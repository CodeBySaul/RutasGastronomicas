package es.ieselrincon.saul.rutasgastronomicas.data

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
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

// Cada función corresponde a un endpoint del backend.
// Retrofit genera el código que hace la llamada HTTP.
interface ApiService {

    // ----- Usuarios -----
    @POST("usuarios")
    suspend fun registrar(@Body datos: RegistroPeticion): Response<Usuario>

    @POST("usuarios/login")
    suspend fun iniciarSesion(@Body datos: LoginPeticion): Response<Usuario>

    @GET("usuarios/{id}")
    suspend fun obtenerUsuario(@Path("id") id: Int): Response<Usuario>

    @PUT("usuarios/{id}")
    suspend fun actualizarUsuario(@Path("id") id: Int, @Body datos: PerfilPeticion): Response<Usuario>

    @DELETE("usuarios/{id}")
    suspend fun eliminarUsuario(@Path("id") id: Int): Response<Unit>

    // ----- Rutas -----
    @GET("rutas")
    suspend fun listarRutas(): Response<List<Ruta>>

    @GET("rutas/{id}")
    suspend fun obtenerRuta(@Path("id") id: Int): Response<Ruta>

    @POST("rutas")
    suspend fun crearRuta(@Body datos: RutaPeticion): Response<Ruta>

    @PUT("rutas/{id}")
    suspend fun actualizarRuta(@Path("id") id: Int, @Body datos: RutaPeticion): Response<Ruta>

    @DELETE("rutas/{id}")
    suspend fun eliminarRuta(@Path("id") id: Int): Response<Unit>

    // Paradas de la ruta (relación N:M): se envía la lista de ids de establecimientos.
    @PUT("rutas/{id}/establecimientos")
    suspend fun cambiarEstablecimientos(@Path("id") id: Int, @Body ids: List<Int>): Response<Ruta>

    // ----- Establecimientos -----
    @GET("establecimientos")
    suspend fun listarEstablecimientos(): Response<List<Establecimiento>>

    @POST("establecimientos")
    suspend fun crearEstablecimiento(@Body datos: EstablecimientoPeticion): Response<Establecimiento>

    @PUT("establecimientos/{id}")
    suspend fun actualizarEstablecimiento(
        @Path("id") id: Int,
        @Body datos: EstablecimientoPeticion
    ): Response<Establecimiento>

    @DELETE("establecimientos/{id}")
    suspend fun eliminarEstablecimiento(@Path("id") id: Int): Response<Unit>

    // ----- Valoraciones -----
    @GET("rutas/{id}/valoraciones")
    suspend fun listarValoraciones(@Path("id") idRuta: Int): Response<List<Valoracion>>

    @POST("rutas/{id}/valoraciones")
    suspend fun crearValoracion(@Path("id") idRuta: Int, @Body datos: ValoracionPeticion): Response<Valoracion>

    @PUT("valoraciones/{id}")
    suspend fun actualizarValoracion(@Path("id") id: Int, @Body datos: ValoracionPeticion): Response<Valoracion>

    // El backend solo deja eliminar una valoración a su autor, por eso se envía el usuario.
    @DELETE("valoraciones/{id}")
    suspend fun eliminarValoracion(@Path("id") id: Int, @Query("usuarioId") idUsuario: Int): Response<Unit>
}
