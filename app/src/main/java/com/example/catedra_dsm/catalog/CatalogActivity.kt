package com.example.catedra_dsm.catalog

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.catedra_dsm.R
import com.example.catedra_dsm.adapter.ProductAdapter
import com.example.catedra_dsm.adapter.ProductDiscountAdapter
import com.example.catedra_dsm.repository.ProductRepository
import com.example.catedra_dsm.utils.CartManager
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.bottomnavigation.BottomNavigationView
import kotlinx.coroutines.launch

class CatalogActivity : AppCompatActivity() {

    private lateinit var rvProducts: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var tvProductCount: TextView
    private lateinit var tvToolbarTitle: TextView
    private val repository = ProductRepository()

    private var categoryFilter: String? = null
    private var isDiscountView = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_catalog)

        categoryFilter = intent.getStringExtra("CATEGORY")
        isDiscountView = categoryFilter == "HeadphonesPremium"

        setupToolbar()
        setupRecyclerView()
        setupClickListeners()
        setupBottomNavigation()
        loadProducts()
    }

    private fun setupToolbar() {
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        tvToolbarTitle = findViewById(R.id.tvToolbarTitle)

        tvToolbarTitle.text = when (categoryFilter) {
            "Laptops" -> "Laptops"
            "Smartphones" -> "Smartphones"
            "Audio" -> "Audio y Audífonos"
            "Gaming" -> "Gaming"
            "Tablets" -> "Tablets"
            "TVs" -> "Televisores"
            "Cameras" -> "Cámaras"
            "Wearables" -> "Smartwatches y Wearables"
            "HeadphonesPremium" -> "🔥 Audífonos Premium - 50% OFF"
            else -> "Todos los Productos"
        }

        // Cambiar a flecha de regreso
        toolbar.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material)

        toolbar.setNavigationOnClickListener {
            // Regresar al Home
            val intent = Intent(this, com.example.catedra_dsm.home.HomeActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
            finish()
        }

        findViewById<ImageView>(R.id.ivCart).setOnClickListener {
            val intent = Intent(this, com.example.catedra_dsm.cart.CartActivity::class.java)
            startActivity(intent)
        }
    }

    private fun setupRecyclerView() {
        rvProducts = findViewById(R.id.rvCatalogProducts)
        progressBar = findViewById(R.id.progressBar)
        tvProductCount = findViewById(R.id.tvProductCount)

        rvProducts.layoutManager = GridLayoutManager(this, 2)
    }

    private fun setupClickListeners() {
        findViewById<View>(R.id.layoutSearch).setOnClickListener {
            val intent = Intent(this, com.example.catedra_dsm.search.SearchActivity::class.java)
            startActivity(intent)
        }
    }

    private fun setupBottomNavigation() {
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNavigation)
        bottomNav.selectedItemId = R.id.nav_search

        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    finish()
                    true
                }
                R.id.nav_search -> {
                    true
                }
                R.id.nav_cart -> {
                    val intent = Intent(this, com.example.catedra_dsm.cart.CartActivity::class.java)
                    startActivity(intent)
                    true
                }
                R.id.nav_profile -> {
                    // CAMBIO AQUÍ: Ir a ProfileActivity en lugar de mostrar toast
                    val intent = Intent(this, com.example.catedra_dsm.profile.ProfileActivity::class.java)
                    startActivity(intent)
                    true
                }
                else -> false
            }
        }
    }

    private fun loadProducts() {
        progressBar.visibility = View.VISIBLE
        tvProductCount.text = "Cargando productos..."

        lifecycleScope.launch {
            try {
                when (categoryFilter) {
                    "Laptops" -> {
                        repository.getLaptops().onSuccess { products ->
                            showProducts(products, "laptops")
                        }.onFailure { error ->
                            showError(error)
                        }
                    }
                    "Smartphones" -> {
                        repository.getSmartphones().onSuccess { products ->
                            showProducts(products, "smartphones")
                        }.onFailure { error ->
                            showError(error)
                        }
                    }
                    "Audio" -> {
                        repository.getHeadphones().onSuccess { products ->
                            showProducts(products, "audífonos")
                        }.onFailure { error ->
                            showError(error)
                        }
                    }
                    "Gaming" -> {
                        repository.getGaming().onSuccess { products ->
                            showProducts(products, "productos gaming")
                        }.onFailure { error ->
                            showError(error)
                        }
                    }
                    "Tablets" -> {
                        repository.getTablets().onSuccess { products ->
                            showProducts(products, "tablets")
                        }.onFailure { error ->
                            showError(error)
                        }
                    }
                    "TVs" -> {
                        repository.getTVs().onSuccess { products ->
                            showProducts(products, "televisores")
                        }.onFailure { error ->
                            showError(error)
                        }
                    }
                    "Cameras" -> {
                        repository.getCameras().onSuccess { products ->
                            showProducts(products, "cámaras")
                        }.onFailure { error ->
                            showError(error)
                        }
                    }
                    "Wearables" -> {
                        repository.getWearables().onSuccess { products ->
                            showProducts(products, "smartwatches")
                        }.onFailure { error ->
                            showError(error)
                        }
                    }
                    "HeadphonesPremium" -> {
                        repository.getHeadphones().onSuccess { allHeadphones ->
                            val premiumHeadphones = allHeadphones.filter { it.getCurrentPrice() >= 100.0 }
                            showProductsWithDiscount(premiumHeadphones)
                        }.onFailure { error ->
                            showError(error)
                        }
                    }
                    else -> {
                        repository.getAllTechProducts().onSuccess { products ->
                            showProducts(products, "productos")
                        }.onFailure { error ->
                            showError(error)
                        }
                    }
                }
            } catch (e: Exception) {
                showError(e)
            }
        }
    }

    private fun showProducts(products: List<com.example.catedra_dsm.model.Product>, categoryName: String) {
        progressBar.visibility = View.GONE

        if (products.isNotEmpty()) {
            val productAdapter = ProductAdapter(
                products = products,
                onProductClick = { product ->
                    Toast.makeText(this, product.name, Toast.LENGTH_SHORT).show()
                },
                onAddToCart = { product ->
                    Toast.makeText(this, "Añadido al carrito", Toast.LENGTH_SHORT).show()
                }
            )

            rvProducts.adapter = productAdapter
            tvProductCount.text = "${products.size} $categoryName encontrados"
            Toast.makeText(this, "¡${products.size} productos cargados!", Toast.LENGTH_SHORT).show()
        } else {
            tvProductCount.text = "No se encontraron $categoryName"
            Toast.makeText(this, "No hay productos en esta categoría", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showProductsWithDiscount(products: List<com.example.catedra_dsm.model.Product>) {
        progressBar.visibility = View.GONE

        if (products.isNotEmpty()) {
            val discountAdapter = ProductDiscountAdapter(
                products = products,
                onProductClick = { product ->
                    Toast.makeText(this, product.name, Toast.LENGTH_SHORT).show()
                },
                onAddToCart = { product ->
                    Toast.makeText(this, "¡Oferta añadida!", Toast.LENGTH_SHORT).show()
                },
                discountPercentage = 50
            )

            rvProducts.adapter = discountAdapter
            tvProductCount.text = "🔥 ${products.size} audífonos premium con 50% OFF"
            Toast.makeText(this, "¡${products.size} ofertas increíbles!", Toast.LENGTH_SHORT).show()
        } else {
            tvProductCount.text = "No se encontraron audífonos premium"
            Toast.makeText(this, "No hay productos en oferta", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showError(error: Throwable) {
        progressBar.visibility = View.GONE
        tvProductCount.text = "Error al cargar productos"
        Toast.makeText(this, "Error: ${error.message}", Toast.LENGTH_LONG).show()
    }
}