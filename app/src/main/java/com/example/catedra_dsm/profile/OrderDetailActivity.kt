package com.example.catedra_dsm.profile

import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.catedra_dsm.R
import com.example.catedra_dsm.adapter.OrderItemAdapter
import com.example.catedra_dsm.model.Order
import com.google.android.material.appbar.MaterialToolbar
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import java.text.SimpleDateFormat
import java.util.*

class OrderDetailActivity : AppCompatActivity() {

    private lateinit var tvOrderId: TextView
    private lateinit var tvOrderDate: TextView
    private lateinit var tvOrderStatus: TextView
    private lateinit var tvShippingName: TextView
    private lateinit var tvShippingAddress: TextView
    private lateinit var tvShippingCity: TextView
    private lateinit var tvShippingPhone: TextView
    private lateinit var tvPaymentMethod: TextView
    private lateinit var tvPaymentCard: TextView
    private lateinit var tvCardHolder: TextView
    private lateinit var tvSubtotal: TextView
    private lateinit var tvTax: TextView
    private lateinit var tvTotal: TextView
    private lateinit var rvOrderItems: RecyclerView
    private lateinit var progressBar: ProgressBar

    // Progress indicators
    private lateinit var tvProgressPending: TextView
    private lateinit var tvProgressProcessing: TextView
    private lateinit var tvProgressShipped: TextView
    private lateinit var tvProgressDelivered: TextView

