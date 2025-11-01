package com.example.catedra_dsm.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.catedra_dsm.R
import com.example.catedra_dsm.model.Order
import java.text.SimpleDateFormat
import java.util.*

class OrderAdapter(
    private var orders: List<Order>,
    private val onOrderClick: (Order) -> Unit
) : RecyclerView.Adapter<OrderAdapter.OrderViewHolder>() {

    inner class OrderViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvOrderId: TextView = itemView.findViewById(R.id.tvOrderId)
        val tvOrderDate: TextView = itemView.findViewById(R.id.tvOrderDate)
        val tvOrderStatus: TextView = itemView.findViewById(R.id.tvOrderStatus)
        val tvOrderItems: TextView = itemView.findViewById(R.id.tvOrderItems)
        val tvOrderTotal: TextView = itemView.findViewById(R.id.tvOrderTotal)
        val btnViewDetails: Button = itemView.findViewById(R.id.btnViewDetails)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_order, parent, false)
        return OrderViewHolder(view)
    }

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        val order = orders[position]

        // Order ID (primeros 8 caracteres en mayúsculas)
        holder.tvOrderId.text = "Orden #${order.orderId.take(8).uppercase()}"

        // Fecha formateada
        holder.tvOrderDate.text = formatDate(order.orderDate)

        // Estado con color
        setupOrderStatus(holder.tvOrderStatus, order.status)

        // Cantidad de items
        val itemCount = order.items.size
        holder.tvOrderItems.text = if (itemCount == 1) {
            "1 artículo"
        } else {
            "$itemCount artículos"
        }

        // Total
        holder.tvOrderTotal.text = "$${String.format("%.2f", order.total)}"

        // Click en ver detalles
        holder.btnViewDetails.setOnClickListener {
            onOrderClick(order)
        }

        // Click en toda la tarjeta
        holder.itemView.setOnClickListener {
            onOrderClick(order)
        }
    }

    override fun getItemCount(): Int = orders.size

    private fun formatDate(timestamp: Long): String {
        val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("es", "ES"))
        return sdf.format(Date(timestamp))
    }

    private fun setupOrderStatus(textView: TextView, status: String) {
        when (status.lowercase()) {
            "pending" -> {
                textView.text = "Pendiente"
                textView.setBackgroundResource(R.drawable.bg_status_pending)
            }
            "processing" -> {
                textView.text = "Procesando"
                textView.setBackgroundResource(R.drawable.bg_status_processing)
            }
            "shipped" -> {
                textView.text = "Enviado"
                textView.setBackgroundResource(R.drawable.bg_status_shipped)
            }
            "delivered" -> {
                textView.text = "Entregado"
                textView.setBackgroundResource(R.drawable.bg_status_delivered)
            }
            "cancelled" -> {
                textView.text = "Cancelado"
                textView.setBackgroundResource(R.drawable.bg_status_cancelled)
            }
            else -> {
                textView.text = "Desconocido"
                textView.setBackgroundResource(R.drawable.bg_status_pending)
            }
        }
    }

    fun updateOrders(newOrders: List<Order>) {
        orders = newOrders
        notifyDataSetChanged()
    }
}