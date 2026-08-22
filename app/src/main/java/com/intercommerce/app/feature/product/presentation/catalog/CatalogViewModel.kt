package com.intercommerce.app.feature.product.presentation.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.intercommerce.app.core.common.NetworkMonitor
import com.intercommerce.app.feature.cart.domain.usecase.ObserveCartUseCase
import com.intercommerce.app.feature.product.domain.model.Product
import com.intercommerce.app.feature.product.domain.usecase.GetProductsUseCase
import com.intercommerce.app.feature.product.domain.usecase.SearchProductsUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class CatalogViewModel(
    private val getProductsUseCase: GetProductsUseCase,
    private val searchProductsUseCase: SearchProductsUseCase,
    networkMonitor: NetworkMonitor,
    observeCartUseCase: ObserveCartUseCase,
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    val query: StateFlow<String> = searchQuery.asStateFlow()

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class, kotlinx.coroutines.FlowPreview::class)
    val products: Flow<PagingData<Product>> = searchQuery
        .debounce(300)
        .distinctUntilChanged()
        .flatMapLatest { q ->
            if (q.isBlank()) getProductsUseCase() else searchProductsUseCase(q.trim())
        }
        .cachedIn(viewModelScope)

    val isOnline: StateFlow<Boolean> = networkMonitor.isOnline
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), true)

    val cartItemCount: StateFlow<Int> = observeCartUseCase()
        .map { items -> items.sumOf { it.quantity } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    fun onSearchQueryChange(newQuery: String) {
        searchQuery.value = newQuery
    }
}
