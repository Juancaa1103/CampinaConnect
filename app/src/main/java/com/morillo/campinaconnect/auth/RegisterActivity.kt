package com.morillo.campinaconnect.auth

import android.content.Intent
import android.os.Bundle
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
import com.google.firebase.firestore.FirebaseFirestore
import com.morillo.campinaconnect.MainActivity
import com.morillo.campinaconnect.R
// Se eliminó el import incompleto que tenías aquí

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
        this.auth.createUserWithEmailAndPassword(email, pass).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val userId = this.auth.currentUser?.uid
                val userMap = hashMapOf(
                    "nombre" to nombre,
                    "email" to email,
                    "rol" to rol,
                    "uid" to userId
                )

                if (userId != null) {
                    this.db.collection("users").document(userId).set(userMap)
                        .addOnSuccessListener {
                            Toast.makeText(this, "¡Bienvenido, $nombre!", Toast.LENGTH_SHORT).show()
                            finish()
                        }
                        .addOnFailureListener { e ->
                            Toast.makeText(this, "Error en DB: ${e.message}", Toast.LENGTH_SHORT).show()
                        }
                }
            } else {
                Toast.makeText(this, "Error: ${task.exception?.message}", Toast.LENGTH_LONG).show()
            }
        }
    }
}