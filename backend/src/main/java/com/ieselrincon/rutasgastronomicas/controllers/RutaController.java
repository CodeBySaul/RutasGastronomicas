package com.ieselrincon.rutasgastronomicas.controllers;

import com.ieselrincon.rutasgastronomicas.models.Establecimiento;
import com.ieselrincon.rutasgastronomicas.models.Ruta;
import com.ieselrincon.rutasgastronomicas.services.RutaService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Set;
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
@RequestMapping("/api/rutas")
public class RutaController {
    private final RutaService servicio;

    public RutaController(RutaService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public List<Ruta> listar() {
        return servicio.listar();
    }

    @GetMapping("/{id}")
    public Ruta obtener(@PathVariable Integer id) {
        return servicio.obtener(id);
    }

    // @Valid comprueba las validaciones de Ruta antes de entrar en el método.
    @PostMapping
    public ResponseEntity<Ruta> crear(@Valid @RequestBody Ruta datos) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicio.crear(datos));
    }

    @PutMapping("/{id}")
    public Ruta actualizar(@PathVariable Integer id, @Valid @RequestBody Ruta datos) {
        return servicio.actualizar(id, datos);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        servicio.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    // ----- Paradas de una ruta: relación N:M con Establecimiento -----

    @GetMapping("/{id}/establecimientos")
    public Set<Establecimiento> listarEstablecimientos(@PathVariable Integer id) {
        return servicio.listarEstablecimientos(id);
    }

    // Añade un establecimiento que ya existe como parada de la ruta.
    @PostMapping("/{id}/establecimientos/{idEstablecimiento}")
    public ResponseEntity<Ruta> anadirEstablecimiento(@PathVariable Integer id,
                                                      @PathVariable Integer idEstablecimiento) {
        Ruta ruta = servicio.anadirEstablecimiento(id, idEstablecimiento);
        return ResponseEntity.status(HttpStatus.CREATED).body(ruta);
    }

    // Recibe la lista de ids, por ejemplo [1, 3], y sustituye todas las paradas.
    @PutMapping("/{id}/establecimientos")
    public Ruta cambiarEstablecimientos(@PathVariable Integer id,
                                        @RequestBody List<Integer> idsEstablecimientos) {
        return servicio.cambiarEstablecimientos(id, idsEstablecimientos);
    }

    @DeleteMapping("/{id}/establecimientos/{idEstablecimiento}")
    public Ruta quitarEstablecimiento(@PathVariable Integer id,
                                      @PathVariable Integer idEstablecimiento) {
        return servicio.quitarEstablecimiento(id, idEstablecimiento);
    }
}
