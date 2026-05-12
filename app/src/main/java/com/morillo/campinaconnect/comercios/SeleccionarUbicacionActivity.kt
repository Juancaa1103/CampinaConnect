package com.morillo.campinaconnect.comercios

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions
import com.morillo.campinaconnect.R

/**
 * Selector visual de ubicación. El usuario toca o arrastra el marcador
 * y devuelve las coordenadas a la Activity que la llamó vía setResult.
 *
 * Extras de entrada (opcionales): "lat" y "lng" para precargar posición.
 * Extras de salida: "lat" (double) y "lng" (double).
 */
class SeleccionarUbicacionActivity : AppCompatActivity(), OnMapReadyCallback {

    private val azuaga = LatLng(38.2531, -5.6736)
    private var marker: Marker? = null
    private var googleMap: GoogleMap? = null

    companion object {
        const val EXTRA_LAT = "lat"
        const val EXTRA_LNG = "lng"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_seleccionar_ubicacion)

        findViewById<TextView>(R.id.tv_header_title).text = "Seleccionar ubicación"

        val mapFragment =
            supportFragmentManager.findFragmentById(R.id.map_fragment) as SupportMapFragment
        mapFragment.getMapAsync(this)

        findViewById<Button>(R.id.btn_confirmar).setOnClickListener {
            val pos = marker?.position ?: azuaga
            setResult(Activity.RESULT_OK, Intent().apply {
                putExtra(EXTRA_LAT, pos.latitude)
                putExtra(EXTRA_LNG, pos.longitude)
            })
            finish()
        }
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map
        map.uiSettings.isZoomControlsEnabled = true

        val inicial = LatLng(
            intent.getDoubleExtra(EXTRA_LAT, azuaga.latitude),
            intent.getDoubleExtra(EXTRA_LNG, azuaga.longitude)
        )
        marker = map.addMarker(
            MarkerOptions()
                .position(inicial)
                .draggable(true)
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN))
                .title("Ubicación del comercio")
        )
        map.moveCamera(CameraUpdateFactory.newLatLngZoom(inicial, 15f))

        map.setOnMapClickListener { latLng ->
            marker?.position = latLng
        }
    }
}
