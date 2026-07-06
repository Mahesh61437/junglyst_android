package com.junglyst.customer.sharedLogic.mapper

import com.junglyst.customer.sharedLogic.data.remote.dto.AuthUserDto
import com.junglyst.customer.sharedLogic.data.remote.dto.AddressDto
import com.junglyst.customer.sharedLogic.data.remote.dto.CartItemDto
import com.junglyst.customer.sharedLogic.data.remote.dto.CartResponseDto
import com.junglyst.customer.sharedLogic.data.remote.dto.CategoryDto
import com.junglyst.customer.sharedLogic.data.remote.dto.FeaturedSellersDTO
import com.junglyst.customer.sharedLogic.data.remote.dto.GrowerStorefrontDto
import com.junglyst.customer.sharedLogic.data.remote.dto.GrowerSummaryDto
import com.junglyst.customer.sharedLogic.data.remote.dto.CheckoutOrderDto
import com.junglyst.customer.sharedLogic.data.remote.dto.CheckoutOrderItemDto
import com.junglyst.customer.sharedLogic.data.remote.dto.CheckoutResponseDto
import com.junglyst.customer.sharedLogic.data.remote.dto.CheckoutShippingAddressDto
import com.junglyst.customer.sharedLogic.data.remote.dto.HomeAggregatorV2Dto
import com.junglyst.customer.sharedLogic.data.remote.dto.OrderSummaryDto
import com.junglyst.customer.sharedLogic.data.remote.dto.PaymentStatusResponseDto
import com.junglyst.customer.sharedLogic.data.remote.dto.PaymentVerifyResponseDto
import com.junglyst.customer.sharedLogic.data.remote.dto.ProductDetailDto
import com.junglyst.customer.sharedLogic.data.remote.dto.ProductImageDto
import com.junglyst.customer.sharedLogic.data.remote.dto.ProductListItemDto
import com.junglyst.customer.sharedLogic.data.remote.dto.ProductVariantDto
import com.junglyst.customer.sharedLogic.data.remote.dto.ProductsDTO
import com.junglyst.customer.sharedLogic.data.remote.dto.ReviewDto
import com.junglyst.customer.sharedLogic.data.remote.dto.SellerProfileDTO
import com.junglyst.customer.sharedLogic.data.remote.dto.Stats
import com.junglyst.customer.sharedLogic.domain.model.Address
import com.junglyst.customer.sharedLogic.domain.model.CarouselBannerItem
import com.junglyst.customer.sharedLogic.domain.model.Category
import com.junglyst.customer.sharedLogic.domain.model.Cart
import com.junglyst.customer.sharedLogic.domain.model.CartItem
import com.junglyst.customer.sharedLogic.domain.model.CheckoutOrder
import com.junglyst.customer.sharedLogic.domain.model.CheckoutOrderItem
import com.junglyst.customer.sharedLogic.domain.model.CheckoutQuote
import com.junglyst.customer.sharedLogic.domain.model.CheckoutShippingAddress
import com.junglyst.customer.sharedLogic.domain.model.GrowerStorefront
import com.junglyst.customer.sharedLogic.domain.model.GrowerSummary
import com.junglyst.customer.sharedLogic.domain.model.HomeAggregator
import com.junglyst.customer.sharedLogic.domain.model.HomeAggregatorProduct
import com.junglyst.customer.sharedLogic.domain.model.HomeAggregatorStats
import com.junglyst.customer.sharedLogic.domain.model.HomeFeaturedSeller
import com.junglyst.customer.sharedLogic.domain.model.HomeSellerProfile
import com.junglyst.customer.sharedLogic.domain.model.OrderSummary
import com.junglyst.customer.sharedLogic.domain.model.PaymentStatus
import com.junglyst.customer.sharedLogic.domain.model.PaymentVerification
import com.junglyst.customer.sharedLogic.domain.model.Product
import com.junglyst.customer.sharedLogic.domain.model.ProductDetail
import com.junglyst.customer.sharedLogic.domain.model.ProductVariant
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

fun ProductDetailDto.toDomain(): ProductDetail = ProductDetail(
    id = id,
    name = name,
    slug = slug,
    tagline = tagline,
    description = description,
    scientificName = scientificName,
    careLevel = careLevel,
    lightRequirements = lightRequirements,
    growthRate = growthRate,
    origin = origin,
    co2Requirement = co2Requirement,
    rating = rating?.toDoubleOrNull(),
    category = category,
    imageUrls = images.map { it.imageUrl }.ifEmpty { image?.let { listOf(it) } ?: emptyList() },
    variants = variants.map { it.toDomain() },
)

