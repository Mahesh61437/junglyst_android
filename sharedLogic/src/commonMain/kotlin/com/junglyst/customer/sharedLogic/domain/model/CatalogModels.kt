package com.junglyst.customer.sharedLogic.domain.model

data class Product(
    val id: String,
    val slug: String,
    val name: String,
    val subtitle: String?,
    val price: String,
    val imageUrl: String?,
    val growerName: String?,
)

data class ProductQuery(
    val query: String = "",
    val filters: Map<String, String> = emptyMap(),
    val sort: String? = null,
    val page: Int = 1,
    val pageSize: Int = 20,
)

data class Category(
    val id: Int,
    val name: String,
)

data class HomeAggregator(
    val featuredSellers: List<HomeFeaturedSeller>,
    val products: List<HomeAggregatorProduct>,
    val stats: HomeAggregatorStats,
)

data class HomeFeaturedSeller(
    val id: Int,
    val storeName: String,
    val slug: String,
    val logoUrl: String?,
    val bannerUrl: String?,
    val locationCity: String?,
    val rating: Double,
    val isFeatured: Boolean,
)

data class HomeSellerProfile(
    val storeName: String,
    val slug: String,
    val brandColor: String?,
    val iconUrl: String?,
)

data class HomeAggregatorProduct(
    val id: String,
    val name: String,
    val slug: String,
    val imageUrl: String?,
    val sellerId: String?,
    val sellerProfile: HomeSellerProfile?,
    val categoryName: String?,
    val rating: Double,
    val price: String,
)

data class HomeAggregatorStats(
    val totalSellers: Int = 0,
    val totalProducts: Int = 0,
    val totalUsers: Int = 0,
)

data class Review(
    val id: String,
    val authorName: String,
    val rating: Double,
    val comment: String,
    val createdAt: String?,
)


data class CarouselBannerItem(
    val titlePrefix: String,     // e.g., "THE APRIL COLLECTION"
    val headline: String,        // e.g., "Quietly curated."
    val subHeadline: String,     // e.g., "For the patient collector."
    val ctaText: String        // e.g., "VIEW EDITION"
)
