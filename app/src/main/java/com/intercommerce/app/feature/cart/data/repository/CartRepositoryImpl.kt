package com.intercommerce.app.feature.cart.data.repository

import com.intercommerce.app.feature.cart.data.local.CartDao
import com.intercommerce.app.feature.cart.data.local.CartItemEntity
import com.intercommerce.app.feature.cart.data.mapper.toDomain
import com.intercommerce.app.feature.cart.domain.model.CartItem
import com.intercommerce.app.feature.cart.domain.repository.CartRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CartRepositoryImpl(
    private val cartDao: CartDao,
) : CartRepository {

    override fun observeCart(): Flow<List<CartItem>> =
        cartDao.observeCart().map { entities -> entities.map { it.toDomain() } }

    override suspend fun addToCart(
        productId: Int,
        title: String,
        thumbnail: String,
        price: Double,
        discountPercentage: Double,
        quantity: Int,
    ) {
        val existing = cartDao.getByProductId(productId)
        val newQuantity = (existing?.quantity ?: 0) + quantity
        cartDao.upsert(
            CartItemEntity(
                productId = productId,
                title = title,
                thumbnail = thumbnail,
                price = price,
                discountPercentage = discountPercentage,
                quantity = newQuantity,
            ),
        )
    }

    override suspend fun updateQuantity(productId: Int, quantity: Int) {
        cartDao.updateQuantity(productId, quantity)
    }

    override suspend fun removeFromCart(productId: Int) {
        cartDao.remove(productId)
    }

    override suspend fun clearCart() {
        cartDao.clear()
    }
}
