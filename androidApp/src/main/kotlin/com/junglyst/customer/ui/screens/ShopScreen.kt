package com.junglyst.customer.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.junglyst.customer.sharedLogic.core.AppResult
import com.junglyst.customer.sharedLogic.domain.model.Category
import com.junglyst.customer.sharedLogic.domain.model.Product
import com.junglyst.customer.sharedLogic.domain.model.ProductQuery
import com.junglyst.customer.sharedLogic.domain.usecase.ListCategoriesUseCase
import com.junglyst.customer.sharedLogic.domain.usecase.ListProductsUseCase
import com.junglyst.customer.sharedUI.R
import com.junglyst.customer.ui.ProductCard
import com.junglyst.customer.ui.widgets.FiltersFloatingActionButton
import kotlinx.coroutines.launch

@Composable
fun ShopScreen(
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

    var shouldOpenFiltersBottomSheet by remember { mutableStateOf(false) }

    if (shouldOpenFiltersBottomSheet) {
        FiltersBottomSheet(
            onDismissRequest = {
                shouldOpenFiltersBottomSheet = !shouldOpenFiltersBottomSheet
            },
            onApplyFilters = {})
    }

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
            when (val result = productsUseCase(
                ProductQuery(
                    query = query,
                    filters = selectedCategory?.let { mapOf("category" to it) } ?: emptyMap(),
                    sort = sort,
                    page = 1))) {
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
            when (val result = productsUseCase(
                ProductQuery(
                    query = query,
                    filters = selectedCategory?.let { mapOf("category" to it) } ?: emptyMap(),
                    sort = sort,
                    page = next))) {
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

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Image(
                    painter = painterResource(com.junglyst.customer.R.drawable.ic_back_screen),
                    contentDescription = "close",
                    modifier = Modifier.clickable {
                        onBackHome()
                    }
                )
                Button(onClick = {
                    sort =
                        if (sort == "price_low_to_high") "featured" else "price_low_to_high"; loadFirstPage()
                }) {
                    Text(if (sort == "price_low_to_high") "Sort: Featured" else "Sort: Low->High")
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                trailingIcon = {
                    Image(
                        painter = painterResource(com.junglyst.customer.R.drawable.ic_close),
                        contentDescription = "close"
                    )
                },
                leadingIcon = {
                    Image(
                        painter = painterResource(com.junglyst.customer.R.drawable.baseline_search_24),
                        contentDescription = "search"
                    )
                },
                value = query,
                onValueChange = { query = it },
                label = { Text("Search products") },
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp)),
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { selectedCategory = null; loadFirstPage() }) { Text("All") }
                categories.take(4).forEach { category ->
                    Button(onClick = {
                        selectedCategory = category.id.toString(); loadFirstPage()
                    }) {
                        Text(category.name)
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = { loadFirstPage() },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Apply filters") }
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
                            hasNext -> Button(
                                onClick = { loadNextPage() },
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("Load more") }

                            else -> Text(
                                "End of catalog",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }

        FiltersFloatingActionButton(
            onClick = {
                shouldOpenFiltersBottomSheet = !shouldOpenFiltersBottomSheet
            },
            modifier = Modifier.align(Alignment.BottomEnd)
        )
    }

}
