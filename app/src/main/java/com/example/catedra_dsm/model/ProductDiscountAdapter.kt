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

class ProductDiscountAdapter(
    private var products: List<Product>,
    private val onProductClick: (Product) -> Unit,
    private val onAddToCart: (Product) -> Unit,
    private val discountPercentage: Int = 50
) : RecyclerView.Adapter<ProductDiscountAdapter.ProductDiscountViewHolder>() {

    class ProductDiscountViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivProductImage: ImageView = view.findViewById(R.id.ivProductImage)
        val tvProductName: TextView = view.findViewById(R.id.tvProductName)
        val tvRating: TextView = view.findViewById(R.id.tvRating)
        val tvReviewCount: TextView = view.findViewById(R.id.tvReviewCount)
        val tvOriginalPrice: TextView = view.findViewById(R.id.tvOriginalPrice)
        val tvPrice: TextView = view.findViewById(R.id.tvPrice)
        val tvDiscountBadge: TextView = view.findViewById(R.id.tvDiscountBadge)
        val tvSavings: TextView = view.findViewById(R.id.tvSavings)
        val btnAddToCart: Button = view.findViewById(R.id.btnAddToCart)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductDiscountViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_product_discount, parent, false)
        return ProductDiscountViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProductDiscountViewHolder, position: Int) {
        val product = products[position]
        val originalPrice = product.getCurrentPrice()
        val discountedPrice = originalPrice * (1 - discountPercentage / 100.0)
        val savings = originalPrice - discountedPrice

        holder.tvProductName.text = product.name

        // Precio original (tachado)
        holder.tvOriginalPrice.text = "$${String.format("%.2f", originalPrice)}"
        holder.tvOriginalPrice.paintFlags = holder.tvOriginalPrice.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG

        // Precio con descuento
        holder.tvPrice.text = "$${String.format("%.2f", discountedPrice)}"

        // Badge de descuento
        holder.tvDiscountBadge.text = "-$discountPercentage%"

        // Ahorro
        holder.tvSavings.text = "Ahorras $${String.format("%.0f", savings)}"

        // Rating
        val rating = product.customerReviewAverage
        holder.tvRating.text = if (rating != null) {
            String.format("%.1f", rating)
        } else {
            "N/A"
        }

        holder.tvReviewCount.text = "(${product.customerReviewCount ?: 0})"

        // Cargar imagen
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
                "¡Oferta añadida al carrito!",
                Toast.LENGTH_SHORT
            ).show()
            onAddToCart(product)
        }
    }

    override fun getItemCount(): Int = products.size

    fun updateProducts(newProducts: List<Product>) {
        products = newProducts
        notifyDataSetChanged()
    }
}