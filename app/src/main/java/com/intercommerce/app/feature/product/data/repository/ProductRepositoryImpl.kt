package com.intercommerce.app.feature.product.data.repository

import androidx.paging.ExperimentalPagingApi
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import com.intercommerce.app.core.common.Resource
import com.intercommerce.app.core.database.AppDatabase
import com.intercommerce.app.core.network.AppError
import com.intercommerce.app.core.network.DummyJsonApi
import com.intercommerce.app.core.network.safeApiCall
import com.intercommerce.app.feature.product.data.local.ProductDao
import com.intercommerce.app.feature.product.data.local.ProductEntity
import com.intercommerce.app.feature.product.data.mapper.toDomain
import com.intercommerce.app.feature.product.data.mapper.toEntity
import com.intercommerce.app.feature.product.data.paging.ProductRemoteMediator
import com.intercommerce.app.feature.product.data.paging.SearchProductsPagingSource
import com.intercommerce.app.feature.product.domain.model.Product
import com.intercommerce.app.feature.product.domain.repository.ProductRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map

private const val PAGE_SIZE = 10

@OptIn(ExperimentalPagingApi::class)
class ProductRepositoryImpl(
    private val api: DummyJsonApi,
    private val productDao: ProductDao,
    private val database: AppDatabase,
    private val ioDispatcher: CoroutineDispatcher,
) : ProductRepository {

    override fun getCatalogStream(): Flow<PagingData<Product>> =
        Pager(
            config = PagingConfig(pageSize = PAGE_SIZE, enablePlaceholders = false),
            remoteMediator = ProductRemoteMediator(api, database),
            pagingSourceFactory = { productDao.pagingSource() },
        ).flow.map { pagingData: PagingData<ProductEntity> ->
            pagingData.map { entity -> entity.toDomain() }
        }

    override fun searchProducts(query: String): Flow<PagingData<Product>> =
        Pager(
            config = PagingConfig(pageSize = PAGE_SIZE, enablePlaceholders = false),
            pagingSourceFactory = { SearchProductsPagingSource(api, query) },
        ).flow

    override fun getProductDetail(productId: Int): Flow<Resource<Product>> = flow {
        emit(Resource.Loading)

        val remoteResult = safeApiCall { api.getProductById(productId) }
        remoteResult.fold(
            onSuccess = { dto ->
                // Preserve the catalog's sortOrder if this product was already cached from
                // paging; only a fresh deep-link (no prior sortOrder) falls back to the end.
                val existingSortOrder = productDao.getById(productId)?.sortOrder ?: Int.MAX_VALUE
                productDao.upsert(dto.toEntity(sortOrder = existingSortOrder))
                emit(Resource.Success(dto.toDomain()))
            },
            onFailure = { error ->
                val cached = productDao.getById(productId)
                if (cached != null) {
                    emit(Resource.Success(cached.toDomain(), fromCache = true))
                } else {
                    val message = (error as? AppError)?.message ?: "No se pudo cargar el producto."
                    emit(Resource.Error(message))
                }
            },
        )
    }.flowOn(ioDispatcher)
}
