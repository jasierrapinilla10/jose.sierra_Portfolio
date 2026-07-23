package com.nexo.app

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class ResidenteHomeActivity : AppCompatActivity() {

    private var email = ""
    private var idEdificio = ""
    private val areas = mutableListOf<AreaComun>()
    private lateinit var adapter: AreasAdapter
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_residente_home)

        db = FirebaseFirestore.getInstance()
        email = intent.getStringExtra("email") ?: ""
        findViewById<TextView>(R.id.tvBienvenido).text = "Hola 👋"
        cargarNombreUsuario()

        val rv = findViewById<RecyclerView>(R.id.rvAreas)
        rv.layoutManager = LinearLayoutManager(this)
        adapter = AreasAdapter(areas) { area ->
            val intent = Intent(this, FormularioReservaActivity::class.java)
            intent.putExtra("email", email)
            intent.putExtra("id_edificio", idEdificio)
            intent.putExtra("area_id", area.id)
            intent.putExtra("area_nombre", area.nombre)
            intent.putExtra("area_capacidad", area.capacidad)
            intent.putExtra("area_estado", area.estado)
            intent.putExtra("area_descripcion", area.descripcion)
            startActivity(intent)
        }
        rv.adapter = adapter

        obtenerEdificioYCargarAreas()

        findViewById<TextView>(R.id.btnNexoHeader).setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }

        findViewById<LinearLayout>(R.id.btnNavHome).setOnClickListener {
            // Ya estamos en Home
        }

        findViewById<LinearLayout>(R.id.btnNavReservas).setOnClickListener {
            val intent = Intent(this, MisReservasActivity::class.java)
            intent.putExtra("email", email)
            startActivity(intent)
        }

        findViewById<LinearLayout>(R.id.btnNavPerfil).setOnClickListener {
            val intent = Intent(this, PerfilActivity::class.java)
            intent.putExtra("email", email)
            startActivity(intent)
        }
        findViewById<Button>(R.id.btnCerrarSesion).setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }
    }

    private fun obtenerEdificioYCargarAreas() {
        db.collection("users")
            .whereEqualTo("correo", email)
            .get()
            .addOnSuccessListener { userDocs ->
                if (!userDocs.isEmpty) {
                    idEdificio = userDocs.documents[0].getString("id_edificio") ?: ""
                    cargarAreasConEstadoReal(idEdificio)
                } else {
                    Toast.makeText(this, "Usuario no encontrado", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Error al cargar datos", Toast.LENGTH_SHORT).show()
            }
    }

    private fun cargarAreasConEstadoReal(idEdificio: String) {
        val calendar = Calendar.getInstance()
        val fechaHoy = SimpleDateFormat("d/M/yyyy", Locale.getDefault()).format(calendar.time)
        val horaActual = calendar.get(Calendar.HOUR_OF_DAY) * 60 + calendar.get(Calendar.MINUTE)

        db.collection("Buildings")
            .whereEqualTo("code", idEdificio)
            .get()
            .addOnSuccessListener { buildingDocs ->
                if (!buildingDocs.isEmpty) {
                    val buildingId = buildingDocs.documents[0].id

                    db.collection("Buildings")
                        .document(buildingId)
                        .collection("commonAreas")
                        .get()
                        .addOnSuccessListener { areaDocs ->

                            db.collection("reservations")
                                .whereEqualTo("id_edificio", idEdificio)
                                .whereEqualTo("fecha", fechaHoy)
                                .whereEqualTo("estado", "Activa")
                                .get()
                                .addOnSuccessListener { reservaDocs ->

                                    val areasOcupadasAhora = mutableSetOf<String>()

                                    for (res in reservaDocs) {
                                        val horaInicioStr = res.getString("hora_inicio") ?: continue
                                        val horaFinStr = res.getString("hora_fin") ?: continue
                                        val areaId = res.getString("area_id") ?: continue

                                        val partsInicio = horaInicioStr.split(":")
                                        val partsFin = horaFinStr.split(":")

                                        if (partsInicio.size == 2 && partsFin.size == 2) {
                                            val inicio = partsInicio[0].toIntOrNull()?.times(60)?.plus(partsInicio[1].toIntOrNull() ?: 0) ?: continue
                                            val fin = partsFin[0].toIntOrNull()?.times(60)?.plus(partsFin[1].toIntOrNull() ?: 0) ?: continue

                                            if (horaActual in inicio until fin) {
                                                areasOcupadasAhora.add(areaId)
                                            }
                                        }
                                    }

                                    areas.clear()
                                    for (doc in areaDocs) {
                                        val statusFirestore = doc.getString("status") ?: "Disponible"
                                        val estadoReal = when {
                                            statusFirestore == "Mantenimiento" -> "Mantenimiento"
                                            doc.id in areasOcupadasAhora -> "Ocupada"
                                            else -> "Disponible"
                                        }
                                        val area = AreaComun(
                                            id = doc.id,
                                            nombre = doc.getString("name") ?: "",
                                            capacidad = (doc.getLong("capacity") ?: 0).toInt(),
                                            estado = estadoReal,
                                            descripcion = doc.getString("description") ?: ""
                                        )
                                        areas.add(area)
                                    }
                                    adapter.notifyDataSetChanged()
                                }
                                .addOnFailureListener {
                                    Toast.makeText(this, "Error al verificar reservas", Toast.LENGTH_SHORT).show()
                                }
                        }
                } else {
                    Toast.makeText(this, "Edificio no encontrado", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Error al cargar áreas", Toast.LENGTH_SHORT).show()
            }
    }

    private fun cargarNombreUsuario() {
        db.collection("users")
            .whereEqualTo("correo", email)
            .get()
            .addOnSuccessListener { docs ->
                if (!docs.isEmpty) {
                    val nombre = docs.documents[0].getString("nombre") ?: email.substringBefore("@")
                    findViewById<TextView>(R.id.tvBienvenido).text = "Hola, $nombre 👋"
                }
            }
    }

    override fun onResume() {
        super.onResume()
        cargarNombreUsuario()
        if (idEdificio.isNotEmpty()) {
            cargarAreasConEstadoReal(idEdificio)
        }
    }
}