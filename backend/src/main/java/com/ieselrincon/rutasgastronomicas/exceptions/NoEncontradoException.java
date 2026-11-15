package com.ieselrincon.rutasgastronomicas.exceptions;

// Se lanza cuando se pide algo que no existe.
// ManejadorErrores la convierte en una respuesta 404.
public class NoEncontradoException extends RuntimeException {
    public NoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
