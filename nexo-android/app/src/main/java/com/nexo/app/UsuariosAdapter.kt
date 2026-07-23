package com.nexo.app

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class UsuariosAdapter(
    private val usuarios: List<Usuario>,
    private val onEliminarClick: (Usuario) -> Unit
) : RecyclerView.Adapter<UsuariosAdapter.UsuarioViewHolder>() {

    inner class UsuarioViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvNombre: TextView = view.findViewById(R.id.tvUsuarioNombre)
        val tvCorreo: TextView = view.findViewById(R.id.tvUsuarioCorreo)
        val tvApartamento: TextView = view.findViewById(R.id.tvUsuarioApartamento)
        val btnEliminar: Button = view.findViewById(R.id.btnEliminarUsuario)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UsuarioViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_usuario, parent, false)
        return UsuarioViewHolder(view)
    }

    override fun onBindViewHolder(holder: UsuarioViewHolder, position: Int) {
        val usuario = usuarios[position]
        holder.tvNombre.text = usuario.nombre
        holder.tvCorreo.text = usuario.correo
        holder.tvApartamento.text = if (usuario.id.isNotEmpty()) "Apto: ${usuario.id}" else ""
        holder.btnEliminar.setOnClickListener {
            onEliminarClick(usuario)
        }
    }

    override fun getItemCount() = usuarios.size
}