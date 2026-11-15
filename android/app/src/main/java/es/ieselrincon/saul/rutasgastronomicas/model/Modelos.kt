package es.ieselrincon.saul.rutasgastronomicas.model

// Datos que devuelve el backend. Los nombres de las propiedades
// coinciden con los del JSON para que Gson los rellene solo.

data class Usuario(
    val id: Int,
    val nombre: String,
    val email: String
)

data class Establecimiento(
    val id: Int,
    val nombre: String,
    val direccion: String,
    val tipo: String,
    val especialidad: String?
)

data class Ruta(
    val id: Int,
    val nombre: String,
    val descripcion: String?,
    val ubicacion: String,
    val tematica: String,
    val precioMedio: Double,
    val establecimientos: List<Establecimiento>,
    val valoracionMedia: Double?,
    val numeroValoraciones: Int
)

data class Valoracion(
    val id: Int,
    val puntuacion: Int,
    val comentario: String?,
    val fecha: String,
    val usuario: Usuario
)
