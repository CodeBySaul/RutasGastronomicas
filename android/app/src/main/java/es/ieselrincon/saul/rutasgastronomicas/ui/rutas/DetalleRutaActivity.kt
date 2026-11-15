package es.ieselrincon.saul.rutasgastronomicas.ui.rutas

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import es.ieselrincon.saul.rutasgastronomicas.R
import es.ieselrincon.saul.rutasgastronomicas.data.Sesion
import es.ieselrincon.saul.rutasgastronomicas.ui.theme.RutasGastronomicasTheme

// Pantalla hecha con Jetpack Compose: no tiene layout XML.
// La interfaz está en PantallaDetalle.kt.
class DetalleRutaActivity : ComponentActivity() {
    private val viewModel: DetalleRutaViewModel by viewModels()
    private var idRuta = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        idRuta = intent.getIntExtra(EXTRA_ID_RUTA, -1)
        val idUsuario = Sesion(this).idUsuario()

        setContent {
            RutasGastronomicasTheme {
                PantallaDetalle(
                    viewModel = viewModel,
                    idUsuario = idUsuario,
                    onVolver = { finish() },
                    onEditar = {
                        val intent = Intent(this, FormularioRutaActivity::class.java)
                        intent.putExtra(FormularioRutaActivity.EXTRA_ID_RUTA, idRuta)
                        startActivity(intent)
                    }
                )
            }
        }

        viewModel.error.observe(this) { mensaje ->
            Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
        }
        // Cuando la ruta se elimina, se cierra la pantalla.
        viewModel.eliminada.observe(this) { eliminada ->
            if (eliminada) {
                Toast.makeText(this, R.string.ruta_eliminada, Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }

    // Se recarga al volver a la pantalla, por si la ruta se ha editado.
    override fun onResume() {
        super.onResume()
        viewModel.cargar(idRuta)
    }

    companion object {
        const val EXTRA_ID_RUTA = "idRuta"
    }
}
