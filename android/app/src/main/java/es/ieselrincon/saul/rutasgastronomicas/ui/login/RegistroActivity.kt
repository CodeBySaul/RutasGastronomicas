package es.ieselrincon.saul.rutasgastronomicas.ui.login

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.textfield.TextInputEditText
import es.ieselrincon.saul.rutasgastronomicas.R
import es.ieselrincon.saul.rutasgastronomicas.data.Sesion
import es.ieselrincon.saul.rutasgastronomicas.ui.ajustarABarrasDelSistema
import es.ieselrincon.saul.rutasgastronomicas.ui.rutas.RutasActivity

class RegistroActivity : AppCompatActivity() {
    private val viewModel: LoginViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_registro)
        ajustarABarrasDelSistema(findViewById(R.id.main))

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        val campoNombre = findViewById<TextInputEditText>(R.id.campoNombre)
        val campoEmail = findViewById<TextInputEditText>(R.id.campoEmail)
        val campoPassword = findViewById<TextInputEditText>(R.id.campoPassword)
        val botonRegistrarme = findViewById<Button>(R.id.botonRegistrarme)
        val progreso = findViewById<ProgressBar>(R.id.progreso)

        toolbar.setNavigationOnClickListener { finish() }

        botonRegistrarme.setOnClickListener {
            viewModel.registrar(
                campoNombre.text.toString().trim(),
                campoEmail.text.toString().trim(),
                campoPassword.text.toString()
            )
        }

        viewModel.usuario.observe(this) { usuario ->
            Sesion(this).guardar(usuario)
            // Se abre la lista de rutas y se cierran las pantallas de acceso.
            val intent = Intent(this, RutasActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }
        viewModel.error.observe(this) { mensaje ->
            Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
        }
        viewModel.cargando.observe(this) { cargando ->
            progreso.visibility = if (cargando) View.VISIBLE else View.GONE
            botonRegistrarme.isEnabled = !cargando
        }
    }
}
