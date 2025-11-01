package com.example.catedra_dsm.profile

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.catedra_dsm.R
import com.example.catedra_dsm.model.SavedCard

class SavedCardAdapter(
    private var cards: List<SavedCard>,
    private val onDeleteClick: (SavedCard) -> Unit,
    private val onEditClick: (SavedCard) -> Unit,
    private val onCardClick: (SavedCard) -> Unit
) : RecyclerView.Adapter<SavedCardAdapter.CardViewHolder>() {

    inner class CardViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvCardType: TextView = itemView.findViewById(R.id.tvCardType)
        val tvCardNumber: TextView = itemView.findViewById(R.id.tvCardNumber)
        val tvCardHolder: TextView = itemView.findViewById(R.id.tvCardHolder)
        val tvCardExpiry: TextView = itemView.findViewById(R.id.tvCardExpiry)
        val tvDefaultBadge: TextView = itemView.findViewById(R.id.tvDefaultBadge)
        val ivEditCard: ImageView = itemView.findViewById(R.id.ivEditCard)
        val ivDeleteCard: ImageView = itemView.findViewById(R.id.ivDeleteCard)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CardViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_saved_card, parent, false)
        return CardViewHolder(view)
    }

    override fun onBindViewHolder(holder: CardViewHolder, position: Int) {
        val card = cards[position]

        // Tipo de tarjeta con marca
        holder.tvCardType.text = card.cardType

        // Número de tarjeta (solo últimos 4 dígitos)
        holder.tvCardNumber.text = "•••• •••• •••• ${card.lastFourDigits}"

        // Titular
        holder.tvCardHolder.text = card.cardHolderName.uppercase()

        // Fecha de expiración
        holder.tvCardExpiry.text = "Exp: ${card.expiryMonth}/${card.expiryYear}"

        // Badge de predeterminada
        if (card.isDefault) {
            holder.tvDefaultBadge.visibility = View.VISIBLE
        } else {
            holder.tvDefaultBadge.visibility = View.GONE
        }

        // Click en la tarjeta
        holder.itemView.setOnClickListener {
            onCardClick(card)
        }

        // Click en editar
        holder.ivEditCard.setOnClickListener {
            onEditClick(card)
        }

        // Click en eliminar
        holder.ivDeleteCard.setOnClickListener {
            onDeleteClick(card)
        }
    }

    override fun getItemCount() = cards.size

    fun updateCards(newCards: List<SavedCard>) {
        cards = newCards
        notifyDataSetChanged()
    }
}