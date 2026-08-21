package com.intercommerce.app.feature.product.data.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.intercommerce.app.core.network.DummyJsonApi
import com.intercommerce.app.feature.product.data.mapper.toDomain
import com.intercommerce.app.feature.product.domain.model.Product
import retrofit2.HttpException
import java.io.IOException

/**
 * Search results are transient and query-specific, so they are paged straight from the
 * network instead of going through Room — caching arbitrary search queries offline is out
 * of scope for this MVP (see README assumptions).
 */
class SearchProductsPagingSource(
    private val api: DummyJsonApi,
    private val query: String,
) : PagingSource<Int, Product>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Product> {
        val skip = params.key ?: 0
        val limit = params.loadSize
        return try {
            val response = api.searchProducts(query = query, limit = limit, skip = skip)
            val products = response.products.map { it.toDomain() }
            val nextSkip = skip + products.size
            LoadResult.Page(
                data = products,
                prevKey = if (skip == 0) null else (skip - limit).coerceAtLeast(0),
                nextKey = if (products.isEmpty() || nextSkip >= response.total) null else nextSkip,
            )
        } catch (e: IOException) {
            LoadResult.Error(e)
        } catch (e: HttpException) {
            LoadResult.Error(e)
        }
    }

    override fun getRefreshKey(state: PagingState<Int, Product>): Int? =
        state.anchorPosition?.let { anchorPosition ->
            val page = state.closestPageToPosition(anchorPosition)
            page?.prevKey?.plus(state.config.pageSize) ?: page?.nextKey?.minus(state.config.pageSize)
        }
}
