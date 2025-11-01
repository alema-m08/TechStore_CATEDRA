package com.example.catedra_dsm.profile

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.catedra_dsm.R
import com.example.catedra_dsm.adapter.OrderAdapter
import com.example.catedra_dsm.home.HomeActivity
import com.example.catedra_dsm.model.Order
import com.google.android.material.appbar.MaterialToolbar
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class OrdersActivity : AppCompatActivity() {

    private lateinit var rvOrders: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var layoutEmptyState: LinearLayout
    private lateinit var btnStartShopping: Button
    private lateinit var orderAdapter: OrderAdapter

    private val auth = FirebaseAuth.getInstance()
    private val database = FirebaseDatabase.getInstance()
    private val orders = mutableListOf<Order>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_orders)

        setupToolbar()
        setupViews()
        loadOrders()
    }

    private fun setupToolbar() {
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)

        // Configurar flecha de regreso
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)
        toolbar.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material)

        toolbar.setNavigationOnClickListener {
            finish()  // Solo cierra la actividad actual
        }
    }

    private fun setupViews() {
        rvOrders = findViewById(R.id.rvOrders)
        progressBar = findViewById(R.id.progressBar)
        layoutEmptyState = findViewById(R.id.layoutEmptyState)
        btnStartShopping = findViewById(R.id.btnStartShopping)

        rvOrders.layoutManager = LinearLayoutManager(this)
        orderAdapter = OrderAdapter(orders) { order ->
            openOrderDetail(order)
        }
        rvOrders.adapter = orderAdapter

        btnStartShopping.setOnClickListener {
            val intent = Intent(this, HomeActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
            startActivity(intent)
            finish()
        }
    }

    private fun loadOrders() {
        val currentUser = auth.currentUser

        if (currentUser == null) {
            showEmptyState()
            Toast.makeText(this, "Inicia sesión para ver tus órdenes", Toast.LENGTH_SHORT).show()
            return
        }

        progressBar.visibility = View.VISIBLE
        layoutEmptyState.visibility = View.GONE
        rvOrders.visibility = View.GONE

        val userId = currentUser.uid

        // Cargar las órdenes del usuario
        database.reference.child("users").child(userId).child("orders")
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val orderIds = mutableListOf<String>()

                    for (orderSnapshot in snapshot.children) {
                        orderSnapshot.key?.let { orderIds.add(it) }
                    }

                    if (orderIds.isEmpty()) {
                        progressBar.visibility = View.GONE
                        showEmptyState()
                        return
                    }

                    // Cargar detalles de cada orden
                    loadOrderDetails(orderIds)
                }

                override fun onCancelled(error: DatabaseError) {
                    progressBar.visibility = View.GONE
                    Toast.makeText(
                        this@OrdersActivity,
                        "Error al cargar órdenes: ${error.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }

    private fun loadOrderDetails(orderIds: List<String>) {
        orders.clear()
        var loadedCount = 0

        for (orderId in orderIds) {
            database.reference.child("orders").child(orderId)
                .addListenerForSingleValueEvent(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        val order = snapshot.getValue(Order::class.java)
                        if (order != null) {
                            orders.add(order)
                        }

                        loadedCount++

                        // Cuando todas las órdenes estén cargadas
                        if (loadedCount == orderIds.size) {
                            progressBar.visibility = View.GONE

                            if (orders.isEmpty()) {
                                showEmptyState()
                            } else {
                                // Ordenar por fecha (más reciente primero)
                                orders.sortByDescending { it.orderDate }
                                orderAdapter.updateOrders(orders)
                                rvOrders.visibility = View.VISIBLE
                                layoutEmptyState.visibility = View.GONE
                            }
                        }
                    }

                    override fun onCancelled(error: DatabaseError) {
                        loadedCount++

                        if (loadedCount == orderIds.size) {
                            progressBar.visibility = View.GONE

                            if (orders.isEmpty()) {
                                showEmptyState()
                            } else {
                                orders.sortByDescending { it.orderDate }
                                orderAdapter.updateOrders(orders)
                                rvOrders.visibility = View.VISIBLE
                            }
                        }
                    }
                })
        }
    }

    private fun showEmptyState() {
        layoutEmptyState.visibility = View.VISIBLE
        rvOrders.visibility = View.GONE
    }

    private fun openOrderDetail(order: Order) {
        val intent = Intent(this, OrderDetailActivity::class.java)
        intent.putExtra("ORDER_ID", order.orderId)
        startActivity(intent)
    }
}