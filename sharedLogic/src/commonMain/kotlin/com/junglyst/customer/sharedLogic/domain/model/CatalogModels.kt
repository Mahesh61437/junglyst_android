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

data class HomeAggregate(
    val welcomeTitle: String,
    val heroTitle: String?,
    val featuredProducts: List<Product>,
    val freshProducts: List<Product>,
)

data class Review(
    val id: String,
    val authorName: String,
    val rating: Double,
    val comment: String,
    val createdAt: String?,
)
