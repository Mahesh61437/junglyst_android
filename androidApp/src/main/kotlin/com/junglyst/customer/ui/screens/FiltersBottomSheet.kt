package com.junglyst.customer.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FiltersBottomSheet(
    onDismissRequest: () -> Unit,
    onApplyFilters: (FilterUiState) -> Unit,
    modifier: Modifier = Modifier,
    initialState: FilterUiState = FilterUiState()
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scrollState = rememberScrollState()

    // Internal mutable states tracking user selection modifications before clicking "Show Results"
    var selectedCategories by remember { mutableStateOf(initialState.selectedCategories) }
    var selectedCareLevels by remember { mutableStateOf(initialState.selectedCareLevels) }
    var priceRange by remember { mutableStateOf(initialState.priceRange) }
    var selectedSortOption by remember { mutableStateOf(initialState.selectedSortOption) }

    val categoriesList = listOf("Bucephalandra", "Cryptocoryne", "Anubias", "Moss", "Stem plants", "Hardscape")

    // Theme Colors
    val primaryDarkGreen = Color(0xFF132A23)
    val accentGold = Color(0xFFC5A852)
    val neutralMutedText = Color(0xFF5A6961)

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        containerColor = Color.White,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(scrollState)
                .padding(horizontal = 24.dp)
        ) {
            // Header Section
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Filter & Sort",
                    fontSize = 24.sp,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                TextButton(
                    onClick = {
                        selectedCategories = emptySet()
                        selectedCareLevels = emptySet()
                        priceRange = 450f..4200f
                        selectedSortOption = SortOption.FEATURED
                    }
                ) {
                    Text(
                        text = "CLEAR ALL",
                        color = accentGold,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Section: Category (Multi-select Grid)
            SectionHeader(text = "CATEGORY", color = primaryDarkGreen)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                categoriesList.forEach { category ->
                    val isSelected = selectedCategories.contains(category)
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            selectedCategories = if (isSelected) {
                                selectedCategories - category
                            } else {
                                selectedCategories + category
                            }
                        },
                        label = { Text(text = category, fontWeight = FontWeight.SemiBold) },
                        shape = RoundedCornerShape(20.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = Color.White,
                            labelColor = primaryDarkGreen,
                            selectedContainerColor = primaryDarkGreen,
                            selectedLabelColor = Color.White
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = Color(0xFFE2E8E5),
                            selectedBorderColor = primaryDarkGreen
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Section: Care Level (Multi-select Buttons)
            SectionHeader(text = "CARE LEVEL", color = primaryDarkGreen)
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                CareLevel.values().forEach { level ->
                    val isSelected = selectedCareLevels.contains(level)
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            selectedCareLevels = if (isSelected) {
                                selectedCareLevels - level
                            } else {
                                selectedCareLevels + level
                            }
                        },
                        label = { Text(text = level.name, fontWeight = FontWeight.SemiBold) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f),
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = Color.White,
                            labelColor = primaryDarkGreen,
                            selectedContainerColor = primaryDarkGreen,
                            selectedLabelColor = Color.White
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = Color(0xFFE2E8E5),
                            selectedBorderColor = primaryDarkGreen
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Section: Price Range
            SectionHeader(text = "PRICE RANGE", color = primaryDarkGreen)
            RangeSlider(
                modifier = Modifier.clip(RoundedCornerShape(24.dp)),
                value = priceRange,
                onValueChange = { priceRange = it },
                valueRange = 450f..4200f,
                colors = SliderDefaults.colors(
                    thumbColor = Color.White,
                    activeTrackColor = primaryDarkGreen,
                    inactiveTrackColor = Color(0xFFE2E8E5)
                )
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "₹${priceRange.start.roundToInt()}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color.Black
                )
                Text(
                    text = "—",
                    color = neutralMutedText
                )
                Text(
                    text = "₹${priceRange.endInclusive.roundToInt()}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color.Black
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Section: Sort By (Single choice Radio Group)
            SectionHeader(text = "SORT BY", color = primaryDarkGreen)
            Column(modifier = Modifier.fillMaxWidth()) {
                SortOption.values().forEach { option ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = (selectedSortOption == option),
                                onClick = { selectedSortOption = option }
                            )
                            .padding(vertical = 0.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = option.displayName,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.Black
                        )
                        RadioButton(
                            selected = (selectedSortOption == option),
                            onClick = { selectedSortOption = option },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = primaryDarkGreen,
                                unselectedColor = Color(0xFFDCDCDC)
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Action Footer Buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onDismissRequest,
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp),
                    shape = RoundedCornerShape(27.dp),
                    border = ButtonDefaults.outlinedButtonBorder.copy(
                        brush = androidx.compose.ui.graphics.SolidColor(Color(0xFFE2E8E5))
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = primaryDarkGreen)
                ) {
                    Text(text = "CANCEL", fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                }

                Button(
                    onClick = {
                        onApplyFilters(
                            FilterUiState(
                                selectedCategories,
                                selectedCareLevels,
                                priceRange,
                                selectedSortOption
                            )
                        )
                    },
                    modifier = Modifier
                        .weight(1.3f)
                        .height(54.dp),
                    shape = RoundedCornerShape(27.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = primaryDarkGreen)
                ) {
                    Text(text = "SHOW 24 RESULTS", fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                }
            }
        }
    }
}

@Composable
fun SectionHeader(text: String, color: Color) {
    Text(
        text = text,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.5.sp,
        color = color,
        modifier = Modifier.padding(bottom = 12.dp)
    )
}

enum class CareLevel { Easy, Medium, Advanced }

enum class SortOption(val displayName: String) {
    FEATURED("Featured"),
    NEW_ARRIVALS("New arrivals"),
    PRICE_LOW_HIGH("Price: low to high")
}

data class FilterUiState(
    val selectedCategories: Set<String> = emptySet(),
    val selectedCareLevels: Set<CareLevel> = emptySet(),
    val priceRange: ClosedFloatingPointRange<Float> = 450f..4200f,
    val selectedSortOption: SortOption = SortOption.FEATURED
)


@Preview(showBackground = true)
@Composable
fun FiltersBottomSheetPreview() {
    var showSheet by remember { mutableStateOf(true) }
    var currentFilters by remember { mutableStateOf(FilterUiState()) }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {


        if (showSheet) {
            FiltersBottomSheet(
                initialState = currentFilters,
                onDismissRequest = { showSheet = false },
                onApplyFilters = { appliedState ->
                    currentFilters = appliedState
                    showSheet = false
                    // Execute backend/database search update query here
                }
            )
        }
    }
}