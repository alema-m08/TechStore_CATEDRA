package com.example.catedra_dsm.adapter

import android.content.Intent
import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.catedra_dsm.R
import com.example.catedra_dsm.model.Product
import com.example.catedra_dsm.product.ProductDetailActivity
import com.example.catedra_dsm.utils.CartManager

class ProductAdapter(
    private var products: List<Product>,
    private val onProductClick: (Product) -> Unit,
    private val onAddToCart: (Product) -> Unit,
    private val discountPercentage: Int = 0  // Nuevo parámetro para descuento
) : RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {

    class ProductViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivProductImage: ImageView = view.findViewById(R.id.ivProductImage)
        val tvProductName: TextView = view.findViewById(R.id.tvProductName)
        val tvRating: TextView = view.findViewById(R.id.tvRating)
        val tvReviewCount: TextView = view.findViewById(R.id.tvReviewCount)
        val tvPrice: TextView = view.findViewById(R.id.tvPrice)
        val tvOriginalPrice: TextView? = try { view.findViewById(R.id.tvOriginalPrice) } catch (e: Exception) { null }
        val tvDiscountBadge: TextView? = try { view.findViewById(R.id.tvDiscountBadge) } catch (e: Exception) { null }
        val btnAddToCart: Button = view.findViewById(R.id.btnAddToCart)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_product, parent, false)
        return ProductViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        val product = products[position]
        val currentPrice = product.getCurrentPrice()

        holder.tvProductName.text = product.name

        // Aplicar descuento si existe
        if (discountPercentage > 0) {
            val discountedPrice = currentPrice * (1 - discountPercentage / 100.0)

            // Precio con descuento (grande)
            holder.tvPrice.text = "$${String.format("%.2f", discountedPrice)}"

            // Precio original (tachado) si existe el TextView
            holder.tvOriginalPrice?.let {
                it.visibility = View.VISIBLE
                it.text = "$${String.format("%.2f", currentPrice)}"
                it.paintFlags = it.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            }

            // Badge de descuento si existe
            holder.tvDiscountBadge?.let {
                it.visibility = View.VISIBLE
                it.text = "-$discountPercentage%"
            }
        } else {
            // Sin descuento adicional
            holder.tvPrice.text = "$${String.format("%.2f", currentPrice)}"
            holder.tvOriginalPrice?.visibility = View.GONE
            holder.tvDiscountBadge?.visibility = View.GONE
        }

        val rating = product.customerReviewAverage
        holder.tvRating.text = if (rating != null) {
            String.format("%.1f", rating)
        } else {
            "N/A"
        }

        holder.tvReviewCount.text = "(${product.customerReviewCount ?: 0})"

        // Cargar imagen con Glide
        val imageUrl = product.image ?: product.thumbnailImage
        if (imageUrl != null) {
            Glide.with(holder.itemView.context)
                .load(imageUrl)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_gallery)
                .into(holder.ivProductImage)
        } else {
            holder.ivProductImage.setImageResource(android.R.drawable.ic_menu_gallery)
        }

        // Click en el producto completo -> Abrir detalle
        holder.itemView.setOnClickListener {
            val intent = Intent(holder.itemView.context, ProductDetailActivity::class.java)
            intent.putExtra("PRODUCT", product)
            holder.itemView.context.startActivity(intent)
            onProductClick(product)
        }

        // Click en añadir al carrito
        holder.btnAddToCart.setOnClickListener {
            CartManager.addProduct(product)
            Toast.makeText(
                holder.itemView.context,
                "Añadido al carrito",
                Toast.LENGTH_SHORT
            ).show()
            onAddToCart(product)
        }
    }

    override fun getItemCount(): Int = products.size

    fun updateProducts(newProducts: List<Product>, newDiscount: Int = 0) {
        products = newProducts
        notifyDataSetChanged()
    }
}