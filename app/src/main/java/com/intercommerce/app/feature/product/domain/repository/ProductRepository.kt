package com.intercommerce.app.feature.product.domain.repository

import androidx.paging.PagingData
import com.intercommerce.app.core.common.Resource
import com.intercommerce.app.feature.product.domain.model.Product
import kotlinx.coroutines.flow.Flow

/**
 * Domain-facing contract. The implementation (Room + Retrofit via a [androidx.paging.RemoteMediator])
 * lives entirely in the data layer — swapping SQLite/Room for another persistence engine
 * (e.g. ObjectBox) only requires a new implementation of this interface; nothing above
 * Domain (use cases, ViewModels, Compose UI) would change.
 */
interface ProductRepository {
    fun getCatalogStream(): Flow<PagingData<Product>>
    fun searchProducts(query: String): Flow<PagingData<Product>>
    fun getProductDetail(productId: Int): Flow<Resource<Product>>
}
