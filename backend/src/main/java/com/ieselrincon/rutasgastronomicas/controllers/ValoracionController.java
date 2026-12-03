package com.ieselrincon.rutasgastronomicas.controllers;

import com.ieselrincon.rutasgastronomicas.dto.ValoracionRequest;
import com.ieselrincon.rutasgastronomicas.models.Valoracion;
import com.ieselrincon.rutasgastronomicas.services.ValoracionService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ValoracionController {
    private final ValoracionService servicio;

    public ValoracionController(ValoracionService servicio) {
        this.servicio = servicio;
    }

    @GetMapping("/rutas/{idRuta}/valoraciones")
    public List<Valoracion> listarPorRuta(@PathVariable Integer idRuta) {
        return servicio.listarPorRuta(idRuta);
    }

    @PostMapping("/rutas/{idRuta}/valoraciones")
    public ResponseEntity<Valoracion> crear(@PathVariable Integer idRuta,
                                            @Valid @RequestBody ValoracionRequest datos) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicio.crear(idRuta, datos));
    }

    @PutMapping("/valoraciones/{id}")
    public Valoracion actualizar(@PathVariable Integer id, @Valid @RequestBody ValoracionRequest datos) {
        return servicio.actualizar(id, datos);
    }

    // El usuario que elimina se indica con un parámetro: DELETE /api/valoraciones/3?usuarioId=1
    @DeleteMapping("/valoraciones/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id, @RequestParam Integer usuarioId) {
        servicio.eliminar(id, usuarioId);
        return ResponseEntity.noContent().build();
    }
}
