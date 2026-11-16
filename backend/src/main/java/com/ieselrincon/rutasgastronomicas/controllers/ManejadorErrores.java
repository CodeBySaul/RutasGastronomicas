package com.ieselrincon.rutasgastronomicas.controllers;

import com.ieselrincon.rutasgastronomicas.exceptions.ConflictoException;
import com.ieselrincon.rutasgastronomicas.exceptions.CredencialesIncorrectasException;
import com.ieselrincon.rutasgastronomicas.exceptions.NoEncontradoException;
import com.ieselrincon.rutasgastronomicas.exceptions.PermisoDenegadoException;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

// Convierte las excepciones en respuestas HTTP con un JSON {"error": "mensaje"},
// para que la app pueda mostrar al usuario qué ha fallado.
@RestControllerAdvice
public class ManejadorErrores {

    @ExceptionHandler(NoEncontradoException.class)
    public ResponseEntity<Map<String, String>> noEncontrado(NoEncontradoException ex) {
        return respuesta(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(ConflictoException.class)
    public ResponseEntity<Map<String, String>> conflicto(ConflictoException ex) {
        return respuesta(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(CredencialesIncorrectasException.class)
    public ResponseEntity<Map<String, String>> credencialesIncorrectas(CredencialesIncorrectasException ex) {
        return respuesta(HttpStatus.UNAUTHORIZED, ex.getMessage());
    }

    @ExceptionHandler(PermisoDenegadoException.class)
    public ResponseEntity<Map<String, String>> permisoDenegado(PermisoDenegadoException ex) {
        return respuesta(HttpStatus.FORBIDDEN, ex.getMessage());
    }

    // Salta cuando falta un parámetro obligatorio de la URL, como ?usuarioId=1.
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<Map<String, String>> faltaParametro(MissingServletRequestParameterException ex) {
        return respuesta(HttpStatus.BAD_REQUEST, "Falta el parámetro " + ex.getParameterName());
    }

    // Salta cuando un parámetro o una parte de la URL no tiene el tipo esperado (un id que no es un número).
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, String>> tipoIncorrecto(MethodArgumentTypeMismatchException ex) {
        return respuesta(HttpStatus.BAD_REQUEST, "El valor de " + ex.getName() + " no es válido");
    }

    // Salta cuando los datos recibidos no cumplen las validaciones (@Valid).
    // Junta en un solo texto los mensajes de todos los campos incorrectos.
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> datosNoValidos(MethodArgumentNotValidException ex) {
        StringBuilder mensaje = new StringBuilder();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            if (mensaje.length() > 0) {
                mensaje.append(". ");
            }
            mensaje.append(error.getDefaultMessage());
        }
        return respuesta(HttpStatus.BAD_REQUEST, mensaje.toString());
    }

    // Salta cuando el cuerpo de la petición no es un JSON correcto.
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> jsonIncorrecto(HttpMessageNotReadableException ex) {
        return respuesta(HttpStatus.BAD_REQUEST, "El cuerpo de la petición no es un JSON válido");
    }

    private ResponseEntity<Map<String, String>> respuesta(HttpStatus estado, String mensaje) {
        return ResponseEntity.status(estado).body(Map.of("error", mensaje));
    }
}
