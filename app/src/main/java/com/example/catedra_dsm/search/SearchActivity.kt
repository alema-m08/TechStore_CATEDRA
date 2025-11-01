package com.example.catedra_dsm.search

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.catedra_dsm.R
import com.example.catedra_dsm.adapter.ProductAdapter
import com.example.catedra_dsm.model.Product
import com.example.catedra_dsm.repository.ProductRepository
import com.google.android.material.appbar.MaterialToolbar
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SearchActivity : AppCompatActivity() {

    private lateinit var etSearch: EditText
    private lateinit var rvSearchResults: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var tvResultCount: TextView
    private lateinit var productAdapter: ProductAdapter
    private val repository = ProductRepository()

    private var allProducts: List<Product> = emptyList()
    private var searchJob: Job? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_search)

        setupToolbar()
        setupViews()
        setupRecyclerView()
        setupSearch()

        // Cargar todos los productos al inicio
        loadAllProducts()
    }

    private fun setupToolbar() {
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)

        // Cambiar a flecha de regreso
        toolbar.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material)

        toolbar.setNavigationOnClickListener {
            finish()
        }
    }

    private fun setupViews() {
        etSearch = findViewById(R.id.etSearch)
        rvSearchResults = findViewById(R.id.rvSearchResults)
        progressBar = findViewById(R.id.progressBar)
        tvResultCount = findViewById(R.id.tvResultCount)
    }

    private fun setupRecyclerView() {
        productAdapter = ProductAdapter(
            products = emptyList(),
            onProductClick = { product ->
                // El adapter ya maneja la navegación a ProductDetailActivity
            },
            onAddToCart = { product ->
                // El adapter ya maneja esto
            }
        )

        rvSearchResults.apply {
            layoutManager = GridLayoutManager(this@SearchActivity, 2)
            adapter = productAdapter
        }
    }

    private fun setupSearch() {
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(s: Editable?) {
                searchJob?.cancel()
                searchJob = lifecycleScope.launch {
                    delay(300) // Debounce de 300ms
                    val query = s.toString().trim()
                    filterProducts(query)
                }
            }
        })
    }

    private fun loadAllProducts() {
        progressBar.visibility = View.VISIBLE
        tvResultCount.text = "Cargando productos..."

        lifecycleScope.launch {
            try {
                repository.getAllTechProducts().onSuccess { products ->
                    allProducts = products
                    showProducts(products)
                    tvResultCount.text = "Busca entre ${products.size} productos"
                    progressBar.visibility = View.GONE
                }.onFailure { error ->
                    progressBar.visibility = View.GONE
                    tvResultCount.text = "Error al cargar productos"
                    Toast.makeText(
                        this@SearchActivity,
                        "Error: ${error.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                progressBar.visibility = View.GONE
                tvResultCount.text = "Error al cargar productos"
                Toast.makeText(
                    this@SearchActivity,
                    "Error: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun filterProducts(query: String) {
        if (query.isEmpty()) {
            // Si no hay búsqueda, mostrar todos
            showProducts(allProducts)
            tvResultCount.text = "Busca entre ${allProducts.size} productos"
        } else {
            // Filtrar productos por nombre, marca o descripción
            val filtered = allProducts.filter { product ->
                product.name.contains(query, ignoreCase = true) ||
                        product.manufacturer?.contains(query, ignoreCase = true) == true ||
                        product.shortDescription?.contains(query, ignoreCase = true) == true
            }

            showProducts(filtered)

            if (filtered.isEmpty()) {
                tvResultCount.text = "No se encontraron resultados para \"$query\""
            } else {
                tvResultCount.text = "${filtered.size} resultados para \"$query\""
            }
        }
    }

    private fun showProducts(products: List<Product>) {
        productAdapter.updateProducts(products)
    }
}