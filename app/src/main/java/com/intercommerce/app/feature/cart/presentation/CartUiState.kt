package com.intercommerce.app.feature.cart.presentation

import com.intercommerce.app.feature.cart.domain.model.CartItem
import com.intercommerce.app.feature.cart.domain.model.CartTotals

data class CartUiState(
    val items: List<CartItem> = emptyList(),
    val totals: CartTotals = CartTotals(subtotal = 0.0, discount = 0.0, tax = 0.0, total = 0.0, itemCount = 0),
) {
    val isEmpty: Boolean get() = items.isEmpty()
}
