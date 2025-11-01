package com.example.catedra_dsm.profile

import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageView
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.catedra_dsm.R
import com.example.catedra_dsm.model.SavedCard
import com.example.catedra_dsm.utils.CardDetector
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.textfield.TextInputLayout
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class EditCardActivity : AppCompatActivity() {

    private lateinit var rgCardType: RadioGroup
    private lateinit var rbCredit: RadioButton
    private lateinit var rbDebit: RadioButton
    private lateinit var tilCardNumber: TextInputLayout
    private lateinit var etCardNumber: EditText
    private lateinit var etCardHolder: EditText
    private lateinit var etExpiry: EditText
    private lateinit var etCVV: EditText
    private lateinit var ivCardIcon: ImageView
    private lateinit var cbSetDefault: CheckBox
    private lateinit var btnUpdateCard: Button

    private val auth = FirebaseAuth.getInstance()
    private val database = FirebaseDatabase.getInstance()
    private val userId = auth.currentUser?.uid ?: ""

    private var cardId: String = ""
    private var currentCardType = CardDetector.CardType.UNKNOWN

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_card)

        cardId = intent.getStringExtra("CARD_ID") ?: ""
        if (cardId.isEmpty()) {
            Toast.makeText(this, "Error: ID de tarjeta no encontrado", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        setupToolbar()
        setupViews()
        setupCardDetection()
        setupFormatters()
        loadCardData()
        setupClickListeners()
    }

    private fun setupToolbar() {
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        toolbar.setNavigationOnClickListener {
            finish()
        }
    }

    private fun setupViews() {
        rgCardType = findViewById(R.id.rgCardType)
        rbCredit = findViewById(R.id.rbCredit)
        rbDebit = findViewById(R.id.rbDebit)
        tilCardNumber = findViewById(R.id.tilCardNumber)
        etCardNumber = findViewById(R.id.etCardNumber)
        etCardHolder = findViewById(R.id.etCardHolder)
        etExpiry = findViewById(R.id.etExpiry)
        etCVV = findViewById(R.id.etCVV)
        ivCardIcon = findViewById(R.id.ivCardIcon)
        cbSetDefault = findViewById(R.id.cbSetDefault)
        btnUpdateCard = findViewById(R.id.btnUpdateCard)
    }

    // ✅ Detección automática de tarjetas
    private fun setupCardDetection() {
        etCardNumber.addTextChangedListener(object : TextWatcher {
            private var isFormatting = false

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(editable: Editable?) {
                if (isFormatting) return

                isFormatting = true

                val originalText = editable.toString()
                val digitsOnly = originalText.replace(" ", "")

                // Detectar tipo de tarjeta
                currentCardType = CardDetector.detectCardType(digitsOnly)

                // Actualizar ícono
                ivCardIcon.setImageResource(currentCardType.icon)

                // Actualizar color de fondo del campo
                tilCardNumber.boxBackgroundColor = Color.argb(30,
                    Color.red(currentCardType.color),
                    Color.green(currentCardType.color),
                    Color.blue(currentCardType.color)
                )

                // Formatear número según el tipo de tarjeta
                val formatted = CardDetector.formatCardNumber(digitsOnly, currentCardType)

                if (formatted != originalText) {
                    etCardNumber.setText(formatted)
                    etCardNumber.setSelection(formatted.length)
                }

                // Actualizar hint del CVV según el tipo
                if (currentCardType == CardDetector.CardType.AMEX) {
                    etCVV.hint = "CVV (4 dígitos)"
                    etCVV.filters = arrayOf(android.text.InputFilter.LengthFilter(4))
                } else {
                    etCVV.hint = "CVV (3 dígitos)"
                    etCVV.filters = arrayOf(android.text.InputFilter.LengthFilter(3))
                }

                isFormatting = false
            }
        })
    }

    private fun setupFormatters() {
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
    }

    private fun loadCardData() {
        database.reference.child("users").child(userId).child("savedCards").child(cardId)
            .get()
            .addOnSuccessListener { snapshot ->
                val card = snapshot.getValue(SavedCard::class.java)
                if (card != null) {
                    fillCardData(card)
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Error al cargar tarjeta", Toast.LENGTH_SHORT).show()
                finish()
            }
    }

    private fun fillCardData(card: SavedCard) {
        if (card.cardType == "Crédito") {
            rbCredit.isChecked = true
        } else {
            rbDebit.isChecked = true
        }

        // Formatear y mostrar número de tarjeta
        val formatted = CardDetector.formatCardNumber(card.cardNumber,
            CardDetector.detectCardType(card.cardNumber))
        etCardNumber.setText(formatted)

        etCardHolder.setText(card.cardHolderName)
        etExpiry.setText("${card.expiryMonth}/${card.expiryYear}")
        cbSetDefault.isChecked = card.isDefault
    }

    private fun setupClickListeners() {
        btnUpdateCard.setOnClickListener {
            updateCard()
        }
    }

    private fun updateCard() {
        val cardType = if (rbCredit.isChecked) "Crédito" else "Débito"
        val cardNumber = etCardNumber.text.toString().replace(" ", "").trim()
        val cardHolder = etCardHolder.text.toString().trim()
        val expiry = etExpiry.text.toString().replace("/", "").trim()
        val cvv = etCVV.text.toString().trim()
        val setDefault = cbSetDefault.isChecked

        if (userId.isEmpty()) {
            Toast.makeText(this, "Error: Usuario no autenticado", Toast.LENGTH_SHORT).show()
            return
        }

        // Validaciones
        if (cardNumber.isEmpty()) {
            Toast.makeText(this, "Ingresa el número de tarjeta", Toast.LENGTH_SHORT).show()
            etCardNumber.requestFocus()
            return
        }

        // ✅ Validar longitud según tipo de tarjeta
        if (cardNumber.length != currentCardType.maxLength) {
            Toast.makeText(this, "Número de tarjeta inválido para ${currentCardType.displayName}", Toast.LENGTH_SHORT).show()
            etCardNumber.requestFocus()
            return
        }

        // ✅ Validar usando algoritmo de Luhn
        if (!CardDetector.isValidCardNumber(cardNumber)) {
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

        val month = expiry.substring(0, 2)
        val year = expiry.substring(2, 4)

        val monthInt = month.toIntOrNull()
        if (monthInt == null || monthInt < 1 || monthInt > 12) {
            Toast.makeText(this, "Mes inválido (debe ser 01-12)", Toast.LENGTH_SHORT).show()
            etExpiry.requestFocus()
            return
        }

        val yearInt = year.toIntOrNull()
        if (yearInt == null) {
            Toast.makeText(this, "Año inválido", Toast.LENGTH_SHORT).show()
            etExpiry.requestFocus()
            return
        }

        val currentYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR) % 100
        val currentMonth = java.util.Calendar.getInstance().get(java.util.Calendar.MONTH) + 1

        if (yearInt < currentYear || (yearInt == currentYear && monthInt < currentMonth)) {
            Toast.makeText(this, "Tarjeta vencida", Toast.LENGTH_SHORT).show()
            etExpiry.requestFocus()
            return
        }

        val maxYear = currentYear + 10
        if (yearInt > maxYear) {
            Toast.makeText(this, "Fecha de expiración inválida", Toast.LENGTH_SHORT).show()
            etExpiry.requestFocus()
            return
        }

        // ✅ Validar CVV según tipo de tarjeta (solo si se ingresó)
        if (cvv.isNotEmpty()) {
            val expectedCvvLength = currentCardType.cvvLength
            if (cvv.length != expectedCvvLength) {
                Toast.makeText(this, "CVV debe tener $expectedCvvLength dígitos", Toast.LENGTH_SHORT).show()
                etCVV.requestFocus()
                return
            }
        }

        val updatedCard = SavedCard(
            id = cardId,
            cardType = cardType,
            cardNumber = cardNumber,
            cardHolderName = cardHolder,
            expiryMonth = month,
            expiryYear = year,
            lastFourDigits = cardNumber.takeLast(4),
            cardBrand = currentCardType.displayName,
            isDefault = setDefault
        )

        if (setDefault) {
            database.reference.child("users").child(userId).child("savedCards")
                .get().addOnSuccessListener { snapshot ->
                    for (child in snapshot.children) {
                        if (child.key != cardId) {
                            child.ref.child("isDefault").setValue(false)
                        }
                    }
                }
        }

        database.reference.child("users").child(userId)
            .child("savedCards").child(cardId)
            .setValue(updatedCard)
            .addOnSuccessListener {
                Toast.makeText(this, "Tarjeta actualizada exitosamente", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener { error ->
                Toast.makeText(this, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
    }
}