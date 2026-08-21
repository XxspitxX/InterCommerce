package com.intercommerce.app.feature.cart.domain.usecase

import com.intercommerce.app.feature.cart.domain.model.CartItem
import com.intercommerce.app.feature.cart.domain.repository.CartRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveCartUseCase @Inject constructor(
    private val repository: CartRepository,
) {
    operator fun invoke(): Flow<List<CartItem>> = repository.observeCart()
}

class AddToCartUseCase @Inject constructor(
    private val repository: CartRepository,
) {
    suspend operator fun invoke(
        productId: Int,
        title: String,
        thumbnail: String,
        price: Double,
        discountPercentage: Double,
        quantity: Int = 1,
    ) {
        require(quantity > 0) { "La cantidad debe ser mayor a 0" }
        repository.addToCart(productId, title, thumbnail, price, discountPercentage, quantity)
    }
}

class UpdateCartItemQuantityUseCase @Inject constructor(
    private val repository: CartRepository,
) {
    suspend operator fun invoke(productId: Int, quantity: Int) {
        if (quantity <= 0) {
            repository.removeFromCart(productId)
        } else {
            repository.updateQuantity(productId, quantity)
        }
    }
}

class RemoveFromCartUseCase @Inject constructor(
    private val repository: CartRepository,
) {
    suspend operator fun invoke(productId: Int) = repository.removeFromCart(productId)
}

class ClearCartUseCase @Inject constructor(
    private val repository: CartRepository,
) {
    suspend operator fun invoke() = repository.clearCart()
}
