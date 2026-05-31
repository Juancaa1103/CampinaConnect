package com.morillo.campinaconnect

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.morillo.campinaconnect.auth.RegisterActivity
import com.morillo.campinaconnect.data.Session
import com.morillo.campinaconnect.home.HomeActivity

class MainActivity : AppCompatActivity() {
    private lateinit var auth: FirebaseAuth

    private fun isValidEmail(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        // Cambia del tema de splash al tema normal de la app
        // (el splash se muestra durante la inicialización del proceso).
        setTheme(R.style.Theme_CampinaConnect)
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        auth = FirebaseAuth.getInstance()

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Autologin: si ya hay sesión Firebase activa, cargar perfil y saltar a Home
        if (auth.currentUser != null) {
            Session.cargarDesdeFirestore { user ->
                if (user != null) irAHome()
            }
        }

        val emailField = findViewById<EditText>(R.id.etEmail)
        val passwordField = findViewById<EditText>(R.id.etPassword)
        val loginButton = findViewById<Button>(R.id.btnLogin)
        val tvGoToRegister = findViewById<TextView>(R.id.tvGoToRegister)

        loginButton.setOnClickListener {
            val email = emailField.text.toString().trim()
            val pass = passwordField.text.toString()

            if (email.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, R.string.login_fields_required, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (!isValidEmail(email)) {
                Toast.makeText(this, "Correo no válido", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            loginButton.isEnabled = false
            auth.signInWithEmailAndPassword(email, pass)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        Session.cargarDesdeFirestore { user ->
                            if (user != null) {
                                Toast.makeText(this, R.string.login_welcome, Toast.LENGTH_SHORT).show()
                                irAHome()
                            } else {
                                loginButton.isEnabled = true
                                Toast.makeText(
                                    this,
                                    "No se pudo cargar tu perfil. Vuelve a intentarlo.",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                    } else {
                        loginButton.isEnabled = true
                        Toast.makeText(
                            this,
                            "Error: ${task.exception?.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
        }

        tvGoToRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun irAHome() {
        startActivity(Intent(this, HomeActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
        })
        finish()
    }
}
