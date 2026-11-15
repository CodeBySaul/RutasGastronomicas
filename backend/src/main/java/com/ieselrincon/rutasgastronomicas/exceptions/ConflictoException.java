package com.ieselrincon.rutasgastronomicas.exceptions;

// Se lanza cuando la operación choca con datos que ya existen
// (email repetido, ruta ya valorada, parada repetida).
// ManejadorErrores la convierte en una respuesta 409.
public class ConflictoException extends RuntimeException {
    public ConflictoException(String mensaje) {
        super(mensaje);
    }
}
