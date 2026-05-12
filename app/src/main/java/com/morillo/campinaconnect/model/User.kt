package com.morillo.campinaconnect.model

data class User(
    val uid: String = "",
    val nombre: String = "",
    val email: String = "",
    val rol: String = ROL_CLIENTE
) {
    val esComercio: Boolean get() = rol == ROL_COMERCIO

    companion object {
        const val ROL_CLIENTE = "Cliente"
        const val ROL_COMERCIO = "Comercio"
    }
}
