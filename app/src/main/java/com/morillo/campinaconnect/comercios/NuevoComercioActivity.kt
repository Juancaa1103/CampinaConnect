package com.morillo.campinaconnect.comercios

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import com.morillo.campinaconnect.R
import com.morillo.campinaconnect.data.Session

class NuevoComercioActivity : AppCompatActivity() {

    private lateinit var ivLogo: ImageView
    private lateinit var tvUbicacionEstado: TextView
    private var logoUri: Uri? = null
    private var latitudSeleccionada: Double = 0.0
    private var longitudSeleccionada: Double = 0.0
    private var ubicacionSeleccionada = false

    private val pickImage = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            logoUri = result.data?.data
            logoUri?.let {
                Glide.with(this).load(it).centerCrop().into(ivLogo)
            }
        }
    }

    private val pickLocation = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val data = result.data ?: return@registerForActivityResult
            latitudSeleccionada = data.getDoubleExtra(SeleccionarUbicacionActivity.EXTRA_LAT, 0.0)
            longitudSeleccionada = data.getDoubleExtra(SeleccionarUbicacionActivity.EXTRA_LNG, 0.0)
            ubicacionSeleccionada = true
            tvUbicacionEstado.text = String.format(
                "Lat %.5f · Lng %.5f", latitudSeleccionada, longitudSeleccionada
            )
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_nuevo_comercio)

        findViewById<TextView>(R.id.tv_header_title).text = getString(R.string.comercios_nuevo)

        ivLogo = findViewById(R.id.iv_logo_preview)
        tvUbicacionEstado = findViewById(R.id.tv_ubicacion_estado)

        val btnLogo = findViewById<Button>(R.id.btn_logo)
        val btnUbicacion = findViewById<Button>(R.id.btn_seleccionar_ubicacion)
        val btnGuardar = findViewById<Button>(R.id.btn_guardar)

        val etNombre = findViewById<EditText>(R.id.et_nombre)
        val etTipo = findViewById<EditText>(R.id.et_tipo)
        val etDir = findViewById<EditText>(R.id.et_direccion)
        val etTel = findViewById<EditText>(R.id.et_telefono)
        val etDesc = findViewById<EditText>(R.id.et_descripcion)

        btnLogo.setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK).apply { type = "image/*" }
            pickImage.launch(intent)
        }

        btnUbicacion.setOnClickListener {
            val intent = Intent(this, SeleccionarUbicacionActivity::class.java).apply {
                if (ubicacionSeleccionada) {
                    putExtra(SeleccionarUbicacionActivity.EXTRA_LAT, latitudSeleccionada)
                    putExtra(SeleccionarUbicacionActivity.EXTRA_LNG, longitudSeleccionada)
                }
            }
            pickLocation.launch(intent)
        }

        btnGuardar.setOnClickListener {
            val nombre = etNombre.text.toString().trim()
            val tipo = etTipo.text.toString().trim()
            val direccion = etDir.text.toString().trim()
            val telefono = etTel.text.toString().trim()
            val descripcion = etDesc.text.toString().trim()

            if (nombre.isEmpty() || tipo.isEmpty() || direccion.isEmpty()) {
                Toast.makeText(this, "Nombre, tipo y dirección son obligatorios", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (!ubicacionSeleccionada) {
                Toast.makeText(this, "Selecciona la ubicación en el mapa", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val uid = Session.currentUser?.uid ?: run {
                Toast.makeText(this, "Sesión no válida", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            btnGuardar.isEnabled = false
            if (logoUri != null) {
                val ref = FirebaseStorage.getInstance().reference
                    .child("comercios_logos/${System.currentTimeMillis()}_${uid}.jpg")
                ref.putFile(logoUri!!)
                    .continueWithTask { ref.downloadUrl }
                    .addOnSuccessListener { uri ->
                        guardarComercio(
                            nombre, tipo, direccion, telefono, descripcion,
                            latitudSeleccionada, longitudSeleccionada, uri.toString(), uid
                        )
                    }
                    .addOnFailureListener {
                        guardarComercio(
                            nombre, tipo, direccion, telefono, descripcion,
                            latitudSeleccionada, longitudSeleccionada, "", uid
                        )
                    }
            } else {
                guardarComercio(
                    nombre, tipo, direccion, telefono, descripcion,
                    latitudSeleccionada, longitudSeleccionada, "", uid
                )
            }
        }
    }

    private fun guardarComercio(
        nombre: String, tipo: String, direccion: String, telefono: String,
        descripcion: String, lat: Double, lng: Double, logoUrl: String, uid: String
    ) {
        val data = hashMapOf(
            "nombre" to nombre,
            "tipo" to tipo,
            "direccion" to direccion,
            "telefono" to telefono,
            "descripcion" to descripcion,
            "latitud" to lat,
            "longitud" to lng,
            "logoUrl" to logoUrl,
            "dueno" to uid,
            "creadoEn" to Timestamp.now()
        )
        FirebaseFirestore.getInstance().collection("comercios")
            .add(data)
            .addOnSuccessListener {
                Toast.makeText(this, "Comercio guardado", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }
}
