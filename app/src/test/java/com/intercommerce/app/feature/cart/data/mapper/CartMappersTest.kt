package com.intercommerce.app.feature.cart.data.mapper

import com.intercommerce.app.feature.cart.data.local.CartItemEntity
import org.junit.Assert.assertEquals
import org.junit.Test

class CartMappersTest {

    @Test
    fun `toDomain maps every field one to one`() {
        val entity = CartItemEntity(
            productId = 1,
            title = "Mascara",
            thumbnail = "thumb.jpg",
            price = 9.99,
            discountPercentage = 10.0,
            quantity = 3,
        )

        val domain = entity.toDomain()

        assertEquals(entity.productId, domain.productId)
        assertEquals(entity.title, domain.title)
        assertEquals(entity.thumbnail, domain.thumbnail)
        assertEquals(entity.price, domain.unitPrice, 0.0)
        assertEquals(entity.discountPercentage, domain.discountPercentage, 0.0)
        assertEquals(entity.quantity, domain.quantity)
    }
}
