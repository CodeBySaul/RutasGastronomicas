package com.ieselrincon.rutasgastronomicas.services;

import com.ieselrincon.rutasgastronomicas.dto.LoginRequest;
import com.ieselrincon.rutasgastronomicas.dto.RegistroRequest;
import com.ieselrincon.rutasgastronomicas.exceptions.ConflictoException;
import com.ieselrincon.rutasgastronomicas.exceptions.CredencialesIncorrectasException;
import com.ieselrincon.rutasgastronomicas.models.Usuario;
import com.ieselrincon.rutasgastronomicas.repositories.UsuarioRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UsuarioService {
    private final UsuarioRepository repositorio;
    private final BCryptPasswordEncoder cifrador = new BCryptPasswordEncoder();

    public UsuarioService(UsuarioRepository repositorio) {
        this.repositorio = repositorio;
    }

    public Usuario registrar(RegistroRequest datos) {
        if (repositorio.findByEmail(datos.getEmail()) != null) {
            throw new ConflictoException("Ya existe un usuario con ese email");
        }
        // La contraseña no se guarda tal cual: se guarda cifrada con BCrypt.
        String passwordCifrada = cifrador.encode(datos.getPassword());
        return repositorio.save(new Usuario(datos.getNombre(), datos.getEmail(), passwordCifrada));
    }

    public Usuario iniciarSesion(LoginRequest datos) {
        Usuario usuario = repositorio.findByEmail(datos.getEmail());
        // matches compara la contraseña recibida con la cifrada que hay guardada.
        if (usuario == null || !cifrador.matches(datos.getPassword(), usuario.getPassword())) {
            throw new CredencialesIncorrectasException("Email o contraseña incorrectos");
        }
        return usuario;
    }
}
