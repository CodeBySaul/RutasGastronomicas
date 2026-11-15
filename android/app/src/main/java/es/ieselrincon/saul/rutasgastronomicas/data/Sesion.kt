package es.ieselrincon.saul.rutasgastronomicas.data

import android.content.Context
import es.ieselrincon.saul.rutasgastronomicas.model.Usuario

// Guarda en SharedPreferences el usuario que ha iniciado sesión,
// para no pedir el email y la contraseña cada vez que se abre la app.
class Sesion(context: Context) {
    private val preferencias = context.getSharedPreferences("sesion", Context.MODE_PRIVATE)

    fun guardar(usuario: Usuario) {
        preferencias.edit()
            .putInt("id", usuario.id)
            .putString("nombre", usuario.nombre)
            .apply()
    }

    fun haySesion(): Boolean = preferencias.contains("id")

    fun idUsuario(): Int = preferencias.getInt("id", -1)

    fun nombreUsuario(): String = preferencias.getString("nombre", "") ?: ""

    fun cerrar() {
        preferencias.edit().clear().apply()
    }
}
