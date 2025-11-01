package com.example.catedra_dsm.repository

import com.example.catedra_dsm.api.RetrofitClient
import com.example.catedra_dsm.model.Product
import com.example.catedra_dsm.model.ProductResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Response

class ProductRepository {

    private val apiService = RetrofitClient.apiService

    // Metodo para obtener productos de múltiples categorías
    suspend fun getAllTechProducts(): Result<List<Product>> {
        return withContext(Dispatchers.IO) {
            try {
                val allProducts = mutableListOf<Product>()

                // Cargar 10 páginas de cada categoría con pageSize=50
                // 11 categorías × 10 páginas × 50 productos =5,500 productos max
                for (page in 1..10) {
                    // Laptops
                    try {
                        val laptopsResponse = apiService.getLaptops(RetrofitClient.API_KEY, page = page)
                        addProductsFromResponse(laptopsResponse, allProducts)
                    } catch (e: Exception) { /* Continuar */ }

                    // Smartphones
                    try {
                        val smartphonesResponse = apiService.getSmartphones(RetrofitClient.API_KEY, page = page)
                        addProductsFromResponse(smartphonesResponse, allProducts)
                    } catch (e: Exception) { /* Continuar */ }

                    // Tablets
                    try {
                        val tabletsResponse = apiService.getTablets(RetrofitClient.API_KEY, page = page)
                        addProductsFromResponse(tabletsResponse, allProducts)
                    } catch (e: Exception) { /* Continuar */ }

                    // Headphones
                    try {
                        val headphonesResponse = apiService.getHeadphones(RetrofitClient.API_KEY, page = page)
                        addProductsFromResponse(headphonesResponse, allProducts)
                    } catch (e: Exception) { /* Continuar */ }

                    // TVs
                    try {
                        val tvsResponse = apiService.getTVs(RetrofitClient.API_KEY, page = page)
                        addProductsFromResponse(tvsResponse, allProducts)
                    } catch (e: Exception) { /* Continuar */ }

                    // Cameras
                    try {
                        val camerasResponse = apiService.getCameras(RetrofitClient.API_KEY, page = page)
                        addProductsFromResponse(camerasResponse, allProducts)
                    } catch (e: Exception) { /* Continuar */ }

                    // Wearables
                    try {
                        val wearablesResponse = apiService.getWearables(RetrofitClient.API_KEY, page = page)
                        addProductsFromResponse(wearablesResponse, allProducts)
                    } catch (e: Exception) { /* Continuar */ }

                    // Gaming
                    try {
                        val gamingResponse = apiService.getGaming(RetrofitClient.API_KEY, page = page)
                        addProductsFromResponse(gamingResponse, allProducts)
                    } catch (e: Exception) { /* Continuar */ }

                    // Desktops
                    try {
                        val desktopsResponse = apiService.getDesktops(RetrofitClient.API_KEY, page = page)
                        addProductsFromResponse(desktopsResponse, allProducts)
                    } catch (e: Exception) { /* Continuar */ }

                    // Monitors
                    try {
                        val monitorsResponse = apiService.getMonitors(RetrofitClient.API_KEY, page = page)
                        addProductsFromResponse(monitorsResponse, allProducts)
                    } catch (e: Exception) { /* Continuar */ }

                    // Speakers
                    try {
                        val speakersResponse = apiService.getSpeakers(RetrofitClient.API_KEY, page = page)
                        addProductsFromResponse(speakersResponse, allProducts)
                    } catch (e: Exception) { /* Continuar */ }
                }

                if (allProducts.isNotEmpty()) {
                    Result.success(allProducts.shuffled()) // Mezclar para variedad
                } else {
                    Result.failure(Exception("No se encontraron productos"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    // Metodo helper para agregar productos filtrados
    private fun addProductsFromResponse(response: Response<ProductResponse>, productList: MutableList<Product>) {
        if (response.isSuccessful && response.body()?.products != null) {
            val products = response.body()!!.products!!.filter {
                it.image != null && it.regularPrice > 50
            }
            productList.addAll(products)
        }
    }



    suspend fun getProducts(): Result<List<Product>> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.getLaptops(
                    apiKey = RetrofitClient.API_KEY
                )

                if (response.isSuccessful && response.body()?.products != null) {
                    val products = response.body()!!.products!!.filter {
                        it.image != null && it.regularPrice > 100
                    }
                    Result.success(products)
                } else {
                    Result.failure(Exception("Error al obtener productos"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun getLaptops(): Result<List<Product>> {
        return getCategory { page -> apiService.getLaptops(RetrofitClient.API_KEY, page = page) }
    }

    suspend fun getSmartphones(): Result<List<Product>> {
        return getCategory { page -> apiService.getSmartphones(RetrofitClient.API_KEY, page = page) }
    }

    suspend fun getTablets(): Result<List<Product>> {
        return getCategory { page -> apiService.getTablets(RetrofitClient.API_KEY, page = page) }
    }

    suspend fun getHeadphones(): Result<List<Product>> {
        return getCategory { page -> apiService.getHeadphones(RetrofitClient.API_KEY, page = page) }
    }

    suspend fun getTVs(): Result<List<Product>> {
        return getCategory { page -> apiService.getTVs(RetrofitClient.API_KEY, page = page) }
    }

    suspend fun getCameras(): Result<List<Product>> {
        return getCategory { page -> apiService.getCameras(RetrofitClient.API_KEY, page = page) }
    }

    suspend fun getWearables(): Result<List<Product>> {
        return getCategory { page -> apiService.getWearables(RetrofitClient.API_KEY, page = page) }
    }

    suspend fun getGaming(): Result<List<Product>> {
        return getCategory { page -> apiService.getGaming(RetrofitClient.API_KEY, page = page) }
    }



    // Metodo helper para evitar código repetido
    private suspend fun getCategory(call: suspend (Int) -> Response<ProductResponse>): Result<List<Product>> {
        return withContext(Dispatchers.IO) {
            try {
                val response = call(1)

                if (response.isSuccessful && response.body()?.products != null) {
                    val products = response.body()!!.products!!.filter {
                        it.image != null && it.regularPrice > 50
                    }
                    Result.success(products)
                } else {
                    Result.failure(Exception("Error"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun getProductsOnSale(): Result<List<Product>> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.getProductsOnSale(
                    apiKey = RetrofitClient.API_KEY
                )

                if (response.isSuccessful && response.body()?.products != null) {
                    val products = response.body()!!.products!!.filter {
                        it.image != null && it.regularPrice > 100
                    }
                    Result.success(products)
                } else {
                    Result.failure(Exception("Error al obtener ofertas"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
}