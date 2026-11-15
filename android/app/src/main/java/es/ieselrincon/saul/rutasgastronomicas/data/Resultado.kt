package es.ieselrincon.saul.rutasgastronomicas.data

// Resultado de una llamada al backend:
// o sale bien y trae los datos, o falla y trae un mensaje para el usuario.
sealed class Resultado<out T> {
    data class Exito<T>(val datos: T) : Resultado<T>()
    data class Error(val mensaje: String) : Resultado<Nothing>()
}
