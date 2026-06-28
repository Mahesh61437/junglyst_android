package com.junglyst.customer.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.junglyst.customer.sharedLogic.domain.model.Product
import com.junglyst.customer.sharedLogic.domain.usecase.GetHomeAggregateUseCase
import com.junglyst.customer.ui.screens.HomeScreen

@Composable
fun DiscoveryRootScreen(
    homeUseCase: GetHomeAggregateUseCase,
    onOpenShop: () -> Unit,
    onOpenGrowers: () -> Unit,
    onSelectProduct: (Product) -> Unit,
    onOpenCart: () -> Unit,
    onOpenOrders: () -> Unit,
    onSignOut: () -> Unit,
) {
    HomeScreen(
        homeUseCase = homeUseCase,
        onOpenShop = onOpenShop,
        onOpenGrowers = onOpenGrowers,
        onSelectProduct = onSelectProduct,
        onOpenCart = onOpenCart,
        onOpenOrders = onOpenOrders,
        onSignOut = onSignOut,
    )
}

@Composable
fun ProductCard(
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
