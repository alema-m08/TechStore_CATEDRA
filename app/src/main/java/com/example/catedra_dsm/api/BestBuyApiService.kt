package com.example.catedra_dsm.api

import com.example.catedra_dsm.model.ProductResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface BestBuyApiService {

    // Laptops
    @GET("products(categoryPath.id=abcat0502000)?")
    suspend fun getLaptops(
        @Query("apiKey") apiKey: String,
        @Query("format") format: String = "json",
        @Query("show") show: String = "sku,name,regularPrice,salePrice,onSale,image,thumbnailImage,shortDescription,customerReviewAverage,customerReviewCount,manufacturer",
        @Query("pageSize") pageSize: Int = 50,
        @Query("page") page: Int = 1
    ): Response<ProductResponse>

    // Smartphones & Cell Phones
    @GET("products(categoryPath.id=pcmcat209400050001)?")
    suspend fun getSmartphones(
        @Query("apiKey") apiKey: String,
        @Query("format") format: String = "json",
        @Query("show") show: String = "sku,name,regularPrice,salePrice,onSale,image,thumbnailImage,shortDescription,customerReviewAverage,customerReviewCount,manufacturer",
        @Query("pageSize") pageSize: Int = 50,
        @Query("page") page: Int = 1
    ): Response<ProductResponse>

    // Tablets
    @GET("products(categoryPath.id=pcmcat209000050006)?")
    suspend fun getTablets(
        @Query("apiKey") apiKey: String,
        @Query("format") format: String = "json",
        @Query("show") show: String = "sku,name,regularPrice,salePrice,onSale,image,thumbnailImage,shortDescription,customerReviewAverage,customerReviewCount,manufacturer",
        @Query("pageSize") pageSize: Int = 50,
        @Query("page") page: Int = 1
    ): Response<ProductResponse>

    // Headphones
    @GET("products(categoryPath.id=abcat0204000)?")
    suspend fun getHeadphones(
        @Query("apiKey") apiKey: String,
        @Query("format") format: String = "json",
        @Query("show") show: String = "sku,name,regularPrice,salePrice,onSale,image,thumbnailImage,shortDescription,customerReviewAverage,customerReviewCount,manufacturer",
        @Query("pageSize") pageSize: Int = 50,
        @Query("page") page: Int = 1
    ): Response<ProductResponse>

    // TVs
    @GET("products(categoryPath.id=abcat0101000)?")
    suspend fun getTVs(
        @Query("apiKey") apiKey: String,
        @Query("format") format: String = "json",
        @Query("show") show: String = "sku,name,regularPrice,salePrice,onSale,image,thumbnailImage,shortDescription,customerReviewAverage,customerReviewCount,manufacturer",
        @Query("pageSize") pageSize: Int = 50,
        @Query("page") page: Int = 1
    ): Response<ProductResponse>

    // Cameras
    @GET("products(categoryPath.id=abcat0401000)?")
    suspend fun getCameras(
        @Query("apiKey") apiKey: String,
        @Query("format") format: String = "json",
        @Query("show") show: String = "sku,name,regularPrice,salePrice,onSale,image,thumbnailImage,shortDescription,customerReviewAverage,customerReviewCount,manufacturer",
        @Query("pageSize") pageSize: Int = 50,
        @Query("page") page: Int = 1
    ): Response<ProductResponse>

    // Smart Watches & Wearables
    @GET("products(categoryPath.id=pcmcat332000050000)?")
    suspend fun getWearables(
        @Query("apiKey") apiKey: String,
        @Query("format") format: String = "json",
        @Query("show") show: String = "sku,name,regularPrice,salePrice,onSale,image,thumbnailImage,shortDescription,customerReviewAverage,customerReviewCount,manufacturer",
        @Query("pageSize") pageSize: Int = 50,
        @Query("page") page: Int = 1
    ): Response<ProductResponse>

    // Video Games & Consoles
    @GET("products(categoryPath.id=abcat0700000)?")
    suspend fun getGaming(
        @Query("apiKey") apiKey: String,
        @Query("format") format: String = "json",
        @Query("show") show: String = "sku,name,regularPrice,salePrice,onSale,image,thumbnailImage,shortDescription,customerReviewAverage,customerReviewCount,manufacturer",
        @Query("pageSize") pageSize: Int = 50,
        @Query("page") page: Int = 1
    ): Response<ProductResponse>

    // Desktops & All-in-Ones
    @GET("products(categoryPath.id=abcat0501000)?")
    suspend fun getDesktops(
        @Query("apiKey") apiKey: String,
        @Query("format") format: String = "json",
        @Query("show") show: String = "sku,name,regularPrice,salePrice,onSale,image,thumbnailImage,shortDescription,customerReviewAverage,customerReviewCount,manufacturer",
        @Query("pageSize") pageSize: Int = 50,
        @Query("page") page: Int = 1
    ): Response<ProductResponse>

    // Monitors
    @GET("products(categoryPath.id=abcat0509000)?")
    suspend fun getMonitors(
        @Query("apiKey") apiKey: String,
        @Query("format") format: String = "json",
        @Query("show") show: String = "sku,name,regularPrice,salePrice,onSale,image,thumbnailImage,shortDescription,customerReviewAverage,customerReviewCount,manufacturer",
        @Query("pageSize") pageSize: Int = 50,
        @Query("page") page: Int = 1
    ): Response<ProductResponse>

    // Speakers & Home Audio
    @GET("products(categoryPath.id=abcat0207000)?")
    suspend fun getSpeakers(
        @Query("apiKey") apiKey: String,
        @Query("format") format: String = "json",
        @Query("show") show: String = "sku,name,regularPrice,salePrice,onSale,image,thumbnailImage,shortDescription,customerReviewAverage,customerReviewCount,manufacturer",
        @Query("pageSize") pageSize: Int = 50,
        @Query("page") page: Int = 1
    ): Response<ProductResponse>

    // Genérico - Para buscar por categoría o parámetros
    @GET("products")
    suspend fun getProducts(
        @Query("apiKey") apiKey: String,
        @Query("format") format: String = "json",
        @Query("show") show: String = "sku,name,regularPrice,salePrice,onSale,image,thumbnailImage,shortDescription,customerReviewAverage,customerReviewCount,manufacturer",
        @Query("pageSize") pageSize: Int = 50,
        @Query("page") page: Int = 1
    ): Response<ProductResponse>

    // Productos en oferta
    @GET("products((categoryPath.id=abcat0502000)&onSale=true)?")
    suspend fun getProductsOnSale(
        @Query("apiKey") apiKey: String,
        @Query("format") format: String = "json",
        @Query("show") show: String = "sku,name,regularPrice,salePrice,onSale,image,thumbnailImage,shortDescription,customerReviewAverage,customerReviewCount,manufacturer",
        @Query("pageSize") pageSize: Int = 50
    ): Response<ProductResponse>
}