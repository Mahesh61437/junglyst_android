package com.junglyst.customer.sharedLogic.presentation.productdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.junglyst.customer.sharedLogic.core.AppResult
import com.junglyst.customer.sharedLogic.domain.model.ProductDetail
import com.junglyst.customer.sharedLogic.domain.usecase.GetCartUseCase
import com.junglyst.customer.sharedLogic.domain.usecase.product.ProductDetailUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProductDetailUiState(
    val isLoading: Boolean,
    val errorMessage: String?,
    val imageUrls: List<String>,
    val vendorName: String,
    val title: String,
    val scientificName: String,
    val basePrice: String,
    val stockWarning: String,
    val shippingInfo: String,
    val sizes: List<ProductSizeOption>,
    val selectedPrice: String,
    val selectedVariantId: String?,
    val specimenDetails: List<SpecimenDetail>,
    val curatorNote: String,
    val longDescription: String,
    val overallRating: String,
    val addToCartInFlight: Boolean,
    val addToCartSuccess: Boolean,
)

data class ProductSizeOption(
    val variantId: String,
    val size: String,
    val priceLabel: String,
    val priceValue: String,
    val isSelected: Boolean,
)

data class SpecimenDetail(
    val label: String,
    val value: String,
)

class ProductDetailViewModel(
    private val productDetailUseCase: ProductDetailUseCase,
    private val getCartUseCase: GetCartUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(buildInitialState())
    val state: StateFlow<ProductDetailUiState> = _state.asStateFlow()

    fun onSizeSelected(variantId: String) {
        val current = _state.value
        val updatedSizes = current.sizes.map { option ->
            option.copy(isSelected = option.variantId == variantId)
        }
        val selected = updatedSizes.firstOrNull { it.isSelected }
        _state.value = current.copy(
            sizes = updatedSizes,
            selectedPrice = selected?.priceValue ?: current.selectedPrice,
            selectedVariantId = selected?.variantId ?: current.selectedVariantId,
        )
    }

    fun loadProductDetails(productId: String) {

        viewModelScope.launch {

            _state.update {
                _state.value.copy(isLoading = true, errorMessage = null)
            }
            when (val result = productDetailUseCase(ProductDetailUseCase.Params(productId))) {
                is AppResult.Success -> {
                    _state.update {
                        buildStateFromProduct(result.value)
                    }

                }
                is AppResult.Failure -> {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        errorMessage = "Unable to load product details",
                    )
                }
            }
        }
    }

    fun addToCart(sessionId: String? = null) {
        val variantId = _state.value.selectedVariantId ?: return
        if (_state.value.addToCartInFlight) return
        viewModelScope.launch {
            _state.value = _state.value.copy(addToCartInFlight = true, addToCartSuccess = false)
            when (getCartUseCase.addItemToCart(sessionId = sessionId, variantId = variantId, quantity = 1)) {
                is AppResult.Success -> {
                    _state.value = _state.value.copy(addToCartInFlight = false, addToCartSuccess = true)
                }
                is AppResult.Failure -> {
                    _state.value = _state.value.copy(
                        addToCartInFlight = false,
                        errorMessage = "Unable to add item to cart",
                    )
                }
            }
        }
    }

    fun consumeAddToCartSuccess() {
        _state.value = _state.value.copy(addToCartSuccess = false)
    }
}

private fun buildInitialState(): ProductDetailUiState = ProductDetailUiState(
    isLoading = true,
    errorMessage = null,
    imageUrls = emptyList(),
    vendorName = "",
    title = "",
    scientificName = "",
    basePrice = "",
    stockWarning = "",
    shippingInfo = "",
    sizes = emptyList(),
    selectedPrice = "",
    selectedVariantId = null,
    specimenDetails = emptyList(),
    curatorNote = "",
    longDescription = "",
    overallRating = "",
    addToCartInFlight = false,
    addToCartSuccess = false,
)

private fun buildStateFromProduct(product: ProductDetail): ProductDetailUiState {
    val variants = if (product.variants.isNotEmpty()) product.variants else emptyList()
    val firstVariant = variants.firstOrNull()
    val sizes = variants.mapIndexed { index, variant ->
        ProductSizeOption(
            variantId = variant.id,
            size = variant.name,
            priceLabel = "₹${"%.2f".format(variant.price)}",
            priceValue = "%.2f".format(variant.price),
            isSelected = index == 0,
        )
    }
    val specimenDetails = buildList {
        product.careLevel?.takeIf { it.isNotBlank() }?.let { add(SpecimenDetail("CARE", it)) }
        product.lightRequirements?.takeIf { it.isNotBlank() }?.let { add(SpecimenDetail("LIGHT", it)) }
        product.growthRate?.takeIf { it.isNotBlank() }?.let { add(SpecimenDetail("GROWTH", it)) }
        product.origin?.takeIf { it.isNotBlank() }?.let { add(SpecimenDetail("ORIGIN", it)) }
        product.co2Requirement?.takeIf { it.isNotBlank() }?.let { add(SpecimenDetail("CO2", it)) }
    }

    return ProductDetailUiState(
        isLoading = false,
        errorMessage = null,
        imageUrls = product.imageUrls,
        vendorName = product.category ?: "Junglyst",
        title = product.name,
        scientificName = product.scientificName.orEmpty(),
        basePrice = "%.2f".format(firstVariant?.basePrice ?: firstVariant?.price ?: 0.0),
        stockWarning = firstVariant?.stock?.let { if (it <= 5) "Only $it left" else "" }.orEmpty(),
        shippingInfo = "Ships in 2-3 days",
        sizes = sizes,
        selectedPrice = sizes.firstOrNull()?.priceValue.orEmpty(),
        selectedVariantId = firstVariant?.id,
        specimenDetails = specimenDetails,
        curatorNote = product.tagline.orEmpty(),
        longDescription = product.description.orEmpty(),
        overallRating = product.rating?.toString() ?: "",
        addToCartInFlight = false,
        addToCartSuccess = false,
    )
}
