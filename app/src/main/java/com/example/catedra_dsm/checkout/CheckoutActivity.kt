package com.example.catedra_dsm.checkout

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.catedra_dsm.R
import com.example.catedra_dsm.home.HomeActivity
import com.example.catedra_dsm.model.Order
import com.example.catedra_dsm.model.OrderItem
import com.example.catedra_dsm.model.PaymentInfo
import com.example.catedra_dsm.model.ShippingInfo
import com.example.catedra_dsm.model.SavedCard
import com.example.catedra_dsm.model.SavedAddress
import com.example.catedra_dsm.utils.CartManager
import com.google.android.material.appbar.MaterialToolbar
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener

class CheckoutActivity : AppCompatActivity() {

    private lateinit var etCardNumber: EditText
    private lateinit var etCardHolder: EditText
    private lateinit var etExpiry: EditText
    private lateinit var etCVV: EditText
    private lateinit var etFullName: EditText
    private lateinit var etAddress: EditText
    private lateinit var etCity: EditText
    private lateinit var etPhone: EditText
    private lateinit var tvCheckoutSubtotal: TextView
    private lateinit var tvCheckoutTax: TextView
    private lateinit var tvCheckoutTotal: TextView
    private lateinit var btnPlaceOrder: Button
    private lateinit var btnSelectCard: Button
    private lateinit var btnSelectAddress: Button

    private val auth = FirebaseAuth.getInstance()
    private val database = FirebaseDatabase.getInstance()

