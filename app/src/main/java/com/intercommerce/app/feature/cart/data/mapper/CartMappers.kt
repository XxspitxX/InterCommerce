package com.intercommerce.app.feature.cart.data.mapper

import com.intercommerce.app.feature.cart.data.local.CartItemEntity
import com.intercommerce.app.feature.cart.domain.model.CartItem

fun CartItemEntity.toDomain(): CartItem = CartItem(
    productId = productId,
    title = title,
    thumbnail = thumbnail,
    unitPrice = price,
    discountPercentage = discountPercentage,
    quantity = quantity,
)
