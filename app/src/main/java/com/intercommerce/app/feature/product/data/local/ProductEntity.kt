package com.intercommerce.app.feature.product.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: Int,
    val title: String,
    val description: String,
    val category: String,
    val price: Double,
    val discountPercentage: Double,
    val rating: Double,
    val stock: Int,
    val brand: String?,
    val thumbnail: String,
    val images: List<String>,
    /** Preserves the order returned by the API across paginated inserts. */
    val sortOrder: Int,
)

@Entity(tableName = "remote_keys")
data class RemoteKeysEntity(
    @PrimaryKey val productId: Int,
    val prevKey: Int?,
    val nextKey: Int?,
)
