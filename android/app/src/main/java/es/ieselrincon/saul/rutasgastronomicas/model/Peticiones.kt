package es.ieselrincon.saul.rutasgastronomicas.model

// Datos que la app envía al backend en el cuerpo de las peticiones.

data class LoginPeticion(
    val email: String,
    val password: String
)

data class RegistroPeticion(
    val nombre: String,
    val email: String,
    val password: String
)

// Si password es null, Gson no lo envía y la contraseña no cambia.
data class PerfilPeticion(
    val nombre: String,
    val email: String,
    val password: String?
)

data class RutaPeticion(
    val nombre: String,
    val descripcion: String?,
    val ubicacion: String,
    val tematica: String,
    val precioMedio: Double
)

data class EstablecimientoPeticion(
    val nombre: String,
    val direccion: String,
    val tipo: String,
    val especialidad: String?
)

data class ValoracionPeticion(
    val usuarioId: Int,
    val puntuacion: Int,
    val comentario: String?
)
