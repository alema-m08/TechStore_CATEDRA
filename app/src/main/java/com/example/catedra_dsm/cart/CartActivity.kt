package com.example.catedra_dsm.cart

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.catedra_dsm.R
import com.example.catedra_dsm.adapter.CartAdapter
import com.example.catedra_dsm.auth.LoginActivity
import com.example.catedra_dsm.checkout.CheckoutActivity
import com.example.catedra_dsm.utils.CartManager
import com.google.android.material.appbar.MaterialToolbar
import com.google.firebase.auth.FirebaseAuth

class CartActivity : AppCompatActivity() {

    private lateinit var rvCartItems: RecyclerView
    private lateinit var cartAdapter: CartAdapter
    private lateinit var layoutEmptyCart: LinearLayout
    private lateinit var layoutCartContent: LinearLayout
    private lateinit var tvSubtotal: TextView
    private lateinit var tvTax: TextView
    private lateinit var tvTotal: TextView
    private lateinit var btnCheckout: Button

    private val auth = FirebaseAuth.getInstance() // ✅ AGREGADO

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cart)

        setupToolbar()
        setupViews()
        setupRecyclerView()
        updateUI()
    }

    private fun setupToolbar() {
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)

        toolbar.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material)

        toolbar.setNavigationOnClickListener {
            val intent = Intent(this, com.example.catedra_dsm.home.HomeActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
            finish()
        }
    }

    private fun setupViews() {
        rvCartItems = findViewById(R.id.rvCartItems)
        layoutEmptyCart = findViewById(R.id.layoutEmptyCart)
        layoutCartContent = findViewById(R.id.layoutCartContent)
        tvSubtotal = findViewById(R.id.tvSubtotal)
        tvTax = findViewById(R.id.tvTax)
        tvTotal = findViewById(R.id.tvTotal)
        btnCheckout = findViewById(R.id.btnCheckout)

        findViewById<Button>(R.id.btnStartShopping).setOnClickListener {
            finish()
        }

        // ✅ ACTUALIZADO: Verificar login antes de ir al checkout
        btnCheckout.setOnClickListener {
            checkLoginAndProceedToCheckout()
        }
    }

    // ✅ NUEVA FUNCIÓN: Verificar si el usuario está logueado
    private fun checkLoginAndProceedToCheckout() {
        val currentUser = auth.currentUser

        if (currentUser == null) {
            // Usuario no logueado - Mostrar diálogo
            AlertDialog.Builder(this)
                .setTitle("Iniciar Sesión Requerido")
                .setMessage("Debes iniciar sesión para realizar una compra.\n\n¿Deseas ir a iniciar sesión ahora?")
                .setPositiveButton("Iniciar Sesión") { _, _ ->
                    val intent = Intent(this, LoginActivity::class.java)
                    startActivity(intent)
                }
                .setNegativeButton("Cancelar", null)
                .show()
        } else {
            // Usuario logueado - Proceder al checkout
            val intent = Intent(this, CheckoutActivity::class.java)
            startActivity(intent)
        }
    }

    private fun setupRecyclerView() {
        cartAdapter = CartAdapter(
            cartItems = CartManager.getCartItems(),
            onQuantityChanged = { cartItem, newQuantity ->
                CartManager.updateQuantity(cartItem.product, newQuantity)
                updateUI()
            },
            onRemoveItem = { cartItem ->
                CartManager.removeProduct(cartItem.product)
                updateUI()
            }
        )

        rvCartItems.apply {
            layoutManager = LinearLayoutManager(this@CartActivity)
            adapter = cartAdapter
        }
    }

    private fun updateUI() {
        val cartItems = CartManager.getCartItems()

        if (cartItems.isEmpty()) {
            layoutEmptyCart.visibility = View.VISIBLE
            layoutCartContent.visibility = View.GONE
        } else {
            layoutEmptyCart.visibility = View.GONE
            layoutCartContent.visibility = View.VISIBLE

            cartAdapter.updateItems(cartItems)

            val subtotal = CartManager.getSubtotal()
            val tax = CartManager.getTax()
            val total = CartManager.getTotal()

            tvSubtotal.text = "$${String.format("%.2f", subtotal)}"
            tvTax.text = "$${String.format("%.2f", tax)}"
            tvTotal.text = "$${String.format("%.2f", total)}"
        }
    }

    override fun onResume() {
        super.onResume()
        updateUI()
    }
}