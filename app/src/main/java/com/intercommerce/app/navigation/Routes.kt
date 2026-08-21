package com.intercommerce.app.navigation

import kotlinx.serialization.Serializable

@Serializable
data object Catalog

@Serializable
data class ProductDetail(val productId: Int)

@Serializable
data object Cart
