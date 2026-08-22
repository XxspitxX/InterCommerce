package com.intercommerce.app.feature.cart.domain.usecase

import com.intercommerce.app.feature.cart.domain.model.CartItem
import org.junit.Assert.assertEquals
import org.junit.Test

class CalculateCartTotalsUseCaseTest {

    private val useCase = CalculateCartTotalsUseCase()

    private fun item(price: Double, discountPercentage: Double, quantity: Int, id: Int = 1) = CartItem(
        productId = id,
        title = "item-$id",
        thumbnail = "thumb.jpg",
        unitPrice = price,
        discountPercentage = discountPercentage,
        quantity = quantity,
    )

    @Test
    fun `an empty cart totals to zero`() {
        val totals = useCase(emptyList())

        assertEquals(0.0, totals.subtotal, 0.0001)
        assertEquals(0.0, totals.discount, 0.0001)
        assertEquals(0.0, totals.tax, 0.0001)
        assertEquals(0.0, totals.total, 0.0001)
        assertEquals(0, totals.itemCount)
    }

    @Test
    fun `a single item with no discount applies only the tax rate`() {
        val totals = useCase(listOf(item(price = 100.0, discountPercentage = 0.0, quantity = 1)))

        assertEquals(100.0, totals.subtotal, 0.0001)
        assertEquals(0.0, totals.discount, 0.0001)
        assertEquals(8.0, totals.tax, 0.0001)
        assertEquals(108.0, totals.total, 0.0001)
    }

    @Test
    fun `discount is applied before computing tax`() {
        // subtotal 100, 25% discount -> 25 off, taxable amount 75, 8% tax -> 6, total 81
        val totals = useCase(listOf(item(price = 100.0, discountPercentage = 25.0, quantity = 1)))

        assertEquals(100.0, totals.subtotal, 0.0001)
        assertEquals(25.0, totals.discount, 0.0001)
        assertEquals(6.0, totals.tax, 0.0001)
        assertEquals(81.0, totals.total, 0.0001)
    }

    @Test
    fun `quantity multiplies price, discount and tax proportionally`() {
        val totals = useCase(listOf(item(price = 10.0, discountPercentage = 10.0, quantity = 3)))

        assertEquals(30.0, totals.subtotal, 0.0001)
        assertEquals(3.0, totals.discount, 0.0001)
        assertEquals(2.16, totals.tax, 0.0001)
        assertEquals(29.16, totals.total, 0.0001)
    }

    @Test
    fun `multiple items are summed together`() {
        val totals = useCase(
            listOf(
                item(price = 100.0, discountPercentage = 0.0, quantity = 1, id = 1),
                item(price = 50.0, discountPercentage = 10.0, quantity = 2),
            ),
        )

        assertEquals(200.0, totals.subtotal, 0.0001)
        assertEquals(10.0, totals.discount, 0.0001)
        assertEquals(15.2, totals.tax, 0.0001)
        assertEquals(205.2, totals.total, 0.0001)
    }

    @Test
    fun `itemCount sums quantities, not the number of distinct products`() {
        val totals = useCase(
            listOf(
                item(price = 1.0, discountPercentage = 0.0, quantity = 2, id = 1),
                item(price = 1.0, discountPercentage = 0.0, quantity = 5, id = 2),
            ),
        )

        assertEquals(7, totals.itemCount)
    }
}
