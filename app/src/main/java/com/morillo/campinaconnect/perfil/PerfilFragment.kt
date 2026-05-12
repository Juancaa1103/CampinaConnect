package com.morillo.campinaconnect.perfil

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.morillo.campinaconnect.MainActivity
import com.morillo.campinaconnect.R
import com.morillo.campinaconnect.data.Session
import com.morillo.campinaconnect.model.User

class PerfilFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_perfil, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val tvNombre = view.findViewById<TextView>(R.id.tv_nombre)
        val tvEmail = view.findViewById<TextView>(R.id.tv_email)
        val tvRol = view.findViewById<TextView>(R.id.tv_rol)
        val btnCerrar = view.findViewById<Button>(R.id.btn_cerrar)

        val user = Session.currentUser
        tvNombre.text = user?.nombre ?: ""
        tvEmail.text = user?.email ?: ""
        tvRol.text = if (user?.rol == User.ROL_COMERCIO) {
            getString(R.string.perfil_rol_comercio)
        } else {
            getString(R.string.perfil_rol_cliente)
        }

        btnCerrar.setOnClickListener {
            Session.cerrar()
            startActivity(Intent(requireContext(), MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK
            })
            requireActivity().finish()
        }
    }
}
