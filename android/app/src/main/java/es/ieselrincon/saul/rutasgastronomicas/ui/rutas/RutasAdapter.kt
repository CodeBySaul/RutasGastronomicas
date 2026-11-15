package es.ieselrincon.saul.rutasgastronomicas.ui.rutas

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import es.ieselrincon.saul.rutasgastronomicas.R
import es.ieselrincon.saul.rutasgastronomicas.model.Ruta

class RutasAdapter(
    private val onClick: (Ruta) -> Unit
) : RecyclerView.Adapter<RutasAdapter.RutaViewHolder>() {

    private var rutas: List<Ruta> = emptyList()

    class RutaViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val textoTematica: TextView = view.findViewById(R.id.textoTematica)
        val textoValoracion: TextView = view.findViewById(R.id.textoValoracion)
        val textoNombre: TextView = view.findViewById(R.id.textoNombre)
        val textoUbicacion: TextView = view.findViewById(R.id.textoUbicacion)
        val textoDetalles: TextView = view.findViewById(R.id.textoDetalles)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RutaViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_ruta, parent, false)
        return RutaViewHolder(view)
    }

    override fun onBindViewHolder(holder: RutaViewHolder, position: Int) {
        val ruta = rutas[position]
        val contexto = holder.itemView.context

        holder.textoTematica.text = ruta.tematica
        holder.textoNombre.text = ruta.nombre
        holder.textoUbicacion.text = ruta.ubicacion
        holder.textoValoracion.text = if (ruta.valoracionMedia == null) {
            contexto.getString(R.string.sin_valoraciones)
        } else {
            contexto.getString(R.string.valoracion_media, ruta.valoracionMedia, ruta.numeroValoraciones)
        }
        holder.textoDetalles.text =
            contexto.getString(R.string.detalles_ruta, ruta.establecimientos.size, ruta.precioMedio)

        holder.itemView.setOnClickListener { onClick(ruta) }
    }

    override fun getItemCount(): Int = rutas.size

    fun actualizar(nuevas: List<Ruta>) {
        rutas = nuevas
        notifyDataSetChanged()
    }
}
