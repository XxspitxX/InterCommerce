package com.intercommerce.app.core.di

import kotlinx.coroutines.Dispatchers
import org.koin.dsl.module

val dispatcherModule = module {
    single(IoDispatcherQualifier) { Dispatchers.IO }
    single(DefaultDispatcherQualifier) { Dispatchers.Default }
}
