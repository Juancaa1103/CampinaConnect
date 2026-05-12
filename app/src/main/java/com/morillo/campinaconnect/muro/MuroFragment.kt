package com.morillo.campinaconnect.muro

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.morillo.campinaconnect.R
import com.morillo.campinaconnect.data.Session
import com.morillo.campinaconnect.model.Publicacion

class MuroFragment : Fragment() {

    private lateinit var adapter: PublicacionesAdapter
    private lateinit var tvEmpty: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_muro, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val rv = view.findViewById<RecyclerView>(R.id.rv_muro)
        tvEmpty = view.findViewById(R.id.tv_empty)
        val fab = view.findViewById<FloatingActionButton>(R.id.fab_nueva)

        adapter = PublicacionesAdapter(mutableListOf())
        rv.layoutManager = LinearLayoutManager(requireContext())
        rv.adapter = adapter

        if (Session.currentUser?.esComercio == true) {
            fab.visibility = View.VISIBLE
            fab.setOnClickListener {
                startActivity(Intent(requireContext(), NuevaPublicacionActivity::class.java))
            }
        }

        cargarPublicaciones()
    }

    override fun onResume() {
        super.onResume()
        cargarPublicaciones()
    }

    private fun cargarPublicaciones() {
        FirebaseFirestore.getInstance().collection("publicaciones")
            .orderBy("fecha", Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener { snapshot ->
                val lista = snapshot.documents.mapNotNull { doc ->
                    doc.toObject(Publicacion::class.java)?.copy(id = doc.id)
                }
                adapter.reemplazar(lista)
                tvEmpty.visibility = if (lista.isEmpty()) View.VISIBLE else View.GONE
            }
            .addOnFailureListener {
                tvEmpty.visibility = View.VISIBLE
            }
    }
}
