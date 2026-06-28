package com.junglyst.customer.ui.widgets

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.junglyst.customer.sharedLogic.domain.model.Product

@Composable
fun ProductGridItem(
    product: Product,
    modifier: Modifier = Modifier,
    onProductClick: (product: Product) -> Unit,
    onProductAdded: (product: Product) -> Unit
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onProductClick(product) },
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            // Upper Image/Visual Placeholder Section
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f) // Makes the image area perfectly square
                    .padding(8.dp) // Subtle gap from card border
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF557C65), // Darker sage green gradient top
                                Color(0xFF8AA996)  // Lighter sage green bottom
                            )
                        )
                    )
            ) {
                // If using Coil, replace this Box background with:
              //   AsyncImage(model = product.imageUrl, contentDescription = null, ...)
            }

            // Lower Info Details Section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, bottom = 16.dp, top = 8.dp)
            ) {
                Text(
                    text = product.name,
                    color = Color(0xFF112211), // Dark off-black editorial tone
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif
                )

                Text(
                    text = product.slug,
                    color = Color(0xFF707A75), // Slate muted subtext
                    fontSize = 14.sp,
                    fontStyle = FontStyle.Italic,
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Price and Add Action Button Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "₹${product.price}",
                        color = Color(0xFFC5A852), // Muted gold theme accent color
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )

                    // Deep Green Round Action Button
                    IconButton(
                        onClick = { onProductAdded(product) },
                        modifier = Modifier
                            .size(40.dp)
                            .background(Color(0xFF132A23), shape = CircleShape)
                    ) {
                        Icon(
                            painter = painterResource(id = com.junglyst.customer.R.drawable.ic_product_add),
                            contentDescription = "Add to Cart",
                            tint = Color(0xFFC5A852), // Gold cross indicator
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}