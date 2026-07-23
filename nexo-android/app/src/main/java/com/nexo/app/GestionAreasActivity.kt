package com.nexo.app

import android.os.Bundle
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore

class GestionAreasActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private var buildingId = ""
    private var idEdificio = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_gestion_areas)

        db = FirebaseFirestore.getInstance()
        idEdificio = intent.getStringExtra("id_edificio") ?: ""

        val rv = findViewById<RecyclerView>(R.id.rvGestionAreas)
        rv.layoutManager = LinearLayoutManager(this)

        cargarAreas(rv)

        findViewById<ImageButton>(R.id.btnVolver).setOnClickListener {
            finish()
        }
    }

    private fun cargarAreas(rv: RecyclerView) {
        db.collection("Buildings")
            .whereEqualTo("code", idEdificio)
            .get()
            .addOnSuccessListener { buildingDocs ->
                if (!buildingDocs.isEmpty) {
                    buildingId = buildingDocs.documents[0].id
                    db.collection("Buildings")
                        .document(buildingId)
                        .collection("commonAreas")
                        .get()
                        .addOnSuccessListener { areaDocs ->
                            val areas = mutableListOf<AreaComun>()
                            for (doc in areaDocs) {
                                areas.add(AreaComun(
                                    id = doc.id,
                                    nombre = doc.getString("name") ?: "",
                                    capacidad = (doc.getLong("capacity") ?: 0).toInt(),
                                    estado = doc.getString("status") ?: "Disponible",
                                    descripcion = doc.getString("description") ?: ""
                                ))
                            }
                            rv.adapter = GestionAreasAdapter(areas) { area, nuevoEstado ->
                                actualizarEstado(area, nuevoEstado, rv)
                            }
                        }
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Error al cargar áreas", Toast.LENGTH_SHORT).show()
            }
    }

    private fun actualizarEstado(area: AreaComun, nuevoEstado: String, rv: RecyclerView) {
        db.collection("Buildings")
            .document(buildingId)
            .collection("commonAreas")
            .document(area.id)
            .update("status", nuevoEstado)
            .addOnSuccessListener {
                Toast.makeText(
                    this,
                    "${area.nombre} actualizada a $nuevoEstado",
                    Toast.LENGTH_SHORT
                ).show()
                cargarAreas(rv)
            }
            .addOnFailureListener {
                Toast.makeText(this, "Error al actualizar área", Toast.LENGTH_SHORT).show()
            }
    }
}