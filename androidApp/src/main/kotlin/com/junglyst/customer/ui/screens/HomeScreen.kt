package com.junglyst.customer.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.junglyst.customer.sharedLogic.core.AppResult
import com.junglyst.customer.sharedLogic.domain.model.HomeAggregator
import com.junglyst.customer.sharedLogic.domain.model.HomeAggregatorProduct
import com.junglyst.customer.sharedLogic.domain.model.Product
import com.junglyst.customer.sharedLogic.domain.usecase.GetHomeAggregateUseCase
import com.junglyst.customer.sharedLogic.mapper.toCarouselBanner
import com.junglyst.customer.ui.widgets.AutoPlayCarouselBanner
import com.junglyst.customer.ui.widgets.ProductGridItem
import kotlinx.coroutines.launch

private fun HomeAggregatorProduct.toProductCardModel(): Product = Product(
    id = id,
    slug = slug,
    name = name,
    subtitle = categoryName,
    price = price.ifBlank { "Price unavailable" },
    imageUrl = imageUrl,
    growerName = null,
)

@Composable
fun HomeScreen(
    homeUseCase: GetHomeAggregateUseCase,
    onOpenShop: () -> Unit,
    onOpenGrowers: () -> Unit,
    onSelectProduct: (Product) -> Unit,
    onOpenCart: () -> Unit,
    onOpenOrders: () -> Unit,
    onSignOut: () -> Unit,
) {
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var home by remember { mutableStateOf<HomeAggregator?>(null) }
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        val stats = home?.stats
        Text(
            text = "Discover from ${stats?.totalSellers ?: 0} trusted sellers",
            style = MaterialTheme.typography.headlineMedium,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = "${stats?.totalProducts ?: 0} products available right now")
        Spacer(modifier = Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onOpenShop) { Text("Open Shop") }
            Button(onClick = onOpenGrowers) { Text("Growers") }
            Button(onClick = onOpenCart) { Text("Cart") }
            Button(onClick = onOpenOrders) { Text("Orders") }
            Button(onClick = onSignOut) { Text("Sign out") }
            Button(onClick = { loadHome() }) { Text("Refresh") }
        }

        Spacer(modifier = Modifier.height(16.dp))
        when {
            loading -> CircularProgressIndicator()
            error != null -> Text(error ?: "Error", color = MaterialTheme.colorScheme.error)
            else -> home?.let {
                HomeScreenDetail(
                    homeAggregator = it,
                    onSelectProduct = onSelectProduct,
                    onBannerClick = {},
                )
            }
        }
    }
}

@Composable
fun HomeScreenDetail(
    homeAggregator: HomeAggregator,
    onSelectProduct: (Product) -> Unit,
    onBannerClick: (id: String) -> Unit
) {

    AutoPlayCarouselBanner(
        items = homeAggregator.featuredSellers.map { it.toCarouselBanner() },
        onCarouselItemClick = { onBannerClick(it) })
    LazyVerticalGrid(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        columns = GridCells.Fixed(2),
    ) {
        val featured = homeAggregator.products
        items(featured, key = { it.id.ifBlank { it.slug } }) { product ->

            // Pass the click actions straight into the mapping converter function
            val productCardModel = product.toProductCardModel()

            // Composable takes just the model
            ProductGridItem(
                product = productCardModel,
                onProductClick = { onSelectProduct(productCardModel) },
                onProductAdded = { /* Handle add to cart */ })
        }
    }
}