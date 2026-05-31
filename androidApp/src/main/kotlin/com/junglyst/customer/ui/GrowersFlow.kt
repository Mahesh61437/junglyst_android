package com.junglyst.customer.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.junglyst.customer.sharedLogic.core.AppResult
import com.junglyst.customer.sharedLogic.domain.model.GrowerStorefront
import com.junglyst.customer.sharedLogic.domain.model.GrowerSummary
import com.junglyst.customer.sharedLogic.domain.model.Product
import com.junglyst.customer.sharedLogic.domain.model.ProductQuery
import com.junglyst.customer.sharedLogic.domain.usecase.GetGrowerStorefrontUseCase
import com.junglyst.customer.sharedLogic.domain.usecase.ListGrowersUseCase
import com.junglyst.customer.sharedLogic.domain.usecase.ListProductsUseCase
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

private enum class GrowerScreen {
    Directory,
    Storefront,
}

private enum class StorefrontTab {
    Shop,
    About,
    Reviews,
}

@Composable
fun GrowersRootScreen(
    onBack: () -> Unit,
    onOpenProduct: (Product) -> Unit,
) {
    val listGrowersUseCase: ListGrowersUseCase = koinInject()
    val storefrontUseCase: GetGrowerStorefrontUseCase = koinInject()
    val listProductsUseCase: ListProductsUseCase = koinInject()

    var screen by rememberSaveable { mutableStateOf(GrowerScreen.Directory) }
    var selectedGrowerSlug by rememberSaveable { mutableStateOf<String?>(null) }

    when (screen) {
        GrowerScreen.Directory -> GrowersDirectoryScreen(
            onBack = onBack,
            listGrowersUseCase = listGrowersUseCase,
            onOpenStore = { slug ->
                selectedGrowerSlug = slug
                screen = GrowerScreen.Storefront
            },
        )

        GrowerScreen.Storefront -> GrowerStorefrontScreen(
            slug = selectedGrowerSlug,
            onBack = { screen = GrowerScreen.Directory },
            storefrontUseCase = storefrontUseCase,
            listProductsUseCase = listProductsUseCase,
            onOpenProduct = onOpenProduct,
        )
    }
}

