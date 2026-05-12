package com.morillo.campinaconnect.muro

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import com.morillo.campinaconnect.R
import com.morillo.campinaconnect.data.Session
import com.morillo.campinaconnect.model.Comercio

class NuevaPublicacionActivity : AppCompatActivity() {

    private var imagenUri: Uri? = null
    private lateinit var ivPreview: ImageView
    private val misComercios = mutableListOf<Comercio>()

    private val pickImage = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            imagenUri = result.data?.data
            imagenUri?.let {
                ivPreview.visibility = ImageView.VISIBLE
                Glide.with(this).load(it).centerCrop().into(ivPreview)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_nueva_publicacion)

        findViewById<android.widget.TextView>(R.id.tv_header_title).text = getString(R.string.muro_nueva)

        ivPreview = findViewById(R.id.iv_imagen_preview)
        val spComercio = findViewById<Spinner>(R.id.sp_comercio)
        val etTexto = findViewById<EditText>(R.id.et_texto)
        val btnImagen = findViewById<Button>(R.id.btn_imagen)
        val btnPublicar = findViewById<Button>(R.id.btn_publicar)

        val uid = Session.currentUser?.uid
        if (uid == null) {
            finish()
            return
        }

        // Cargar comercios del usuario
        FirebaseFirestore.getInstance().collection("comercios")
            .whereEqualTo("dueno", uid)
            .get()
            .addOnSuccessListener { snap ->
                misComercios.clear()
                misComercios.addAll(snap.documents.mapNotNull {
                    it.toObject(Comercio::class.java)?.copy(id = it.id)
                })
                if (misComercios.isEmpty()) {
                    Toast.makeText(this, "Primero registra un comercio", Toast.LENGTH_LONG).show()
                    finish()
                    return@addOnSuccessListener
                }
                val nombres = misComercios.map { it.nombre }
                spComercio.adapter = ArrayAdapter(
                    this, android.R.layout.simple_spinner_dropdown_item, nombres
                )
            }

        btnImagen.setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK)
            intent.type = "image/*"
            pickImage.launch(intent)
        }

        btnPublicar.setOnClickListener {
            val texto = etTexto.text.toString().trim()
            if (texto.isEmpty()) {
                Toast.makeText(this, "Escribe algo antes de publicar", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val comercio = misComercios.getOrNull(spComercio.selectedItemPosition) ?: return@setOnClickListener
            btnPublicar.isEnabled = false
            if (imagenUri != null) {
                val ref = FirebaseStorage.getInstance().reference
                    .child("publicaciones/${System.currentTimeMillis()}_${uid}.jpg")
                ref.putFile(imagenUri!!)
                    .continueWithTask { ref.downloadUrl }
                    .addOnSuccessListener { uri -> publicar(comercio, texto, uri.toString()) }
                    .addOnFailureListener { publicar(comercio, texto, "") }
            } else {
                publicar(comercio, texto, "")
            }
        }
    }

    private fun publicar(comercio: Comercio, texto: String, imagenUrl: String) {
        val data = hashMapOf(
            "comercioId" to comercio.id,
            "comercioNombre" to comercio.nombre,
            "texto" to texto,
            "imagenUrl" to imagenUrl,
            "fecha" to Timestamp.now(),
            "likes" to 0,
            "likedBy" to emptyList<String>()
        )
        FirebaseFirestore.getInstance().collection("publicaciones")
            .add(data)
            .addOnSuccessListener {
                Toast.makeText(this, "Publicación creada", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }
}
