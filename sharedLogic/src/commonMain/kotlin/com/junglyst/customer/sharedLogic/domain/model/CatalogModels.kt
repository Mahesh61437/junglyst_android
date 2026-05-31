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
