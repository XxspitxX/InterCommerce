package com.intercommerce.app.feature.product.data.local

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert

@Dao
interface ProductDao {

    @Query("SELECT * FROM products ORDER BY sortOrder ASC")
    fun pagingSource(): PagingSource<Int, ProductEntity>

    @Upsert
    suspend fun upsertAll(products: List<ProductEntity>)

    @Upsert
    suspend fun upsert(product: ProductEntity)

    @Query("SELECT * FROM products WHERE id = :id")
    suspend fun getById(id: Int): ProductEntity?

    @Query("DELETE FROM products")
    suspend fun clearAll()

    @Query("SELECT COUNT(*) FROM products")
    suspend fun count(): Int
}

@Dao
interface RemoteKeysDao {

    @Upsert
    suspend fun upsertAll(keys: List<RemoteKeysEntity>)

    @Query("SELECT * FROM remote_keys WHERE productId = :productId")
    suspend fun remoteKeysByProductId(productId: Int): RemoteKeysEntity?

    @Query("DELETE FROM remote_keys")
    suspend fun clearAll()
}
