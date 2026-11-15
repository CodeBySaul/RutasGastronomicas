package es.ieselrincon.saul.rutasgastronomicas.ui.establecimientos

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import es.ieselrincon.saul.rutasgastronomicas.R
import es.ieselrincon.saul.rutasgastronomicas.model.Establecimiento

class EstablecimientosAdapter(
    private val onEditar: (Establecimiento) -> Unit,
    private val onEliminar: (Establecimiento) -> Unit
) : RecyclerView.Adapter<EstablecimientosAdapter.EstablecimientoViewHolder>() {

    private var establecimientos: List<Establecimiento> = emptyList()

    class EstablecimientoViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val textoNombre: TextView = view.findViewById(R.id.textoNombre)
        val textoTipo: TextView = view.findViewById(R.id.textoTipo)
        val textoDireccion: TextView = view.findViewById(R.id.textoDireccion)
        val textoEspecialidad: TextView = view.findViewById(R.id.textoEspecialidad)
        val botonEditar: ImageButton = view.findViewById(R.id.botonEditar)
        val botonEliminar: ImageButton = view.findViewById(R.id.botonEliminar)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EstablecimientoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_establecimiento, parent, false)
        return EstablecimientoViewHolder(view)
    }

    override fun onBindViewHolder(holder: EstablecimientoViewHolder, position: Int) {
        val establecimiento = establecimientos[position]
        val contexto = holder.itemView.context

        holder.textoNombre.text = establecimiento.nombre
        holder.textoTipo.text = establecimiento.tipo
        holder.textoDireccion.text = establecimiento.direccion
        if (establecimiento.especialidad.isNullOrBlank()) {
            holder.textoEspecialidad.visibility = View.GONE
        } else {
            holder.textoEspecialidad.visibility = View.VISIBLE
            holder.textoEspecialidad.text =
                contexto.getString(R.string.probar, establecimiento.especialidad)
        }

        holder.botonEditar.setOnClickListener { onEditar(establecimiento) }
        holder.botonEliminar.setOnClickListener { onEliminar(establecimiento) }
    }

    override fun getItemCount(): Int = establecimientos.size

    fun actualizar(nuevos: List<Establecimiento>) {
        establecimientos = nuevos
        notifyDataSetChanged()
    }
}
