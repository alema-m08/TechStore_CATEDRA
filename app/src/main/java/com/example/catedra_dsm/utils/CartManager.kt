package com.example.catedra_dsm.utils

import com.example.catedra_dsm.model.CartItem
import com.example.catedra_dsm.model.Product

object CartManager {

    private val cartItems = mutableListOf<CartItem>()

    // Listeners para notificar cambios
    private val listeners = mutableListOf<() -> Unit>()

    fun addProduct(product: Product) {
        val existingItem = cartItems.find { it.product.sku == product.sku }

        if (existingItem != null) {
            existingItem.quantity++
        } else {
            cartItems.add(CartItem(product, 1))
        }

        notifyListeners()
    }

    fun removeProduct(product: Product) {
        cartItems.removeAll { it.product.sku == product.sku }
        notifyListeners()
    }

    fun updateQuantity(product: Product, quantity: Int) {
        val item = cartItems.find { it.product.sku == product.sku }
        if (item != null) {
            if (quantity > 0) {
                item.quantity = quantity
            } else {
                cartItems.remove(item)
            }
        }
        notifyListeners()
    }

    fun getCartItems(): List<CartItem> {
        return cartItems.toList()
    }

    fun getItemCount(): Int {
        return cartItems.sumOf { it.quantity }
    }

    fun getSubtotal(): Double {
        return cartItems.sumOf { it.getTotalPrice() }
    }

    fun getTax(): Double {
        return getSubtotal() * 0.13 // 13% IVA
    }

    fun getTotal(): Double {
        return getSubtotal() + getTax()
    }

    fun clearCart() {
        cartItems.clear()
        notifyListeners()
    }

    fun addListener(listener: () -> Unit) {
        listeners.add(listener)
    }

    fun removeListener(listener: () -> Unit) {
        listeners.remove(listener)
    }

    private fun notifyListeners() {
        listeners.forEach { it.invoke() }
    }
}