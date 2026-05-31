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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import com.junglyst.customer.sharedLogic.domain.model.Category
import com.junglyst.customer.sharedLogic.domain.model.HomeAggregate
import com.junglyst.customer.sharedLogic.domain.model.PagedResult
import com.junglyst.customer.sharedLogic.domain.model.Product
import com.junglyst.customer.sharedLogic.domain.model.ProductQuery
import com.junglyst.customer.sharedLogic.domain.model.Review
import com.junglyst.customer.sharedLogic.domain.usecase.GetHomeAggregateUseCase
import com.junglyst.customer.sharedLogic.domain.usecase.ListCategoriesUseCase
import com.junglyst.customer.sharedLogic.domain.usecase.ListProductsUseCase
import com.junglyst.customer.sharedLogic.domain.usecase.ListReviewsUseCase
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

private enum class DiscoveryScreen {
    Home,
    Shop,
    Growers,
    Product,
    Reviews,
    Buy,
}

@Composable
fun DiscoveryRootScreen(onSignOut: () -> Unit) {
    val homeUseCase: GetHomeAggregateUseCase = koinInject()
    val categoriesUseCase: ListCategoriesUseCase = koinInject()
    val productsUseCase: ListProductsUseCase = koinInject()
    val reviewsUseCase: ListReviewsUseCase = koinInject()

    var screen by rememberSaveable { mutableStateOf(DiscoveryScreen.Home) }
    var selectedProduct by remember { mutableStateOf<Product?>(null) }

    Surface(modifier = Modifier.fillMaxSize()) {
        when (screen) {
            DiscoveryScreen.Home -> HomeScreen(
                homeUseCase = homeUseCase,
                onOpenShop = { screen = DiscoveryScreen.Shop },
                onOpenGrowers = { screen = DiscoveryScreen.Growers },
                onSelectProduct = {
                    selectedProduct = it
                    screen = DiscoveryScreen.Product
                },
                onSignOut = onSignOut,
            )

            DiscoveryScreen.Shop -> ShopScreen(
                categoriesUseCase = categoriesUseCase,
                productsUseCase = productsUseCase,
                onBackHome = { screen = DiscoveryScreen.Home },
                onSelectProduct = {
                    selectedProduct = it
                    screen = DiscoveryScreen.Product
                },
            )

            DiscoveryScreen.Growers -> GrowersRootScreen(
                onBack = { screen = DiscoveryScreen.Home },
                onOpenProduct = {
                    selectedProduct = it
                    screen = DiscoveryScreen.Product
                },
            )

            DiscoveryScreen.Product -> ProductDetailScreen(
                product = selectedProduct,
                onBack = { screen = DiscoveryScreen.Shop },
                onOpenReviews = { screen = DiscoveryScreen.Reviews },
                onBuyNow = { screen = DiscoveryScreen.Buy },
            )

            DiscoveryScreen.Reviews -> ReviewsScreen(
                reviewsUseCase = reviewsUseCase,
                product = selectedProduct,
                onBack = { screen = DiscoveryScreen.Product },
            )

            DiscoveryScreen.Buy -> BuyFlowScreen(
                onBack = { screen = DiscoveryScreen.Home },
            )
        }
    }
}

