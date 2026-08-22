package com.intercommerce.app.feature.cart.di

import com.intercommerce.app.feature.cart.data.repository.CartRepositoryImpl
import com.intercommerce.app.feature.cart.domain.repository.CartRepository
import com.intercommerce.app.feature.cart.domain.usecase.AddToCartUseCase
import com.intercommerce.app.feature.cart.domain.usecase.CalculateCartTotalsUseCase
import com.intercommerce.app.feature.cart.domain.usecase.ClearCartUseCase
import com.intercommerce.app.feature.cart.domain.usecase.ObserveCartUseCase
import com.intercommerce.app.feature.cart.domain.usecase.RemoveFromCartUseCase
import com.intercommerce.app.feature.cart.domain.usecase.UpdateCartItemQuantityUseCase
import com.intercommerce.app.feature.cart.presentation.CartViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val cartFeatureModule = module {

    single<CartRepository> { CartRepositoryImpl(cartDao = get()) }

    factory { ObserveCartUseCase(get()) }
    factory { AddToCartUseCase(get()) }
    factory { UpdateCartItemQuantityUseCase(get()) }
    factory { RemoveFromCartUseCase(get()) }
    factory { ClearCartUseCase(get()) }
    factory { CalculateCartTotalsUseCase() }

    viewModel { CartViewModel(get(), get(), get(), get(), get()) }
}
