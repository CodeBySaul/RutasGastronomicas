package com.ieselrincon.rutasgastronomicas.repositories;

import com.ieselrincon.rutasgastronomicas.models.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {
    // Spring Data JPA genera la consulta a partir del nombre del método.
    // Devuelve null si no hay ningún usuario con ese email.
    Usuario findByEmail(String email);
}
