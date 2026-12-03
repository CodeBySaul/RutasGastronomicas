package com.ieselrincon.rutasgastronomicas.services;

import com.ieselrincon.rutasgastronomicas.dto.LoginRequest;
import com.ieselrincon.rutasgastronomicas.dto.RegistroRequest;
import com.ieselrincon.rutasgastronomicas.exceptions.ConflictoException;
import com.ieselrincon.rutasgastronomicas.exceptions.CredencialesIncorrectasException;
import com.ieselrincon.rutasgastronomicas.models.Usuario;
import com.ieselrincon.rutasgastronomicas.repositories.UsuarioRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ieselrincon.rutasgastronomicas.dto.PerfilRequest;
import com.ieselrincon.rutasgastronomicas.exceptions.NoEncontradoException;
import com.ieselrincon.rutasgastronomicas.repositories.ValoracionRepository;

@Service
public class UsuarioService {
    private final UsuarioRepository repositorio;
    private final ValoracionRepository valoraciones;
    private final BCryptPasswordEncoder cifrador = new BCryptPasswordEncoder();

    public UsuarioService(UsuarioRepository repositorio, ValoracionRepository valoraciones) {
        this.repositorio = repositorio;
        this.valoraciones = valoraciones;
    }

    public Usuario obtener(Integer id) {
        return repositorio.findById(id)
                .orElseThrow(() -> new NoEncontradoException("No existe el usuario " + id));
    }

    public Usuario actualizar(Integer id, PerfilRequest datos) {
        Usuario usuario = obtener(id);
        Usuario otro = repositorio.findByEmail(datos.getEmail());
        if (otro != null && !otro.getId().equals(id)) {
            throw new ConflictoException("Ya existe un usuario con ese email");
        }
        usuario.setNombre(datos.getNombre());
        usuario.setEmail(datos.getEmail());
        if (datos.getPassword() != null) {
            usuario.setPassword(cifrador.encode(datos.getPassword()));
        }
        return repositorio.save(usuario);
    }

    // Sin cascade: primero se borran sus valoraciones y después el usuario.
    @Transactional
    public void eliminar(Integer id) {
        Usuario usuario = obtener(id);
        valoraciones.deleteAll(usuario.getValoraciones());
        repositorio.delete(usuario);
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
