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
