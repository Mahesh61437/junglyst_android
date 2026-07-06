package com.junglyst.customer.sharedLogic.domain.model

data class ProductDetail(
    val id: String,
    val name: String,
    val slug: String,
    val tagline: String?,
    val description: String?,
    val scientificName: String?,
    val careLevel: String?,
    val lightRequirements: String?,
    val growthRate: String?,
    val origin: String?,
    val co2Requirement: String?,
    val rating: Double?,
    val category: String?,
    val imageUrls: List<String>,
    val variants: List<ProductVariant>,
)

data class ProductVariant(
    val id: String,
    val name: String,
    val price: Double,
    val basePrice: Double?,
    val stock: Int?,
)
