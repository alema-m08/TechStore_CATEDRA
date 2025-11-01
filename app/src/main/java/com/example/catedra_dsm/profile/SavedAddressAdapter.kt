package com.example.catedra_dsm.profile

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.catedra_dsm.R
import com.example.catedra_dsm.model.SavedAddress

class SavedAddressAdapter(
    private var addresses: List<SavedAddress>,
    private val onDeleteClick: (SavedAddress) -> Unit,
    private val onEditClick: (SavedAddress) -> Unit,  // ✅ NUEVO PARÁMETRO
    private val onAddressClick: (SavedAddress) -> Unit
) : RecyclerView.Adapter<SavedAddressAdapter.AddressViewHolder>() {

    inner class AddressViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvAddressName: TextView = itemView.findViewById(R.id.tvAddressName)
        val tvAddress: TextView = itemView.findViewById(R.id.tvAddress)
        val tvCity: TextView = itemView.findViewById(R.id.tvCity)
        val tvPhone: TextView = itemView.findViewById(R.id.tvPhone)
        val tvDefaultBadge: TextView = itemView.findViewById(R.id.tvDefaultBadge)
        val ivEditAddress: ImageView = itemView.findViewById(R.id.ivEditAddress)  // ✅ NUEVO
        val ivDeleteAddress: ImageView = itemView.findViewById(R.id.ivDeleteAddress)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AddressViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_saved_address, parent, false)
        return AddressViewHolder(view)
    }

    override fun onBindViewHolder(holder: AddressViewHolder, position: Int) {
        val address = addresses[position]

        holder.tvAddressName.text = address.fullName
        holder.tvAddress.text = address.address
        holder.tvCity.text = address.city
        holder.tvPhone.text = "📱 ${address.phone}"

        // Badge de predeterminada
        if (address.isDefault) {
            holder.tvDefaultBadge.visibility = View.VISIBLE
        } else {
            holder.tvDefaultBadge.visibility = View.GONE
        }

        // Click en la dirección
        holder.itemView.setOnClickListener {
            onAddressClick(address)
        }

        // Click en editar
        holder.ivEditAddress.setOnClickListener {
            onEditClick(address)
        }

        // Click en eliminar
        holder.ivDeleteAddress.setOnClickListener {
            onDeleteClick(address)
        }
    }

    override fun getItemCount() = addresses.size

    fun updateAddresses(newAddresses: List<SavedAddress>) {
        addresses = newAddresses
        notifyDataSetChanged()
    }
}