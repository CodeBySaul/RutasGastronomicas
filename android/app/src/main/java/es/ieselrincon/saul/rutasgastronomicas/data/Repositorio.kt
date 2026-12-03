package es.ieselrincon.saul.rutasgastronomicas.data

import android.util.Log
import es.ieselrincon.saul.rutasgastronomicas.model.Establecimiento
import es.ieselrincon.saul.rutasgastronomicas.model.EstablecimientoPeticion
import es.ieselrincon.saul.rutasgastronomicas.model.LoginPeticion
import es.ieselrincon.saul.rutasgastronomicas.model.PerfilPeticion
import es.ieselrincon.saul.rutasgastronomicas.model.RegistroPeticion
import es.ieselrincon.saul.rutasgastronomicas.model.Ruta
import es.ieselrincon.saul.rutasgastronomicas.model.RutaPeticion
import es.ieselrincon.saul.rutasgastronomicas.model.Usuario
import es.ieselrincon.saul.rutasgastronomicas.model.Valoracion
import es.ieselrincon.saul.rutasgastronomicas.model.ValoracionPeticion
import java.io.IOException
import org.json.JSONException
import org.json.JSONObject
import retrofit2.Response

// Es la parte "Model" de MVVM: los ViewModel piden aquí los datos
// y no saben nada de Retrofit ni de HTTP.
class Repositorio {
    private val api = RetrofitClient.api

    // ----- Usuarios -----
    suspend fun registrar(nombre: String, email: String, password: String): Resultado<Usuario> =
        llamar { api.registrar(RegistroPeticion(nombre, email, password)) }

    suspend fun iniciarSesion(email: String, password: String): Resultado<Usuario> =
        llamar { api.iniciarSesion(LoginPeticion(email, password)) }

    suspend fun obtenerUsuario(id: Int): Resultado<Usuario> = llamar { api.obtenerUsuario(id) }

    suspend fun actualizarUsuario(id: Int, datos: PerfilPeticion): Resultado<Usuario> =
        llamar { api.actualizarUsuario(id, datos) }

    suspend fun eliminarUsuario(id: Int): Resultado<Unit> = llamarSinDatos { api.eliminarUsuario(id) }

    // ----- Rutas -----
    suspend fun listarRutas(): Resultado<List<Ruta>> = llamar { api.listarRutas() }

    suspend fun obtenerRuta(id: Int): Resultado<Ruta> = llamar { api.obtenerRuta(id) }

    suspend fun crearRuta(datos: RutaPeticion): Resultado<Ruta> = llamar { api.crearRuta(datos) }

    suspend fun actualizarRuta(id: Int, datos: RutaPeticion): Resultado<Ruta> =
        llamar { api.actualizarRuta(id, datos) }

    suspend fun eliminarRuta(id: Int): Resultado<Unit> = llamarSinDatos { api.eliminarRuta(id) }

    suspend fun cambiarEstablecimientos(idRuta: Int, ids: List<Int>): Resultado<Ruta> =
        llamar { api.cambiarEstablecimientos(idRuta, ids) }

    // ----- Establecimientos -----
    suspend fun listarEstablecimientos(): Resultado<List<Establecimiento>> =
        llamar { api.listarEstablecimientos() }

    suspend fun crearEstablecimiento(datos: EstablecimientoPeticion): Resultado<Establecimiento> =
        llamar { api.crearEstablecimiento(datos) }

    suspend fun actualizarEstablecimiento(id: Int, datos: EstablecimientoPeticion): Resultado<Establecimiento> =
        llamar { api.actualizarEstablecimiento(id, datos) }

    suspend fun eliminarEstablecimiento(id: Int): Resultado<Unit> =
        llamarSinDatos { api.eliminarEstablecimiento(id) }

    // ----- Valoraciones -----
    suspend fun listarValoraciones(idRuta: Int): Resultado<List<Valoracion>> =
        llamar { api.listarValoraciones(idRuta) }

    suspend fun crearValoracion(idRuta: Int, datos: ValoracionPeticion): Resultado<Valoracion> =
        llamar { api.crearValoracion(idRuta, datos) }

    suspend fun actualizarValoracion(id: Int, datos: ValoracionPeticion): Resultado<Valoracion> =
        llamar { api.actualizarValoracion(id, datos) }

    suspend fun eliminarValoracion(id: Int, idUsuario: Int): Resultado<Unit> =
        llamarSinDatos { api.eliminarValoracion(id, idUsuario) }

    // Hace una llamada que devuelve datos y la convierte en un Resultado.
    private suspend fun <T> llamar(llamada: suspend () -> Response<T>): Resultado<T> {
        return try {
            val respuesta = llamada()
            val cuerpo = respuesta.body()
            if (respuesta.isSuccessful && cuerpo != null) {
                Resultado.Exito(cuerpo)
            } else {
                Resultado.Error(leerError(respuesta))
            }
        } catch (e: IOException) {
            // El detalle del fallo queda en Logcat para poder investigarlo.
            Log.e("Repositorio", "Fallo de red", e)
            Resultado.Error(SIN_CONEXION)
        }
    }

    // Igual que la anterior, para las llamadas que no devuelven nada (los DELETE).
    private suspend fun llamarSinDatos(llamada: suspend () -> Response<Unit>): Resultado<Unit> {
        return try {
            val respuesta = llamada()
            if (respuesta.isSuccessful) {
                Resultado.Exito(Unit)
            } else {
                Resultado.Error(leerError(respuesta))
            }
        } catch (e: IOException) {
            // El detalle del fallo queda en Logcat para poder investigarlo.
            Log.e("Repositorio", "Fallo de red", e)
            Resultado.Error(SIN_CONEXION)
        }
    }

    // El backend responde a los errores con un JSON {"error": "mensaje"}.
    private fun leerError(respuesta: Response<*>): String {
        val texto = respuesta.errorBody()?.string() ?: ""
        return try {
            JSONObject(texto).getString("error")
        } catch (e: JSONException) {
            "Error ${respuesta.code()}"
        }
    }

    companion object {
        private const val SIN_CONEXION = "No se puede conectar con el servidor"
    }
}