    private var savedCards = mutableListOf<SavedCard>()
    private var savedAddresses = mutableListOf<SavedAddress>()
    private var selectedCard: SavedCard? = null
    private var selectedAddress: SavedAddress? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_checkout)

        setupToolbar()
        setupViews()
        setupFormatters()
        updateOrderSummary()
        loadSavedData()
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
        etCardNumber = findViewById(R.id.etCardNumber)
        etCardHolder = findViewById(R.id.etCardHolder)
        etExpiry = findViewById(R.id.etExpiry)
        etCVV = findViewById(R.id.etCVV)
        etFullName = findViewById(R.id.etFullName)
        etAddress = findViewById(R.id.etAddress)
        etCity = findViewById(R.id.etCity)
        etPhone = findViewById(R.id.etPhone)
        tvCheckoutSubtotal = findViewById(R.id.tvCheckoutSubtotal)
        tvCheckoutTax = findViewById(R.id.tvCheckoutTax)
        tvCheckoutTotal = findViewById(R.id.tvCheckoutTotal)
        btnPlaceOrder = findViewById(R.id.btnPlaceOrder)
        btnSelectCard = findViewById(R.id.btnSelectCard)
        btnSelectAddress = findViewById(R.id.btnSelectAddress)

        btnPlaceOrder.setOnClickListener {
            processPayment()
        }

        btnSelectCard.setOnClickListener {
            showCardSelectionDialog()
        }

        btnSelectAddress.setOnClickListener {
            showAddressSelectionDialog()
        }
    }

    private fun setupFormatters() {
        // Formato de número de tarjeta (XXXX XXXX XXXX XXXX)
        etCardNumber.addTextChangedListener(object : TextWatcher {
            private var isFormatting = false

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(editable: Editable?) {
                if (isFormatting) return

                isFormatting = true

                val originalText = editable.toString()
                val digitsOnly = originalText.replace(" ", "")

                val formatted = StringBuilder()
                for (i in digitsOnly.indices) {
                    if (i > 0 && i % 4 == 0) {
                        formatted.append(" ")
                    }
                    formatted.append(digitsOnly[i])
                }

                val finalText = formatted.toString().take(19)

                if (finalText != originalText) {
                    etCardNumber.setText(finalText)
                    etCardNumber.setSelection(finalText.length)
                }

                isFormatting = false
            }
        })

        // Formato de fecha de expiración (MM/AA)
        etExpiry.addTextChangedListener(object : TextWatcher {
            private var isFormatting = false

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(editable: Editable?) {
                if (isFormatting) return

                isFormatting = true

                val originalText = editable.toString()
                val digitsOnly = originalText.replace("/", "")

                val formatted = StringBuilder()
                for (i in digitsOnly.indices) {
                    if (i == 2) {
                        formatted.append("/")
                    }
                    formatted.append(digitsOnly[i])
                }

                val finalText = formatted.toString().take(5)

                if (finalText != originalText) {
                    etExpiry.setText(finalText)
                    etExpiry.setSelection(finalText.length)
                }

                isFormatting = false
            }
        })

        // ✅ NUEVO: Formato de teléfono (XXXX-XXXX)
        etPhone.addTextChangedListener(object : TextWatcher {
            private var isFormatting = false

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(editable: Editable?) {
                if (isFormatting) return

                isFormatting = true

                val originalText = editable.toString()
                val digitsOnly = originalText.replace("-", "").replace(" ", "")

                // Formato: XXXX-XXXX (8 dígitos)
                val formatted = StringBuilder()
                for (i in digitsOnly.indices) {
                    if (i == 4) {
                        formatted.append("-")
                    }
                    formatted.append(digitsOnly[i])
                }

                val finalText = formatted.toString().take(9) // 8 dígitos + 1 guion

                if (finalText != originalText) {
                    etPhone.setText(finalText)
                    etPhone.setSelection(finalText.length)
                }

                isFormatting = false
            }
        })
    }

    private fun updateOrderSummary() {
        val subtotal = CartManager.getSubtotal()
        val tax = CartManager.getTax()
        val total = CartManager.getTotal()

        tvCheckoutSubtotal.text = "$${String.format("%.2f", subtotal)}"
        tvCheckoutTax.text = "$${String.format("%.2f", tax)}"
        tvCheckoutTotal.text = "$${String.format("%.2f", total)}"
    }

    private fun loadSavedData() {
        val currentUser = auth.currentUser
        if (currentUser != null) {
            val userId = currentUser.uid

            // Cargar tarjetas guardadas
            database.reference.child("users").child(userId).child("savedCards")
                .addListenerForSingleValueEvent(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        savedCards.clear()
                        for (cardSnapshot in snapshot.children) {
                            val card = cardSnapshot.getValue(SavedCard::class.java)
                            if (card != null) {
                                savedCards.add(card)
                                if (card.isDefault) {
                                    selectedCard = card
                                    fillCardData(card)
                                }
                            }
                        }

                        if (savedCards.isNotEmpty() && selectedCard == null) {
                            selectedCard = savedCards[0]
                            fillCardData(savedCards[0])
                        }

                        if (savedCards.size > 1) {
                            showSelectCardButton()
                        }
                    }

                    override fun onCancelled(error: DatabaseError) {}
                })

            // Cargar direcciones guardadas
            database.reference.child("users").child(userId).child("savedAddresses")
                .addListenerForSingleValueEvent(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        savedAddresses.clear()
                        for (addressSnapshot in snapshot.children) {
                            val address = addressSnapshot.getValue(SavedAddress::class.java)
                            if (address != null) {
                                savedAddresses.add(address)
                                if (address.isDefault) {
                                    selectedAddress = address
                                    fillAddressData(address)
                                }
                            }
                        }

                        if (savedAddresses.isNotEmpty() && selectedAddress == null) {
                            selectedAddress = savedAddresses[0]
                            fillAddressData(savedAddresses[0])
                        }

                        if (savedAddresses.size > 1) {
                            showSelectAddressButton()
                        }
                    }

                    override fun onCancelled(error: DatabaseError) {}
                })
        }
    }

    private fun fillCardData(card: SavedCard) {
        etCardNumber.setText(formatCardNumber(card.cardNumber))
        etCardHolder.setText(card.cardHolderName)
        etExpiry.setText("${card.expiryMonth}/${card.expiryYear}")
        etCVV.setText("")
    }

    private fun fillAddressData(address: SavedAddress) {
        etFullName.setText(address.fullName)
        etAddress.setText(address.address)
        etCity.setText(address.city)

        // ✅ Formatear el teléfono al cargar
        val phone = address.phone.replace("-", "").replace(" ", "")
        if (phone.length == 8) {
            etPhone.setText("${phone.substring(0, 4)}-${phone.substring(4, 8)}")
        } else {
            etPhone.setText(address.phone)
        }
    }

    private fun formatCardNumber(cardNumber: String): String {
        val cleaned = cardNumber.replace(" ", "")
        return cleaned.chunked(4).joinToString(" ")
    }

    private fun showSelectCardButton() {
        btnSelectCard.visibility = View.VISIBLE
        btnSelectCard.text = "Cambiar tarjeta (${savedCards.size} disponibles)"
    }

    private fun showSelectAddressButton() {
        btnSelectAddress.visibility = View.VISIBLE
        btnSelectAddress.text = "Cambiar dirección (${savedAddresses.size} disponibles)"
    }

    private fun showCardSelectionDialog() {
        val cardNames = savedCards.mapIndexed { index, card ->
            val defaultLabel = if (card.isDefault) " ⭐ Predeterminada" else ""
            "${index + 1}. ${card.cardType} •••• ${card.lastFourDigits}$defaultLabel"
        }.toTypedArray()

        AlertDialog.Builder(this)
            .setTitle("Seleccionar Tarjeta")
            .setItems(cardNames) { _, which ->
                selectedCard = savedCards[which]
                fillCardData(savedCards[which])
                Toast.makeText(this, "Tarjeta seleccionada", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun showAddressSelectionDialog() {
        val addressNames = savedAddresses.mapIndexed { index, address ->
            val defaultLabel = if (address.isDefault) " ⭐ Predeterminada" else ""
            "${index + 1}. ${address.fullName} - ${address.city}$defaultLabel"
        }.toTypedArray()

        AlertDialog.Builder(this)
            .setTitle("Seleccionar Dirección")
            .setItems(addressNames) { _, which ->
                selectedAddress = savedAddresses[which]
                fillAddressData(savedAddresses[which])
                Toast.makeText(this, "Dirección seleccionada", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun processPayment() {
        val cardNumber = etCardNumber.text.toString().replace(" ", "").trim()
        val cardHolder = etCardHolder.text.toString().trim()
        val expiry = etExpiry.text.toString().replace("/", "").trim()
        val cvv = etCVV.text.toString().trim()
        val fullName = etFullName.text.toString().trim()
        val address = etAddress.text.toString().trim()
        val city = etCity.text.toString().trim()
        val phone = etPhone.text.toString().replace("-", "").replace(" ", "").trim() // ✅ ACTUALIZADO

        // Validaciones básicas
        if (cardNumber.isEmpty() || cardNumber.length < 16) {
            Toast.makeText(this, "Número de tarjeta inválido", Toast.LENGTH_SHORT).show()
            etCardNumber.requestFocus()
            return
        }

        if (cardHolder.isEmpty()) {
            Toast.makeText(this, "Ingresa el nombre del titular", Toast.LENGTH_SHORT).show()
            etCardHolder.requestFocus()
            return
        }

        if (expiry.isEmpty() || expiry.length < 4) {
            Toast.makeText(this, "Fecha de expiración inválida (MM/AA)", Toast.LENGTH_SHORT).show()
            etExpiry.requestFocus()
            return
        }

        val month = expiry.substring(0, 2).toIntOrNull()
        if (month == null || month < 1 || month > 12) {
            Toast.makeText(this, "Mes inválido (debe ser 01-12)", Toast.LENGTH_SHORT).show()
            etExpiry.requestFocus()
            return
        }

        val year = expiry.substring(2, 4).toIntOrNull()
        if (year == null) {
            Toast.makeText(this, "Año inválido", Toast.LENGTH_SHORT).show()
            etExpiry.requestFocus()
            return
        }

        val currentYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR) % 100
        val currentMonth = java.util.Calendar.getInstance().get(java.util.Calendar.MONTH) + 1

        if (year < currentYear || (year == currentYear && month < currentMonth)) {
            Toast.makeText(this, "Tarjeta vencida", Toast.LENGTH_SHORT).show()
            etExpiry.requestFocus()
            return
        }

        val maxYear = currentYear + 10
        if (year > maxYear) {
            Toast.makeText(this, "Fecha de expiración inválida", Toast.LENGTH_SHORT).show()
            etExpiry.requestFocus()
            return
        }

        if (cvv.isEmpty() || cvv.length < 3) {
            Toast.makeText(this, "CVV inválido", Toast.LENGTH_SHORT).show()
            etCVV.requestFocus()
            return
        }

        if (fullName.isEmpty()) {
            Toast.makeText(this, "Ingresa tu nombre completo", Toast.LENGTH_SHORT).show()
            etFullName.requestFocus()
            return
        }

        if (address.isEmpty()) {
            Toast.makeText(this, "Ingresa tu dirección", Toast.LENGTH_SHORT).show()
            etAddress.requestFocus()
            return
        }

        if (city.isEmpty()) {
            Toast.makeText(this, "Ingresa tu ciudad", Toast.LENGTH_SHORT).show()
            etCity.requestFocus()
            return
        }

        // ✅ VALIDACIÓN MEJORADA: Exactamente 8 dígitos
        if (phone.isEmpty() || phone.length != 8) {
            Toast.makeText(this, "Ingresa un teléfono válido de 8 dígitos", Toast.LENGTH_SHORT).show()
            etPhone.requestFocus()
            return
        }

        // Verificar que solo contenga números
        if (!phone.all { it.isDigit() }) {
            Toast.makeText(this, "El teléfono debe contener solo números", Toast.LENGTH_SHORT).show()
            etPhone.requestFocus()
            return
        }

        saveOrderToFirebase(cardNumber, cardHolder, fullName, address, city, phone)
    }

    private fun saveOrderToFirebase(
        cardNumber: String,
        cardHolder: String,
        fullName: String,
        address: String,
        city: String,
        phone: String
    ) {
        val dialog = AlertDialog.Builder(this)
            .setTitle("Procesando Pago")
            .setMessage("Por favor espera mientras procesamos tu pago...")
            .setCancelable(false)
            .create()

        dialog.show()

        val currentUser = auth.currentUser
        val userId = currentUser?.uid ?: "guest"
        val userEmail = currentUser?.email ?: "guest@techstore.com"

        val orderId = database.reference.child("orders").push().key ?: return

        val orderItems = CartManager.getCartItems().map { cartItem ->
            OrderItem(
                sku = cartItem.product.sku,
                name = cartItem.product.name,
                price = cartItem.product.getCurrentPrice(),
                quantity = cartItem.quantity,
                imageUrl = cartItem.product.image ?: cartItem.product.thumbnailImage ?: ""
            )
        }

        val paymentInfo = PaymentInfo(
            cardHolderName = cardHolder,
            cardLastFourDigits = cardNumber.takeLast(4),
            paymentMethod = "credit_card"
        )

        val shippingInfo = ShippingInfo(
            fullName = fullName,
            address = address,
            city = city,
            phone = phone
        )

        val order = Order(
            orderId = orderId,
            userId = userId,
            userEmail = userEmail,
            orderDate = System.currentTimeMillis(),
            items = orderItems,
            subtotal = CartManager.getSubtotal(),
            tax = CartManager.getTax(),
            total = CartManager.getTotal(),
            paymentInfo = paymentInfo,
            shippingInfo = shippingInfo,
            status = "pending"
        )

        database.reference.child("orders").child(orderId)
            .setValue(order)
            .addOnSuccessListener {
                if (userId != "guest") {
                    database.reference.child("users").child(userId).child("orders").child(orderId)
                        .setValue(true)
                }

                android.os.Handler(mainLooper).postDelayed({
                    dialog.dismiss()
                    showSuccessDialog(orderId)
                }, 1500)
            }
            .addOnFailureListener { error ->
                dialog.dismiss()
                Toast.makeText(
                    this,
                    "Error al procesar el pago: ${error.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    private fun showSuccessDialog(orderId: String) {
        val total = CartManager.getTotal()
        val itemCount = CartManager.getItemCount()

        AlertDialog.Builder(this)
            .setTitle("¡Pago Exitoso! 🎉")
            .setMessage(
                "Tu pedido ha sido confirmado.\n\n" +
                        "📝 Orden #: ${orderId.take(8).uppercase()}\n" +
                        "✓ Artículos: $itemCount\n" +
                        "✓ Total: $${String.format("%.2f", total)}\n\n" +
                        "Recibirás un correo de confirmación pronto.\n" +
                        "📦 Tiempo estimado de entrega: 3-5 días hábiles."
            )
            .setPositiveButton("Continuar Comprando") { _, _ ->
                CartManager.clearCart()

                val intent = Intent(this, HomeActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
                startActivity(intent)
                finish()
            }
            .setCancelable(false)
            .show()
    }
}