fun ProductVariantDto.toDomain(): ProductVariant = ProductVariant(
    id = id,
    name = name,
    price = price?.toDoubleOrNull() ?: 0.0,
    basePrice = basePrice?.toDoubleOrNull(),
    stock = stock,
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
    gateway = gateway,
    order = order.toDomain(),
    razorpayOrderId = razorpayOrderId,
    razorpayKeyId = razorpayKeyId,
    amount = amount,
    currency = currency,
)

fun CheckoutOrderDto.toDomain(): CheckoutOrder = CheckoutOrder(
    id = id,
    orderNumber = orderNumber,
    totalQuantity = totalQuantity,
    totalAmount = totalAmount,
    isPaid = isPaid,
    shippingAddress = shippingAddress.toDomain(),
    subtotal = subtotal,
    shippingFee = shippingFee,
    items = items.map { it.toDomain() },
)

fun CheckoutShippingAddressDto.toDomain(): CheckoutShippingAddress = CheckoutShippingAddress(
    fullName = fullName,
    phone = phone,
    email = email,
    addressLine1 = addressLine1,
    addressLine2 = addressLine2,
    city = city,
    state = state,
    pincode = pincode,
    country = country,
)

fun CheckoutOrderItemDto.toDomain(): CheckoutOrderItem = CheckoutOrderItem(
    id = id,
    productName = productName,
    variantName = variantName,
    unitPrice = unitPrice,
    quantity = quantity,
    productImage = productImage,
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

fun HomeAggregatorV2Dto.toDomain(): HomeAggregator = HomeAggregator(
    featuredSellers = featuredSellers.map { it.toDomain() },
    products = products.map { it.toDomain() },
    stats = stats?.toDomain() ?: HomeAggregatorStats(),
)

fun FeaturedSellersDTO.toDomain(): HomeFeaturedSeller = HomeFeaturedSeller(
    id = id ?: 0,
    storeName = storeName.orEmpty(),
    slug = slug.orEmpty(),
    logoUrl = logoUrl,
    bannerUrl = bannerUrl,
    locationCity = locationCity,
    rating = rating?.toDoubleOrNull() ?: 0.0,
    isFeatured = isFeatured ?: false,
)

fun ProductsDTO.toDomain(): HomeAggregatorProduct = HomeAggregatorProduct(
    id = id.orEmpty(),
    name = name.orEmpty(),
    slug = slug.orEmpty(),
    imageUrl = image,
    sellerId = seller?.id,
    sellerProfile = seller?.sellerProfile?.toDomain(),
    categoryName = categoryName,
    rating = rating?.toDoubleOrNull() ?: 0.0,
    price = price ?: basePrice?.toString().orEmpty(),
)

fun SellerProfileDTO.toDomain(): HomeSellerProfile = HomeSellerProfile(
    storeName = storeName.orEmpty(),
    slug = slug.orEmpty(),
    brandColor = brandColor,
    iconUrl = iconUrl,
)

fun Stats.toDomain(): HomeAggregatorStats = HomeAggregatorStats(
    totalSellers = totalSellers ?: 0,
    totalProducts = totalProducts ?: 0,
    totalUsers = totalUsers ?: 0,
)

fun ReviewDto.toDomain(): Review = Review(
    id = id,
    authorName = authorName ?: "Collector",
    rating = rating,
    comment = comment ?: "",
    createdAt = createdAt,
)

fun CartResponseDto.toDomain(): Cart = Cart(
    id = id,
    items = items.map { it.toDomain() },
    subtotal = totalPrice,
    shipping = 0.0,
    total = totalPrice,
)

fun CartItemDto.toDomain(): CartItem = CartItem(
    id = id,
    productId = product,
    variantId = variant,
    name = productDetails.name,
    variantName = variantDetails.name,
    quantity = quantity,
    unitPrice = variantDetails.price.toDoubleOrNull() ?: 0.0,
    totalPrice = (variantDetails.price.toDoubleOrNull() ?: 0.0) * quantity,
    imageUrl = productDetails.imageUrl ?: variantDetails.imageUrl,
)

fun OrderSummaryDto.toDomain(): OrderSummary = OrderSummary(
    id = id,
    orderNumber = orderNumber,
    status = status,
    total = total,
)

fun HomeFeaturedSeller.toCarouselBanner() : CarouselBannerItem = CarouselBannerItem(
    titlePrefix = storeName,
    headline = slug,
    subHeadline = locationCity?: "",
    ctaText = "View Edition"
)

