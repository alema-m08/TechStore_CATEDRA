package com.example.catedra_dsm.categories

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.catedra_dsm.R
import com.example.catedra_dsm.adapter.CategoryAdapter
import com.example.catedra_dsm.catalog.CatalogActivity
import com.example.catedra_dsm.model.Category
import com.google.android.material.appbar.MaterialToolbar

class CategoriesActivity : AppCompatActivity() {

    private lateinit var rvCategories: RecyclerView
    private lateinit var categoryAdapter: CategoryAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_categories)

        setupToolbar()
        setupCategories()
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

    private fun setupCategories() {
        rvCategories = findViewById(R.id.rvCategories)

        // Todas las 8 categorías
        val allCategories = listOf(
            Category("1", "Laptops", R.drawable.ic_laptop, "Laptops"),
            Category("2", "Smartphones", R.drawable.ic_smartphone, "Smartphones"),
            Category("3", "Audio", R.drawable.ic_headphones, "Audio"),
            Category("4", "Gaming", R.drawable.ic_gaming, "Gaming"),
            Category("5", "Tablets", R.drawable.ic_tablet, "Tablets"),
            Category("6", "TVs", R.drawable.ic_tv, "TVs"),
            Category("7", "Cámaras", R.drawable.ic_camera, "Cameras"),
            Category("8", "Smartwatches", R.drawable.ic_watch, "Wearables")
        )

        categoryAdapter = CategoryAdapter(allCategories) { category ->
            val intent = Intent(this, CatalogActivity::class.java)
            intent.putExtra("CATEGORY", category.filter)
            startActivity(intent)
        }

        rvCategories.apply {
            layoutManager = GridLayoutManager(this@CategoriesActivity, 2)
            adapter = categoryAdapter
        }
    }
}