package com.example.mealo.features.cart

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mealo.network.model.Dish
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
open class CartViewModel @Inject constructor() : ViewModel() {

    private val _cartItems = MutableStateFlow<Map<Int, CartItem>>(emptyMap())
    open val cartItems: StateFlow<Map<Int, CartItem>> = _cartItems.asStateFlow()

    private val _cartItemsList = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItemsList: StateFlow<List<CartItem>> = _cartItemsList.asStateFlow()

    private val _totalItems = MutableStateFlow(0)
    val totalItems: StateFlow<Int> = _totalItems.asStateFlow()

    private val _totalPrice = MutableStateFlow(0.0)
    val totalPrice: StateFlow<Double> = _totalPrice.asStateFlow()

    init {
        updateDerivedState()
    }

    private fun updateDerivedState() {
        val items = _cartItems.value.values.toList()
        _cartItemsList.value = items
        _totalItems.value = items.sumOf { it.quantity }
        _totalPrice.value = items.sumOf { it.totalPrice }.toDouble()
    }

    fun addItem(dish: Dish, quantity: Int = 1) {
        val currentItems = _cartItems.value.toMutableMap()
        val existingItem = currentItems[dish.id]
        
        if (existingItem != null) {
            currentItems[dish.id] = existingItem.copy(quantity = existingItem.quantity + quantity)
        } else {
            currentItems[dish.id] = CartItem(dish, quantity)
        }
        
        _cartItems.value = currentItems
        updateDerivedState()
    }

    fun removeItem(dishId: Int, quantity: Int = 1) {
        val currentItems = _cartItems.value.toMutableMap()
        val existingItem = currentItems[dishId]
        
        if (existingItem != null) {
            val newQuantity = existingItem.quantity - quantity
            if (newQuantity <= 0) {
                currentItems.remove(dishId)
            } else {
                currentItems[dishId] = existingItem.copy(quantity = newQuantity)
            }
        }
        
        _cartItems.value = currentItems
        updateDerivedState()
    }

    fun clearCart() {
        _cartItems.value = emptyMap()
        updateDerivedState()
    }

    fun getItemQuantity(dishId: Int): Int {
        return _cartItems.value[dishId]?.quantity ?: 0
    }
}

