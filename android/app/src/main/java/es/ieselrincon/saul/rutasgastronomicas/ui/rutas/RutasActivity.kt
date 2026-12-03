package es.ieselrincon.saul.rutasgastronomicas.ui.rutas

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import es.ieselrincon.saul.rutasgastronomicas.R
import es.ieselrincon.saul.rutasgastronomicas.data.Sesion
import es.ieselrincon.saul.rutasgastronomicas.ui.ajustarABarrasDelSistema
import es.ieselrincon.saul.rutasgastronomicas.ui.establecimientos.EstablecimientosActivity
import es.ieselrincon.saul.rutasgastronomicas.ui.login.LoginActivity
import es.ieselrincon.saul.rutasgastronomicas.ui.perfil.PerfilActivity

class RutasActivity : AppCompatActivity() {
    private val viewModel: RutasViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_rutas)
        ajustarABarrasDelSistema(findViewById(R.id.main))

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        val campoBuscar = findViewById<TextInputEditText>(R.id.campoBuscar)
        val listaRutas = findViewById<RecyclerView>(R.id.listaRutas)
        val textoVacio = findViewById<TextView>(R.id.textoVacio)
        val progreso = findViewById<ProgressBar>(R.id.progreso)
        val botonNueva = findViewById<FloatingActionButton>(R.id.botonNueva)

        val sesion = Sesion(this)
        toolbar.subtitle = getString(R.string.hola_usuario, sesion.nombreUsuario())
        toolbar.setOnMenuItemClickListener { opcion ->
            when (opcion.itemId) {
                R.id.menuEstablecimientos -> {
                    startActivity(Intent(this, EstablecimientosActivity::class.java))
                    true
                }
                R.id.menuCuenta -> {
                    startActivity(Intent(this, PerfilActivity::class.java))
                    true
                }
                R.id.menuCerrarSesion -> {
                    sesion.cerrar()
                    startActivity(Intent(this, LoginActivity::class.java))
                    finish()
                    true
                }
                else -> false
            }
        }

        // Al pulsar una ruta se abre su detalle.
        val adaptador = RutasAdapter { ruta ->
            val intent = Intent(this, DetalleRutaActivity::class.java)
            intent.putExtra(DetalleRutaActivity.EXTRA_ID_RUTA, ruta.id)
            startActivity(intent)
        }
        listaRutas.layoutManager = LinearLayoutManager(this)
        listaRutas.adapter = adaptador

        campoBuscar.doAfterTextChanged { texto -> viewModel.buscar(texto.toString()) }

        botonNueva.setOnClickListener {
            startActivity(Intent(this, FormularioRutaActivity::class.java))
        }

        viewModel.rutas.observe(this) { rutas ->
            adaptador.actualizar(rutas)
            textoVacio.visibility = if (rutas.isEmpty()) View.VISIBLE else View.GONE
        }
        viewModel.error.observe(this) { mensaje ->
            Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
        }
        viewModel.cargando.observe(this) { cargando ->
            progreso.visibility = if (cargando) View.VISIBLE else View.GONE
        }
    }

    // Se recarga la lista cada vez que la pantalla vuelve a verse,
    // por si se ha creado, editado o borrado una ruta en otra pantalla.
    override fun onResume() {
        super.onResume()
        findViewById<MaterialToolbar>(R.id.toolbar).subtitle =
            getString(R.string.hola_usuario, Sesion(this).nombreUsuario())
        viewModel.cargar()
    }
}
