package com.intercommerce.app.feature.cart.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.intercommerce.app.feature.cart.domain.usecase.CalculateCartTotalsUseCase
import com.intercommerce.app.feature.cart.domain.usecase.ClearCartUseCase
import com.intercommerce.app.feature.cart.domain.usecase.ObserveCartUseCase
import com.intercommerce.app.feature.cart.domain.usecase.RemoveFromCartUseCase
import com.intercommerce.app.feature.cart.domain.usecase.UpdateCartItemQuantityUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CartViewModel(
    observeCartUseCase: ObserveCartUseCase,
    private val calculateCartTotalsUseCase: CalculateCartTotalsUseCase,
    private val updateCartItemQuantityUseCase: UpdateCartItemQuantityUseCase,
    private val removeFromCartUseCase: RemoveFromCartUseCase,
    private val clearCartUseCase: ClearCartUseCase,
) : ViewModel() {

    val state: StateFlow<CartUiState> = observeCartUseCase()
        .map { items -> CartUiState(items = items, totals = calculateCartTotalsUseCase(items)) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CartUiState())

    fun incrementQuantity(productId: Int, currentQuantity: Int) {
        viewModelScope.launch { updateCartItemQuantityUseCase(productId, currentQuantity + 1) }
    }

    fun decrementQuantity(productId: Int, currentQuantity: Int) {
        viewModelScope.launch { updateCartItemQuantityUseCase(productId, currentQuantity - 1) }
    }

    fun removeItem(productId: Int) {
        viewModelScope.launch { removeFromCartUseCase(productId) }
    }

    fun clearCart() {
        viewModelScope.launch { clearCartUseCase() }
    }
}
