package com.morillo.campinaconnect.comercios

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.morillo.campinaconnect.R
import com.morillo.campinaconnect.model.Comercio
import com.morillo.campinaconnect.model.Publicacion
import com.morillo.campinaconnect.muro.PublicacionesAdapter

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
        val rvPublicaciones = findViewById<RecyclerView>(R.id.rv_publicaciones)
        val tvPublicacionesEmpty = findViewById<TextView>(R.id.tv_publicaciones_empty)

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
                    Glide.with(this).load(c.logoUrl).into(ivLogo)
                } else {
                    ivLogo.setImageResource(R.drawable.ic_comercios)
                }
                tvTelefono.setOnClickListener {
                    if (c.telefono.isNotBlank()) {
                        startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${c.telefono}")))
                    }
                }
            }

        // Feed de publicaciones del comercio
        val adapter = PublicacionesAdapter(mutableListOf())
        rvPublicaciones.layoutManager = LinearLayoutManager(this)
        rvPublicaciones.adapter = adapter

        FirebaseFirestore.getInstance().collection("publicaciones")
            .whereEqualTo("comercioId", comercioId)
            .orderBy("fecha", Query.Direction.DESCENDING)
            .limit(10)
            .get()
            .addOnSuccessListener { snap ->
                val lista = snap.documents.mapNotNull { d ->
                    d.toObject(Publicacion::class.java)?.copy(id = d.id)
                }
                if (lista.isEmpty()) {
                    tvPublicacionesEmpty.visibility = View.VISIBLE
                    rvPublicaciones.visibility = View.GONE
                } else {
                    tvPublicacionesEmpty.visibility = View.GONE
                    rvPublicaciones.visibility = View.VISIBLE
                    adapter.reemplazar(lista)
                }
            }
            .addOnFailureListener {
                tvPublicacionesEmpty.visibility = View.VISIBLE
                rvPublicaciones.visibility = View.GONE
            }
    }
}
