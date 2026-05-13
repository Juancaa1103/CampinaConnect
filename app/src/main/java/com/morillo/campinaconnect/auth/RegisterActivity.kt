package com.morillo.campinaconnect.auth

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.firestore.FirebaseFirestore
import com.morillo.campinaconnect.MainActivity
import com.morillo.campinaconnect.R

class RegisterActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_register)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        val etNombre = findViewById<EditText>(R.id.etNombre)
        val etEmail = findViewById<EditText>(R.id.etEmailRegistro)
        val etPass = findViewById<EditText>(R.id.etPassRegistro)
        val spinnerRol = findViewById<Spinner>(R.id.spinnerRol)
        val btnRegistrar = findViewById<Button>(R.id.btnRegistrar)

        // 1. REFERENCIA EL BOTÓN VOLVER (Asegúrate de que este ID existe en tu XML)
        val btnVolver = findViewById<Button>(R.id.btnVolver)

        val adapter = ArrayAdapter.createFromResource(
            this,
            R.array.roles_array,
            android.R.layout.simple_spinner_item
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerRol.adapter = adapter

        btnRegistrar.setOnClickListener {
            val nombre = etNombre.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val pass = etPass.text.toString()
            val rol = spinnerRol.selectedItem.toString()

            if (nombre.isEmpty() || email.isEmpty() || pass.length < 6) {
                Toast.makeText(this, getString(R.string.register_validation_error), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (spinnerRol.selectedItemPosition == 0) {
                Toast.makeText(this, getString(R.string.register_select_role), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            registrarUsuario(email, pass, nombre, rol)
        }

        // 2. CONFIGURA EL CLICK DENTRO DE ONCREATE
        btnVolver.setOnClickListener {
            finish()
        }
    } // AQUÍ CIERRA ONCREATE

    // 3. LA FUNCIÓN ESTÁ BIEN DECLARADA AQUÍ (ES UN MIEMBRO DE LA CLASE)
    private fun registrarUsuario(email: String, pass: String, nombre: String, rol: String) {
        val btnRegistrar = findViewById<Button>(R.id.btnRegistrar)
        btnRegistrar.isEnabled = false

        this.auth.createUserWithEmailAndPassword(email, pass).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val userId = this.auth.currentUser?.uid ?: run {
                    Toast.makeText(this, "Error: no se obtuvo UID", Toast.LENGTH_LONG).show()
                    btnRegistrar.isEnabled = true
                    return@addOnCompleteListener
                }
                val userMap = hashMapOf(
                    "nombre" to nombre,
                    "email" to email,
                    "rol" to rol,
                    "uid" to userId
                )
                this.db.collection("users").document(userId).set(userMap)
                    .addOnSuccessListener {
                        Toast.makeText(this, "¡Bienvenido, $nombre!", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                    .addOnFailureListener { e ->
                        Log.e("RegisterActivity", "Firestore error", e)
                        val msg = when {
                            e.message?.contains("PERMISSION_DENIED") == true ->
                                "Error: Reglas de Firestore denegadas. Consulta FIREBASE_SETUP.md"
                            e.message?.contains("UNAVAILABLE") == true ->
                                "Error: Sin conexión a internet"
                            else -> "Error DB: ${e.message}"
                        }
                        Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
                        btnRegistrar.isEnabled = true
                    }
            } else {
                Log.e("RegisterActivity", "Auth error", task.exception)
                val msg = when (val ex = task.exception) {
                    is FirebaseAuthException -> when (ex.errorCode) {
                        "ERROR_EMAIL_ALREADY_IN_USE" -> "Ese email ya está registrado"
                        "ERROR_WEAK_PASSWORD" -> "Contraseña demasiado débil"
                        "ERROR_INVALID_EMAIL" -> "Email no válido"
                        "ERROR_NETWORK_REQUEST_FAILED" -> "Sin conexión a internet"
                        else -> "Error auth (${ex.errorCode}): ${ex.message}"
                    }
                    else -> "Error: ${ex?.message}"
                }
                Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
                btnRegistrar.isEnabled = true
            }
        }
    }
}