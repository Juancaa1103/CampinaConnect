package com.morillo.campinaconnect.map

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.material.progressindicator.CircularProgressIndicator
import com.google.firebase.firestore.FirebaseFirestore
import com.morillo.campinaconnect.R
import com.morillo.campinaconnect.model.Comercio

class MapFragment : Fragment(), OnMapReadyCallback {

    private var googleMap: GoogleMap? = null
    private var progress: CircularProgressIndicator? = null

    private val azuaga = LatLng(38.2531, -5.6736)

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_map, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        progress = view.findViewById(R.id.progress)
        val mapFragment = childFragmentManager.findFragmentById(R.id.map_fragment) as? SupportMapFragment
        mapFragment?.getMapAsync(this)
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map
        map.uiSettings.isZoomControlsEnabled = true
        map.moveCamera(CameraUpdateFactory.newLatLngZoom(azuaga, 14.5f))
        cargarComercios()
    }

    private fun cargarComercios() {
        FirebaseFirestore.getInstance()
            .collection("comercios")
            .get()
            .addOnSuccessListener { snapshot ->
                progress?.visibility = View.GONE
                snapshot.documents.forEach { doc ->
                    val comercio = doc.toObject(Comercio::class.java)?.copy(id = doc.id)
                    comercio?.let { addMarker(it) }
                }
            }
            .addOnFailureListener {
                progress?.visibility = View.GONE
            }
    }

    private fun addMarker(c: Comercio) {
        if (c.latitud == 0.0 && c.longitud == 0.0) return
        googleMap?.addMarker(
            MarkerOptions()
                .position(LatLng(c.latitud, c.longitud))
                .title(c.nombre)
                .snippet("${c.tipo} • ${c.direccion}")
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN))
        )?.tag = c.id
    }
}
