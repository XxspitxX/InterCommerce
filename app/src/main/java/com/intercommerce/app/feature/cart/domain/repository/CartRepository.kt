package com.intercommerce.app.feature.cart.domain.repository

import com.intercommerce.app.feature.cart.domain.model.CartItem
import kotlinx.coroutines.flow.Flow

/**
 * The local database (Room) is the single source of truth for the cart: DummyJSON does not
 * persist carts server-side, so there is no remote state to reconcile or sync — every write
 * lands directly in the local store and survives process death / app restarts.
 */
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
