package com.intercommerce.app.core.di

import android.content.Context
import androidx.room.Room
import com.intercommerce.app.core.database.AppDatabase
import com.intercommerce.app.feature.cart.data.local.CartDao
import com.intercommerce.app.feature.product.data.local.ProductDao
import com.intercommerce.app.feature.product.data.local.RemoteKeysDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, AppDatabase.DATABASE_NAME)
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()

    @Provides
    fun provideProductDao(database: AppDatabase): ProductDao = database.productDao()

    @Provides
    fun provideRemoteKeysDao(database: AppDatabase): RemoteKeysDao = database.remoteKeysDao()

    @Provides
    fun provideCartDao(database: AppDatabase): CartDao = database.cartDao()
}
