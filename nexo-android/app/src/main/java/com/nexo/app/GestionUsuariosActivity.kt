package com.nexo.app

import android.os.Bundle
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore

class GestionUsuariosActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private var idEdificio = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_gestion_usuarios)

        db = FirebaseFirestore.getInstance()
        idEdificio = intent.getStringExtra("id_edificio") ?: ""

        val rv = findViewById<RecyclerView>(R.id.rvUsuarios)
        rv.layoutManager = LinearLayoutManager(this)

        cargarUsuarios(rv)

        findViewById<ImageButton>(R.id.btnVolver).setOnClickListener {
            finish()
        }
    }

    private fun cargarUsuarios(rv: RecyclerView) {
        db.collection("users")
            .whereEqualTo("id_edificio", idEdificio)
            .get()
            .addOnSuccessListener { docs ->
                val usuarios = mutableListOf<Usuario>()
                for (doc in docs) {
                    usuarios.add(Usuario(
                        id = doc.getString("apartamento") ?: "",
                        nombre = doc.getString("nombre") ?: "Sin nombre",
                        correo = doc.getString("correo") ?: "",
                        telefono = doc.getString("telefono") ?: "",
                        idEdificio = doc.getString("id_edificio") ?: "",
                        activo = doc.getBoolean("activo") ?: true
                    ))
                }
                rv.adapter = UsuariosAdapter(usuarios) { usuario ->
                    eliminarUsuario(usuario, rv)
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Error al cargar usuarios", Toast.LENGTH_SHORT).show()
            }
    }

    private fun eliminarUsuario(usuario: Usuario, rv: RecyclerView) {
        android.app.AlertDialog.Builder(this)
            .setTitle("Eliminar usuario")
            .setMessage("¿Estás seguro que deseas eliminar a ${usuario.nombre}?")
            .setPositiveButton("Sí, eliminar") { _, _ ->
                db.collection("users")
                    .whereEqualTo("correo", usuario.correo)
                    .get()
                    .addOnSuccessListener { docs ->
                        if (!docs.isEmpty) {
                            docs.documents[0].reference.delete()
                                .addOnSuccessListener {
                                    Toast.makeText(
                                        this,
                                        "${usuario.nombre} eliminado correctamente",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    cargarUsuarios(rv)
                                }
                        }
                    }
            }
            .setNegativeButton("No") { dialog, _ -> dialog.dismiss() }
            .show()
    }
}