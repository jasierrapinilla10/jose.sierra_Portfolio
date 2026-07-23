package com.nexo.app

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore
import android.widget.LinearLayout
class MisReservasActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var adapter: ReservasAdapter
    private val reservas = mutableListOf<Reserva>()
    private lateinit var tvVacio: TextView
    private lateinit var rvReservas: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_mis_reservas)

        db = FirebaseFirestore.getInstance()
        val email = intent.getStringExtra("email") ?: ""

        tvVacio = findViewById(R.id.tvVacio)

        rvReservas = findViewById(R.id.rvReservas)
        rvReservas.layoutManager = LinearLayoutManager(this)
        adapter = ReservasAdapter(reservas) { reserva ->
            cancelarReserva(reserva, email)
        }
        rvReservas.adapter = adapter

        cargarReservas(email)

        findViewById<ImageButton>(R.id.btnVolver).setOnClickListener {
            finish()

        }
        findViewById<LinearLayout>(R.id.btnNavHome).setOnClickListener {
            finish()
        }

        findViewById<LinearLayout>(R.id.btnNavReservas).setOnClickListener {
            // Ya estamos en Reservas
        }

        findViewById<LinearLayout>(R.id.btnNavPerfil).setOnClickListener {
            val intent = Intent(this, PerfilActivity::class.java)
            intent.putExtra("email", email)
            startActivity(intent)
        }
    }

    private fun cargarReservas(email: String) {
        db.collection("reservations")
            .whereEqualTo("id_usuario", email)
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

                if (reservas.isEmpty()) {
                    rvReservas.visibility = View.GONE
                    tvVacio.visibility = View.VISIBLE
                } else {
                    rvReservas.visibility = View.VISIBLE
                    tvVacio.visibility = View.GONE
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Error al cargar reservas", Toast.LENGTH_SHORT).show()
            }
    }

    private fun cancelarReserva(reserva: Reserva, email: String) {
        android.app.AlertDialog.Builder(this)
            .setTitle("Cancelar reserva")
            .setMessage("¿Estás seguro que deseas cancelar la reserva de ${reserva.areaNombre}?")
            .setPositiveButton("Sí, cancelar") { _, _ ->
                db.collection("reservations")
                    .document(reserva.id)
                    .update("estado", "Cancelada")
                    .addOnSuccessListener {
                        Toast.makeText(
                            this,
                            "Reserva cancelada correctamente",
                            Toast.LENGTH_LONG
                        ).show()
                        cargarReservas(email)
                    }
                    .addOnFailureListener {
                        Toast.makeText(this, "Error al cancelar reserva", Toast.LENGTH_SHORT).show()
                    }
            }
            .setNegativeButton("No") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }
}