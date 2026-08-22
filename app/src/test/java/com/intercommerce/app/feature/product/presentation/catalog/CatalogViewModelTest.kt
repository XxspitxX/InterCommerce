package com.intercommerce.app.feature.product.presentation.catalog

import androidx.paging.PagingData
import app.cash.turbine.test
import com.intercommerce.app.core.common.NetworkMonitor
import com.intercommerce.app.feature.cart.domain.model.CartItem
import com.intercommerce.app.feature.cart.domain.usecase.ObserveCartUseCase
import com.intercommerce.app.feature.product.domain.usecase.GetProductsUseCase
import com.intercommerce.app.feature.product.domain.usecase.SearchProductsUseCase
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CatalogViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val getProductsUseCase = mockk<GetProductsUseCase>()
    private val searchProductsUseCase = mockk<SearchProductsUseCase>()
    private val networkMonitor = mockk<NetworkMonitor>()
    private val observeCartUseCase = mockk<ObserveCartUseCase>()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        every { networkMonitor.isOnline } returns flowOf(true)
        every { observeCartUseCase() } returns flowOf(emptyList())
    }

    private fun viewModel() =
        CatalogViewModel(getProductsUseCase, searchProductsUseCase, networkMonitor, observeCartUseCase)

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `onSearchQueryChange updates the exposed query`() = runTest(dispatcher) {
        every { getProductsUseCase() } returns flowOf(PagingData.empty())
        val viewModel = viewModel()

        viewModel.query.test {
            assertEquals("", awaitItem())
            viewModel.onSearchQueryChange("phone")
            assertEquals("phone", awaitItem())
        }
    }

    @Test
    fun `isOnline mirrors the network monitor`() = runTest(dispatcher) {
        every { getProductsUseCase() } returns flowOf(PagingData.empty())
        val viewModel = viewModel()

        assertEquals(true, viewModel.isOnline.value)
    }

    @Test
    fun `cartItemCount sums the quantity of every cart item`() = runTest(dispatcher) {
        every { getProductsUseCase() } returns flowOf(PagingData.empty())
        every { observeCartUseCase() } returns flowOf(
            listOf(
                CartItem(1, "a", "a.jpg", 10.0, 0.0, quantity = 2),
                CartItem(2, "b", "b.jpg", 5.0, 0.0, quantity = 3),
            ),
        )

        val viewModel = viewModel()
        val job = launch { viewModel.cartItemCount.collect {} }
        advanceUntilIdle()

        assertEquals(5, viewModel.cartItemCount.value)
        job.cancel()
    }

    @Test
    fun `a blank query collects from the catalog use case, not search`() = runTest(dispatcher) {
        every { getProductsUseCase() } returns flowOf(PagingData.empty())
        val viewModel = viewModel()

        val job = launch { viewModel.products.collect {} }
        advanceUntilIdle()

        verify(exactly = 1) { getProductsUseCase() }
        verify(exactly = 0) { searchProductsUseCase(any()) }
        job.cancel()
    }

    @Test
    fun `a non-blank query switches to the search use case after the debounce`() = runTest(dispatcher) {
        every { getProductsUseCase() } returns flowOf(PagingData.empty())
        every { searchProductsUseCase("phone") } returns flowOf(PagingData.empty())
        val viewModel = viewModel()

        val job = launch { viewModel.products.collect {} }
        viewModel.onSearchQueryChange("phone")
        advanceTimeBy(301)
        advanceUntilIdle()

        verify(exactly = 1) { searchProductsUseCase("phone") }
        job.cancel()
    }
}
