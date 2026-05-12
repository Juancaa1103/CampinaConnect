package com.morillo.campinaconnect.model

import com.google.firebase.Timestamp

data class Comercio(
    val id: String = "",
    val nombre: String = "",
    val tipo: String = "",
    val direccion: String = "",
    val descripcion: String = "",
    val telefono: String = "",
    val latitud: Double = 0.0,
    val longitud: Double = 0.0,
    val dueno: String = "",
    val logoUrl: String = "",
    val creadoEn: Timestamp? = null
)
