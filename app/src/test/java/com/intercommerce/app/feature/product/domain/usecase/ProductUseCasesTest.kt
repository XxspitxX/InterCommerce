package com.intercommerce.app.feature.product.domain.usecase

import androidx.paging.PagingData
import com.intercommerce.app.core.common.Resource
import com.intercommerce.app.feature.product.domain.model.Product
import com.intercommerce.app.feature.product.domain.repository.ProductRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertSame
import org.junit.Test

class ProductUseCasesTest {

    private val repository = mockk<ProductRepository>()

    @Test
    fun `GetProductsUseCase delegates to the repository catalog stream`() {
        val flow = flowOf(PagingData.empty<Product>())
        every { repository.getCatalogStream() } returns flow

        val result = GetProductsUseCase(repository)()

        assertSame(flow, result)
        verify(exactly = 1) { repository.getCatalogStream() }
    }

    @Test
    fun `SearchProductsUseCase delegates to the repository with the given query`() {
        val flow = flowOf(PagingData.empty<Product>())
        every { repository.searchProducts("phone") } returns flow

        val result = SearchProductsUseCase(repository)("phone")

        assertSame(flow, result)
        verify(exactly = 1) { repository.searchProducts("phone") }
    }

    @Test
    fun `GetProductDetailUseCase delegates to the repository with the given id`() {
        val flow = flowOf<Resource<Product>>(Resource.Loading)
        every { repository.getProductDetail(42) } returns flow

        val result = GetProductDetailUseCase(repository)(42)

        assertSame(flow, result)
        verify(exactly = 1) { repository.getProductDetail(42) }
    }
}