@Composable
private fun HomeScreen(
    homeUseCase: GetHomeAggregateUseCase,
    onOpenShop: () -> Unit,
    onOpenGrowers: () -> Unit,
    onSelectProduct: (Product) -> Unit,
    onSignOut: () -> Unit,
) {
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var home by remember { mutableStateOf<HomeAggregate?>(null) }
    val scope = rememberCoroutineScope()

    fun loadHome() {
        scope.launch {
            loading = true
            error = null
            when (val result = homeUseCase(Unit)) {
                is AppResult.Success -> home = result.value
                is AppResult.Failure -> error = "Unable to load home"
            }
            loading = false
        }
    }

    LaunchedEffect(Unit) { loadHome() }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(text = home?.welcomeTitle ?: "Welcome back", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = home?.heroTitle ?: "Quietly curated. For the patient collector.")
        Spacer(modifier = Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onOpenShop) { Text("Open Shop") }
            Button(onClick = onOpenGrowers) { Text("Growers") }
            Button(onClick = onSignOut) { Text("Sign out") }
            Button(onClick = { loadHome() }) { Text("Refresh") }
        }

        Spacer(modifier = Modifier.height(16.dp))
        when {
            loading -> CircularProgressIndicator()
            error != null -> Text(error ?: "Error", color = MaterialTheme.colorScheme.error)
            else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                val featured = home?.featuredProducts.orEmpty()
                items(featured, key = { it.id }) { product ->
                    ProductCard(product = product, onClick = { onSelectProduct(product) })
                }
            }
        }
    }
}

