package com.intercommerce.app.feature.product.di

import com.intercommerce.app.core.di.IoDispatcherQualifier
import com.intercommerce.app.feature.product.data.repository.ProductRepositoryImpl
import com.intercommerce.app.feature.product.domain.repository.ProductRepository
import com.intercommerce.app.feature.product.domain.usecase.GetProductDetailUseCase
import com.intercommerce.app.feature.product.domain.usecase.GetProductsUseCase
import com.intercommerce.app.feature.product.domain.usecase.SearchProductsUseCase
import com.intercommerce.app.feature.product.presentation.catalog.CatalogViewModel
import com.intercommerce.app.feature.product.presentation.detail.ProductDetailViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val productFeatureModule = module {

    single<ProductRepository> {
        ProductRepositoryImpl(
            api = get(),
            productDao = get(),
            database = get(),
            ioDispatcher = get(IoDispatcherQualifier),
        )
    }

    factory { GetProductsUseCase(get()) }
    factory { SearchProductsUseCase(get()) }
    factory { GetProductDetailUseCase(get()) }

    viewModel { CatalogViewModel(get(), get(), get(), get()) }
    viewModel { (productId: Int) -> ProductDetailViewModel(productId, get(), get()) }
}
