package com.intercommerce.app.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.intercommerce.app.feature.cart.data.local.CartDao
import com.intercommerce.app.feature.cart.data.local.CartItemEntity
import com.intercommerce.app.feature.product.data.local.ProductDao
import com.intercommerce.app.feature.product.data.local.ProductEntity
import com.intercommerce.app.feature.product.data.local.RemoteKeysDao
import com.intercommerce.app.feature.product.data.local.RemoteKeysEntity

@Database(
    entities = [
        ProductEntity::class,
        RemoteKeysEntity::class,
        CartItemEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao
    abstract fun remoteKeysDao(): RemoteKeysDao
    abstract fun cartDao(): CartDao

    companion object {
        const val DATABASE_NAME = "intercommerce.db"
    }
}
