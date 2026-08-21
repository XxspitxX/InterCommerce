package com.intercommerce.app.feature.product.presentation.detail

import com.intercommerce.app.core.common.Resource
import com.intercommerce.app.feature.product.domain.model.Product

sealed interface ProductDetailUiState {
    data object Loading : ProductDetailUiState
    data class Success(val product: Product, val fromCache: Boolean) : ProductDetailUiState
    data class Error(val message: String) : ProductDetailUiState
}

fun Resource<Product>.toUiState(): ProductDetailUiState = when (this) {
    is Resource.Loading -> ProductDetailUiState.Loading
    is Resource.Success -> ProductDetailUiState.Success(data, fromCache)
    is Resource.Error -> ProductDetailUiState.Error(message)
}
