package com.morillo.campinaconnect.comercios

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.google.firebase.firestore.FirebaseFirestore
import com.morillo.campinaconnect.R
import com.morillo.campinaconnect.model.Comercio

class DetalleComercioActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detalle_comercio)

        val comercioId = intent.getStringExtra("comercioId")
        if (comercioId.isNullOrBlank()) {
            Toast.makeText(this, "Comercio no encontrado", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        findViewById<TextView>(R.id.tv_header_title).text = "Detalle del comercio"

        val ivLogo = findViewById<ImageView>(R.id.iv_logo)
        val tvNombre = findViewById<TextView>(R.id.tv_nombre)
        val tvTipo = findViewById<TextView>(R.id.tv_tipo)
        val tvDireccion = findViewById<TextView>(R.id.tv_direccion)
        val tvTelefono = findViewById<TextView>(R.id.tv_telefono)
        val tvDescripcion = findViewById<TextView>(R.id.tv_descripcion)

        FirebaseFirestore.getInstance().collection("comercios").document(comercioId)
            .get()
            .addOnSuccessListener { doc ->
                val c = doc.toObject(Comercio::class.java) ?: return@addOnSuccessListener
                tvNombre.text = c.nombre
                tvTipo.text = c.tipo
                tvDireccion.text = c.direccion
                tvTelefono.text = c.telefono
                tvDescripcion.text = c.descripcion
                if (c.logoUrl.isNotBlank()) {
                    Glide.with(this).load(c.logoUrl).centerCrop().into(ivLogo)
                } else {
                    ivLogo.setImageResource(R.drawable.ic_comercios)
                }
                tvTelefono.setOnClickListener {
                    if (c.telefono.isNotBlank()) {
                        startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${c.telefono}")))
                    }
                }
            }
    }
}
