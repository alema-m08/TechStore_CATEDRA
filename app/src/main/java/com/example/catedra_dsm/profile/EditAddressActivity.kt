package com.example.catedra_dsm.profile

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.catedra_dsm.R
import com.example.catedra_dsm.model.SavedAddress
import com.google.android.material.appbar.MaterialToolbar
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class EditAddressActivity : AppCompatActivity() {

    private lateinit var etFullName: EditText
    private lateinit var etAddress: EditText
    private lateinit var etCity: EditText
    private lateinit var etPhone: EditText
    private lateinit var cbSetDefault: CheckBox
    private lateinit var btnUpdateAddress: Button

    private val auth = FirebaseAuth.getInstance()
    private val database = FirebaseDatabase.getInstance()
    private val userId = auth.currentUser?.uid ?: ""

    private var addressId: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_address)

        addressId = intent.getStringExtra("ADDRESS_ID") ?: ""
        if (addressId.isEmpty()) {
            Toast.makeText(this, "Error: ID de dirección no encontrado", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        setupToolbar()
        setupViews()
        setupPhoneFormatter()
        loadAddressData()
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
        etFullName = findViewById(R.id.etFullName)
        etAddress = findViewById(R.id.etAddress)
        etCity = findViewById(R.id.etCity)
        etPhone = findViewById(R.id.etPhone)
        cbSetDefault = findViewById(R.id.cbSetDefault)
        btnUpdateAddress = findViewById(R.id.btnUpdateAddress)
    }

    // ✅ NUEVO: Formato automático para teléfono (XXXX-XXXX)
    private fun setupPhoneFormatter() {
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

    private fun loadAddressData() {
        database.reference.child("users").child(userId).child("savedAddresses").child(addressId)
            .get()
            .addOnSuccessListener { snapshot ->
                val address = snapshot.getValue(SavedAddress::class.java)
                if (address != null) {
                    fillAddressData(address)
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Error al cargar dirección", Toast.LENGTH_SHORT).show()
                finish()
            }
    }

    private fun fillAddressData(address: SavedAddress) {
        etFullName.setText(address.fullName)
        etAddress.setText(address.address)
        etCity.setText(address.city)

        // Formatear el teléfono al cargar
        val phone = address.phone.replace("-", "").replace(" ", "")
        if (phone.length == 8) {
            etPhone.setText("${phone.substring(0, 4)}-${phone.substring(4, 8)}")
        } else {
            etPhone.setText(address.phone)
        }

        cbSetDefault.isChecked = address.isDefault
    }

    private fun setupClickListeners() {
        btnUpdateAddress.setOnClickListener {
            updateAddress()
        }
    }

    private fun updateAddress() {
        val fullName = etFullName.text.toString().trim()
        val address = etAddress.text.toString().trim()
        val city = etCity.text.toString().trim()
        val phone = etPhone.text.toString().replace("-", "").replace(" ", "").trim()
        val setDefault = cbSetDefault.isChecked

        if (userId.isEmpty()) {
            Toast.makeText(this, "Error: Usuario no autenticado", Toast.LENGTH_SHORT).show()
            return
        }

        // Validaciones
        if (fullName.isEmpty()) {
            Toast.makeText(this, "Ingresa el nombre completo", Toast.LENGTH_SHORT).show()
            etFullName.requestFocus()
            return
        }

        if (address.isEmpty()) {
            Toast.makeText(this, "Ingresa la dirección", Toast.LENGTH_SHORT).show()
            etAddress.requestFocus()
            return
        }

        if (city.isEmpty()) {
            Toast.makeText(this, "Ingresa la ciudad", Toast.LENGTH_SHORT).show()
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

        // Actualizar dirección
        val updatedAddress = SavedAddress(
            addressId = addressId,
            fullName = fullName,
            address = address,
            city = city,
            phone = phone,
            isDefault = setDefault
        )

        // Si es predeterminada, desmarcar las demás
        if (setDefault) {
            database.reference.child("users").child(userId).child("savedAddresses")
                .get().addOnSuccessListener { snapshot ->
                    for (child in snapshot.children) {
                        if (child.key != addressId) {
                            child.ref.child("isDefault").setValue(false)
                        }
                    }
                }
        }

        // Actualizar en Firebase
        database.reference.child("users").child(userId)
            .child("savedAddresses").child(addressId)
            .setValue(updatedAddress)
            .addOnSuccessListener {
                Toast.makeText(this, "Dirección actualizada exitosamente", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener { error ->
                Toast.makeText(this, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
    }
}