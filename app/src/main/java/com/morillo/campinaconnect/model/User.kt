package com.morillo.campinaconnect.model

data class User(
    val uid: String = "",
    val nombre: String = "",
    val email: String = "",
    val rol: String = "CLIENTE" // Puede ser CLIENTE o COMERCIANTE
)