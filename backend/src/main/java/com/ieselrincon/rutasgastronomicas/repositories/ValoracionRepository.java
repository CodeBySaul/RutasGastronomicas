package com.ieselrincon.rutasgastronomicas.repositories;

import com.ieselrincon.rutasgastronomicas.models.Ruta;
import com.ieselrincon.rutasgastronomicas.models.Usuario;
import com.ieselrincon.rutasgastronomicas.models.Valoracion;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ValoracionRepository extends JpaRepository<Valoracion, Integer> {
    // Consulta generada por el nombre del método: ¿ese usuario ya valoró esa ruta?
    boolean existsByUsuarioAndRuta(Usuario usuario, Ruta ruta);
}
