package es.ieselrincon.saul.rutasgastronomicas.ui.perfil

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import es.ieselrincon.saul.rutasgastronomicas.R
import es.ieselrincon.saul.rutasgastronomicas.data.Sesion
import es.ieselrincon.saul.rutasgastronomicas.ui.ajustarABarrasDelSistema
import es.ieselrincon.saul.rutasgastronomicas.ui.login.LoginActivity

// Pantalla "Mi cuenta": ver, modificar y eliminar el usuario.
class PerfilActivity : AppCompatActivity() {
    private val viewModel: PerfilViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_perfil)
        ajustarABarrasDelSistema(findViewById(R.id.main))

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        val campoNombre = findViewById<TextInputEditText>(R.id.campoNombre)
        val campoEmail = findViewById<TextInputEditText>(R.id.campoEmail)
        val campoPassword = findViewById<TextInputEditText>(R.id.campoPassword)
        val botonGuardar = findViewById<Button>(R.id.botonGuardar)
        val botonEliminar = findViewById<Button>(R.id.botonEliminar)

        val sesion = Sesion(this)
        toolbar.setNavigationOnClickListener { finish() }

        botonGuardar.setOnClickListener {
            viewModel.guardar(
                sesion.idUsuario(),
                campoNombre.text.toString().trim(),
                campoEmail.text.toString().trim(),
                campoPassword.text.toString()
            )
        }
        botonEliminar.setOnClickListener {
            MaterialAlertDialogBuilder(this)
                .setTitle(R.string.eliminar_cuenta)
                .setMessage(R.string.confirmar_eliminar_cuenta)
                .setNegativeButton(R.string.cancelar, null)
                .setPositiveButton(R.string.eliminar) { _, _ -> viewModel.eliminar(sesion.idUsuario()) }
                .show()
        }

        viewModel.usuario.observe(this) { usuario ->
            // Solo se rellenan si están vacíos, para no borrar lo que el usuario ya haya escrito.
            if (campoNombre.text.isNullOrEmpty()) campoNombre.setText(usuario.nombre)
            if (campoEmail.text.isNullOrEmpty()) campoEmail.setText(usuario.email)
        }
        viewModel.guardado.observe(this) { usuario ->
            sesion.guardar(usuario)
            Toast.makeText(this, R.string.cuenta_guardada, Toast.LENGTH_SHORT).show()
            finish()
        }
        viewModel.eliminado.observe(this) { eliminado ->
            if (eliminado) {
                sesion.cerrar()
                val intent = Intent(this, LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
            }
        }
        viewModel.error.observe(this) { mensaje ->
            Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
        }

        viewModel.cargar(sesion.idUsuario())
    }
}
