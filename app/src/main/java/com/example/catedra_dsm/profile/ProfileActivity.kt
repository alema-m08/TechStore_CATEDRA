package com.example.catedra_dsm.profile

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.catedra_dsm.R
import com.example.catedra_dsm.auth.LoginActivity
import com.example.catedra_dsm.cart.CartActivity
import com.example.catedra_dsm.home.HomeActivity
import com.example.catedra_dsm.model.SavedAddress
import com.example.catedra_dsm.model.SavedCard
import com.example.catedra_dsm.search.SearchActivity
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ProfileActivity : AppCompatActivity() {

    // ✅ Views del perfil logueado
    private lateinit var layoutLoggedIn: LinearLayout
    private lateinit var tvUserName: TextView
    private lateinit var tvUserEmail: TextView
    private lateinit var tvMemberSince: TextView
    private lateinit var rvSavedCards: RecyclerView
    private lateinit var rvSavedAddresses: RecyclerView
    private lateinit var btnAddCard: Button
    private lateinit var btnAddAddress: Button
    private lateinit var layoutMyOrders: LinearLayout
    private lateinit var layoutLogout: LinearLayout

    // ✅ Views para usuario NO logueado
    private lateinit var layoutNotLoggedIn: LinearLayout
    private lateinit var btnLoginRegister: Button

    private lateinit var cardAdapter: SavedCardAdapter
    private lateinit var addressAdapter: SavedAddressAdapter

    private val auth = FirebaseAuth.getInstance()
    private val database = FirebaseDatabase.getInstance()

    private var savedCards = mutableListOf<SavedCard>()
    private var savedAddresses = mutableListOf<SavedAddress>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        setupToolbar()
        setupViews()
        checkUserLoginStatus() // ✅ NUEVO: Verificar estado de login
        setupBottomNavigation()
    }

    override fun onResume() {
        super.onResume()
        checkUserLoginStatus() // ✅ Verificar cada vez que se vuelve a la actividad
    }

    private fun setupToolbar() {
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)

        toolbar.setNavigationOnClickListener {
            val intent = Intent(this, HomeActivity::class.java)
            startActivity(intent)
            finish()
        }
    }

    private fun setupViews() {
        // Views del perfil logueado
        layoutLoggedIn = findViewById(R.id.layoutLoggedIn)
        tvUserName = findViewById(R.id.tvUserName)
        tvUserEmail = findViewById(R.id.tvUserEmail)
        tvMemberSince = findViewById(R.id.tvMemberSince)
        rvSavedCards = findViewById(R.id.rvSavedCards)
        rvSavedAddresses = findViewById(R.id.rvSavedAddresses)
        btnAddCard = findViewById(R.id.btnAddCard)
        btnAddAddress = findViewById(R.id.btnAddAddress)
        layoutMyOrders = findViewById(R.id.layoutMyOrders)
        layoutLogout = findViewById(R.id.layoutLogout)

        // Views para usuario NO logueado
        layoutNotLoggedIn = findViewById(R.id.layoutNotLoggedIn)
        btnLoginRegister = findViewById(R.id.btnLoginRegister)

        // Click listener para botón de login/registro
        btnLoginRegister.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
        }
    }

    // ✅ NUEVA FUNCIÓN: Verificar si el usuario está logueado
    private fun checkUserLoginStatus() {
        val currentUser = auth.currentUser

        if (currentUser == null) {
            // Usuario NO logueado - Mostrar solo botón de login
            layoutLoggedIn.visibility = View.GONE
            layoutNotLoggedIn.visibility = View.VISIBLE
        } else {
            // Usuario SÍ logueado - Mostrar perfil completo
            layoutLoggedIn.visibility = View.VISIBLE
            layoutNotLoggedIn.visibility = View.GONE

            setupRecyclerViews()
            setupClickListeners()
            loadUserProfile()
            loadSavedCards()
            loadSavedAddresses()
        }
    }

    private fun setupRecyclerViews() {
        // Adapter de tarjetas
        cardAdapter = SavedCardAdapter(
            cards = savedCards,
            onDeleteClick = { card -> deleteCard(card) },
            onEditClick = { card -> editCard(card) },
            onCardClick = { card -> setDefaultCard(card) }
        )

        rvSavedCards.apply {
            layoutManager = LinearLayoutManager(this@ProfileActivity)
            adapter = cardAdapter
        }

        // Adapter de direcciones
        addressAdapter = SavedAddressAdapter(
            addresses = savedAddresses,
            onDeleteClick = { address -> deleteAddress(address) },
            onEditClick = { address -> editAddress(address) },
            onAddressClick = { address -> setDefaultAddress(address) }
        )

        rvSavedAddresses.apply {
            layoutManager = LinearLayoutManager(this@ProfileActivity)
            adapter = addressAdapter
        }
    }

    private fun setupClickListeners() {
        btnAddCard.setOnClickListener {
            if (savedCards.size >= 3) {
                Toast.makeText(this, "Máximo 3 tarjetas permitidas", Toast.LENGTH_SHORT).show()
            } else {
                val intent = Intent(this, AddCardActivity::class.java)
                startActivity(intent)
            }
        }

        btnAddAddress.setOnClickListener {
            val intent = Intent(this, AddAddressActivity::class.java)
            startActivity(intent)
        }

        layoutMyOrders.setOnClickListener {
            val intent = Intent(this, OrdersActivity::class.java)
            startActivity(intent)
        }

        layoutLogout.setOnClickListener {
            showLogoutDialog()
        }
    }

    private fun setupBottomNavigation() {
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNavigation)
        bottomNav.selectedItemId = R.id.nav_profile

        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    val intent = Intent(this, HomeActivity::class.java)
                    startActivity(intent)
                    finish()
                    true
                }
                R.id.nav_search -> {
                    val intent = Intent(this, SearchActivity::class.java)
                    startActivity(intent)
                    true
                }
                R.id.nav_cart -> {
                    val intent = Intent(this, CartActivity::class.java)
                    startActivity(intent)
                    true
                }
                R.id.nav_profile -> {
                    true
                }
                else -> false
            }
        }
    }

    private fun loadUserProfile() {
        val currentUser = auth.currentUser ?: return
        val userId = currentUser.uid

        tvUserEmail.text = currentUser.email

        // Cargar nombre desde Firebase
        database.reference.child("users").child(userId).child("profile")
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val fullName = snapshot.child("fullName").value as? String
                    val memberSince = snapshot.child("memberSince").value as? Long

                    tvUserName.text = fullName ?: "Usuario"

                    if (memberSince != null) {
                        val date = Date(memberSince)
                        val format = SimpleDateFormat("MMMM yyyy", Locale("es", "ES"))
                        tvMemberSince.text = "Miembro desde: ${format.format(date)}"
                    } else {
                        tvMemberSince.text = "Miembro desde: ${SimpleDateFormat("MMMM yyyy", Locale("es", "ES")).format(Date())}"
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    tvUserName.text = "Usuario"
                }
            })
    }

    private fun loadSavedCards() {
        val currentUser = auth.currentUser ?: return
        val userId = currentUser.uid

        database.reference.child("users").child(userId).child("savedCards")
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    savedCards.clear()
                    for (cardSnapshot in snapshot.children) {
                        val card = cardSnapshot.getValue(SavedCard::class.java)
                        if (card != null) {
                            savedCards.add(card)
                        }
                    }
                    cardAdapter.updateCards(savedCards)
                }

                override fun onCancelled(error: DatabaseError) {
                    Toast.makeText(
                        this@ProfileActivity,
                        "Error al cargar tarjetas",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }

    private fun loadSavedAddresses() {
        val currentUser = auth.currentUser ?: return
        val userId = currentUser.uid

        database.reference.child("users").child(userId).child("savedAddresses")
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    savedAddresses.clear()
                    for (addressSnapshot in snapshot.children) {
                        val address = addressSnapshot.getValue(SavedAddress::class.java)
                        if (address != null) {
                            savedAddresses.add(address)
                        }
                    }
                    addressAdapter.updateAddresses(savedAddresses)
                }

                override fun onCancelled(error: DatabaseError) {
                    Toast.makeText(
                        this@ProfileActivity,
                        "Error al cargar direcciones",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }

    private fun deleteCard(card: SavedCard) {
        val currentUser = auth.currentUser ?: return
        val userId = currentUser.uid

        AlertDialog.Builder(this)
            .setTitle("Eliminar Tarjeta")
            .setMessage("¿Estás seguro de eliminar esta tarjeta?")
            .setPositiveButton("Eliminar") { _, _ ->
                database.reference.child("users").child(userId)
                    .child("savedCards").child(card.id)
                    .removeValue()
                    .addOnSuccessListener {
                        Toast.makeText(this, "Tarjeta eliminada", Toast.LENGTH_SHORT).show()
                    }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun editCard(card: SavedCard) {
        val intent = Intent(this, EditCardActivity::class.java)
        intent.putExtra("CARD_ID", card.id)
        startActivity(intent)
    }

    private fun deleteAddress(address: SavedAddress) {
        val currentUser = auth.currentUser ?: return
        val userId = currentUser.uid

        AlertDialog.Builder(this)
            .setTitle("Eliminar Dirección")
            .setMessage("¿Estás seguro de eliminar esta dirección?")
            .setPositiveButton("Eliminar") { _, _ ->
                database.reference.child("users").child(userId)
                    .child("savedAddresses").child(address.addressId)
                    .removeValue()
                    .addOnSuccessListener {
                        Toast.makeText(this, "Dirección eliminada", Toast.LENGTH_SHORT).show()
                    }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun editAddress(address: SavedAddress) {
        val intent = Intent(this, EditAddressActivity::class.java)
        intent.putExtra("ADDRESS_ID", address.addressId)
        startActivity(intent)
    }

    private fun setDefaultCard(card: SavedCard) {
        val currentUser = auth.currentUser ?: return
        val userId = currentUser.uid

        // Desmarcar todas las tarjetas
        for (savedCard in savedCards) {
            database.reference.child("users").child(userId)
                .child("savedCards").child(savedCard.id)
                .child("isDefault").setValue(false)
        }

        // Marcar la seleccionada como predeterminada
        database.reference.child("users").child(userId)
            .child("savedCards").child(card.id)
            .child("isDefault").setValue(true)
            .addOnSuccessListener {
                Toast.makeText(this, "Tarjeta predeterminada actualizada", Toast.LENGTH_SHORT).show()
            }
    }

    private fun setDefaultAddress(address: SavedAddress) {
        val currentUser = auth.currentUser ?: return
        val userId = currentUser.uid

        // Desmarcar todas las direcciones
        for (savedAddress in savedAddresses) {
            database.reference.child("users").child(userId)
                .child("savedAddresses").child(savedAddress.addressId)
                .child("isDefault").setValue(false)
        }

        // Marcar la seleccionada como predeterminada
        database.reference.child("users").child(userId)
            .child("savedAddresses").child(address.addressId)
            .child("isDefault").setValue(true)
            .addOnSuccessListener {
                Toast.makeText(this, "Dirección predeterminada actualizada", Toast.LENGTH_SHORT).show()
            }
    }

    private fun showLogoutDialog() {
        AlertDialog.Builder(this)
            .setTitle("Cerrar Sesión")
            .setMessage("¿Estás seguro de cerrar sesión?")
            .setPositiveButton("Cerrar Sesión") { _, _ ->
                auth.signOut()

                // ✅ Recargar la actividad para mostrar el botón de login
                recreate()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
}