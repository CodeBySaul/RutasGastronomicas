package es.ieselrincon.saul.rutasgastronomicas.ui.establecimientos

import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import es.ieselrincon.saul.rutasgastronomicas.R
import es.ieselrincon.saul.rutasgastronomicas.model.Establecimiento
import es.ieselrincon.saul.rutasgastronomicas.ui.ajustarABarrasDelSistema

class EstablecimientosActivity : AppCompatActivity() {
    private val viewModel: EstablecimientosViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_establecimientos)
        ajustarABarrasDelSistema(findViewById(R.id.main))

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        val lista = findViewById<RecyclerView>(R.id.listaEstablecimientos)
        val textoVacio = findViewById<TextView>(R.id.textoVacio)
        val botonNuevo = findViewById<FloatingActionButton>(R.id.botonNuevo)

        toolbar.setNavigationOnClickListener { finish() }

        val adaptador = EstablecimientosAdapter(
            onEditar = { establecimiento -> mostrarFormulario(establecimiento) },
            onEliminar = { establecimiento -> confirmarEliminar(establecimiento) }
        )
        lista.layoutManager = LinearLayoutManager(this)
        lista.adapter = adaptador

        // null indica que se va a crear un establecimiento nuevo.
        botonNuevo.setOnClickListener { mostrarFormulario(null) }

        viewModel.establecimientos.observe(this) { establecimientos ->
            adaptador.actualizar(establecimientos)
            textoVacio.visibility = if (establecimientos.isEmpty()) View.VISIBLE else View.GONE
        }
        viewModel.error.observe(this) { mensaje ->
            Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
        }

        viewModel.cargar()
    }

    // El mismo diálogo sirve para crear y para editar.
    private fun mostrarFormulario(establecimiento: Establecimiento?) {
        val vista = layoutInflater.inflate(R.layout.dialogo_establecimiento, null)
        val campoNombre = vista.findViewById<TextInputEditText>(R.id.campoNombre)
        val campoDireccion = vista.findViewById<TextInputEditText>(R.id.campoDireccion)
        val campoTipo = vista.findViewById<TextInputEditText>(R.id.campoTipo)
        val campoEspecialidad = vista.findViewById<TextInputEditText>(R.id.campoEspecialidad)

        if (establecimiento != null) {
            campoNombre.setText(establecimiento.nombre)
            campoDireccion.setText(establecimiento.direccion)
            campoTipo.setText(establecimiento.tipo)
            campoEspecialidad.setText(establecimiento.especialidad ?: "")
        }

        val titulo = if (establecimiento == null) {
            R.string.nuevo_establecimiento
        } else {
            R.string.editar_establecimiento
        }

        MaterialAlertDialogBuilder(this)
            .setTitle(titulo)
            .setView(vista)
            .setPositiveButton(R.string.guardar) { _, _ ->
                viewModel.guardar(
                    establecimiento?.id,
                    campoNombre.text.toString().trim(),
                    campoDireccion.text.toString().trim(),
                    campoTipo.text.toString().trim(),
                    campoEspecialidad.text.toString().trim()
                )
            }
            .setNegativeButton(R.string.cancelar, null)
            .show()
    }

    private fun confirmarEliminar(establecimiento: Establecimiento) {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.eliminar_establecimiento)
            .setMessage(R.string.confirmar_eliminar_establecimiento)
            .setPositiveButton(R.string.eliminar) { _, _ -> viewModel.eliminar(establecimiento.id) }
            .setNegativeButton(R.string.cancelar, null)
            .show()
    }
}
