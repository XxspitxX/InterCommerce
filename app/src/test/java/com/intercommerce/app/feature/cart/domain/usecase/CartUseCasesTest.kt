package com.intercommerce.app.feature.cart.domain.usecase

import com.intercommerce.app.feature.cart.domain.model.CartItem
import com.intercommerce.app.feature.cart.domain.repository.CartRepository
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertSame
import org.junit.Assert.assertThrows
import org.junit.Test

class CartUseCasesTest {

    private val repository = mockk<CartRepository>(relaxed = true)

    @Test
    fun `ObserveCartUseCase delegates to the repository`() {
        val flow = flowOf(emptyList<CartItem>())
        every { repository.observeCart() } returns flow

        val result = ObserveCartUseCase(repository)()

        assertSame(flow, result)
    }

    @Test
    fun `AddToCartUseCase forwards a positive quantity to the repository`() = runTest {
        AddToCartUseCase(repository)(
            productId = 1,
            title = "t",
            thumbnail = "t.jpg",
            price = 10.0,
            discountPercentage = 0.0,
            quantity = 2,
        )

        coVerify(exactly = 1) {
            repository.addToCart(
                productId = 1,
                title = "t",
                thumbnail = "t.jpg",
                price = 10.0,
                discountPercentage = 0.0,
                quantity = 2,
            )
        }
    }

    @Test
    fun `AddToCartUseCase rejects a non-positive quantity`() {
        assertThrows(IllegalArgumentException::class.java) {
            runBlocking {
                AddToCartUseCase(repository)(
                    productId = 1,
                    title = "t",
                    thumbnail = "t.jpg",
                    price = 10.0,
                    discountPercentage = 0.0,
                    quantity = 0,
                )
            }
        }
        coVerify(exactly = 0) { repository.addToCart(any(), any(), any(), any(), any(), any()) }
    }

    @Test
    fun `UpdateCartItemQuantityUseCase updates the quantity when it stays positive`() = runTest {
        UpdateCartItemQuantityUseCase(repository)(productId = 1, quantity = 3)

        coVerify(exactly = 1) { repository.updateQuantity(1, 3) }
        coVerify(exactly = 0) { repository.removeFromCart(any()) }
    }

    @Test
    fun `UpdateCartItemQuantityUseCase removes the item once quantity reaches zero`() = runTest {
        UpdateCartItemQuantityUseCase(repository)(productId = 1, quantity = 0)

        coVerify(exactly = 1) { repository.removeFromCart(1) }
        coVerify(exactly = 0) { repository.updateQuantity(any(), any()) }
    }

    @Test
    fun `RemoveFromCartUseCase delegates to the repository`() = runTest {
        RemoveFromCartUseCase(repository)(5)

        coVerify(exactly = 1) { repository.removeFromCart(5) }
    }

    @Test
    fun `ClearCartUseCase delegates to the repository`() = runTest {
        ClearCartUseCase(repository)()

        coVerify(exactly = 1) { repository.clearCart() }
    }
}
