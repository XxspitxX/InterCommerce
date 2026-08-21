package com.intercommerce.app.feature.cart.domain.repository

import com.intercommerce.app.feature.cart.domain.model.CartItem
import kotlinx.coroutines.flow.Flow

interface CartRepository {
    fun observeCart(): Flow<List<CartItem>>

    suspend fun addToCart(
        productId: Int,
        title: String,
        thumbnail: String,
        price: Double,
        discountPercentage: Double,
        quantity: Int,
    )

    suspend fun updateQuantity(productId: Int, quantity: Int)
    suspend fun removeFromCart(productId: Int)
    suspend fun clearCart()
}