    private lateinit var orderItemAdapter: OrderItemAdapter
    private val database = FirebaseDatabase.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_order_detail)

        setupToolbar()
        setupViews()

        val orderId = intent.getStringExtra("ORDER_ID")
        if (orderId != null) {
            loadOrderDetails(orderId)
        } else {
            Toast.makeText(this, "Error al cargar la orden", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun setupToolbar() {
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)
        toolbar.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material)

        toolbar.setNavigationOnClickListener {
            finish()
        }
    }

    private fun setupViews() {
        tvOrderId = findViewById(R.id.tvOrderId)
        tvOrderDate = findViewById(R.id.tvOrderDate)
        tvOrderStatus = findViewById(R.id.tvOrderStatus)
        tvShippingName = findViewById(R.id.tvShippingName)
        tvShippingAddress = findViewById(R.id.tvShippingAddress)
        tvShippingCity = findViewById(R.id.tvShippingCity)
        tvShippingPhone = findViewById(R.id.tvShippingPhone)
        tvPaymentMethod = findViewById(R.id.tvPaymentMethod)
        tvPaymentCard = findViewById(R.id.tvPaymentCard)
        tvCardHolder = findViewById(R.id.tvCardHolder)
        tvSubtotal = findViewById(R.id.tvSubtotal)
        tvTax = findViewById(R.id.tvTax)
        tvTotal = findViewById(R.id.tvTotal)
        rvOrderItems = findViewById(R.id.rvOrderItems)
        progressBar = findViewById(R.id.progressBar)

        // Progress indicators
        tvProgressPending = findViewById(R.id.tvProgressPending)
        tvProgressProcessing = findViewById(R.id.tvProgressProcessing)
        tvProgressShipped = findViewById(R.id.tvProgressShipped)
        tvProgressDelivered = findViewById(R.id.tvProgressDelivered)

        // Setup RecyclerView
        rvOrderItems.layoutManager = LinearLayoutManager(this)
        orderItemAdapter = OrderItemAdapter(emptyList())
        rvOrderItems.adapter = orderItemAdapter
    }

    private fun loadOrderDetails(orderId: String) {
        progressBar.visibility = View.VISIBLE

        database.reference.child("orders").child(orderId)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    progressBar.visibility = View.GONE

                    val order = snapshot.getValue(Order::class.java)
                    if (order != null) {
                        displayOrderDetails(order)
                    } else {
                        Toast.makeText(
                            this@OrderDetailActivity,
                            "No se encontró la orden",
                            Toast.LENGTH_SHORT
                        ).show()
                        finish()
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    progressBar.visibility = View.GONE
                    Toast.makeText(
                        this@OrderDetailActivity,
                        "Error: ${error.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                    finish()
                }
            })
    }

    private fun displayOrderDetails(order: Order) {
        // Order Header
        tvOrderId.text = "Orden #${order.orderId.take(8).uppercase()}"
        tvOrderDate.text = formatDate(order.orderDate)
        setupOrderStatus(order.status)

        // Items
        orderItemAdapter.updateItems(order.items)

        // Shipping Info
        tvShippingName.text = order.shippingInfo.fullName
        tvShippingAddress.text = order.shippingInfo.address
        tvShippingCity.text = order.shippingInfo.city
        tvShippingPhone.text = "📞 ${order.shippingInfo.phone}"

        // Payment Info
        tvPaymentMethod.text = when (order.paymentInfo.paymentMethod) {
            "credit_card" -> "💳 Tarjeta de Crédito"
            "debit_card" -> "💳 Tarjeta de Débito"
            else -> "💳 Tarjeta"
        }
        tvPaymentCard.text = "•••• ${order.paymentInfo.cardLastFourDigits}"
        tvCardHolder.text = order.paymentInfo.cardHolderName

        // Order Summary
        tvSubtotal.text = "$${String.format("%.2f", order.subtotal)}"
        tvTax.text = "$${String.format("%.2f", order.tax)}"
        tvTotal.text = "$${String.format("%.2f", order.total)}"

        // Update progress indicator
        updateProgressIndicator(order.status)
    }

    private fun formatDate(timestamp: Long): String {
        val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("es", "ES"))
        return sdf.format(Date(timestamp))
    }

    private fun setupOrderStatus(status: String) {
        when (status.lowercase()) {
            "pending" -> {
                tvOrderStatus.text = "Pendiente"
                tvOrderStatus.setBackgroundResource(R.drawable.bg_status_pending)
            }
            "processing" -> {
                tvOrderStatus.text = "Procesando"
                tvOrderStatus.setBackgroundResource(R.drawable.bg_status_processing)
            }
            "shipped" -> {
                tvOrderStatus.text = "Enviado"
                tvOrderStatus.setBackgroundResource(R.drawable.bg_status_shipped)
            }
            "delivered" -> {
                tvOrderStatus.text = "Entregado"
                tvOrderStatus.setBackgroundResource(R.drawable.bg_status_delivered)
            }
            "cancelled" -> {
                tvOrderStatus.text = "Cancelado"
                tvOrderStatus.setBackgroundResource(R.drawable.bg_status_cancelled)
            }
            else -> {
                tvOrderStatus.text = "Desconocido"
                tvOrderStatus.setBackgroundResource(R.drawable.bg_status_pending)
            }
        }
    }

    private fun updateProgressIndicator(status: String) {
        // Reset all to default color
        val defaultColor = ContextCompat.getColor(this, R.color.text_secondary)
        val activeColor = ContextCompat.getColor(this, R.color.primary_blue)

        tvProgressPending.setTextColor(defaultColor)
        tvProgressProcessing.setTextColor(defaultColor)
        tvProgressShipped.setTextColor(defaultColor)
        tvProgressDelivered.setTextColor(defaultColor)

        // Highlight based on status
        when (status.lowercase()) {
            "pending" -> {
                tvProgressPending.setTextColor(activeColor)
            }
            "processing" -> {
                tvProgressPending.setTextColor(activeColor)
                tvProgressProcessing.setTextColor(activeColor)
            }
            "shipped" -> {
                tvProgressPending.setTextColor(activeColor)
                tvProgressProcessing.setTextColor(activeColor)
                tvProgressShipped.setTextColor(activeColor)
            }
            "delivered" -> {
                tvProgressPending.setTextColor(activeColor)
                tvProgressProcessing.setTextColor(activeColor)
                tvProgressShipped.setTextColor(activeColor)
                tvProgressDelivered.setTextColor(activeColor)
            }
            "cancelled" -> {
                val cancelledColor = ContextCompat.getColor(this, R.color.error_red)
                tvProgressPending.setTextColor(cancelledColor)
            }
        }
    }
}