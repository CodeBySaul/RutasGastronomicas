package com.ieselrincon.rutasgastronomicas.exceptions;

// Se lanza cuando un usuario intenta hacer algo que no le corresponde,
// por ejemplo eliminar la valoración de otro.
// ManejadorErrores la convierte en una respuesta 403.
public class PermisoDenegadoException extends RuntimeException {
    public PermisoDenegadoException(String mensaje) {
        super(mensaje);
    }
}
