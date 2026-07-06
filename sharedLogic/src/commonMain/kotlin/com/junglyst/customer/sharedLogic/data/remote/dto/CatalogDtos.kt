package com.junglyst.customer.sharedLogic.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ProductListItemDto(
    val id: String,
    val slug: String,
    val name: String,
    val subtitle: String? = null,
    val price: String,
    @SerialName("image_url") val imageUrl: String? = null,
    @SerialName("grower_name") val growerName: String? = null,
)

@Serializable
data class ProductDetailDto(
    val id: String,
    val variants: List<ProductVariantDto> = emptyList(),
    val images: List<ProductImageDto> = emptyList(),
    val seller: SellerDTO? = null,
    val category: String? = null,
    val image: String? = null,
    val name: String,
    val slug: String,
    val tagline: String? = null,
    val description: String? = null,
    @SerialName("scientific_name") val scientificName: String? = null,
    @SerialName("care_level") val careLevel: String? = null,
    @SerialName("light_requirements") val lightRequirements: String? = null,
    @SerialName("growth_rate") val growthRate: String? = null,
    val origin: String? = null,
    @SerialName("co2_requirement") val co2Requirement: String? = null,
    val rating: String? = null,
)

@Serializable
data class ProductVariantDto(
    val id: String,
    val name: String,
    @SerialName("variant_type") val variantType: String? = null,
    @SerialName("base_price") val basePrice: String? = null,
    val price: String? = null,
    @SerialName("compare_at_price") val compareAtPrice: String? = null,
    val stock: Int? = null,
)

//@Serializable
//data class ProductImageDto(

//)

@Serializable
data class ProductListResponseDto(
    val count: Int = 0,
    val next: String? = null,
    val previous: String? = null,
    val results: List<ProductListItemDto> = emptyList(),
)

@Serializable
data class CategoryDto(
    val id: Int,
    val name: String,
)

@Serializable
data class ReviewDto(
    val id: String,
    @SerialName("author_name") val authorName: String? = null,
    val rating: Double = 0.0,
    val comment: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
)

@Serializable
data class ReviewListResponseDto(
    val count: Int = 0,
    val next: String? = null,
    val previous: String? = null,
    val results: List<ReviewDto> = emptyList(),
)

@Serializable
data class HomeAggregatorV2Dto(
    @SerialName("featured_sellers") var featuredSellers: ArrayList<FeaturedSellersDTO> = arrayListOf(),
    @SerialName("products") var products: ArrayList<ProductsDTO> = arrayListOf(),
    @SerialName("stats") var stats: Stats? = Stats()
)

@Serializable
data class FeaturedSellersDTO(
    @SerialName("id") var id: Int? = null,
    @SerialName("user_email") var userEmail: String? = null,
    @SerialName("user_name") var userName: String? = null,
    @SerialName("next_shipping_date") var nextShippingDate: String? = null,
    @SerialName("blackout_dates") var blackoutDates: ArrayList<String> = arrayListOf(),
    @SerialName("store_name") var storeName: String? = null,
    @SerialName("slug") var slug: String? = null,
    @SerialName("logo_url") var logoUrl: String? = null,
    @SerialName("icon_url") var iconUrl: String? = null,
    @SerialName("banner_url") var bannerUrl: String? = null,
    @SerialName("brand_color") var brandColor: String? = null,
    @SerialName("bio") var bio: String? = null,
    @SerialName("tagline") var tagline: String? = null,
    @SerialName("gst_number") var gstNumber: String? = null,
    @SerialName("gst_document_url") var gstDocumentUrl: String? = null,
    @SerialName("payout_type") var payoutType: String? = null,
    @SerialName("payout_account") var payoutAccount: String? = null,
    @SerialName("ifsc_code") var ifscCode: String? = null,
    @SerialName("account_holder_name") var accountHolderName: String? = null,
    @SerialName("location_city") var locationCity: String? = null,
    @SerialName("location_state") var locationState: String? = null,
    @SerialName("location_pincode") var locationPincode: String? = null,
    @SerialName("pickup_address") var pickupAddress: String? = null,
    @SerialName("shiprocket_pickup_location") var shiprocketPickupLocation: String? = null,
    @SerialName("expertise_tags") var expertiseTags: ArrayList<String> = arrayListOf(),
    @SerialName("infrastructure_details") var infrastructureDetails: String? = null,
    @SerialName("experience_years") var experienceYears: Int? = null,
    @SerialName("identity_verified") var identityVerified: Boolean? = null,
    @SerialName("is_featured") var isFeatured: Boolean? = null,
    @SerialName("sort_order") var sortOrder: Int? = null,
    @SerialName("total_sales") var totalSales: String? = null,
    @SerialName("rating") var rating: String? = null,
    @SerialName("shipping_days") var shippingDays: ArrayList<Int>? = null,
    @SerialName("daily_cutoff_time") var dailyCutoffTime: String? = null,
    @SerialName("is_active") var isActive: Boolean? = null,
    @SerialName("created_at") var createdAt: String? = null,
    @SerialName("user") var user: String? = null

)


