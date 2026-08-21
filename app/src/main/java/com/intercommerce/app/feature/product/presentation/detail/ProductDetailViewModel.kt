package com.intercommerce.app.feature.product.presentation.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.intercommerce.app.feature.cart.domain.usecase.AddToCartUseCase
import com.intercommerce.app.feature.product.domain.usecase.GetProductDetailUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProductDetailViewModel(
    private val productId: Int,
    private val getProductDetailUseCase: GetProductDetailUseCase,
    private val addToCartUseCase: AddToCartUseCase,
) : ViewModel() {

    private val retryTrigger = MutableStateFlow(0)

    private val cartFeedbackChannel = Channel<Unit>(Channel.BUFFERED)
    val cartFeedback: Flow<Unit> = cartFeedbackChannel.receiveAsFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val state: StateFlow<ProductDetailUiState> = retryTrigger
        .flatMapLatest { getProductDetailUseCase(productId) }
        .map { it.toUiState() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProductDetailUiState.Loading)

    fun retry() {
        retryTrigger.value++
    }

    fun addToCart() {
        val current = state.value as? ProductDetailUiState.Success ?: return
        val product = current.product
        viewModelScope.launch {
            addToCartUseCase(
                productId = product.id,
                title = product.title,
                thumbnail = product.thumbnail,
                price = product.price,
                discountPercentage = product.discountPercentage,
                quantity = 1,
            )
            cartFeedbackChannel.trySend(Unit)
        }
    }
}
