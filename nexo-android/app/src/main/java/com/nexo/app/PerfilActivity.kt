package com.nexo.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore

class PerfilActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private var email = ""
    private var documentoId = ""
    private var modoEdicion = false

    private lateinit var tvNombre: TextView
    private lateinit var tvTelefono: TextView
    private lateinit var tvApartamento: TextView
    private lateinit var etNombre: EditText
    private lateinit var etTelefono: EditText
    private lateinit var etApartamento: EditText
    private lateinit var btnEditar: Button
    private lateinit var btnGuardar: Button
    private lateinit var btnCambiarFoto: Button
    private lateinit var imgAvatar: ImageView

    private val seleccionarImagenLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            imgAvatar.setImageURI(it)
            imgAvatar.clearColorFilter()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_perfil)

        db = FirebaseFirestore.getInstance()
        email = intent.getStringExtra("email") ?: ""

        tvNombre = findViewById(R.id.tvNombre)
        tvTelefono = findViewById(R.id.tvTelefono)
        tvApartamento = findViewById(R.id.tvApartamento)
        etNombre = findViewById(R.id.etNombre)
        etTelefono = findViewById(R.id.etTelefono)
        etApartamento = findViewById(R.id.etApartamento)
        btnEditar = findViewById(R.id.btnEditar)
        btnGuardar = findViewById(R.id.btnGuardar)
        btnCambiarFoto = findViewById(R.id.btnCambiarFoto)
        imgAvatar = findViewById(R.id.imgAvatar)

        findViewById<TextView>(R.id.tvCorreo).text = email

        cargarPerfil()

        btnEditar.setOnClickListener {
            activarModoEdicion()
        }

        btnGuardar.setOnClickListener {
            val nombre = etNombre.text.toString().trim()
            val telefono = etTelefono.text.toString().trim()
            val apartamento = etApartamento.text.toString().trim()

            val nombreRegex = Regex("^[A-ZÁÉÍÓÚÑ][a-záéíóúñA-ZÁÉÍÓÚÑ]*(\\s[A-ZÁÉÍÓÚÑ][a-záéíóúñA-ZÁÉÍÓÚÑ]*)*$")
            val telefonoRegex = Regex("^[6][0-9]{3}-[0-9]{4}$")
            val apartamentoRegex = Regex("^[A-Za-z0-9\\-]+$")

            when {
                nombre.isEmpty() -> {
                    etNombre.error = "El nombre es obligatorio"
                    Toast.makeText(this, "El nombre no puede estar vacío", Toast.LENGTH_SHORT).show()
                }
                !nombreRegex.matches(nombre) -> {
                    etNombre.error = "Solo letras, cada palabra inicia en mayúscula"
                    Toast.makeText(this, "Ejemplo de nombre válido: Jose Sierra", Toast.LENGTH_LONG).show()
                }
                telefono.isNotEmpty() && !telefonoRegex.matches(telefono) -> {
                    etTelefono.error = "Formato: 6000-0000"
                    Toast.makeText(this, "El teléfono debe tener formato 6000-0000", Toast.LENGTH_LONG).show()
                }
                apartamento.isNotEmpty() && !apartamentoRegex.matches(apartamento) -> {
                    etApartamento.error = "Solo letras, números y guiones"
                    Toast.makeText(this, "Ejemplo de apartamento válido: 4B o PH-1", Toast.LENGTH_LONG).show()
                }
                else -> {
                    guardarPerfil(nombre, telefono, apartamento)
                }
            }
        }

        btnCambiarFoto.setOnClickListener {
            seleccionarImagenLauncher.launch("image/*")
        }

        findViewById<ImageButton>(R.id.btnVolver).setOnClickListener {
            finish()
        }

        findViewById<LinearLayout>(R.id.btnNavHome).setOnClickListener {
            finish()
        }

        findViewById<LinearLayout>(R.id.btnNavReservas).setOnClickListener {
            val intent = Intent(this, MisReservasActivity::class.java)
            intent.putExtra("email", email)
            startActivity(intent)
        }

        findViewById<LinearLayout>(R.id.btnNavPerfil).setOnClickListener {
            // Ya estamos en perfil
        }
    }

    private fun activarModoEdicion() {
        modoEdicion = true
        etNombre.setText(tvNombre.text)
        etTelefono.setText(tvTelefono.text)
        etApartamento.setText(tvApartamento.text)

        tvNombre.visibility = View.GONE
        tvTelefono.visibility = View.GONE
        tvApartamento.visibility = View.GONE
        etNombre.visibility = View.VISIBLE
        etTelefono.visibility = View.VISIBLE
        etApartamento.visibility = View.VISIBLE
        btnGuardar.visibility = View.VISIBLE
        btnCambiarFoto.visibility = View.VISIBLE
        btnEditar.visibility = View.GONE
    }

    private fun desactivarModoEdicion() {
        modoEdicion = false
        tvNombre.visibility = View.VISIBLE
        tvTelefono.visibility = View.VISIBLE
        tvApartamento.visibility = View.VISIBLE
        etNombre.visibility = View.GONE
        etTelefono.visibility = View.GONE
        etApartamento.visibility = View.GONE
        btnGuardar.visibility = View.GONE
        btnCambiarFoto.visibility = View.GONE
        btnEditar.visibility = View.VISIBLE
    }

    private fun cargarPerfil() {
        db.collection("users")
            .whereEqualTo("correo", email)
            .get()
            .addOnSuccessListener { docs ->
                if (!docs.isEmpty) {
                    val doc = docs.documents[0]
                    documentoId = doc.id
                    tvNombre.text = doc.getString("nombre") ?: "Sin nombre"
                    tvTelefono.text = doc.getString("telefono") ?: "Sin teléfono"
                    tvApartamento.text = doc.getString("apartamento") ?: "Sin apartamento"
                    val idEdificio = doc.getString("id_edificio") ?: ""
                    cargarNombreEdificio(idEdificio)
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Error al cargar perfil", Toast.LENGTH_SHORT).show()
            }
    }

    private fun cargarNombreEdificio(idEdificio: String) {
        db.collection("Buildings")
            .whereEqualTo("code", idEdificio)
            .get()
            .addOnSuccessListener { docs ->
                if (!docs.isEmpty) {
                    val nombre = docs.documents[0].getString("name") ?: idEdificio
                    findViewById<TextView>(R.id.tvEdificio).text = nombre
                }
            }
    }

    private fun guardarPerfil(nombre: String, telefono: String, apartamento: String) {
        if (documentoId.isEmpty()) {
            Toast.makeText(this, "Error al guardar, intenta de nuevo", Toast.LENGTH_SHORT).show()
            return
        }

        db.collection("users")
            .document(documentoId)
            .update(
                mapOf(
                    "nombre" to nombre,
                    "telefono" to telefono,
                    "apartamento" to apartamento
                )
            )
            .addOnSuccessListener {
                tvNombre.text = nombre
                tvTelefono.text = telefono
                tvApartamento.text = apartamento
                desactivarModoEdicion()
                Toast.makeText(this, "Perfil actualizado correctamente", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Error al guardar perfil", Toast.LENGTH_SHORT).show()
            }
    }
}