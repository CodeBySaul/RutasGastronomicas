package com.ieselrincon.rutasgastronomicas.services;

import com.ieselrincon.rutasgastronomicas.exceptions.ConflictoException;
import com.ieselrincon.rutasgastronomicas.exceptions.NoEncontradoException;
import com.ieselrincon.rutasgastronomicas.models.Establecimiento;
import com.ieselrincon.rutasgastronomicas.models.Ruta;
import com.ieselrincon.rutasgastronomicas.repositories.EstablecimientoRepository;
import com.ieselrincon.rutasgastronomicas.repositories.RutaRepository;
import com.ieselrincon.rutasgastronomicas.repositories.ValoracionRepository;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RutaService {
    private final RutaRepository rutas;
    private final EstablecimientoRepository establecimientos;
    private final ValoracionRepository valoraciones;

    public RutaService(RutaRepository rutas, EstablecimientoRepository establecimientos,
                       ValoracionRepository valoraciones) {
        this.rutas = rutas;
        this.establecimientos = establecimientos;
        this.valoraciones = valoraciones;
    }

    public List<Ruta> listar() {
        return rutas.findAll();
    }

    public Ruta obtener(Integer id) {
        return rutas.findById(id)
                .orElseThrow(() -> new NoEncontradoException("No existe la ruta " + id));
    }

    public Ruta crear(Ruta datos) {
        Ruta ruta = new Ruta(datos.getNombre(), datos.getDescripcion(), datos.getUbicacion(),
                datos.getTematica(), datos.getPrecioMedio());
        return rutas.save(ruta);
    }

    public Ruta actualizar(Integer id, Ruta datos) {
        Ruta ruta = obtener(id);
        ruta.setNombre(datos.getNombre());
        ruta.setDescripcion(datos.getDescripcion());
        ruta.setUbicacion(datos.getUbicacion());
        ruta.setTematica(datos.getTematica());
        ruta.setPrecioMedio(datos.getPrecioMedio());
        return rutas.save(ruta);
    }

    // Primero se borran las valoraciones de la ruta, porque dependen de ella.
    // Las filas de ruta_establecimiento las elimina Hibernate al borrar la ruta.
    @Transactional
    public void eliminar(Integer id) {
        Ruta ruta = obtener(id);
        valoraciones.deleteAll(ruta.getValoraciones());
        rutas.delete(ruta);
    }

    // ----- Relación N:M entre Ruta y Establecimiento -----

    public Set<Establecimiento> listarEstablecimientos(Integer idRuta) {
        return obtener(idRuta).getEstablecimientos();
    }

    @Transactional
    public Ruta anadirEstablecimiento(Integer idRuta, Integer idEstablecimiento) {
        Ruta ruta = obtener(idRuta);
        Establecimiento establecimiento = obtenerEstablecimiento(idEstablecimiento);
        if (ruta.getEstablecimientos().contains(establecimiento)) {
            throw new ConflictoException("El establecimiento ya forma parte de la ruta");
        }
        ruta.getEstablecimientos().add(establecimiento);
        return rutas.save(ruta);
    }

    // Sustituye todas las paradas de la ruta por las indicadas.
    @Transactional
    public Ruta cambiarEstablecimientos(Integer idRuta, List<Integer> idsEstablecimientos) {
        Ruta ruta = obtener(idRuta);
        Set<Establecimiento> nuevos = new HashSet<>();
        for (Integer idEstablecimiento : idsEstablecimientos) {
            nuevos.add(obtenerEstablecimiento(idEstablecimiento));
        }
        ruta.getEstablecimientos().clear();
        ruta.getEstablecimientos().addAll(nuevos);
        return rutas.save(ruta);
    }

    @Transactional
    public Ruta quitarEstablecimiento(Integer idRuta, Integer idEstablecimiento) {
        Ruta ruta = obtener(idRuta);
        Establecimiento establecimiento = obtenerEstablecimiento(idEstablecimiento);
        if (!ruta.getEstablecimientos().remove(establecimiento)) {
            throw new NoEncontradoException("El establecimiento no forma parte de la ruta");
        }
        return rutas.save(ruta);
    }

    private Establecimiento obtenerEstablecimiento(Integer id) {
        return establecimientos.findById(id)
                .orElseThrow(() -> new NoEncontradoException("No existe el establecimiento " + id));
    }
}
