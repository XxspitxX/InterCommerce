package com.intercommerce.app.feature.cart.domain.usecase

import com.intercommerce.app.feature.cart.domain.model.CartItem
import com.intercommerce.app.feature.cart.domain.model.CartTotals
import javax.inject.Inject

/**
 * Pure Kotlin business logic — no Android/Room/network types — so it is trivially unit
 * testable and fully isolated from persistence/UI, as required for the pricing rules.
 *
 * DummyJSON does not expose a tax rate, so a fixed [TAX_RATE] is assumed for this MVP
 * (documented as an explicit assumption in the README).
 */
class CalculateCartTotalsUseCase @Inject constructor() {

    operator fun invoke(items: List<CartItem>): CartTotals {
        val subtotal = items.sumOf { it.unitPrice * it.quantity }
        val discount = items.sumOf { it.unitPrice * it.quantity * (it.discountPercentage / 100.0) }
        val taxableAmount = subtotal - discount
        val tax = taxableAmount * TAX_RATE
        val total = taxableAmount + tax

        return CartTotals(
            subtotal = subtotal,
            discount = discount,
            tax = tax,
            total = total,
            itemCount = items.sumOf { it.quantity },
        )
    }

    companion object {
        const val TAX_RATE = 0.08
    }
}
