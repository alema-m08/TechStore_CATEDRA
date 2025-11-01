package com.example.catedra_dsm.welcome

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.example.catedra_dsm.R
import com.example.catedra_dsm.auth.LoginActivity
import com.example.catedra_dsm.home.HomeActivity

class WelcomeActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_welcome)

        // Botón Explorar Ahora - Va a Home
        findViewById<Button>(R.id.btnExplore).setOnClickListener {
            val intent = Intent(this, HomeActivity::class.java)
            startActivity(intent)
        }

        // Botón Registro/Ingreso - Va a Login
        findViewById<Button>(R.id.btnRegisterLogin).setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
        }
    }
}