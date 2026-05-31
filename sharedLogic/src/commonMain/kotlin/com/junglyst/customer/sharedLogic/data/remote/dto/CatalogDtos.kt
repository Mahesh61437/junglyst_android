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
data class HomeAggregateDto(
    @SerialName("welcome_title") val welcomeTitle: String? = null,
    @SerialName("hero_title") val heroTitle: String? = null,
    @SerialName("featured_products") val featuredProducts: List<ProductListItemDto> = emptyList(),
    @SerialName("fresh_products") val freshProducts: List<ProductListItemDto> = emptyList(),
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
