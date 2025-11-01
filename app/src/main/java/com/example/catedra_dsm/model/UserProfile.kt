package com.example.catedra_dsm.model

data class UserProfile(
    val userId: String = "",
    val email: String = "",
    val fullName: String = "",
    val phone: String = "",
    val photoUrl: String = "",
    val memberSince: Long = 0,
    val savedCards: List<SavedCard> = emptyList(),
    val savedAddresses: List<SavedAddress> = emptyList()
)