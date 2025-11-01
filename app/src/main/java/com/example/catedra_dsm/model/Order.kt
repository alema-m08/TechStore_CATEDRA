package com.example.catedra_dsm.model

data class Order(
    val orderId: String = "",
    val userId: String = "",
    val userEmail: String = "",
    val orderDate: Long = System.currentTimeMillis(),
    val items: List<OrderItem> = emptyList(),
    val subtotal: Double = 0.0,
    val tax: Double = 0.0,
    val total: Double = 0.0,
    val paymentInfo: PaymentInfo = PaymentInfo(),
    val shippingInfo: ShippingInfo = ShippingInfo(),
    val status: String = "pending" // pending, processing, shipped, delivered, cancelled
)

data class OrderItem(
    val sku: String = "",
    val name: String = "",
    val price: Double = 0.0,
    val quantity: Int = 0,
    val imageUrl: String = ""
)

data class PaymentInfo(
    val cardHolderName: String = "",
    val cardLastFourDigits: String = "",
    val paymentMethod: String = "credit_card"
)

data class ShippingInfo(
    val fullName: String = "",
    val address: String = "",
    val city: String = "",
    val phone: String = ""
)