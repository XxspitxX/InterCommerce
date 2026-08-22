package com.intercommerce.app.feature.product.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProductTest {

    private fun product(price: Double, discountPercentage: Double, stock: Int) = Product(
        id = 1,
        title = "Test product",
        description = "description",
        category = "category",
        price = price,
        discountPercentage = discountPercentage,
        rating = 4.0,
        stock = stock,
        brand = null,
        thumbnail = "thumb.jpg",
        images = emptyList(),
    )

    @Test
    fun `discountedPrice applies the discount percentage to the price`() {
        val product = product(price = 100.0, discountPercentage = 25.0, stock = 1)

        assertEquals(75.0, product.discountedPrice, 0.0001)
    }

    @Test
    fun `discountedPrice equals price when there is no discount`() {
        val product = product(price = 49.99, discountPercentage = 0.0, stock = 1)

        assertEquals(49.99, product.discountedPrice, 0.0001)
    }

    @Test
    fun `inStock is true while stock is above zero`() {
        assertTrue(product(price = 1.0, discountPercentage = 0.0, stock = 1).inStock)
    }

    @Test
    fun `inStock is false once stock reaches zero`() {
        assertFalse(product(price = 1.0, discountPercentage = 0.0, stock = 0).inStock)
    }
}
