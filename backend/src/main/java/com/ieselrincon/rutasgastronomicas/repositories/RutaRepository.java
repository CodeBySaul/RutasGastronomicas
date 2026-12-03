package com.ieselrincon.rutasgastronomicas.repositories;

import com.ieselrincon.rutasgastronomicas.models.Ruta;
import org.springframework.data.jpa.repository.JpaRepository;

// Acceso a la tabla rutas. No hace falta escribir métodos: al extender JpaRepository
// ya tiene findAll, findById, save, delete...
public interface RutaRepository extends JpaRepository<Ruta, Integer> { }
