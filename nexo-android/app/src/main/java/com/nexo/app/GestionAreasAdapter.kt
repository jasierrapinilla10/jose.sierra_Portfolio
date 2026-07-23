package com.nexo.app

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class GestionAreasAdapter(
    private val areas: List<AreaComun>,
    private val onEstadoClick: (AreaComun, String) -> Unit
) : RecyclerView.Adapter<GestionAreasAdapter.GestionViewHolder>() {

    inner class GestionViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvNombre: TextView = view.findViewById(R.id.tvAreaName)
        val tvEstado: TextView = view.findViewById(R.id.tvEstado)
        val tvCapacidad: TextView = view.findViewById(R.id.tvCapacidad)
        val btnDisponible: Button = view.findViewById(R.id.btnSetDisponible)
        val btnMantenimiento: Button = view.findViewById(R.id.btnSetMantenimiento)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GestionViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_gestion_area, parent, false)
        return GestionViewHolder(view)
    }

    override fun onBindViewHolder(holder: GestionViewHolder, position: Int) {
        val area = areas[position]
        holder.tvNombre.text = area.nombre
        holder.tvEstado.text = area.estado
        holder.tvCapacidad.text = "Capacidad: ${area.capacidad} personas"

        val color = when (area.estado) {
            "Disponible" -> R.color.nexo_gold
            "Ocupada" -> android.R.color.holo_red_light
            else -> android.R.color.darker_gray
        }
        holder.tvEstado.backgroundTintList =
            ColorStateList.valueOf(holder.itemView.context.getColor(color))

        holder.btnDisponible.setOnClickListener {
            onEstadoClick(area, "Disponible")
        }

        holder.btnMantenimiento.setOnClickListener {
            onEstadoClick(area, "Mantenimiento")
        }
    }

    override fun getItemCount() = areas.size
}