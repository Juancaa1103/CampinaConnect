package com.morillo.campinaconnect.comercios

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.morillo.campinaconnect.R
import com.morillo.campinaconnect.model.Comercio

class ComerciosAdapter(
    private val items: MutableList<Comercio>,
    private val onClick: (Comercio) -> Unit
) : RecyclerView.Adapter<ComerciosAdapter.VH>() {

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val logo: ImageView = view.findViewById(R.id.iv_logo)
        val nombre: TextView = view.findViewById(R.id.tv_nombre)
        val tipo: TextView = view.findViewById(R.id.tv_tipo)
        val direccion: TextView = view.findViewById(R.id.tv_direccion)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_comercio, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val c = items[position]
        holder.nombre.text = c.nombre
        holder.tipo.text = c.tipo
        holder.direccion.text = c.direccion
        if (c.logoUrl.isNotBlank()) {
            Glide.with(holder.logo).load(c.logoUrl).centerCrop().into(holder.logo)
        } else {
            holder.logo.setImageResource(R.drawable.ic_comercios)
        }
        holder.itemView.setOnClickListener { onClick(c) }
    }

    override fun getItemCount(): Int = items.size

    fun reemplazar(nuevos: List<Comercio>) {
        items.clear()
        items.addAll(nuevos)
        notifyDataSetChanged()
    }
}
