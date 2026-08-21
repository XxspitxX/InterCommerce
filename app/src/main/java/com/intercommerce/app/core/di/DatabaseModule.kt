package com.intercommerce.app.core.di

import androidx.room.Room
import com.intercommerce.app.core.database.AppDatabase
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val databaseModule = module {

    single {
        Room.databaseBuilder(androidContext(), AppDatabase::class.java, AppDatabase.DATABASE_NAME)
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()
    }

    single { get<AppDatabase>().productDao() }
    single { get<AppDatabase>().remoteKeysDao() }
    single { get<AppDatabase>().cartDao() }
}
