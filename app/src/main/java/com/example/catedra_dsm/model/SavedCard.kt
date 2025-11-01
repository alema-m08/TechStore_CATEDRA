package com.example.catedra_dsm.model

data class SavedCard(
    val id: String = "",
    val cardNumber: String = "", // Número COMPLETO de la tarjeta (16 dígitos)
    val lastFourDigits: String = "", // Solo últimos 4 para mostrar en lista
    val cardHolderName: String = "",
    val expiryMonth: String = "",
    val expiryYear: String = "",
    val cardType: String = "", // Crédito o Débito
    val cardBrand: String = "", // Visa, Mastercard, Amex, etc.
    val isDefault: Boolean = false
)