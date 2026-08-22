package com.intercommerce.app.feature.cart.presentation

import app.cash.turbine.test
import com.intercommerce.app.feature.cart.domain.model.CartItem
import com.intercommerce.app.feature.cart.domain.usecase.CalculateCartTotalsUseCase
import com.intercommerce.app.feature.cart.domain.usecase.ClearCartUseCase
import com.intercommerce.app.feature.cart.domain.usecase.ObserveCartUseCase
import com.intercommerce.app.feature.cart.domain.usecase.RemoveFromCartUseCase
import com.intercommerce.app.feature.cart.domain.usecase.UpdateCartItemQuantityUseCase
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CartViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val observeCartUseCase = mockk<ObserveCartUseCase>()
    private val calculateCartTotalsUseCase = CalculateCartTotalsUseCase()
    private val updateCartItemQuantityUseCase = mockk<UpdateCartItemQuantityUseCase>(relaxed = true)
    private val removeFromCartUseCase = mockk<RemoveFromCartUseCase>(relaxed = true)
    private val clearCartUseCase = mockk<ClearCartUseCase>(relaxed = true)

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun cartItem(id: Int, price: Double, quantity: Int) = CartItem(
        productId = id,
        title = "item-$id",
        thumbnail = "thumb.jpg",
        unitPrice = price,
        discountPercentage = 0.0,
        quantity = quantity,
    )

    private fun viewModel() = CartViewModel(
        observeCartUseCase,
        calculateCartTotalsUseCase,
        updateCartItemQuantityUseCase,
        removeFromCartUseCase,
        clearCartUseCase,
    )

    @Test
    fun `state starts empty before the cart flow emits`() = runTest(dispatcher) {
        every { observeCartUseCase() } returns flowOf(emptyList())

        val state = viewModel().state.value

        assertEquals(true, state.isEmpty)
    }

    @Test
    fun `state combines the cart items with their calculated totals`() = runTest(dispatcher) {
        val items = listOf(cartItem(1, price = 10.0, quantity = 2))
        every { observeCartUseCase() } returns flowOf(items)

        viewModel().state.test {
            assertEquals(CartUiState(), awaitItem())
            val state = awaitItem()
            assertEquals(items, state.items)
            assertEquals(calculateCartTotalsUseCase(items), state.totals)
        }
    }

    @Test
    fun `incrementQuantity calls the use case with quantity plus one`() = runTest(dispatcher) {
        every { observeCartUseCase() } returns flowOf(emptyList())
        val viewModel = viewModel()

        viewModel.incrementQuantity(productId = 1, currentQuantity = 2)
        dispatcher.scheduler.advanceUntilIdle()

        coVerify(exactly = 1) { updateCartItemQuantityUseCase(1, 3) }
    }

    @Test
    fun `decrementQuantity calls the use case with quantity minus one`() = runTest(dispatcher) {
        every { observeCartUseCase() } returns flowOf(emptyList())
        val viewModel = viewModel()

        viewModel.decrementQuantity(productId = 1, currentQuantity = 2)
        dispatcher.scheduler.advanceUntilIdle()

        coVerify(exactly = 1) { updateCartItemQuantityUseCase(1, 1) }
    }

    @Test
    fun `removeItem delegates to RemoveFromCartUseCase`() = runTest(dispatcher) {
        every { observeCartUseCase() } returns flowOf(emptyList())
        val viewModel = viewModel()

        viewModel.removeItem(7)
        dispatcher.scheduler.advanceUntilIdle()

        coVerify(exactly = 1) { removeFromCartUseCase(7) }
    }

    @Test
    fun `clearCart delegates to ClearCartUseCase`() = runTest(dispatcher) {
        every { observeCartUseCase() } returns flowOf(emptyList())
        val viewModel = viewModel()

        viewModel.clearCart()
        dispatcher.scheduler.advanceUntilIdle()

        coVerify(exactly = 1) { clearCartUseCase() }
    }
}
