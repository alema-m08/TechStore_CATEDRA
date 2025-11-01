package com.example.catedra_dsm.auth

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.catedra_dsm.R
import com.example.catedra_dsm.home.HomeActivity
import com.example.catedra_dsm.welcome.WelcomeActivity
import com.google.android.material.tabs.TabLayout
import com.google.android.material.textfield.TextInputLayout
import com.google.firebase.auth.FirebaseAuth

class LoginActivity : AppCompatActivity() {

    private val auth = FirebaseAuth.getInstance()
    private var isLoginMode = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        setupTabs()
        setupButtons()
    }

    private fun setupTabs() {
        val tabLayout = findViewById<TabLayout>(R.id.tabLayout)
        val tilName = findViewById<TextInputLayout>(R.id.tilName)
        val tilConfirmPassword = findViewById<TextInputLayout>(R.id.tilConfirmPassword)
        val tvForgotPassword = findViewById<TextView>(R.id.tvForgotPassword)
        val btnAuth = findViewById<Button>(R.id.btnAuth)

        tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                when (tab?.position) {
                    0 -> {
                        // Modo Login
                        isLoginMode = true
                        tilName.visibility = View.GONE
                        tilConfirmPassword.visibility = View.GONE
                        tvForgotPassword.visibility = View.VISIBLE
                        btnAuth.text = "Iniciar sesión"
                    }
                    1 -> {
                        // Modo Registro
                        isLoginMode = false
                        tilName.visibility = View.VISIBLE
                        tilConfirmPassword.visibility = View.VISIBLE
                        tvForgotPassword.visibility = View.GONE
                        btnAuth.text = "Registrarse"
                    }
                }
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
    }

    private fun setupButtons() {
        findViewById<Button>(R.id.btnAuth).setOnClickListener {
            if (isLoginMode) {
                performLogin()
            } else {
                performRegister()
            }
        }

        // ✅ ARREGLADO: Ir a WelcomeActivity en lugar de solo finish()
        findViewById<TextView>(R.id.tvGoHome).setOnClickListener {
            val intent = Intent(this, WelcomeActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }

    private fun performLogin() {
        val email = findViewById<EditText>(R.id.etEmail).text.toString().trim()
        val password = findViewById<EditText>(R.id.etPassword).text.toString().trim()

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show()
            return
        }

        // ✅ VALIDACIÓN DE EMAIL
        if (!isValidEmail(email)) {
            Toast.makeText(this, "Ingresa un correo electrónico válido", Toast.LENGTH_SHORT).show()
            return
        }

        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener {
                Toast.makeText(this, "¡Bienvenido!", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, HomeActivity::class.java))
                finish()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Error: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun performRegister() {
        val name = findViewById<EditText>(R.id.etName).text.toString().trim()
        val email = findViewById<EditText>(R.id.etEmail).text.toString().trim()
        val password = findViewById<EditText>(R.id.etPassword).text.toString().trim()
        val confirmPassword = findViewById<EditText>(R.id.etConfirmPassword).text.toString().trim()

        // Validaciones
        if (name.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show()
            return
        }

        // ✅ VALIDACIÓN DE EMAIL
        if (!isValidEmail(email)) {
            Toast.makeText(this, "Ingresa un correo electrónico válido", Toast.LENGTH_SHORT).show()
            return
        }

        if (password != confirmPassword) {
            Toast.makeText(this, "Las contraseñas no coinciden", Toast.LENGTH_SHORT).show()
            return
        }

        if (password.length < 6) {
            Toast.makeText(this, "La contraseña debe tener al menos 6 caracteres", Toast.LENGTH_SHORT).show()
            return
        }

        // Crear usuario en Firebase
        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener {
                Toast.makeText(this, "¡Cuenta creada exitosamente!", Toast.LENGTH_SHORT).show()

                // ✅ ARREGLADO: Ir a WelcomeActivity en lugar de cerrar
                val intent = Intent(this, WelcomeActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Error: ${it.message}", Toast.LENGTH_LONG).show()
            }
    }

    // VALIDACON DE EMAIL
    private fun isValidEmail(email: String): Boolean {
        // Verificar formato básico
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            return false
        }

        // Verificar que tenga al menos 3 caracteres antes del @
        val atIndex = email.indexOf('@')
        if (atIndex < 3) {
            return false
        }

        // Verificar que el dominio tenga al menos 3 caracteres y un punto
        val domain = email.substring(atIndex + 1)
        if (domain.length < 5) { // Ej: "a.co" = 4 caracteres (mínimo)
            return false
        }

        // Verificar que tenga un punto después del @
        if (!domain.contains(".")) {
            return false
        }

        // Verificar que no empiece con punto después del @
        if (domain.startsWith(".")) {
            return false
        }

        // Verificar que la extensión tenga al menos 2 caracteres
        val lastDotIndex = domain.lastIndexOf('.')
        val extension = domain.substring(lastDotIndex + 1)
        if (extension.length < 2) {
            return false
        }

        // Verificar que el dominio tenga al menos 2 caracteres antes del punto
        val domainName = domain.substring(0, lastDotIndex)
        if (domainName.length < 2) {
            return false
        }

        return true
    }
}