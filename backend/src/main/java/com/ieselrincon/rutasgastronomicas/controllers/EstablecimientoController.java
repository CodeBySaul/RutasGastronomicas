package com.ieselrincon.rutasgastronomicas.controllers;

import com.ieselrincon.rutasgastronomicas.models.Establecimiento;
import com.ieselrincon.rutasgastronomicas.services.EstablecimientoService;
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
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/establecimientos")
public class EstablecimientoController {
    private final EstablecimientoService servicio;

    public EstablecimientoController(EstablecimientoService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public List<Establecimiento> listar() {
        return servicio.listar();
    }

    @GetMapping("/{id}")
    public Establecimiento obtener(@PathVariable Integer id) {
        return servicio.obtener(id);
    }

    @PostMapping
    public ResponseEntity<Establecimiento> crear(@Valid @RequestBody Establecimiento datos) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicio.crear(datos));
    }

    @PutMapping("/{id}")
    public Establecimiento actualizar(@PathVariable Integer id, @Valid @RequestBody Establecimiento datos) {
        return servicio.actualizar(id, datos);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        servicio.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
