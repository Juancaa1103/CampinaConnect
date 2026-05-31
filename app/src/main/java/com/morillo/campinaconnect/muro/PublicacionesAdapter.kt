package com.morillo.campinaconnect.muro

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.MediaController
import android.widget.TextView
import android.widget.VideoView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.morillo.campinaconnect.R
import com.morillo.campinaconnect.data.Session
import com.morillo.campinaconnect.model.Publicacion
import java.text.SimpleDateFormat
import java.util.Locale

class PublicacionesAdapter(
    private val items: MutableList<Publicacion>
) : RecyclerView.Adapter<PublicacionesAdapter.VH>() {

    private val df = SimpleDateFormat("d MMM yyyy · HH:mm", Locale.forLanguageTag("es-ES"))

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val comercio: TextView = view.findViewById(R.id.tv_comercio)
        val fecha: TextView = view.findViewById(R.id.tv_fecha)
        val texto: TextView = view.findViewById(R.id.tv_texto)
        val imagen: ImageView = view.findViewById(R.id.iv_imagen)
        val video: VideoView = view.findViewById(R.id.vv_video)
        val like: ImageView = view.findViewById(R.id.iv_like)
        val likes: TextView = view.findViewById(R.id.tv_likes)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_publicacion, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val p = items[position]
        holder.comercio.text = p.comercioNombre
        holder.fecha.text = p.fecha?.toDate()?.let { df.format(it) } ?: ""
        holder.texto.text = p.texto

        // Render condicional de la media: prioriza vídeo si existe, luego imagen.
        when {
            p.videoUrl.isNotBlank() -> {
                holder.imagen.visibility = View.GONE
                holder.video.visibility = View.VISIBLE
                holder.video.setVideoURI(Uri.parse(p.videoUrl))
                val controller = MediaController(holder.video.context).apply {
                    setAnchorView(holder.video)
                }
                holder.video.setMediaController(controller)
                holder.video.setOnPreparedListener { mp -> mp.isLooping = false }
            }
            p.imagenUrl.isNotBlank() -> {
                holder.video.visibility = View.GONE
                holder.imagen.visibility = View.VISIBLE
                Glide.with(holder.imagen).load(p.imagenUrl).into(holder.imagen)
            }
            else -> {
                holder.imagen.visibility = View.GONE
                holder.video.visibility = View.GONE
            }
        }

        holder.likes.text = p.likes.toString()
        holder.like.setOnClickListener { toggleLike(p, holder) }
    }

    private fun toggleLike(p: Publicacion, holder: VH) {
        val uid = Session.currentUser?.uid ?: return
        val ya = p.likedBy.contains(uid)
        val ref = FirebaseFirestore.getInstance().collection("publicaciones").document(p.id)
        if (ya) {
            ref.update(
                "likes", FieldValue.increment(-1),
                "likedBy", FieldValue.arrayRemove(uid)
            )
            val nuevo = p.copy(likes = p.likes - 1, likedBy = p.likedBy - uid)
            items[holder.bindingAdapterPosition] = nuevo
        } else {
            ref.update(
                "likes", FieldValue.increment(1),
                "likedBy", FieldValue.arrayUnion(uid)
            )
            val nuevo = p.copy(likes = p.likes + 1, likedBy = p.likedBy + uid)
            items[holder.bindingAdapterPosition] = nuevo
        }
        notifyItemChanged(holder.bindingAdapterPosition)
    }

    override fun getItemCount(): Int = items.size

    fun reemplazar(nuevos: List<Publicacion>) {
        items.clear()
        items.addAll(nuevos)
        notifyDataSetChanged()
    }
}
