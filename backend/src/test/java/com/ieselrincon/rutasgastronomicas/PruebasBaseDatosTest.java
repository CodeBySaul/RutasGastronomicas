package com.ieselrincon.rutasgastronomicas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.ieselrincon.rutasgastronomicas.models.Ruta;
import com.ieselrincon.rutasgastronomicas.repositories.RutaRepository;
import java.sql.Connection;
import java.sql.SQLException;
import javax.sql.DataSource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

// Pruebas iniciales con la base de datos. Se ejecutan contra la MariaDB real
// configurada en application.properties, y cada prueba borra lo que crea.
@SpringBootTest
class PruebasBaseDatosTest {

    // Todas las rutas de prueba empiezan por esta marca, para poder encontrarlas y borrarlas.
    private static final String MARCA = "ZZ-PRUEBA";

    @Autowired
    private DataSource dataSource;

    @Autowired
    private RutaRepository rutas;

    // Se ejecuta después de cada prueba: si una falla a medias, no deja datos de prueba.
    @AfterEach
    void limpiar() {
        for (Ruta ruta : rutas.findAll()) {
            if (ruta.getNombre().startsWith(MARCA)) {
                rutas.delete(ruta);
            }
        }
    }

    @Test
    void conexionConLaBaseDeDatos() throws SQLException {
        try (Connection conexion = dataSource.getConnection()) {
            System.out.println("CONECTAR: " + conexion.getMetaData().getDatabaseProductName()
                    + ", base de datos " + conexion.getCatalog());
            assertTrue(conexion.isValid(2));
            assertNotNull(conexion.getCatalog());
        }
    }

    @Test
    void insertarYBorrar() {
        // Insertar
        Ruta ruta = rutas.save(new Ruta(MARCA + " insertar", "Prueba de inserción",
                "Arucas", "Prueba", 10.0));
        Integer id = ruta.getId(); // Id generado por MariaDB.
        System.out.println("INSERTAR: ruta con id " + id);
        assertNotNull(id);
        assertTrue(rutas.existsById(id));

        // Borrar
        rutas.deleteById(id);
        System.out.println("BORRAR: ¿sigue existiendo? " + rutas.existsById(id));
        assertFalse(rutas.existsById(id));
    }

    @Test
    void crudCompleto() {
        // Create
        Ruta creada = rutas.save(new Ruta(MARCA + " crud", "Descripción inicial",
                "Arucas", "Prueba", 12.5));
        Integer id = creada.getId();
        System.out.println("CREAR: id " + id + ", precio " + creada.getPrecioMedio());

        // Read
        Ruta leida = rutas.findById(id).orElseThrow();
        System.out.println("LEER: " + leida.getNombre());
        assertEquals(MARCA + " crud", leida.getNombre());
        assertEquals(12.5, leida.getPrecioMedio(), 0.001);

        // Update
        leida.setDescripcion("Descripción cambiada");
        leida.setPrecioMedio(15.0);
        rutas.save(leida);
        Ruta actualizada = rutas.findById(id).orElseThrow();
        System.out.println("ACTUALIZAR: precio " + actualizada.getPrecioMedio()
                + ", descripción '" + actualizada.getDescripcion() + "'");
        assertEquals(15.0, actualizada.getPrecioMedio(), 0.001);
        assertEquals("Descripción cambiada", actualizada.getDescripcion());

        // Delete
        rutas.delete(actualizada);
        System.out.println("ELIMINAR: ¿sigue existiendo? " + rutas.findById(id).isPresent());
        assertTrue(rutas.findById(id).isEmpty());
    }
}
