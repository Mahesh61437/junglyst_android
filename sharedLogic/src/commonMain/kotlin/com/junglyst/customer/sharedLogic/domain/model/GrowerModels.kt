package com.junglyst.customer.sharedLogic.domain.model

data class GrowerSummary(
    val id: Int,
    val storeName: String,
    val slug: String,
    val city: String?,
    val rating: Double,
    val listedProducts: Int,
    val yearsExperience: Int,
    val isFeatured: Boolean,
)

data class GrowerStorefront(
    val storeName: String,
    val slug: String,
    val tagline: String?,
    val bio: String?,
    val city: String?,
    val rating: Double,
    val totalSales: Int,
    val expertiseTags: List<String>,
    val experienceYears: Int,
    val identityVerified: Boolean,
)
