package com.intercommerce.app.feature.cart.data.repository

import com.intercommerce.app.feature.cart.data.local.CartDao
import com.intercommerce.app.feature.cart.data.local.CartItemEntity
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class CartRepositoryImplTest {

    private val cartDao = mockk<CartDao>(relaxed = true)
    private val repository = CartRepositoryImpl(cartDao)

    @Test
    fun `observeCart maps every entity to its domain model`() = runTest {
        coEvery { cartDao.observeCart() } returns flowOf(
            listOf(CartItemEntity(1, "Mascara", "t.jpg", 9.99, 10.0, 2)),
        )

        val items = repository.observeCart()

        items.collect { list ->
            assertEquals(1, list.size)
            assertEquals(1, list.first().productId)
            assertEquals(2, list.first().quantity)
        }
    }

    @Test
    fun `addToCart inserts a new row with the given quantity when nothing is cached`() = runTest {
        coEvery { cartDao.getByProductId(1) } returns null

        repository.addToCart(
            productId = 1,
            title = "Mascara",
            thumbnail = "t.jpg",
            price = 9.99,
            discountPercentage = 10.0,
            quantity = 2,
        )

        coVerify {
            cartDao.upsert(
                CartItemEntity(
                    productId = 1,
                    title = "Mascara",
                    thumbnail = "t.jpg",
                    price = 9.99,
                    discountPercentage = 10.0,
                    quantity = 2,
                ),
            )
        }
    }

    @Test
    fun `addToCart accumulates the quantity on top of what is already cached`() = runTest {
        coEvery { cartDao.getByProductId(1) } returns CartItemEntity(1, "Mascara", "t.jpg", 9.99, 10.0, quantity = 3)

        repository.addToCart(
            productId = 1,
            title = "Mascara",
            thumbnail = "t.jpg",
            price = 9.99,
            discountPercentage = 10.0,
            quantity = 2,
        )

        coVerify { cartDao.upsert(match { it.quantity == 5 }) }
    }

    @Test
    fun `updateQuantity delegates to the dao`() = runTest {
        repository.updateQuantity(1, 4)

        coVerify(exactly = 1) { cartDao.updateQuantity(1, 4) }
    }

    @Test
    fun `removeFromCart delegates to the dao`() = runTest {
        repository.removeFromCart(1)

        coVerify(exactly = 1) { cartDao.remove(1) }
    }

    @Test
    fun `clearCart delegates to the dao`() = runTest {
        repository.clearCart()

        coVerify(exactly = 1) { cartDao.clear() }
    }
}
