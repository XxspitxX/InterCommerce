package com.intercommerce.app.feature.product.data.paging

import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingState
import androidx.paging.RemoteMediator
import androidx.room.withTransaction
import com.intercommerce.app.core.database.AppDatabase
import com.intercommerce.app.core.network.DummyJsonApi
import com.intercommerce.app.feature.product.data.local.ProductEntity
import com.intercommerce.app.feature.product.data.local.RemoteKeysEntity
import com.intercommerce.app.feature.product.data.mapper.toEntity
import retrofit2.HttpException
import java.io.IOException

/**
 * Bridges network and Room for the main catalog: the UI's [androidx.paging.Pager] always
 * reads from [com.intercommerce.app.feature.product.data.local.ProductDao.pagingSource], and
 * this mediator is the only thing that talks to the network, upserting pages into Room.
 *
 * This is what makes "offline mode" a non-special case: if [load] fails, Paging surfaces a
 * [androidx.paging.LoadState.Error] the UI can show as a retry banner, but the already-cached
 * rows in Room keep being served without interruption.
 */
@OptIn(ExperimentalPagingApi::class)
class ProductRemoteMediator(
    private val api: DummyJsonApi,
    private val database: AppDatabase,
) : RemoteMediator<Int, ProductEntity>() {

    private val productDao = database.productDao()
    private val remoteKeysDao = database.remoteKeysDao()

    override suspend fun load(
        loadType: LoadType,
        state: PagingState<Int, ProductEntity>,
    ): MediatorResult {
        val pageSize = state.config.pageSize

        val skip = when (loadType) {
            LoadType.REFRESH -> 0
            LoadType.PREPEND -> {
                return MediatorResult.Success(endOfPaginationReached = true)
            }
            LoadType.APPEND -> {
                val lastItem = state.lastItemOrNull()
                    ?: return MediatorResult.Success(endOfPaginationReached = true)
                val remoteKeys = remoteKeysDao.remoteKeysByProductId(lastItem.id)
                    ?: return MediatorResult.Success(endOfPaginationReached = true)
                val nextKey = remoteKeys.nextKey
                    ?: return MediatorResult.Success(endOfPaginationReached = true)
                nextKey
            }
        }

        return try {
            val response = api.getProducts(limit = pageSize, skip = skip)
            val endOfPaginationReached = response.products.isEmpty() ||
                (skip + response.products.size) >= response.total

            database.withTransaction {
                if (loadType == LoadType.REFRESH) {
                    productDao.clearAll()
                    remoteKeysDao.clearAll()
                }

                val prevKey = if (skip == 0) null else (skip - pageSize).coerceAtLeast(0)
                val nextKey = if (endOfPaginationReached) null else skip + response.products.size

                val entities = response.products.mapIndexed { index, dto ->
                    dto.toEntity(sortOrder = skip + index)
                }
                val keys = response.products.map { dto ->
                    RemoteKeysEntity(productId = dto.id, prevKey = prevKey, nextKey = nextKey)
                }

                productDao.upsertAll(entities)
                remoteKeysDao.upsertAll(keys)
            }

            MediatorResult.Success(endOfPaginationReached = endOfPaginationReached)
        } catch (e: IOException) {
            MediatorResult.Error(e)
        } catch (e: HttpException) {
            MediatorResult.Error(e)
        }
    }
}
