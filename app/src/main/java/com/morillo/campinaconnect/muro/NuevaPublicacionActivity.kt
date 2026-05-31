package com.morillo.campinaconnect.muro

import android.net.Uri
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.MediaController
import android.widget.Spinner
import android.widget.Toast
import android.widget.VideoView
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import com.morillo.campinaconnect.R
import com.morillo.campinaconnect.data.Session
import com.morillo.campinaconnect.model.Comercio

class NuevaPublicacionActivity : AppCompatActivity() {

    // Uri del archivo elegido (puede ser imagen o vídeo).
    private var mediaUri: Uri? = null
    // true si la media seleccionada es un vídeo; false si es imagen.
    private var esVideo: Boolean = false

    private lateinit var flPreview: FrameLayout
    private lateinit var ivPreview: ImageView
    private lateinit var vvPreview: VideoView
    private val misComercios = mutableListOf<Comercio>()

    // Photo Picker moderno que soporta imagen y vídeo de forma nativa.
    private val pickMedia = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            mediaUri = uri
            // Detección de tipo MIME para diferenciar imagen vs vídeo
            val mime = contentResolver.getType(uri).orEmpty()
            esVideo = mime.startsWith("video/")
            mostrarPreview()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_nueva_publicacion)

        findViewById<android.widget.TextView>(R.id.tv_header_title).text =
            getString(R.string.muro_nueva)

        flPreview = findViewById(R.id.fl_preview)
        ivPreview = findViewById(R.id.iv_imagen_preview)
        vvPreview = findViewById(R.id.vv_video_preview)
        val spComercio = findViewById<Spinner>(R.id.sp_comercio)
        val etTexto = findViewById<EditText>(R.id.et_texto)
        val btnImagen = findViewById<Button>(R.id.btn_imagen)
        val btnPublicar = findViewById<Button>(R.id.btn_publicar)

        val uid = Session.currentUser?.uid
        if (uid == null) {
            finish()
            return
        }

        // Cargar los comercios del usuario
        FirebaseFirestore.getInstance().collection("comercios")
            .whereEqualTo("dueno", uid)
            .get()
            .addOnSuccessListener { snap ->
                misComercios.clear()
                misComercios.addAll(snap.documents.mapNotNull {
                    it.toObject(Comercio::class.java)?.copy(id = it.id)
                })
                if (misComercios.isEmpty()) {
                    Toast.makeText(this, "Primero registra un comercio", Toast.LENGTH_LONG).show()
                    finish()
                    return@addOnSuccessListener
                }
                val nombres = misComercios.map { it.nombre }
                spComercio.adapter = ArrayAdapter(
                    this, android.R.layout.simple_spinner_dropdown_item, nombres
                )
            }

        // Abrir Photo Picker que admite imagen y vídeo
        btnImagen.setOnClickListener {
            pickMedia.launch(
                PickVisualMediaRequest(
                    ActivityResultContracts.PickVisualMedia.ImageAndVideo
                )
            )
        }

        btnPublicar.setOnClickListener {
            val texto = etTexto.text.toString().trim()
            if (texto.isEmpty()) {
                Toast.makeText(this, "Escribe algo antes de publicar", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val comercio = misComercios.getOrNull(spComercio.selectedItemPosition)
                ?: return@setOnClickListener
            btnPublicar.isEnabled = false

            if (mediaUri == null) {
                publicar(comercio, texto, imagenUrl = "", videoUrl = "")
                return@setOnClickListener
            }

            // Sube el archivo a Storage. La extensión depende del tipo.
            val extension = if (esVideo) "mp4" else "jpg"
            val ref = FirebaseStorage.getInstance().reference
                .child("publicaciones/${System.currentTimeMillis()}_${uid}.$extension")
            ref.putFile(mediaUri!!)
                .continueWithTask { ref.downloadUrl }
                .addOnSuccessListener { uri ->
                    val urlStr = uri.toString()
                    if (esVideo) publicar(comercio, texto, imagenUrl = "", videoUrl = urlStr)
                    else publicar(comercio, texto, imagenUrl = urlStr, videoUrl = "")
                }
                .addOnFailureListener {
                    Toast.makeText(this, "No se pudo subir el archivo: ${it.message}", Toast.LENGTH_LONG).show()
                    btnPublicar.isEnabled = true
                }
        }
    }

    /**
     * Muestra el preview de la media seleccionada: ImageView para imágenes,
     * VideoView con controles para vídeos.
     */
    private fun mostrarPreview() {
        val uri = mediaUri ?: return
        flPreview.visibility = FrameLayout.VISIBLE
        if (esVideo) {
            ivPreview.visibility = ImageView.GONE
            vvPreview.visibility = VideoView.VISIBLE
            vvPreview.setVideoURI(uri)
            vvPreview.setMediaController(MediaController(this).apply {
                setAnchorView(vvPreview)
            })
            vvPreview.setOnPreparedListener { mp -> mp.isLooping = false }
        } else {
            vvPreview.visibility = VideoView.GONE
            ivPreview.visibility = ImageView.VISIBLE
            Glide.with(this).load(uri).into(ivPreview)
        }
    }

    private fun publicar(comercio: Comercio, texto: String, imagenUrl: String, videoUrl: String) {
        val data = hashMapOf(
            "comercioId" to comercio.id,
            "comercioNombre" to comercio.nombre,
            "texto" to texto,
            "imagenUrl" to imagenUrl,
            "videoUrl" to videoUrl,
            "fecha" to Timestamp.now(),
            "likes" to 0,
            "likedBy" to emptyList<String>()
        )
        FirebaseFirestore.getInstance().collection("publicaciones")
            .add(data)
            .addOnSuccessListener {
                Toast.makeText(this, getString(R.string.publicacion_publicada), Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }
}
