package com.nexo.app

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ReservasAdapter(
    private val reservas: List<Reserva>,
    private val onCancelarClick: (Reserva) -> Unit
) : RecyclerView.Adapter<ReservasAdapter.ReservaViewHolder>() {

    inner class ReservaViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvArea: TextView = view.findViewById(R.id.tvReservaArea)
        val tvEstado: TextView = view.findViewById(R.id.tvReservaEstado)
        val tvFecha: TextView = view.findViewById(R.id.tvReservaFecha)
        val tvHorario: TextView = view.findViewById(R.id.tvReservaHorario)
        val btnCancelar: Button = view.findViewById(R.id.btnCancelarReserva)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReservaViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_reserva, parent, false)
        return ReservaViewHolder(view)
    }

    override fun onBindViewHolder(holder: ReservaViewHolder, position: Int) {
        val reserva = reservas[position]
        holder.tvArea.text = reserva.areaNombre
        holder.tvEstado.text = reserva.estado
        holder.tvFecha.text = "Fecha: ${reserva.fecha}"
        holder.tvHorario.text = "Horario: ${reserva.horaInicio} - ${reserva.horaFin}"

        val color = when (reserva.estado) {
            "Activa" -> R.color.nexo_gold
            "Cancelada" -> android.R.color.holo_red_light
            else -> android.R.color.darker_gray
        }

        holder.tvEstado.backgroundTintList =
            ColorStateList.valueOf(holder.itemView.context.getColor(color))

        holder.btnCancelar.visibility =
            if (reserva.estado == "Activa") View.VISIBLE else View.GONE

        holder.btnCancelar.setOnClickListener {
            onCancelarClick(reserva)
        }
    }

    override fun getItemCount() = reservas.size
}