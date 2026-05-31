package com.morillo.campinaconnect.comercios

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.morillo.campinaconnect.R
import com.morillo.campinaconnect.data.Session
import com.morillo.campinaconnect.model.Comercio
import java.util.Locale

class ComerciosFragment : Fragment() {

    private lateinit var adapter: ComerciosAdapter
    private lateinit var tvEmpty: TextView
    private lateinit var etBuscar: TextInputEditText

    // Lista completa cargada de Firestore. El filtro se hace en memoria sobre esta.
    private val todosLosComercios = mutableListOf<Comercio>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_comercios, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val rv = view.findViewById<RecyclerView>(R.id.rv_comercios)
        tvEmpty = view.findViewById(R.id.tv_empty)
        etBuscar = view.findViewById(R.id.et_buscar)
        val fab = view.findViewById<FloatingActionButton>(R.id.fab_nuevo)

        adapter = ComerciosAdapter(mutableListOf()) { comercio ->
            startActivity(
                Intent(requireContext(), DetalleComercioActivity::class.java)
                    .putExtra("comercioId", comercio.id)
            )
        }
        rv.layoutManager = LinearLayoutManager(requireContext())
        rv.adapter = adapter

        // Listener del buscador: filtra al escribir
        etBuscar.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                aplicarFiltro(s?.toString().orEmpty())
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        // FAB visible solo para Comerciantes
        if (Session.currentUser?.esComercio == true) {
            fab.visibility = View.VISIBLE
            fab.setOnClickListener {
                startActivity(Intent(requireContext(), NuevoComercioActivity::class.java))
            }
        }

        cargarComercios()
    }

    override fun onResume() {
        super.onResume()
        cargarComercios()
    }

    private fun cargarComercios() {
        FirebaseFirestore.getInstance()
            .collection("comercios")
            .orderBy("nombre", Query.Direction.ASCENDING)
            .get()
            .addOnSuccessListener { snapshot ->
                val lista = snapshot.documents.mapNotNull { doc ->
                    doc.toObject(Comercio::class.java)?.copy(id = doc.id)
                }
                todosLosComercios.clear()
                todosLosComercios.addAll(lista)
                aplicarFiltro(etBuscar.text?.toString().orEmpty())
            }
            .addOnFailureListener {
                todosLosComercios.clear()
                aplicarFiltro("")
            }
    }

    /**
     * Filtra la lista en memoria por nombre o tipo (case-insensitive)
     * y actualiza el adapter + estado de "empty".
     */
    private fun aplicarFiltro(consulta: String) {
        val q = consulta.trim().lowercase(Locale.getDefault())
        val filtrada = if (q.isEmpty()) {
            todosLosComercios.toList()
        } else {
            todosLosComercios.filter { c ->
                c.nombre.lowercase(Locale.getDefault()).contains(q) ||
                c.tipo.lowercase(Locale.getDefault()).contains(q)
            }
        }
        adapter.reemplazar(filtrada)

        when {
            todosLosComercios.isEmpty() -> {
                tvEmpty.text = getString(R.string.comercios_empty)
                tvEmpty.visibility = View.VISIBLE
            }
            filtrada.isEmpty() -> {
                tvEmpty.text = getString(R.string.comercios_empty_buscar)
                tvEmpty.visibility = View.VISIBLE
            }
            else -> {
                tvEmpty.visibility = View.GONE
            }
        }
    }
}
