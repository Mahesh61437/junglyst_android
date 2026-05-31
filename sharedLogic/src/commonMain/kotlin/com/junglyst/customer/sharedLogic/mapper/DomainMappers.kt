package com.junglyst.customer.sharedLogic.mapper

import com.junglyst.customer.sharedLogic.data.remote.dto.AuthUserDto
import com.junglyst.customer.sharedLogic.data.remote.dto.CartItemDto
import com.junglyst.customer.sharedLogic.data.remote.dto.CartResponseDto
import com.junglyst.customer.sharedLogic.data.remote.dto.OrderSummaryDto
import com.junglyst.customer.sharedLogic.data.remote.dto.ProductListItemDto
import com.junglyst.customer.sharedLogic.domain.model.Cart
import com.junglyst.customer.sharedLogic.domain.model.CartItem
import com.junglyst.customer.sharedLogic.domain.model.OrderSummary
import com.junglyst.customer.sharedLogic.domain.model.Product
import com.junglyst.customer.sharedLogic.domain.model.UserProfile

fun AuthUserDto.toDomain(): UserProfile = UserProfile(
    id = id,
    email = email,
    username = username,
    fullName = fullName,
    role = role,
)

fun ProductListItemDto.toDomain(): Product = Product(
    id = id,
    slug = slug,
    name = name,
    subtitle = subtitle,
    price = price,
    imageUrl = imageUrl,
    growerName = growerName,
)

fun CartResponseDto.toDomain(): Cart = Cart(
    items = items.map { it.toDomain() },
    subtotal = subtotal,
    shipping = shipping,
    total = total,
)

fun CartItemDto.toDomain(): CartItem = CartItem(
    id = id,
    productId = productId,
    name = name,
    quantity = quantity,
    unitPrice = unitPrice,
    totalPrice = totalPrice,
)

fun OrderSummaryDto.toDomain(): OrderSummary = OrderSummary(
    id = id,
    orderNumber = orderNumber,
    status = status,
    total = total,
)
