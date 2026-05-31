package com.junglyst.customer.sharedLogic.mapper

import com.junglyst.customer.sharedLogic.data.remote.dto.AuthUserDto
import com.junglyst.customer.sharedLogic.data.remote.dto.AddressDto
import com.junglyst.customer.sharedLogic.data.remote.dto.CartItemDto
import com.junglyst.customer.sharedLogic.data.remote.dto.CartResponseDto
import com.junglyst.customer.sharedLogic.data.remote.dto.CategoryDto
import com.junglyst.customer.sharedLogic.data.remote.dto.GrowerStorefrontDto
import com.junglyst.customer.sharedLogic.data.remote.dto.GrowerSummaryDto
import com.junglyst.customer.sharedLogic.data.remote.dto.CheckoutResponseDto
import com.junglyst.customer.sharedLogic.data.remote.dto.HomeAggregateDto
import com.junglyst.customer.sharedLogic.data.remote.dto.OrderSummaryDto
import com.junglyst.customer.sharedLogic.data.remote.dto.PaymentStatusResponseDto
import com.junglyst.customer.sharedLogic.data.remote.dto.PaymentVerifyResponseDto
import com.junglyst.customer.sharedLogic.data.remote.dto.ProductListItemDto
import com.junglyst.customer.sharedLogic.data.remote.dto.ReviewDto
import com.junglyst.customer.sharedLogic.domain.model.Address
import com.junglyst.customer.sharedLogic.domain.model.Category
import com.junglyst.customer.sharedLogic.domain.model.Cart
import com.junglyst.customer.sharedLogic.domain.model.CartItem
import com.junglyst.customer.sharedLogic.domain.model.CheckoutQuote
import com.junglyst.customer.sharedLogic.domain.model.GrowerStorefront
import com.junglyst.customer.sharedLogic.domain.model.GrowerSummary
import com.junglyst.customer.sharedLogic.domain.model.HomeAggregate
import com.junglyst.customer.sharedLogic.domain.model.OrderSummary
import com.junglyst.customer.sharedLogic.domain.model.PaymentStatus
import com.junglyst.customer.sharedLogic.domain.model.PaymentVerification
import com.junglyst.customer.sharedLogic.domain.model.Product
import com.junglyst.customer.sharedLogic.domain.model.Review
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

fun CategoryDto.toDomain(): Category = Category(
    id = id,
    name = name,
)

fun GrowerSummaryDto.toDomain(): GrowerSummary = GrowerSummary(
    id = id,
    storeName = storeName,
    slug = slug,
    city = locationCity,
    rating = rating,
    listedProducts = listedProducts,
    yearsExperience = experienceYears,
    isFeatured = isFeatured,
)

fun GrowerStorefrontDto.toDomain(): GrowerStorefront = GrowerStorefront(
    storeName = storeName,
    slug = slug,
    tagline = tagline,
    bio = bio,
    city = locationCity,
    rating = rating,
    totalSales = totalSales,
    expertiseTags = expertiseTags,
    experienceYears = experienceYears,
    identityVerified = identityVerified,
)

fun AddressDto.toDomain(): Address = Address(
    id = id,
    name = fullName,
    phone = phone,
    line1 = line1,
    line2 = line2,
    city = city,
    state = state,
    pincode = pincode,
    isDefault = isDefault,
)

fun CheckoutResponseDto.toDomain(): CheckoutQuote = CheckoutQuote(
    orderId = orderId,
    orderNumber = orderNumber,
    totalAmount = totalAmount,
    payableAmountPaise = amountPaise,
    razorpayOrderId = gatewayOrderId,
)

fun PaymentVerifyResponseDto.toDomain(): PaymentVerification = PaymentVerification(
    verified = verified,
    message = message,
)

fun PaymentStatusResponseDto.toDomain(): PaymentStatus = PaymentStatus(
    orderNumber = orderNumber,
    status = status,
    paymentStatus = paymentStatus,
)

fun HomeAggregateDto.toDomain(): HomeAggregate = HomeAggregate(
    welcomeTitle = welcomeTitle ?: "Welcome back",
    heroTitle = heroTitle,
    featuredProducts = featuredProducts.map { it.toDomain() },
    freshProducts = freshProducts.map { it.toDomain() },
)

fun ReviewDto.toDomain(): Review = Review(
    id = id,
    authorName = authorName ?: "Collector",
    rating = rating,
    comment = comment ?: "",
    createdAt = createdAt,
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
