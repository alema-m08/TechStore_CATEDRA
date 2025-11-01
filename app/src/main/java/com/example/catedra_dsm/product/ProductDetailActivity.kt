package com.example.catedra_dsm.product

import android.graphics.Paint
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.bumptech.glide.Glide
import com.example.catedra_dsm.R
import com.example.catedra_dsm.model.Product
import com.example.catedra_dsm.utils.CartManager
import com.google.android.material.appbar.CollapsingToolbarLayout

class ProductDetailActivity : AppCompatActivity() {

    private lateinit var product: Product

    private lateinit var ivProductImage: ImageView
    private lateinit var tvProductName: TextView
    private lateinit var tvManufacturer: TextView
    private lateinit var tvRating: TextView
    private lateinit var tvReviewCount: TextView
    private lateinit var tvSku: TextView
    private lateinit var tvOriginalPrice: TextView
    private lateinit var tvPrice: TextView
    private lateinit var tvSaleBadge: TextView
    private lateinit var tvDescription: TextView
    private lateinit var btnAddToCart: Button
    private lateinit var collapsingToolbar: CollapsingToolbarLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_product_detail)

        // Obtener producto del intent
        product = intent.getSerializableExtra("PRODUCT") as? Product ?: run {
            Toast.makeText(this, "Error al cargar el producto", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        setupToolbar()
        setupViews()
        displayProductDetails()
    }

    private fun setupToolbar() {
        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)

        // Cambiar a flecha de regreso
        toolbar.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material)

        toolbar.setNavigationOnClickListener {
            // Solo cerrar esta pantalla (vuelve a donde venía)
            finish()
        }

        collapsingToolbar = findViewById(R.id.collapsingToolbar)
        collapsingToolbar.title = ""
    }

    private fun setupViews() {
        ivProductImage = findViewById(R.id.ivProductImage)
        tvProductName = findViewById(R.id.tvProductName)
        tvManufacturer = findViewById(R.id.tvManufacturer)
        tvRating = findViewById(R.id.tvRating)
        tvReviewCount = findViewById(R.id.tvReviewCount)
        tvSku = findViewById(R.id.tvSku)
        tvOriginalPrice = findViewById(R.id.tvOriginalPrice)
        tvPrice = findViewById(R.id.tvPrice)
        tvSaleBadge = findViewById(R.id.tvSaleBadge)
        tvDescription = findViewById(R.id.tvDescription)
        btnAddToCart = findViewById(R.id.btnAddToCart)

        btnAddToCart.setOnClickListener {
            CartManager.addProduct(product)
            Toast.makeText(this, "Producto añadido al carrito", Toast.LENGTH_SHORT).show()
        }
    }

    private fun displayProductDetails() {
        // Nombre del producto
        tvProductName.text = product.name

        // Fabricante
        tvManufacturer.text = product.manufacturer ?: "Marca no especificada"

        // Rating
        val rating = product.customerReviewAverage
        if (rating != null) {
            tvRating.text = String.format("%.1f", rating)
        } else {
            tvRating.text = "N/A"
        }

        // Número de opiniones
        val reviewCount = product.customerReviewCount ?: 0
        tvReviewCount.text = "($reviewCount opiniones)"

        // SKU
        tvSku.text = "SKU: ${product.sku}"

        // Precios
        val currentPrice = product.getCurrentPrice()
        tvPrice.text = "$${String.format("%.2f", currentPrice)}"

        // Si está en oferta, mostrar precio original tachado
        val salePrice = product.salePrice  // Guardar en variable local
        if (product.onSale && salePrice != null) {
            tvOriginalPrice.visibility = View.VISIBLE
            tvOriginalPrice.text = "$${String.format("%.2f", product.regularPrice)}"
            tvOriginalPrice.paintFlags = tvOriginalPrice.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG

            tvSaleBadge.visibility = View.VISIBLE

            // Calcular porcentaje de descuento
            val discount = ((product.regularPrice - salePrice) / product.regularPrice * 100).toInt()
            tvSaleBadge.text = "¡$discount% OFF!"
        } else {
            tvOriginalPrice.visibility = View.GONE
            tvSaleBadge.visibility = View.GONE
        }

        // Descripción
        tvDescription.text = product.shortDescription ?: "Sin descripción disponible."

        // Imagen del producto
        val imageUrl = product.image ?: product.thumbnailImage
        if (imageUrl != null) {
            Glide.with(this)
                .load(imageUrl)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_gallery)
                .into(ivProductImage)
        } else {
            ivProductImage.setImageResource(android.R.drawable.ic_menu_gallery)
        }
    }
}