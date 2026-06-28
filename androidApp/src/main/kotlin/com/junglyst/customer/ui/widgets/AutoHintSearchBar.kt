package com.junglyst.customer.ui.widgets

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.junglyst.customer.R
import kotlinx.coroutines.delay

@Composable
fun AutoHintSearchBar(
    hints: List<String>,
    onSearchBarClick: () -> Unit,
    modifier: Modifier = Modifier,
    hintRotationDelayMillis: Long = 3000L,
    backgroundColor: Color = Color.White,
    contentColor: Color = Color(0xFF3F4166) // Matches your dark navy text/icon color
) {
    // State to track the current rotating hint index
    var currentHintIndex by remember { mutableStateOf(0) }

    // Coroutine effect to rotate the hints automatically
    if (hints.isNotEmpty()) {
        LaunchedEffect(hints, hintRotationDelayMillis) {
            while (true) {
                delay(hintRotationDelayMillis)
                currentHintIndex = (currentHintIndex + 1) % hints.size
            }
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .shadow(elevation = 4.dp, shape = RoundedCornerShape(28.dp)) // Pill shape shadow
            .clip(RoundedCornerShape(28.dp))
            .background(backgroundColor)
            .clickable { onSearchBarClick() }
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 1. Leading Search Icon
        Icon(
            painter = painterResource(R.drawable.ic_product_add),
            contentDescription = "Search Icon",
            tint = contentColor,
            modifier = Modifier.size(24.dp)
        )

        Spacer(modifier = Modifier.width(12.dp))

        // 2. Rotating Hint Text Container
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            contentAlignment = Alignment.CenterStart
        ) {
            if (hints.isNotEmpty()) {
                AnimatedContent(
                    targetState = hints[currentHintIndex],
                    transitionSpec = {
                        // Enter from the top, exit out the bottom
                        slideInVertically { height -> -height } + fadeIn() togetherWith
                                slideOutVertically { height -> height } + fadeOut()
                    },
                    label = "HintRotationAnimation"
                ) { text ->
                    Text(
                        text = text,
                        color = contentColor.copy(alpha = 0.6f),
                        fontSize = 16.sp,
                        lineHeight = 20.sp
                    )
                }
            }
        }


    }
}

@Preview
@Composable
fun HomeScreenContent() {
    val searchHints = listOf(
        "What are you looking for?",
        "Search for summer dresses...",
        "Find shoes and sneakers...",
        "Browse latest electronics!"
    )

    // Define the specific icons/actions seen in your design


    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF7F8FA)) // Light background to pop the white bar
            .padding(16.dp)
    ) {
        AutoHintSearchBar(
            hints = searchHints,
            onSearchBarClick = { /* Navigate to full Search Screen */ }
        )
    }
}