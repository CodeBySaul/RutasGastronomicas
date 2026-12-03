package es.ieselrincon.saul.rutasgastronomicas.ui.rutas

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import es.ieselrincon.saul.rutasgastronomicas.R
import es.ieselrincon.saul.rutasgastronomicas.ui.ajustarABarrasDelSistema

// Sirve para crear una ruta y para editarla.
// Si recibe EXTRA_ID_RUTA, edita esa ruta; si no, crea una nueva.
class FormularioRutaActivity : AppCompatActivity() {
    private val viewModel: FormularioRutaViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_formulario_ruta)
        ajustarABarrasDelSistema(findViewById(R.id.main))

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        val campoNombre = findViewById<TextInputEditText>(R.id.campoNombre)
        val campoDescripcion = findViewById<TextInputEditText>(R.id.campoDescripcion)
        val campoUbicacion = findViewById<TextInputEditText>(R.id.campoUbicacion)
        val campoTematica = findViewById<TextInputEditText>(R.id.campoTematica)
        val campoPrecio = findViewById<TextInputEditText>(R.id.campoPrecio)
        val textoParadas = findViewById<TextView>(R.id.textoParadas)
        val botonParadas = findViewById<Button>(R.id.botonParadas)
        val botonGuardar = findViewById<Button>(R.id.botonGuardar)

        // -1 significa que no se ha recibido ningún id: es una ruta nueva.
        val idRecibido = intent.getIntExtra(EXTRA_ID_RUTA, -1)
        val idRuta: Int? = if (idRecibido == -1) null else idRecibido

        toolbar.setNavigationOnClickListener { finish() }
        if (idRuta != null) {
            toolbar.setTitle(R.string.editar_ruta)
        }

        viewModel.cargar(idRuta)

        // Al editar, se rellenan los campos con los datos de la ruta.
        // Solo la primera vez, para no borrar lo escrito si se gira la pantalla.
        val primeraVez = savedInstanceState == null
        viewModel.ruta.observe(this) { ruta ->
            if (primeraVez) {
                campoNombre.setText(ruta.nombre)
                campoDescripcion.setText(ruta.descripcion ?: "")
                campoUbicacion.setText(ruta.ubicacion)
                campoTematica.setText(ruta.tematica)
                campoPrecio.setText(ruta.precioMedio.toString())
            }
        }

        // Muestra los nombres de las paradas elegidas.
        viewModel.idsParadas.observe(this) { mostrarParadas(textoParadas) }
        viewModel.establecimientos.observe(this) { mostrarParadas(textoParadas) }

        botonParadas.setOnClickListener { elegirParadas() }

        botonGuardar.setOnClickListener {
            viewModel.guardar(
                idRuta,
                campoNombre.text.toString().trim(),
                campoDescripcion.text.toString().trim(),
                campoUbicacion.text.toString().trim(),
                campoTematica.text.toString().trim(),
                campoPrecio.text.toString().trim()
            )
        }

        viewModel.error.observe(this) { mensaje ->
            Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
        }
        viewModel.guardado.observe(this) { guardado ->
            if (guardado) {
                Toast.makeText(this, R.string.ruta_guardada, Toast.LENGTH_SHORT).show()
                finish()
            }
        }

        // Al crear un establecimiento nuevo, se vuelve a abrir el diálogo de paradas
        // y el establecimiento aparece ya marcado.
        viewModel.establecimientoCreado.observe(this) { creado ->
            if (creado) {
                viewModel.establecimientoCreadoAtendido()
                elegirParadas()
            }
        }
    }

    private fun mostrarParadas(textoParadas: TextView) {
        val ids = viewModel.idsParadas.value ?: emptyList()
        val todos = viewModel.establecimientos.value ?: emptyList()
        val nombres = todos.filter { it.id in ids }.map { it.nombre }
        textoParadas.text = if (nombres.isEmpty()) {
            getString(R.string.paradas_ninguna)
        } else {
            nombres.joinToString("\n")
        }
    }

    // Diálogo con una casilla por establecimiento para marcar las paradas.
    private fun elegirParadas() {
        val todos = viewModel.establecimientos.value ?: emptyList()
        val ids = viewModel.idsParadas.value ?: emptyList()
        val nombres = todos.map { it.nombre }.toTypedArray()
        val marcados = todos.map { it.id in ids }.toBooleanArray()

        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.elegir_paradas)
            .setMultiChoiceItems(nombres, marcados) { _, posicion, marcado ->
                marcados[posicion] = marcado
            }
            .setPositiveButton(R.string.aceptar) { _, _ ->
                val elegidos = todos.filterIndexed { posicion, _ -> marcados[posicion] }
                viewModel.cambiarParadas(elegidos.map { it.id })
            }
            .setNegativeButton(R.string.cancelar, null)
            // Para usar un sitio que todavía no existe: se guardan las casillas marcadas,
            // se abre el formulario del establecimiento y después se vuelve a este diálogo.
            .setNeutralButton(R.string.nuevo_establecimiento) { _, _ ->
                val elegidos = todos.filterIndexed { posicion, _ -> marcados[posicion] }
                viewModel.cambiarParadas(elegidos.map { it.id })
                mostrarFormularioEstablecimiento()
            }
            .show()
    }

    // Formulario para crear un establecimiento sin salir de la pantalla de la ruta.
    private fun mostrarFormularioEstablecimiento() {
        val vista = layoutInflater.inflate(R.layout.dialogo_establecimiento, null)
        val campoNombre = vista.findViewById<TextInputEditText>(R.id.campoNombre)
        val campoDireccion = vista.findViewById<TextInputEditText>(R.id.campoDireccion)
        val campoTipo = vista.findViewById<TextInputEditText>(R.id.campoTipo)
        val campoEspecialidad = vista.findViewById<TextInputEditText>(R.id.campoEspecialidad)

        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.nuevo_establecimiento)
            .setView(vista)
            .setPositiveButton(R.string.guardar) { _, _ ->
                viewModel.crearEstablecimiento(
                    campoNombre.text.toString().trim(),
                    campoDireccion.text.toString().trim(),
                    campoTipo.text.toString().trim(),
                    campoEspecialidad.text.toString().trim()
                )
            }
            .setNegativeButton(R.string.cancelar) { _, _ -> elegirParadas() }
            .show()
    }

    companion object {
        const val EXTRA_ID_RUTA = "idRuta"
    }
}
