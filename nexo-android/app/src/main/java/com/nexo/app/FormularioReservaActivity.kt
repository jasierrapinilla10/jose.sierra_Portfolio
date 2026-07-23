package com.nexo.app

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Calendar

class FormularioReservaActivity : AppCompatActivity() {

    private var fechaSeleccionada = ""
    private var horaInicio = ""
    private var horaFin = ""
    private var horaInicioMinutos = -1
    private var horaFinMinutos = -1
    private lateinit var db: FirebaseFirestore
    private lateinit var btnFecha: Button
    private lateinit var btnInicio: Button
    private lateinit var btnFin: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_formulario_reserva)

        db = FirebaseFirestore.getInstance()

        val email = intent.getStringExtra("email") ?: ""
        val idEdificio = intent.getStringExtra("id_edificio") ?: ""
        val areaNombre = intent.getStringExtra("area_nombre") ?: "Área"
        val areaId = intent.getStringExtra("area_id") ?: ""

        findViewById<TextView>(R.id.tvAreaTitulo).text = areaNombre

        btnFecha = findViewById(R.id.btnSeleccionarFecha)
        btnInicio = findViewById(R.id.btnHoraInicio)
        btnFin = findViewById(R.id.btnHoraFin)
        val btnConfirmar = findViewById<Button>(R.id.btnConfirmarReserva)
        val etNotas = findViewById<EditText>(R.id.etNotas)
        val tvContadorNotas = findViewById<TextView>(R.id.tvContadorNotas)

        etNotas.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val maxCaracteres = 200
                tvContadorNotas.text = "${s?.length ?: 0}/200"
                if ((s?.length ?: 0) > maxCaracteres) {
                    etNotas.error = "Máximo $maxCaracteres caracteres"
                    etNotas.setText(s?.substring(0, maxCaracteres))
                    etNotas.setSelection(maxCaracteres)
                }
            }
        })

        btnFecha.setOnClickListener {
            val calendar = Calendar.getInstance()
            val datePicker = DatePickerDialog(
                this,
                { _, year, month, day ->
                    fechaSeleccionada = "$day/${month + 1}/$year"
                    btnFecha.text = "Fecha: $fechaSeleccionada"
                    btnFecha.setBackgroundColor(resources.getColor(R.color.nexo_orange, null))
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            )
            datePicker.datePicker.minDate = calendar.timeInMillis
            datePicker.show()
        }

        btnInicio.setOnClickListener {
            val calendar = Calendar.getInstance()
            TimePickerDialog(
                this,
                { _, hour, minute ->
                    horaInicioMinutos = hour * 60 + minute
                    horaInicio = String.format("%02d:%02d", hour, minute)
                    btnInicio.text = "Inicio: $horaInicio"
                    btnInicio.setBackgroundColor(resources.getColor(R.color.nexo_orange, null))
                    if (horaFinMinutos != -1 && horaFinMinutos <= horaInicioMinutos) {
                        horaFin = ""
                        horaFinMinutos = -1
                        btnFin.text = "Seleccionar hora de fin"
                        btnFin.backgroundTintList = null
                        Toast.makeText(
                            this,
                            "La hora de fin fue reiniciada porque era menor o igual a la de inicio",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                },
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                true
            ).show()
        }

        btnFin.setOnClickListener {
            val calendar = Calendar.getInstance()
            TimePickerDialog(
                this,
                { _, hour, minute ->
                    val finMinutos = hour * 60 + minute
                    if (horaInicioMinutos != -1 && finMinutos <= horaInicioMinutos) {
                        Toast.makeText(
                            this,
                            "La hora de fin debe ser posterior a la hora de inicio",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        horaFinMinutos = finMinutos
                        horaFin = String.format("%02d:%02d", hour, minute)
                        btnFin.text = "Fin: $horaFin"
                        btnFin.setBackgroundColor(resources.getColor(R.color.nexo_orange, null))
                    }
                },
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                true
            ).show()
        }

        btnConfirmar.setOnClickListener {
            when {
                fechaSeleccionada.isEmpty() ->
                    Toast.makeText(this, "Selecciona una fecha", Toast.LENGTH_SHORT).show()
                horaInicio.isEmpty() ->
                    Toast.makeText(this, "Selecciona la hora de inicio", Toast.LENGTH_SHORT).show()
                horaFin.isEmpty() ->
                    Toast.makeText(this, "Selecciona la hora de fin", Toast.LENGTH_SHORT).show()
                horaFinMinutos <= horaInicioMinutos ->
                    Toast.makeText(
                        this,
                        "La hora de fin debe ser posterior a la de inicio",
                        Toast.LENGTH_SHORT
                    ).show()
                else -> {
                    btnConfirmar.isEnabled = false
                    btnConfirmar.text = "Guardando..."
                    val reserva = hashMapOf(
                        "id_usuario" to email,
                        "id_edificio" to idEdificio,
                        "area_id" to areaId,
                        "area_nombre" to areaNombre,
                        "fecha" to fechaSeleccionada,
                        "hora_inicio" to horaInicio,
                        "hora_fin" to horaFin,
                        "notas" to etNotas.text.toString(),
                        "estado" to "Activa"
                    )
                    db.collection("reservations")
                        .add(reserva)
                        .addOnSuccessListener {
                            db.collection("Buildings")
                                .whereEqualTo("code", idEdificio)
                                .get()
                                .addOnSuccessListener { buildingDocs ->
                                    if (!buildingDocs.isEmpty) {
                                        val buildingId = buildingDocs.documents[0].id
                                        db.collection("Buildings")
                                            .document(buildingId)
                                            .collection("commonAreas")
                                            .document(areaId)
                                            .update("status", "Ocupada")
                                    }
                                }
                            Toast.makeText(
                                this,
                                "Reserva confirmada exitosamente",
                                Toast.LENGTH_SHORT
                            ).show()
                            finish()
                        }
                        .addOnFailureListener {
                            btnConfirmar.isEnabled = true
                            btnConfirmar.text = "Confirmar reserva"
                            Toast.makeText(
                                this,
                                "Error al guardar reserva",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                }
            }
        }

        findViewById<ImageButton>(R.id.btnVolver).setOnClickListener {
            finish()
        }
    }
}