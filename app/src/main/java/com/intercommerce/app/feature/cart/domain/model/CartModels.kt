package com.intercommerce.app.feature.cart.domain.model

data class CartItem(
    val productId: Int,
    val title: String,
    val thumbnail: String,
    val unitPrice: Double,
    val discountPercentage: Double,
    val quantity: Int,
)
data class CartTotals(
    val subtotal: Double,
    val discount: Double,
    val tax: Double,
    val total: Double,
    val itemCount: Int,
)
