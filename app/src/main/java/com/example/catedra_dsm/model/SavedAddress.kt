package com.example.catedra_dsm.model

data class SavedAddress(
    val addressId: String = "",
    val fullName: String = "",
    val address: String = "",
    val city: String = "",
    val phone: String = "",
    val isDefault: Boolean = false
)