package com.morillo.campinaconnect.model

import com.google.firebase.Timestamp

data class Publicacion(
    val id: String = "",
    val comercioId: String = "",
    val comercioNombre: String = "",
    val texto: String = "",
    val imagenUrl: String = "",
    val videoUrl: String = "",
    val fecha: Timestamp? = null,
    val likes: Int = 0,
    val likedBy: List<String> = emptyList()
)
