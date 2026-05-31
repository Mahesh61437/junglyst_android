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
    val count: Int,
    val next: String? = null,
    val previous: String? = null,
    val results: List<ProductListItemDto> = emptyList(),
)
