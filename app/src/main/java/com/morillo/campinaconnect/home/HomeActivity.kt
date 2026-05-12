package com.morillo.campinaconnect.home

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.morillo.campinaconnect.MainActivity
import com.morillo.campinaconnect.R
import com.morillo.campinaconnect.comercios.ComerciosFragment
import com.morillo.campinaconnect.data.Session
import com.morillo.campinaconnect.map.MapFragment
import com.morillo.campinaconnect.muro.MuroFragment
import com.morillo.campinaconnect.perfil.PerfilFragment

class HomeActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        // Si no hay sesión cargada, intentar recuperarla; si falla, volver a login
        if (Session.currentUser == null) {
            Session.cargarDesdeFirestore { user ->
                if (user == null) {
                    irALogin()
                } else {
                    inicializarUi()
                }
            }
        } else {
            inicializarUi()
        }
    }

    private fun inicializarUi() {
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_nav)

        bottomNav.setOnItemSelectedListener { item ->
            val fragment: Fragment = when (item.itemId) {
                R.id.nav_mapa -> MapFragment()
                R.id.nav_comercios -> ComerciosFragment()
                R.id.nav_muro -> MuroFragment()
                R.id.nav_perfil -> PerfilFragment()
                else -> MapFragment()
            }
            cargarFragment(fragment)
            true
        }

        // Tab inicial
        if (supportFragmentManager.findFragmentById(R.id.fragment_container) == null) {
            cargarFragment(MapFragment())
            bottomNav.selectedItemId = R.id.nav_mapa
        }
    }

    private fun cargarFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }

    private fun irALogin() {
        startActivity(Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
        })
        finish()
    }
}
