package com.ieselrincon.rutasgastronomicas.repositories;

import com.ieselrincon.rutasgastronomicas.models.Ruta;
import org.springframework.data.jpa.repository.JpaRepository;

// Spring Data JPA aporta findAll, findById, save, delete...
public interface RutaRepository extends JpaRepository<Ruta, Integer> { }
