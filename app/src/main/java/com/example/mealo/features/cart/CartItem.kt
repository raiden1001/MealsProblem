package com.example.mealo.features.cart

import com.example.mealo.network.model.Dish

data class CartItem(
    val dish: Dish,
    val quantity: Int
) {
    val totalPrice: Double
        get() = dish.price.toDoubleOrNull()?.times(quantity) ?: 0.0
}