@Composable
private fun ShopScreen(
    categoriesUseCase: ListCategoriesUseCase,
    productsUseCase: ListProductsUseCase,
    onBackHome: () -> Unit,
    onSelectProduct: (Product) -> Unit,
) {
    val products = remember { mutableStateListOf<Product>() }
    var categories by remember { mutableStateOf<List<Category>>(emptyList()) }
    var selectedCategory by rememberSaveable { mutableStateOf<String?>(null) }
    var query by rememberSaveable { mutableStateOf("") }
    var sort by rememberSaveable { mutableStateOf<String?>(null) }
    var page by remember { mutableIntStateOf(1) }
    var hasNext by remember { mutableStateOf(true) }
    var loading by remember { mutableStateOf(false) }
    var loadingMore by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    fun loadCategories() {
        scope.launch {
            when (val result = categoriesUseCase(Unit)) {
                is AppResult.Success -> categories = result.value
                is AppResult.Failure -> Unit
            }
        }
    }

    fun loadFirstPage() {
        scope.launch {
            loading = true
            error = null
            page = 1
            hasNext = true
            when (val result = productsUseCase(ProductQuery(query = query, filters = selectedCategory?.let { mapOf("category" to it) } ?: emptyMap(), sort = sort, page = 1))) {
                is AppResult.Success -> {
                    products.clear()
                    products.addAll(result.value.items)
                    hasNext = result.value.hasNextPage
                }
                is AppResult.Failure -> error = "Unable to load products"
            }
            loading = false
        }
    }

    fun loadNextPage() {
        if (!hasNext || loadingMore || loading) return
        scope.launch {
            loadingMore = true
            error = null
            val next = page + 1
            when (val result = productsUseCase(ProductQuery(query = query, filters = selectedCategory?.let { mapOf("category" to it) } ?: emptyMap(), sort = sort, page = next))) {
                is AppResult.Success -> {
                    products.addAll(result.value.items)
                    page = next
                    hasNext = result.value.hasNextPage
                }
                is AppResult.Failure -> error = "Unable to load more"
            }
            loadingMore = false
        }
    }

    LaunchedEffect(Unit) {
        loadCategories()
        loadFirstPage()
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onBackHome) { Text("Back") }
            Button(onClick = { sort = if (sort == "price_low_to_high") "featured" else "price_low_to_high"; loadFirstPage() }) {
                Text(if (sort == "price_low_to_high") "Sort: Featured" else "Sort: Low->High")
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Search products") },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { selectedCategory = null; loadFirstPage() }) { Text("All") }
            categories.take(4).forEach { category ->
                Button(onClick = { selectedCategory = category.id.toString(); loadFirstPage() }) {
                    Text(category.name)
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = { loadFirstPage() }, modifier = Modifier.fillMaxWidth()) { Text("Apply filters") }
        Spacer(modifier = Modifier.height(12.dp))

        when {
            loading -> CircularProgressIndicator()
            error != null -> Text(error ?: "Error", color = MaterialTheme.colorScheme.error)
            else -> LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 12.dp),
            ) {
                items(products, key = { it.id }) { product ->
                    ProductCard(product = product, onClick = { onSelectProduct(product) })
                }
                item {
                    when {
                        loadingMore -> CircularProgressIndicator()
                        hasNext -> Button(onClick = { loadNextPage() }, modifier = Modifier.fillMaxWidth()) { Text("Load more") }
                        else -> Text("End of catalog", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun ProductDetailScreen(
    product: Product?,
    onBack: () -> Unit,
    onOpenReviews: () -> Unit,
    onBuyNow: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onBack) { Text("Back") }
            Button(onClick = onOpenReviews, enabled = product != null) { Text("Reviews") }
        }
        Spacer(modifier = Modifier.height(16.dp))
        if (product == null) {
            Text("No product selected")
            return
        }
        Text(product.name, style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Text(product.subtitle ?: "Curated specimen")
        Spacer(modifier = Modifier.height(8.dp))
        Text("Price: ${product.price}")
        Spacer(modifier = Modifier.height(8.dp))
        Text("Grower: ${product.growerName ?: "Verified grower"}")
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = {}, modifier = Modifier.fillMaxWidth()) { Text("Add to cart") }
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = onBuyNow, modifier = Modifier.fillMaxWidth()) { Text("Go to checkout") }
    }
}

@Composable
private fun ReviewsScreen(
    reviewsUseCase: ListReviewsUseCase,
    product: Product?,
    onBack: () -> Unit,
) {
    val reviews = remember { mutableStateListOf<Review>() }
    var page by remember { mutableIntStateOf(1) }
    var hasNext by remember { mutableStateOf(true) }
    var loading by remember { mutableStateOf(false) }
    var loadingMore by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    fun loadFirstPage() {
        val productId = product?.id ?: return
        scope.launch {
            loading = true
            error = null
            page = 1
            hasNext = true
            when (val result = reviewsUseCase(ListReviewsUseCase.Params(productId = productId, page = 1))) {
                is AppResult.Success -> {
                    reviews.clear()
                    reviews.addAll(result.value.items)
                    hasNext = result.value.hasNextPage
                }
                is AppResult.Failure -> error = "Unable to load reviews"
            }
            loading = false
        }
    }

    fun loadNextPage() {
        val productId = product?.id ?: return
        if (!hasNext || loadingMore || loading) return
        scope.launch {
            loadingMore = true
            error = null
            val next = page + 1
            when (val result = reviewsUseCase(ListReviewsUseCase.Params(productId = productId, page = next))) {
                is AppResult.Success -> {
                    reviews.addAll(result.value.items)
                    page = next
                    hasNext = result.value.hasNextPage
                }
                is AppResult.Failure -> error = "Unable to load more reviews"
            }
            loadingMore = false
        }
    }

    LaunchedEffect(product?.id) { loadFirstPage() }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Button(onClick = onBack) { Text("Back") }
        Spacer(modifier = Modifier.height(12.dp))
        Text(text = "Reviews · ${product?.name ?: "Product"}", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(12.dp))

        when {
            loading -> CircularProgressIndicator()
            error != null -> Text(error ?: "Error", color = MaterialTheme.colorScheme.error)
            else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(reviews, key = { it.id }) { review ->
                    Column(modifier = Modifier.fillMaxWidth().padding(8.dp)) {
                        Text("${review.authorName} · ${review.rating}")
                        Text(review.comment)
                    }
                }
                item {
                    when {
                        loadingMore -> CircularProgressIndicator()
                        hasNext -> Button(onClick = { loadNextPage() }, modifier = Modifier.fillMaxWidth()) { Text("Load more reviews") }
                        else -> Text("No more reviews", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun ProductCard(
    product: Product,
    onClick: () -> Unit,
) {
    val subtitle = product.subtitle
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(10.dp),
    ) {
        Text(product.name, style = MaterialTheme.typography.titleMedium)
        if (!subtitle.isNullOrBlank()) Text(subtitle)
        Text(product.price, style = MaterialTheme.typography.titleSmall)
    }
}
