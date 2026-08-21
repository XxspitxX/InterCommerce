package com.intercommerce.app.feature.product.domain.model

/**
 * Pure business entity — no Android, Room or network framework types leak in here.
 */
data class Product(
    val id: Int,
    val title: String,
    val description: String,
    val category: String,
    val price: Double,
    val discountPercentage: Double,
    val rating: Double,
    val stock: Int,
    val brand: String?,
    val thumbnail: String,
    val images: List<String>,
) {
    val discountedPrice: Double
        get() = price * (1 - discountPercentage / 100.0)

    val inStock: Boolean
        get() = stock > 0
}
