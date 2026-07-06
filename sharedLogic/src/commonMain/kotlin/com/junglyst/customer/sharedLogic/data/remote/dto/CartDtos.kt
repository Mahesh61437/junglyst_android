package com.junglyst.customer.sharedLogic.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CartItemDto(
    val id: Int,
    val product: String,
    val variant: String,
    val quantity: Int,
    @SerialName("product_details") val productDetails: ProductDetailsDto,
    @SerialName("variant_details") val variantDetails: VariantDetailsDto,
)

@Serializable
data class CartResponseDto(
    val id: String,
    val user: String? = null,
    @SerialName("session_id") val sessionId: String? = null,
    val items: List<CartItemDto> = emptyList(),
    @SerialName("total_price") val totalPrice: Double = 0.0,
    @SerialName("seller_weight_summary") val sellerWeightSummary: List<SellerWeightSummaryDto> = emptyList(),
)

@Serializable
data class ProductDetailsDto(
    val id: String,
    val name: String,
    val slug: String,
    val rating: Double? = null,
    @SerialName("images") val images: List<ProductImageDto> = emptyList(),
    @SerialName("image_url") val imageUrl: String? = null,
    //val seller: SellerDto? = null
)

/**
 * val variant: String? = null,
 *     @SerialName("image_url") val imageUrl: String,
 */
@Serializable
data class ProductImageDto(
    val id: Int? = null,
    @SerialName("image_url") val imageUrl: String,
    @SerialName("is_primary") val isPrimary: Boolean = false,
    val order: Int? = null,
    val variant: String? = null,
)

@Serializable
data class SellerDto(
    @SerialName("id") var id: String? = null,
    @SerialName("store_name") var storeName: String? = null,
    @SerialName("shipping_days") var shippingDays: List<Int>? = null,
    @SerialName("daily_cutoff_time") var dailyCutoffTime: String? = null,
    @SerialName("blackout_dates") var blackoutDates: ArrayList<String> = arrayListOf(),
    @SerialName("next_shipping_date") var nextShippingDate: String? = null,
    @SerialName("slug") var slug: String? = null
)

@Serializable
data class VariantDetailsDto(
    val id: String,
    val name: String,
    @SerialName("variant_type") val variantType: String? = null,
    val price: String,
    @SerialName("compare_at_price") val compareAtPrice: String? = null,
    val stock: Int? = null,
    @SerialName("item_category") val itemCategory: String? = null,
    @SerialName("packed_weight_grams") val packedWeightGrams: Int? = null,
    val length: String? = null,
    val width: String? = null,
    val height: String? = null,
    @SerialName("image_url") val imageUrl: String? = null,
)

@Serializable
data class SellerWeightSummaryDto(
    @SerialName("seller_id") val sellerId: String,
    @SerialName("total_actual_weight_g") val totalActualWeightGrams: Int,
    @SerialName("total_volumetric_weight_g") val totalVolumetricWeightGrams: Int,
    @SerialName("has_heavy") val hasHeavy: Boolean,
    @SerialName("has_light") val hasLight: Boolean,
    @SerialName("item_count") val itemCount: Int,
    @SerialName("chargeable_weight_g") val chargeableWeightGrams: Int,
    @SerialName("shipping_category") val shippingCategory: String,
)

@Serializable
data class AddItemRequestDto(
    @SerialName("variant_id") val variantId: String,
    val quantity: Int,
)

@Serializable
data class UpdateItemRequestDto(
    val quantity: Int,
)

@Serializable
data class RemoveItemRequestDto(
    @SerialName("product_id") val productId: String,
)
