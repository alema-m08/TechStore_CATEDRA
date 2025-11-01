package com.example.catedra_dsm.home

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.catedra_dsm.R
import com.example.catedra_dsm.adapter.CategoryAdapter
import com.example.catedra_dsm.adapter.ProductAdapter
import com.example.catedra_dsm.catalog.CatalogActivity
import com.example.catedra_dsm.model.Category
import com.example.catedra_dsm.repository.ProductRepository
import com.google.android.material.bottomnavigation.BottomNavigationView
import kotlinx.coroutines.launch
import com.example.catedra_dsm.cart.CartActivity
import com.example.catedra_dsm.categories.CategoriesActivity
import com.example.catedra_dsm.profile.ProfileActivity
import com.example.catedra_dsm.search.SearchActivity

class HomeActivity : AppCompatActivity() {

    private lateinit var rvProducts: RecyclerView
    private lateinit var rvCategories: RecyclerView
    private lateinit var productAdapter: ProductAdapter
    private lateinit var categoryAdapter: CategoryAdapter
    private val repository = ProductRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        // ❌ ELIMINADO: setupToolbar() - Ya no hay íconos en el toolbar
        setupCategories()
        setupRecyclerView()
        setupClickListeners()
        setupBottomNavigation()
        loadProducts()
    }

    private fun setupCategories() {
        rvCategories = findViewById(R.id.rvCategories)

        // Solo 4 categorías principales en Home
        val mainCategories = listOf(
            Category("1", "Laptops", R.drawable.ic_laptop, "Laptops"),
            Category("2", "Smartphones", R.drawable.ic_smartphone, "Smartphones"),
            Category("3", "Audio", R.drawable.ic_headphones, "Audio"),
            Category("4", "Gaming", R.drawable.ic_gaming, "Gaming")
        )

        categoryAdapter = CategoryAdapter(mainCategories) { category ->
            val intent = Intent(this, CatalogActivity::class.java)
            intent.putExtra("CATEGORY", category.filter)
            startActivity(intent)
        }

        rvCategories.apply {
            layoutManager = GridLayoutManager(this@HomeActivity, 2)
            adapter = categoryAdapter
        }
    }

    private fun setupRecyclerView() {
        rvProducts = findViewById(R.id.rvProducts)

        productAdapter = ProductAdapter(
            products = emptyList(),
            onProductClick = { product ->
                // El adapter ya maneja la navegación
            },
            onAddToCart = { product ->
                Toast.makeText(this, "${product.name} añadido al carrito", Toast.LENGTH_SHORT).show()
            }
        )

        rvProducts.apply {
            layoutManager = GridLayoutManager(this@HomeActivity, 2)
            adapter = productAdapter
        }
    }

    private fun setupClickListeners() {
        // Barra de búsqueda - IR A SEARCHACTIVITY
        val layoutSearch = findViewById<LinearLayout>(R.id.layoutSearch)
        layoutSearch?.setOnClickListener {
            val intent = Intent(this, SearchActivity::class.java)
            startActivity(intent)
        }

        // Ver ofertas - MOSTRAR SOLO HEADPHONES PREMIUM
        val btnViewOffers = findViewById<Button>(R.id.btnViewOffers)
        btnViewOffers?.setOnClickListener {
            val intent = Intent(this, CatalogActivity::class.java)
            intent.putExtra("CATEGORY", "HeadphonesPremium")
            startActivity(intent)
        }

        // Ver más productos destacados
        val tvSeeMoreProducts = findViewById<TextView>(R.id.tvSeeMoreProducts)
        tvSeeMoreProducts?.setOnClickListener {
            val intent = Intent(this, CatalogActivity::class.java)
            startActivity(intent)
        }

        // Ver todas las categorías → Abrir CategoriesActivity
        val tvSeeAllCategories = findViewById<TextView>(R.id.tvSeeAllCategories)
        tvSeeAllCategories?.setOnClickListener {
            val intent = Intent(this, CategoriesActivity::class.java)
            startActivity(intent)
        }

        // Ver mi carrito
        val btnViewCart = findViewById<Button>(R.id.btnViewCart)
        btnViewCart?.setOnClickListener {
            val intent = Intent(this, CartActivity::class.java)
            startActivity(intent)
        }
    }

    private fun setupBottomNavigation() {
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNavigation)
        bottomNav.selectedItemId = R.id.nav_home

        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    true
                }
                R.id.nav_search -> {
                    val intent = Intent(this, SearchActivity::class.java)
                    startActivity(intent)
                    true
                }
                R.id.nav_cart -> {
                    val intent = Intent(this, CartActivity::class.java)
                    startActivity(intent)
                    true
                }
                R.id.nav_profile -> {
                    val intent = Intent(this, ProfileActivity::class.java)
                    startActivity(intent)
                    true
                }
                else -> false
            }
        }
    }

    private fun loadProducts() {
        lifecycleScope.launch {
            try {
                val result = repository.getProducts()

                result.onSuccess { products ->
                    productAdapter.updateProducts(products.take(6))
                    Toast.makeText(
                        this@HomeActivity,
                        "¡${products.size} productos cargados!",
                        Toast.LENGTH_SHORT
                    ).show()
                }.onFailure { error ->
                    Toast.makeText(
                        this@HomeActivity,
                        "Error: ${error.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    this@HomeActivity,
                    "Error de conexión: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
}