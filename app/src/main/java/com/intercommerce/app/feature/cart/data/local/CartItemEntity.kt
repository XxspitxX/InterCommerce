package com.intercommerce.app.feature.cart.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey val productId: Int,
    val title: String,
    val thumbnail: String,
    val price: Double,
    val discountPercentage: Double,
    val quantity: Int,
)
