package com.nexo.app

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class AreasAdapter(
    private val areas: List<AreaComun>,
    private val onReservarClick: (AreaComun) -> Unit
) : RecyclerView.Adapter<AreasAdapter.AreaViewHolder>() {

    inner class AreaViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvNombre: TextView = view.findViewById(R.id.tvAreaName)
        val tvEstado: TextView = view.findViewById(R.id.tvEstado)
        val tvCapacidad: TextView = view.findViewById(R.id.tvCapacidad)
        val tvDescripcion: TextView = view.findViewById(R.id.tvDescripcion)
        val btnReservar: Button = view.findViewById(R.id.btnReservar)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AreaViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_area, parent, false)
        return AreaViewHolder(view)
    }

    override fun onBindViewHolder(holder: AreaViewHolder, position: Int) {
        val area = areas[position]
        holder.tvNombre.text = area.nombre
        holder.tvEstado.text = area.estado
        holder.tvCapacidad.text = "Capacidad: ${area.capacidad} personas"
        holder.tvDescripcion.text = area.descripcion

        val color = when (area.estado) {
            "Disponible" -> R.color.nexo_gold
            "Ocupada" -> android.R.color.holo_red_light
            else -> android.R.color.darker_gray
        }

        holder.tvEstado.backgroundTintList =
            ColorStateList.valueOf(holder.itemView.context.getColor(color))

        holder.btnReservar.isEnabled = area.estado == "Disponible"

        if (area.estado != "Disponible") {
            holder.btnReservar.backgroundTintList =
                ColorStateList.valueOf(holder.itemView.context.getColor(android.R.color.darker_gray))
        }

        holder.btnReservar.setOnClickListener {
            onReservarClick(area)
        }
    }

    override fun getItemCount() = areas.size
}