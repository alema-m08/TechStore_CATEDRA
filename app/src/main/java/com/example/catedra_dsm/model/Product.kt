package com.example.catedra_dsm.model

import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class ProductResponse(
    @SerializedName("products")
    val products: List<Product>? = null,

    @SerializedName("total")
    val total: Int? = null
)

data class Product(
    @SerializedName("sku")
    val sku: String,

    @SerializedName("name")
    val name: String,

    @SerializedName("regularPrice")
    val regularPrice: Double,

    @SerializedName("salePrice")
    val salePrice: Double? = null,

    @SerializedName("onSale")
    val onSale: Boolean = false,

    @SerializedName("image")
    val image: String? = null,

    @SerializedName("thumbnailImage")
    val thumbnailImage: String? = null,

    @SerializedName("shortDescription")
    val shortDescription: String? = null,

    @SerializedName("customerReviewAverage")
    val customerReviewAverage: Double? = null,

    @SerializedName("customerReviewCount")
    val customerReviewCount: Int? = null,

    @SerializedName("manufacturer")
    val manufacturer: String? = null
) : Serializable {
    fun getCurrentPrice(): Double {
        return salePrice ?: regularPrice
    }

    fun getDiscountPercentage(): Int {
        return if (salePrice != null && salePrice < regularPrice) {
            ((regularPrice - salePrice) / regularPrice * 100).toInt()
        } else {
            0
        }
    }
}