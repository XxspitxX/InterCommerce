package com.intercommerce.app.feature.product.data.mapper

import com.intercommerce.app.core.network.dto.ProductDto
import org.junit.Assert.assertEquals
import org.junit.Test

class ProductMappersTest {

    private val dto = ProductDto(
        id = 1,
        title = "Essence Mascara",
        description = "A volumizing mascara",
        category = "beauty",
        price = 9.99,
        discountPercentage = 10.48,
        rating = 2.56,
        stock = 99,
        brand = "Essence",
        thumbnail = "thumb.jpg",
        images = listOf("a.jpg", "b.jpg"),
    )

    @Test
    fun `toEntity preserves every field and stamps the given sortOrder`() {
        val entity = dto.toEntity(sortOrder = 5)

        assertEquals(dto.id, entity.id)
        assertEquals(dto.title, entity.title)
        assertEquals(dto.description, entity.description)
        assertEquals(dto.category, entity.category)
        assertEquals(dto.price, entity.price, 0.0)
        assertEquals(dto.discountPercentage, entity.discountPercentage, 0.0)
        assertEquals(dto.rating, entity.rating, 0.0)
        assertEquals(dto.stock, entity.stock)
        assertEquals(dto.brand, entity.brand)
        assertEquals(dto.thumbnail, entity.thumbnail)
        assertEquals(dto.images, entity.images)
        assertEquals(5, entity.sortOrder)
    }

    @Test
    fun `dto toDomain maps every field with no persistence concerns`() {
        val domain = dto.toDomain()

        assertEquals(dto.id, domain.id)
        assertEquals(dto.title, domain.title)
        assertEquals(dto.price, domain.price, 0.0)
        assertEquals(dto.images, domain.images)
    }

    @Test
    fun `entity toDomain round-trips the same data the dto produced`() {
        val entity = dto.toEntity(sortOrder = 0)

        val domain = entity.toDomain()

        assertEquals(dto.id, domain.id)
        assertEquals(dto.title, domain.title)
        assertEquals(dto.brand, domain.brand)
        assertEquals(dto.images, domain.images)
    }
}
