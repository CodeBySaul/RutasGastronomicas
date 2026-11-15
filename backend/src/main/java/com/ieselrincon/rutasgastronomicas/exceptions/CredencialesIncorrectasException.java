package com.ieselrincon.rutasgastronomicas.exceptions;

// Se lanza cuando el email o la contraseña del inicio de sesión no son correctos.
// ManejadorErrores la convierte en una respuesta 401.
public class CredencialesIncorrectasException extends RuntimeException {
    public CredencialesIncorrectasException(String mensaje) {
        super(mensaje);
    }
}
