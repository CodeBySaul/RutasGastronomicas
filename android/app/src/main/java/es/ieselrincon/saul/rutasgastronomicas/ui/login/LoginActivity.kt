package es.ieselrincon.saul.rutasgastronomicas.ui.login

import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.textfield.TextInputEditText
import es.ieselrincon.saul.rutasgastronomicas.R
import es.ieselrincon.saul.rutasgastronomicas.data.Sesion
import es.ieselrincon.saul.rutasgastronomicas.ui.ajustarABarrasDelSistema
import es.ieselrincon.saul.rutasgastronomicas.ui.rutas.RutasActivity

class LoginActivity : AppCompatActivity() {
    // "by viewModels()" crea el ViewModel y lo conserva aunque se gire la pantalla.
    private val viewModel: LoginViewModel by viewModels()

    // Muestra el diálogo del sistema para pedir un permiso. No hace falta
    // hacer nada con la respuesta: si se deniega, las llamadas darán error de conexión.
    private val pedirPermiso =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        pedirPermisoRedLocal()
        val sesion = Sesion(this)

        // Si ya hay una sesión guardada no hace falta volver a identificarse.
        if (sesion.haySesion()) {
            abrirRutas()
            return
        }

        enableEdgeToEdge()
        setContentView(R.layout.activity_login)
        ajustarABarrasDelSistema(findViewById(R.id.main))

        val campoEmail = findViewById<TextInputEditText>(R.id.campoEmail)
        val campoPassword = findViewById<TextInputEditText>(R.id.campoPassword)
        val botonEntrar = findViewById<Button>(R.id.botonEntrar)
        val botonRegistro = findViewById<Button>(R.id.botonRegistro)
        val progreso = findViewById<ProgressBar>(R.id.progreso)

        botonEntrar.setOnClickListener {
            viewModel.iniciarSesion(
                campoEmail.text.toString().trim(),
                campoPassword.text.toString()
            )
        }
        botonRegistro.setOnClickListener {
            startActivity(Intent(this, RegistroActivity::class.java))
        }

        // La pantalla observa los datos del ViewModel y reacciona cuando cambian.
        viewModel.usuario.observe(this) { usuario ->
            sesion.guardar(usuario)
            abrirRutas()
        }
        viewModel.error.observe(this) { mensaje ->
            Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
        }
        viewModel.cargando.observe(this) { cargando ->
            progreso.visibility = if (cargando) View.VISIBLE else View.GONE
            botonEntrar.isEnabled = !cargando
        }
    }

    // Las versiones nuevas de Android (API 36 o superior) no dejan conectar con la
    // red local, donde está el backend, hasta que el usuario concede este permiso.
    private fun pedirPermisoRedLocal() {
        val permiso = "android.permission.ACCESS_LOCAL_NETWORK"
        val concedido = ContextCompat.checkSelfPermission(this, permiso) ==
            PackageManager.PERMISSION_GRANTED
        if (Build.VERSION.SDK_INT >= 36 && !concedido) {
            pedirPermiso.launch(permiso)
        }
    }

    private fun abrirRutas() {
        startActivity(Intent(this, RutasActivity::class.java))
        finish()
    }
}
