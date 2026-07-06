package com.junglyst.customer.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.junglyst.customer.sharedLogic.presentation.productdetail.CartViewModel
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    onBackClick: () -> Unit,
    onDeleteCartClick: () -> Unit,
    onQuantityIncrease: (itemId: Int) -> Unit,
    onQuantityDecrease: (itemId: Int) -> Unit,
    onPromoApplyClick: (code: String) -> Unit,
    onCheckoutClick: (cartId: String) -> Unit,
    viewModel: CartViewModel = koinViewModel(),
    modifier: Modifier = Modifier
) {
    // Color Tokens matching your application assets
    val primaryDarkGreen = Color(0xFF132A23)
    val accentGold = Color(0xFFC5A852)
    val neutralLightBg = Color(0xFFF7F9F8)
    val textMuted = Color(0xFF5A6961)

    val state by viewModel.currentCartState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.getCartDetails(sessionId = "guest_session_id") // Replace with actual session ID
    }

    state?.let {
        Scaffold(
            modifier = modifier.fillMaxSize(),
            containerColor = neutralLightBg,

            // 1. STICKY TOP HEADER
            topBar = {
                TopAppBar(
                    title = {
                        val count = it.items.sumOf { it.quantity }
                        Text(
                            text = "Your cart · $count ${if (count == 1) "item" else "items"}",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Serif,
                            color = Color.Black
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onBackClick) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = Color.Black
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = onDeleteCartClick) {
                            Icon(
                                imageVector = Icons.Outlined.Delete,
                                contentDescription = "Clear Cart",
                                tint = textMuted
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
                )
            },

            // 2. STICKY BOTTOM SECTION
            bottomBar = {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    tonalElevation = 12.dp,
                    shadowElevation = 24.dp,
                    color = Color.White
                ) {
                    Column(
                        modifier = Modifier
                            .navigationBarsPadding()
                            .padding(horizontal = 24.dp, vertical = 20.dp)
                    ) {
                        // Total Value Summary Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Total",
                                fontSize = 22.sp,
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold,
                                color = primaryDarkGreen
                            )
                            Text(
                                text = String.format(
                                    LocalLocale.current.platformLocale,
                                    "₹%,.0f",
                                    it.total
                                ),
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Primary Checkout Sticky Button
                        Button(
                            onClick = { onCheckoutClick(it.id) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp),
                            shape = RoundedCornerShape(27.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = primaryDarkGreen)
                        ) {
                            Text(
                                text = "PLACE ORDER",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                letterSpacing = 1.2.sp
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->

            // SCROLLABLE LIST CONTENT
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Vendor Header Banner Grouping (Extracted from the product seller payload)
                // val uniqueSellers = it.items.map { it.sellerStoreName }.distinct()

                /**
                 * uniqueSellers.forEach { sellerName ->
                 *                     item {
                 *                         Row(
                 *                             modifier = Modifier
                 *                                 .fillMaxWidth()
                 *                                 .clip(RoundedCornerShape(12.dp))
                 *                                 .background(Color.White)
                 *                                 .padding(horizontal = 16.dp, vertical = 12.dp),
                 *                             verticalAlignment = Alignment.CenterVertically
                 *                         ) {
                 *                             Text(
                 *                                 text = "STUDIO · ${sellerName.uppercase(LocalLocale.current.platformLocale)}",
                 *                                 color = accentGold,
                 *                                 fontSize = 11.sp,
                 *                                 fontWeight = FontWeight.Bold,
                 *                                 letterSpacing = 1.sp
                 *                             )
                 *                             Text(
                 *                                 text = " · ships in 24h",
                 *                                 color = textMuted,
                 *                                 fontSize = 11.sp,
                 *                                 fontStyle = FontStyle.Italic
                 *                             )
                 *                         }
                 *                     }
                 */

                // Render specific items matching this seller store partition
                items(it.items) { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Image Box
                            Box(
                                modifier = Modifier
                                    .size(80.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color(0xFF557C65), Color(0xFF8AA996))
                                        )
                                    )
                            ) {
                                // AsyncImage(model = item.imageUrl, contentDescription = null, ...)
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            // Item Description & Counter Controls
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.name,
                                    fontSize = 16.sp,
                                    fontFamily = FontFamily.Serif,
                                    fontWeight = FontWeight.Bold,
                                    color = primaryDarkGreen,
                                    maxLines = 1
                                )
                                Text(
                                    text = "Variant : ${item.variantName ?: "Standard"}",
                                    fontSize = 13.sp,
                                    fontStyle = FontStyle.Italic,
                                    color = textMuted
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                // Quantity Pill Counter Box Selector
                                Row(
                                    modifier = Modifier
                                        .border(
                                            1.dp,
                                            Color(0xFFE2E8E5),
                                            RoundedCornerShape(14.dp)
                                        )
                                        .padding(horizontal = 4.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        text = " − ",
                                        modifier = Modifier
                                            .clickable { onQuantityDecrease(item.id) }
                                            .padding(horizontal = 4.dp),
                                        fontWeight = FontWeight.Bold,
                                        color = Color.Black
                                    )
                                    Text(
                                        text = "${item.quantity}",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = " + ",
                                        modifier = Modifier
                                            .clickable { onQuantityIncrease(item.id) }
                                            .padding(horizontal = 4.dp),
                                        fontWeight = FontWeight.Bold,
                                        color = Color.Black
                                    )
                                }
                            }

                            // Price Tag layout
                            Text(
                                text = String.format(
                                    LocalLocale.current.platformLocale,
                                    "₹%,.0f",
                                    item.totalPrice
                                ),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = accentGold,
                                modifier = Modifier.align(Alignment.Bottom)
                            )
                        }
                    }
                }


                // PROMO CODE CARD SECTION
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, accentGold) //shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(text = "✦", color = accentGold, fontSize = 16.sp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = "Apply promo code",
                                    color = textMuted,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            Button(
                                onClick = { onPromoApplyClick("WELCOME") },
                                colors = ButtonDefaults.buttonColors(containerColor = accentGold),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp)
                            ) {
                                Text(
                                    text = "APPLY",
                                    color = primaryDarkGreen,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }

                // DETAILED INVOICE PRICING RECEIPT CARD
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F4F2))
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text(
                                text = "ORDER SUMMARY",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = primaryDarkGreen,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.height(16.dp))

                            InvoiceLineItem(
                                label = "Subtotal · items",
                                value = it.subtotal
                            )
                            InvoiceLineItem(
                                label = "Curated shipping",
                                value = it.shipping
                            )
                        }
                    }
                }
            }
        }
    }

}

@Composable
fun InvoiceLineItem(label: String, value: Double) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = Color(0xFF5A6961), fontSize = 14.sp)
        Text(
            text = String.format(LocalLocale.current.platformLocale, "₹%,.0f", value),
            color = Color.Black,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
        )
    }
}