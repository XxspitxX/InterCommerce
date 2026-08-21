package com.intercommerce.app.feature.product.domain.usecase

import androidx.paging.PagingData
import com.intercommerce.app.core.common.Resource
import com.intercommerce.app.feature.product.domain.model.Product
import com.intercommerce.app.feature.product.domain.repository.ProductRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetProductsUseCase @Inject constructor(
    private val repository: ProductRepository,
) {
    operator fun invoke(): Flow<PagingData<Product>> = repository.getCatalogStream()
}

class SearchProductsUseCase @Inject constructor(
    private val repository: ProductRepository,
) {
    operator fun invoke(query: String): Flow<PagingData<Product>> = repository.searchProducts(query)
}

class GetProductDetailUseCase @Inject constructor(
    private val repository: ProductRepository,
) {
    operator fun invoke(productId: Int): Flow<Resource<Product>> = repository.getProductDetail(productId)
}
