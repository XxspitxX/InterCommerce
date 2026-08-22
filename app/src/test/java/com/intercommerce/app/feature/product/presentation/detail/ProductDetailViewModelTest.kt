package com.intercommerce.app.feature.product.presentation.detail

import app.cash.turbine.test
import com.intercommerce.app.core.common.Resource
import com.intercommerce.app.feature.cart.domain.usecase.AddToCartUseCase
import com.intercommerce.app.feature.product.domain.model.Product
import com.intercommerce.app.feature.product.domain.usecase.GetProductDetailUseCase
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ProductDetailViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val getProductDetailUseCase = mockk<GetProductDetailUseCase>()
    private val addToCartUseCase = mockk<AddToCartUseCase>(relaxed = true)

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private val product = Product(
        id = 7,
        title = "Lipstick",
        description = "description",
        category = "beauty",
        price = 20.0,
        discountPercentage = 0.0,
        rating = 4.0,
        stock = 3,
        brand = "X",
        thumbnail = "thumb.jpg",
        images = emptyList(),
    )

    @Test
    fun `state reflects a successful load`() = runTest(dispatcher) {
        every { getProductDetailUseCase(7) } returns flowOf(Resource.Success(product))
        val viewModel = ProductDetailViewModel(7, getProductDetailUseCase, addToCartUseCase)

        viewModel.state.test {
            assertEquals(ProductDetailUiState.Loading, awaitItem())
            assertEquals(ProductDetailUiState.Success(product, fromCache = false), awaitItem())
        }
    }

    @Test
    fun `state reflects an error`() = runTest(dispatcher) {
        every { getProductDetailUseCase(7) } returns flowOf(Resource.Error("boom"))
        val viewModel = ProductDetailViewModel(7, getProductDetailUseCase, addToCartUseCase)

        viewModel.state.test {
            assertEquals(ProductDetailUiState.Loading, awaitItem())
            assertEquals(ProductDetailUiState.Error("boom"), awaitItem())
        }
    }

    @Test
    fun `addToCart is a no-op while the product has not loaded yet`() = runTest(dispatcher) {
        every { getProductDetailUseCase(7) } returns flowOf(Resource.Loading)
        val viewModel = ProductDetailViewModel(7, getProductDetailUseCase, addToCartUseCase)

        viewModel.addToCart()

        coVerify(exactly = 0) { addToCartUseCase(any(), any(), any(), any(), any(), any()) }
    }

    @Test
    fun `addToCart calls the use case with the loaded product and emits feedback`() = runTest(dispatcher) {
        every { getProductDetailUseCase(7) } returns flowOf(Resource.Success(product))
        val viewModel = ProductDetailViewModel(7, getProductDetailUseCase, addToCartUseCase)

        // Drain the state flow so state.value settles on Success before adding to cart.
        viewModel.state.test {
            awaitItem()
            awaitItem()
        }

        viewModel.cartFeedback.test {
            viewModel.addToCart()
            awaitItem()
        }

        coVerify(exactly = 1) {
            addToCartUseCase(
                productId = 7,
                title = "Lipstick",
                thumbnail = "thumb.jpg",
                price = 20.0,
                discountPercentage = 0.0,
                quantity = 1,
            )
        }
    }

    @Test
    fun `retry re-subscribes to the use case`() = runTest(dispatcher) {
        // The retried call returns the same Error value, so the StateFlow (which only emits on
        // change) won't produce a new item — the observable proof of a retry is a second
        // invocation of the use case, not a new emission.
        every { getProductDetailUseCase(7) } returns flowOf(Resource.Error("boom"))
        val viewModel = ProductDetailViewModel(7, getProductDetailUseCase, addToCartUseCase)

        val job = launch { viewModel.state.collect {} }
        advanceUntilIdle()
        viewModel.retry()
        advanceUntilIdle()

        verify(exactly = 2) { getProductDetailUseCase(7) }
        job.cancel()
    }
}
