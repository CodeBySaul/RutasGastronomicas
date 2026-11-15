package com.ieselrincon.rutasgastronomicas.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// Datos que envía la app para valorar una ruta.
public class ValoracionRequest {
    @NotNull(message = "Falta el usuario que valora")
    private Integer usuarioId;

    @NotNull(message = "La puntuación es obligatoria")
    @Min(value = 1, message = "La puntuación mínima es 1")
    @Max(value = 5, message = "La puntuación máxima es 5")
    private Integer puntuacion;

    @Size(max = 300, message = "El comentario no puede superar los 300 caracteres")
    private String comentario;

    public ValoracionRequest() { }

    public ValoracionRequest(Integer usuarioId, Integer puntuacion, String comentario) {
        this.usuarioId = usuarioId;
        this.puntuacion = puntuacion;
        this.comentario = comentario;
    }

    public Integer getUsuarioId() { return usuarioId; }
    public void setUsuarioId(Integer usuarioId) { this.usuarioId = usuarioId; }
    public Integer getPuntuacion() { return puntuacion; }
    public void setPuntuacion(Integer puntuacion) { this.puntuacion = puntuacion; }
    public String getComentario() { return comentario; }
    public void setComentario(String comentario) { this.comentario = comentario; }
}
