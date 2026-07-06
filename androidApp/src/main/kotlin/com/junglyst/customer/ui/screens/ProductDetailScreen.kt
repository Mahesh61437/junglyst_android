package com.junglyst.customer.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.junglyst.customer.sharedLogic.presentation.productdetail.ProductDetailViewModel

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ProductDetailScreen(
    productId: String,
    onBackClick: () -> Unit,
    onShareClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    onAddToCartClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProductDetailViewModel,
) {
    require(productId.isNotBlank()) { "ProductDetailScreen requires a non-empty productId" }
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(productId) {
        viewModel.loadProductDetails(productId)
    }

    LaunchedEffect(state.addToCartSuccess) {
        if (state.addToCartSuccess) {
            viewModel.consumeAddToCartSuccess()
            onAddToCartClick()
        }
    }

    // Design system tokens matching your screens
    val primaryDarkGreen = Color(0xFF132A23)
    val accentGold = Color(0xFFC5A852)
    val lightGrayBg = Color(0xFFF7F9F8)
    val textMuted = Color(0xFF5A6961)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.White,
        // STICKY BOTTOM SECTION
        bottomBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                tonalElevation = 8.dp,
                shadowElevation = 16.dp,
                color = Color.White
            ) {
                Row(
                    modifier = Modifier
                        .navigationBarsPadding()
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    OutlinedButton(
                        onClick = onFavoriteClick,
                        modifier = Modifier.size(54.dp),
                        shape = CircleShape,
                        border = BorderStroke(1.dp, Color(0xFFE2E8E5)),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.FavoriteBorder,
                            contentDescription = "Save Item",
                            tint = primaryDarkGreen
                        )
                    }

                    Button(
                        onClick = { viewModel.addToCart() },
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp),
                        shape = RoundedCornerShape(27.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = primaryDarkGreen),
                        enabled = !state.addToCartInFlight && state.selectedVariantId != null
                    ) {
                        Text(
                            text = "ADD TO CART • ₹${state.selectedPrice}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            letterSpacing = 1.sp
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            // 1. CAROUSEL IMAGE HEADER
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(420.dp)
                ) {
                    // Fallback to stylized gradient loop or remote image network engine
                    val pagerState = rememberPagerState(pageCount = {
                        state.imageUrls.size.coerceAtLeast(1)
                    })

                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxSize()
                    ) { page ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    brush = Brush.verticalGradient(
                                        colors = listOf(Color(0xFF709380), Color(0xFF9CBCA9))
                                    )
                                )
                        ) {
                            /* Integration with Coil or Glide Image loaders:
                            AsyncImage(
                                model = state.imageUrls.getOrNull(page),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            */
                        }
                    }

                    // Floating action layer top actions row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 24.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(
                            onClick = onBackClick,
                            modifier = Modifier.background(Color.White, CircleShape)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = primaryDarkGreen)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            IconButton(onClick = onFavoriteClick, modifier = Modifier.background(Color.White, CircleShape)) {
                                Icon(Icons.Default.FavoriteBorder, contentDescription = "Favorite", tint = primaryDarkGreen)
                            }
                            IconButton(onClick = onShareClick, modifier = Modifier.background(Color.White, CircleShape)) {
                                Icon(Icons.Default.Share, contentDescription = "Share", tint = primaryDarkGreen)
                            }
                        }
                    }

                    // Floating Page Indicators/Counter
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .statusBarsPadding()
                            .padding(top = 16.dp)
                            .background(Color(0x40000000), RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "${pagerState.currentPage + 1}/${pagerState.pageCount}",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Bottom horizontal dot row
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 24.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        repeat(pagerState.pageCount) { index ->
                            val isSelected = pagerState.currentPage == index
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (isSelected) Color.White else Color(0x66FFFFFF))
                                    .size(width = if (isSelected) 16.dp else 6.dp, height = 6.dp)
                            )
                        }
                    }
                }
            }

            // 2. PRODUCT DETAILS CORE BLOCK
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                ) {
                    // Vendor Info row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = state.vendorName.uppercase(),
                                color = accentGold,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = " • verified grower",
                                color = textMuted,
                                fontSize = 11.sp,
                                fontStyle = FontStyle.Italic
                            )
                        }
                        Row {
                            repeat(5) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = accentGold,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Title
                    Text(
                        text = state.title,
                        fontSize = 32.sp,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        color = primaryDarkGreen,
                        lineHeight = 38.sp
                    )

                    Text(
                        text = state.scientificName,
                        fontSize = 15.sp,
                        fontStyle = FontStyle.Italic,
                        color = textMuted,
                        modifier = Modifier.padding(top = 4.dp)
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Price and Stock Summary Info Block
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column {
                            Text(text = "FROM", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = textMuted)
                            Text(
                                text = "₹${state.basePrice}",
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold,
                                color = primaryDarkGreen
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = state.stockWarning,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFB13B2E) // Deep warning red crimson
                            )
                            Text(text = state.shippingInfo, fontSize = 12.sp, color = textMuted)
                        }
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    // 3. SPECIMEN SIZE PICKER
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "SPECIMEN SIZE",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = primaryDarkGreen,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "SIZE GUIDE",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = accentGold,
                            letterSpacing = 1.sp,
                            modifier = Modifier.clickable { /* Show Size Guide Dialog */ }
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        state.sizes.forEach { option ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(64.dp)
                                    .border(
                                        width = if (option.isSelected) 2.dp else 1.dp,
                                        color = if (option.isSelected) primaryDarkGreen else Color(0xFFE2E8E5),
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { viewModel.onSizeSelected(option.variantId) }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = option.size,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = primaryDarkGreen
                                    )
                                    Text(text = option.priceLabel, fontSize = 11.sp, color = textMuted)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    // 4. METRIC CHARACTERISTICS TABLE GRID
                    Text(
                        text = "ABOUT THIS SPECIMEN",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = primaryDarkGreen,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(lightGrayBg)
                    ) {
                        Column {
                            // Map attributes out symmetrically 2x3 grid matrix
                            val chunks = state.specimenDetails.chunked(2)
                            chunks.forEachIndexed { rowIndex, pair ->
                                Row(modifier = Modifier.fillMaxWidth()) {
                                    pair.forEachIndexed { colIndex, item ->
                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .padding(horizontal = 16.dp, vertical = 12.dp)
                                        ) {
                                            Text(
                                                text = item.label,
                                                fontSize = 10.sp,
                                                color = textMuted,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = item.value,
                                                fontSize = 14.sp,
                                                color = Color.Black,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        // Draw inner dynamic grid lines
                                        if (colIndex == 0 && pair.size > 1) {
                                            Box(
                                                modifier = Modifier
                                                    .width(1.dp)
                                                    .height(45.dp)
                                                    .align(Alignment.CenterVertically)
                                                    .background(Color(0xFFE2E8E5))
                                            )
                                        }
                                    }
                                }
                                if (rowIndex < chunks.size - 1) {
                                    HorizontalDivider(color = Color(0xFFE2E8E5), thickness = 1.dp)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    // 5. CURATOR NOTES & DETAIL PARAGRAPHS
                    Text(
                        text = "CURATOR'S NOTE",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = primaryDarkGreen,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = state.curatorNote,
                        fontSize = 18.sp,
                        fontFamily = FontFamily.Serif,
                        color = primaryDarkGreen,
                        lineHeight = 26.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = state.longDescription,
                        fontSize = 14.sp,
                        color = textMuted,
                        lineHeight = 22.sp
                    )

                    Spacer(modifier = Modifier.height(32.dp))

                    // 6. BOTTOM REVIEW SUB-CARD ACCORDION
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, Color(0xFFE2E8E5))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Row {
                                    repeat(5) {
                                        Icon(
                                            imageVector = Icons.Default.Star,
                                            contentDescription = null,
                                            tint = accentGold,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = state.overallRating,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = primaryDarkGreen
                                )
                            }
                            Text(
                                text = "READ ALL →",
                                color = accentGold,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }
                }
            }
        }
    }
}