package com.junglyst.customer.ui.widgets

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FabPosition
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun FiltersFloatingActionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    ExtendedFloatingActionButton(
        onClick = onClick,
        modifier = modifier.height(56.dp), // Height profile of standard premium capsules
        containerColor = Color(0xFF132A23), // Deep forest green background
        contentColor = Color(0xFFC5A852),    // Premium gold accents
        shape = RoundedCornerShape(28.dp),  // Fully rounded capsule edge
        elevation = androidx.compose.material3.FloatingActionButtonDefaults.elevation(
            defaultElevation = 6.dp,
            pressedElevation = 2.dp
        )
    ) {
        Icon(
            imageVector = FiltersSwapIcon,
            contentDescription = "Filters and Sorting Options",
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "Filters",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp
        )
    }
}

val FiltersSwapIcon: ImageVector
    get() = ImageVector.Builder(
        name = "FiltersSwapIcon",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).path(
        fill = SolidColor(Color.Black),
        pathFillType = PathFillType.NonZero
    ) {
        // Up Arrow (Left Side)
        moveTo(7f, 20f)
        lineTo(7f, 8f)
        lineTo(4f, 11f)
        lineTo(3f, 10f)
        lineTo(8f, 5f)
        lineTo(13f, 10f)
        lineTo(12f, 11f)
        lineTo(9f, 8f)
        lineTo(9f, 20f)
        close()

        // Down Arrow (Right Side)
        moveTo(16f, 4f)
        lineTo(16f, 16f)
        lineTo(13f, 13f)
        lineTo(12f, 14f)
        lineTo(17f, 19f)
        lineTo(22f, 14f)
        lineTo(21f, 13f)
        lineTo(18f, 16f)
        lineTo(18f, 4f)
        close()
    }.build()




@Preview(showBackground = true)
@Composable
fun FiltersFabPreview() {
    Scaffold(
        floatingActionButton = {
            FiltersFloatingActionButton(
                onClick = { /* Open FiltersBottomSheet here */ }
            )
        },
        floatingActionButtonPosition = FabPosition.Center, // Centers it at the bottom of the screen layout
        containerColor = Color(0xFFF7F9F8)
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "Product List Content Goes Here", color = Color.Gray)
        }
    }
}