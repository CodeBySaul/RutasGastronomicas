package com.ieselrincon.rutasgastronomicas.services;

import com.ieselrincon.rutasgastronomicas.dto.ValoracionRequest;
import com.ieselrincon.rutasgastronomicas.exceptions.ConflictoException;
import com.ieselrincon.rutasgastronomicas.exceptions.NoEncontradoException;
import com.ieselrincon.rutasgastronomicas.exceptions.PermisoDenegadoException;
import com.ieselrincon.rutasgastronomicas.models.Ruta;
import com.ieselrincon.rutasgastronomicas.models.Usuario;
import com.ieselrincon.rutasgastronomicas.models.Valoracion;
import com.ieselrincon.rutasgastronomicas.repositories.RutaRepository;
import com.ieselrincon.rutasgastronomicas.repositories.UsuarioRepository;
import com.ieselrincon.rutasgastronomicas.repositories.ValoracionRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ValoracionService {
    private final ValoracionRepository valoraciones;
    private final RutaRepository rutas;
    private final UsuarioRepository usuarios;

    public ValoracionService(ValoracionRepository valoraciones, RutaRepository rutas,
                             UsuarioRepository usuarios) {
        this.valoraciones = valoraciones;
        this.rutas = rutas;
        this.usuarios = usuarios;
    }

    public List<Valoracion> listarPorRuta(Integer idRuta) {
        return obtenerRuta(idRuta).getValoraciones();
    }

    @Transactional
    public Valoracion crear(Integer idRuta, ValoracionRequest datos) {
        Ruta ruta = obtenerRuta(idRuta);
        Usuario usuario = usuarios.findById(datos.getUsuarioId())
                .orElseThrow(() -> new NoEncontradoException("No existe el usuario " + datos.getUsuarioId()));
        if (valoraciones.existsByUsuarioAndRuta(usuario, ruta)) {
            throw new ConflictoException("Ya has valorado esta ruta");
        }
        Valoracion valoracion = new Valoracion(datos.getPuntuacion(), datos.getComentario(),
                LocalDate.now(), usuario, ruta);
        return valoraciones.save(valoracion);
    }

    // Solo el autor puede modificar la puntuación y el comentario.
    public Valoracion actualizar(Integer id, ValoracionRequest datos) {
        Valoracion valoracion = valoraciones.findById(id)
                .orElseThrow(() -> new NoEncontradoException("No existe la valoración " + id));
        if (!valoracion.getUsuario().getId().equals(datos.getUsuarioId())) {
            throw new PermisoDenegadoException("Solo el autor puede modificar su valoración");
        }
        valoracion.setPuntuacion(datos.getPuntuacion());
        valoracion.setComentario(datos.getComentario());
        return valoraciones.save(valoracion);
    }

    // Solo el autor de la valoración puede eliminarla.
    public void eliminar(Integer id, Integer idUsuario) {
        Valoracion valoracion = valoraciones.findById(id)
                .orElseThrow(() -> new NoEncontradoException("No existe la valoración " + id));
        if (!valoracion.getUsuario().getId().equals(idUsuario)) {
            throw new PermisoDenegadoException("Solo el autor puede eliminar su valoración");
        }
        valoraciones.delete(valoracion);
    }

    private Ruta obtenerRuta(Integer id) {
        return rutas.findById(id)
                .orElseThrow(() -> new NoEncontradoException("No existe la ruta " + id));
    }
}