@Composable
private fun GrowersDirectoryScreen(
    onBack: () -> Unit,
    listGrowersUseCase: ListGrowersUseCase,
    onOpenStore: (String) -> Unit,
) {
    val growers = remember { mutableStateListOf<GrowerSummary>() }
    var featuredOnly by rememberSaveable { mutableStateOf(false) }
    var page by remember { mutableIntStateOf(1) }
    var hasNext by remember { mutableStateOf(true) }
    var loading by remember { mutableStateOf(false) }
    var loadingMore by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    fun loadFirstPage() {
        scope.launch {
            loading = true
            error = null
            page = 1
            hasNext = true
            when (val result = listGrowersUseCase(ListGrowersUseCase.Params(featuredOnly = featuredOnly, page = 1))) {
                is AppResult.Success -> {
                    growers.clear()
                    growers.addAll(result.value.items)
                    hasNext = result.value.hasNextPage
                }

                is AppResult.Failure -> error = "Unable to load growers"
            }
            loading = false
        }
    }

    fun loadNextPage() {
        if (!hasNext || loadingMore || loading) return
        scope.launch {
            loadingMore = true
            error = null
            val nextPage = page + 1
            when (val result = listGrowersUseCase(ListGrowersUseCase.Params(featuredOnly = featuredOnly, page = nextPage))) {
                is AppResult.Success -> {
                    growers.addAll(result.value.items)
                    page = nextPage
                    hasNext = result.value.hasNextPage
                }

                is AppResult.Failure -> error = "Unable to load more growers"
            }
            loadingMore = false
        }
    }

    LaunchedEffect(featuredOnly) { loadFirstPage() }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onBack) { Text("Back") }
            Button(onClick = { featuredOnly = !featuredOnly }) {
                Text(if (featuredOnly) "Featured only" else "All growers")
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text("Verified Growers", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(8.dp))
        Text("Directory -> store -> trust builder")
        Spacer(modifier = Modifier.height(12.dp))

        when {
            loading -> CircularProgressIndicator()
            error != null -> Text(error ?: "Error", color = MaterialTheme.colorScheme.error)
            else -> LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(growers, key = { it.id }) { grower ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenStore(grower.slug) }
                            .padding(10.dp),
                    ) {
                        Text(grower.storeName, style = MaterialTheme.typography.titleMedium)
                        Text("${grower.city ?: "India"} · ${grower.yearsExperience} years · ⭐ ${grower.rating}")
                        Text("${grower.listedProducts} listed specimens")
                    }
                }

                item {
                    when {
                        loadingMore -> CircularProgressIndicator()
                        hasNext -> Button(onClick = { loadNextPage() }, modifier = Modifier.fillMaxWidth()) { Text("Load more growers") }
                        else -> Text("End of growers", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun GrowerStorefrontScreen(
    slug: String?,
    onBack: () -> Unit,
    storefrontUseCase: GetGrowerStorefrontUseCase,
    listProductsUseCase: ListProductsUseCase,
    onOpenProduct: (Product) -> Unit,
) {
    var storefront by remember { mutableStateOf<GrowerStorefront?>(null) }
    val products = remember { mutableStateListOf<Product>() }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var tab by rememberSaveable { mutableStateOf(StorefrontTab.Shop) }
    val scope = rememberCoroutineScope()

    fun loadStorefront() {
        if (slug.isNullOrBlank()) return
        scope.launch {
            loading = true
            error = null
            when (val storeResult = storefrontUseCase(slug)) {
                is AppResult.Success -> storefront = storeResult.value
                is AppResult.Failure -> error = "Unable to load storefront"
            }

            when (
                val productsResult = listProductsUseCase(
                    ProductQuery(
                        filters = mapOf("seller_slug" to slug),
                        page = 1,
                        pageSize = 50,
                    )
                )
            ) {
                is AppResult.Success -> {
                    products.clear()
                    products.addAll(productsResult.value.items)
                }

                is AppResult.Failure -> Unit
            }
            loading = false
        }
    }

    LaunchedEffect(slug) { loadStorefront() }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onBack) { Text("Back") }
            Button(onClick = { tab = StorefrontTab.Shop }) { Text("Shop") }
            Button(onClick = { tab = StorefrontTab.About }) { Text("About") }
            Button(onClick = { tab = StorefrontTab.Reviews }) { Text("Reviews") }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text(storefront?.storeName ?: "Storefront", style = MaterialTheme.typography.headlineSmall)
        Text(storefront?.tagline ?: "Verified grower")
        Spacer(modifier = Modifier.height(8.dp))

        if (loading) {
            CircularProgressIndicator()
            return@Column
        }
        if (error != null) {
            Text(error ?: "Error", color = MaterialTheme.colorScheme.error)
            return@Column
        }

        when (tab) {
            StorefrontTab.Shop -> LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(products, key = { it.id }) { product ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenProduct(product) }
                            .padding(10.dp),
                    ) {
                        Text(product.name, style = MaterialTheme.typography.titleMedium)
                        Text(product.subtitle ?: "Curated specimen")
                        Text(product.price)
                    }
                }
            }

            StorefrontTab.About -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Bio")
                Text(storefront?.bio ?: "No bio yet")
                Text("Credentials & checks", style = MaterialTheme.typography.titleMedium)
                Text("Identity verified: ${if (storefront?.identityVerified == true) "Yes" else "No"}")
                Text("Experience: ${storefront?.experienceYears ?: 0} years")
                Text("Sales: ${storefront?.totalSales ?: 0}")
                Text("Expertise: ${(storefront?.expertiseTags ?: emptyList()).joinToString()}")
            }

            StorefrontTab.Reviews -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Store rating", style = MaterialTheme.typography.titleMedium)
                Text("⭐ ${storefront?.rating ?: 0.0}")
                Text("Verified grower reviews are aggregated at product level.")
                products.take(3).forEach { product ->
                    Text("• ${product.name} · ${product.price}")
                }
            }
        }
    }
}
