package com.intercommerce.app.feature.product.presentation.catalog

import androidx.paging.PagingData
import app.cash.turbine.test
import com.intercommerce.app.core.common.NetworkMonitor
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

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        every { networkMonitor.isOnline } returns flowOf(true)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `onSearchQueryChange updates the exposed query`() = runTest(dispatcher) {
        every { getProductsUseCase() } returns flowOf(PagingData.empty())
        val viewModel = CatalogViewModel(getProductsUseCase, searchProductsUseCase, networkMonitor)

        viewModel.query.test {
            assertEquals("", awaitItem())
            viewModel.onSearchQueryChange("phone")
            assertEquals("phone", awaitItem())
        }
    }

    @Test
    fun `isOnline mirrors the network monitor`() = runTest(dispatcher) {
        every { getProductsUseCase() } returns flowOf(PagingData.empty())
        val viewModel = CatalogViewModel(getProductsUseCase, searchProductsUseCase, networkMonitor)

        assertEquals(true, viewModel.isOnline.value)
    }

    @Test
    fun `a blank query collects from the catalog use case, not search`() = runTest(dispatcher) {
        every { getProductsUseCase() } returns flowOf(PagingData.empty())
        val viewModel = CatalogViewModel(getProductsUseCase, searchProductsUseCase, networkMonitor)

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
        val viewModel = CatalogViewModel(getProductsUseCase, searchProductsUseCase, networkMonitor)

        val job = launch { viewModel.products.collect {} }
        viewModel.onSearchQueryChange("phone")
        advanceTimeBy(301)
        advanceUntilIdle()

        verify(exactly = 1) { searchProductsUseCase("phone") }
        job.cancel()
    }
}
