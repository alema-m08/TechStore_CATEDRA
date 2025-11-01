package com.example.catedra_dsm.model

data class CartItem(
    val product: Product,
    var quantity: Int = 1
) {
    fun getTotalPrice(): Double {
        return product.getCurrentPrice() * quantity
    }
}