@Serializable
data class SellerDTO(
    @SerialName("id") var id: String? = null,
    @SerialName("seller_profile") var sellerProfile: SellerProfileDTO? = null,
    @SerialName("store_name") var storeName: String? = null,
    @SerialName("shipping_days") var shippingDays: String? = null,
    @SerialName("daily_cutoff_time") var dailyCutoffTime: String? = null,
    @SerialName("blackout_dates") var blackoutDates: ArrayList<String> = arrayListOf(),
    @SerialName("next_shipping_date") var nextShippingDate: String? = null,
    @SerialName("slug") var slug: String? = null

)

@Serializable
data class SellerProfileDTO(
    @SerialName("store_name") var storeName: String? = null,
    @SerialName("slug") var slug: String? = null,
    @SerialName("brand_color") var brandColor: String? = null,
    @SerialName("icon_url") var iconUrl: String? = null

)

@Serializable
data class VariantsDTO(
    @SerialName("id") var id: String? = null,
    @SerialName("name") var name: String? = null,
    @SerialName("variant_type") var variantType: String? = null,
    @SerialName("price") var price: String? = null,
    @SerialName("base_price") var basePrice: String? = null,
    @SerialName("stock") var stock: Int? = null,
    @SerialName("compare_at_price") var compareAtPrice: String? = null
)

@Serializable
data class ProductsDTO(
    @SerialName("id") var id: String? = null,
    @SerialName("name") var name: String? = null,
    @SerialName("slug") var slug: String? = null,
    @SerialName("scientific_name") var scientificName: String? = null,
    @SerialName("care_level") var careLevel: String? = null,
    @SerialName("growth_rate") var growthRate: String? = null,
    @SerialName("origin") var origin: String? = null,
    @SerialName("is_rare") var isRare: Boolean? = null,
    @SerialName("is_active") var isActive: Boolean? = null,
    @SerialName("is_draft") var isDraft: Boolean? = null,
    @SerialName("image") var image: String? = null,
    @SerialName("seller") var seller: SellerDTO? = SellerDTO(),
    @SerialName("category_name") var categoryName: String? = null,
    @SerialName("category") var category: String? = null,
    @SerialName("rating") var rating: String? = null,
    @SerialName("variants") var variants: ArrayList<VariantsDTO> = arrayListOf(),
    @SerialName("base_price") var basePrice: String? = null,
    @SerialName("stock") var stock: Int? = null,
    @SerialName("price") var price: String? = null

)

@Serializable
data class Stats(
    @SerialName("total_sellers") var totalSellers: Int? = null,
    @SerialName("total_products") var totalProducts: Int? = null,
    @SerialName("total_users") var totalUsers: Int? = null

)

@Serializable
data class GrowerSummaryDto(
    val id: Int,
    @SerialName("store_name") val storeName: String,
    val slug: String,
    @SerialName("location_city") val locationCity: String? = null,
    val rating: Double = 0.0,
    @SerialName("listed_products") val listedProducts: Int = 0,
    @SerialName("experience_years") val experienceYears: Int = 0,
    @SerialName("is_featured") val isFeatured: Boolean = false,
)

@Serializable
data class GrowerListResponseDto(
    val count: Int = 0,
    val next: String? = null,
    val previous: String? = null,
    val results: List<GrowerSummaryDto> = emptyList(),
)

@Serializable
data class GrowerStorefrontDto(
    @SerialName("store_name") val storeName: String,
    val slug: String,
    val tagline: String? = null,
    val bio: String? = null,
    @SerialName("location_city") val locationCity: String? = null,
    val rating: Double = 0.0,
    @SerialName("total_sales") val totalSales: Int = 0,
    @SerialName("expertise_tags") val expertiseTags: List<String> = emptyList(),
    @SerialName("experience_years") val experienceYears: Int = 0,
    @SerialName("identity_verified") val identityVerified: Boolean = false,
)
