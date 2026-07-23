package com.nexo.app

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore

class AdminHomeActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var adapter: ReservasAdapter
    private val reservas = mutableListOf<Reserva>()
    private var idEdificio = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_home)

        db = FirebaseFirestore.getInstance()
        val email = intent.getStringExtra("email") ?: ""

        val rv = findViewById<RecyclerView>(R.id.rvTodasReservas)
        rv.layoutManager = LinearLayoutManager(this)
        adapter = ReservasAdapter(reservas) { reserva ->
            cancelarReserva(reserva)
        }
        rv.adapter = adapter

        obtenerEdificioAdmin(email)

        findViewById<Button>(R.id.btnGestionAreas).setOnClickListener {
            if (idEdificio.isEmpty()) {
                Toast.makeText(this, "Cargando edificio...", Toast.LENGTH_SHORT).show()
            } else {
                val intent = Intent(this, GestionAreasActivity::class.java)
                intent.putExtra("id_edificio", idEdificio)
                startActivity(intent)
            }
        }

        findViewById<Button>(R.id.btnGestionUsuarios).setOnClickListener {
            if (idEdificio.isEmpty()) {
                Toast.makeText(this, "Cargando edificio...", Toast.LENGTH_SHORT).show()
            } else {
                val intent = Intent(this, GestionUsuariosActivity::class.java)
                intent.putExtra("id_edificio", idEdificio)
                startActivity(intent)
            }
        }

        findViewById<Button>(R.id.btnCerrarSesion).setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }
    }

    private fun obtenerEdificioAdmin(email: String) {
        db.collection("admins")
            .whereEqualTo("correo", email)
            .get()
            .addOnSuccessListener { docs ->
                if (!docs.isEmpty) {
                    idEdificio = docs.documents[0].getString("id_edificio") ?: ""
                    cargarReservas()
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Error al cargar datos del admin", Toast.LENGTH_SHORT).show()
            }
    }

    private fun cargarReservas() {
        db.collection("reservations")
            .whereEqualTo("id_edificio", idEdificio)
            .whereEqualTo("estado", "Activa")
            .get()
            .addOnSuccessListener { documents ->
                reservas.clear()
                for (doc in documents) {
                    val reserva = Reserva(
                        id = doc.id,
                        areaNombre = doc.getString("area_nombre") ?: "",
                        fecha = doc.getString("fecha") ?: "",
                        horaInicio = doc.getString("hora_inicio") ?: "",
                        horaFin = doc.getString("hora_fin") ?: "",
                        estado = doc.getString("estado") ?: ""
                    )
                    reservas.add(reserva)
                }
                adapter.notifyDataSetChanged()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Error al cargar reservas", Toast.LENGTH_SHORT).show()
            }
    }

    private fun cancelarReserva(reserva: Reserva) {
        db.collection("reservations")
            .document(reserva.id)
            .delete()
            .addOnSuccessListener {
                Toast.makeText(this, "Reserva eliminada", Toast.LENGTH_SHORT).show()
                cargarReservas()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Error al eliminar reserva", Toast.LENGTH_SHORT).show()
            }
    }
}