package com.morillo.campinaconnect.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.morillo.campinaconnect.model.User

/**
 * Cache simple de la información del usuario autenticado.
 * Se rellena tras login y se consulta desde Fragments sin volver a leer Firestore.
 */
object Session {
    var currentUser: User? = null
        private set

    fun cargarDesdeFirestore(onLoaded: (User?) -> Unit) {
        val auth = FirebaseAuth.getInstance()
        val uid = auth.currentUser?.uid
        if (uid == null) {
            currentUser = null
            onLoaded(null)
            return
        }
        FirebaseFirestore.getInstance()
            .collection("users")
            .document(uid)
            .get()
            .addOnSuccessListener { doc ->
                val user = doc.toObject(User::class.java)
                currentUser = user
                onLoaded(user)
            }
            .addOnFailureListener {
                currentUser = null
                onLoaded(null)
            }
    }

    fun cerrar() {
        currentUser = null
        FirebaseAuth.getInstance().signOut()
    }
}
