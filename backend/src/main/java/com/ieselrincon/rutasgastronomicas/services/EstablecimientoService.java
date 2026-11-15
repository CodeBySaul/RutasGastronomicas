package com.ieselrincon.rutasgastronomicas.services;

import com.ieselrincon.rutasgastronomicas.exceptions.NoEncontradoException;
import com.ieselrincon.rutasgastronomicas.models.Establecimiento;
import com.ieselrincon.rutasgastronomicas.models.Ruta;
import com.ieselrincon.rutasgastronomicas.repositories.EstablecimientoRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EstablecimientoService {
    private final EstablecimientoRepository repositorio;

    public EstablecimientoService(EstablecimientoRepository repositorio) {
        this.repositorio = repositorio;
    }

    public List<Establecimiento> listar() {
        return repositorio.findAll();
    }

    public Establecimiento obtener(Integer id) {
        return repositorio.findById(id)
                .orElseThrow(() -> new NoEncontradoException("No existe el establecimiento " + id));
    }

    public Establecimiento crear(Establecimiento datos) {
        Establecimiento establecimiento = new Establecimiento(datos.getNombre(), datos.getDireccion(),
                datos.getTipo(), datos.getEspecialidad());
        return repositorio.save(establecimiento);
    }

    public Establecimiento actualizar(Integer id, Establecimiento datos) {
        Establecimiento establecimiento = obtener(id);
        establecimiento.setNombre(datos.getNombre());
        establecimiento.setDireccion(datos.getDireccion());
        establecimiento.setTipo(datos.getTipo());
        establecimiento.setEspecialidad(datos.getEspecialidad());
        return repositorio.save(establecimiento);
    }

    // Ruta es el lado que controla la relación N:M, así que antes de borrar
    // el establecimiento hay que quitarlo de todas las rutas que lo incluyen.
    // Al estar en una transacción, Hibernate guarda esos cambios al terminar.
    @Transactional
    public void eliminar(Integer id) {
        Establecimiento establecimiento = obtener(id);
        for (Ruta ruta : establecimiento.getRutas()) {
            ruta.getEstablecimientos().remove(establecimiento);
        }
        repositorio.delete(establecimiento);
    }
}
