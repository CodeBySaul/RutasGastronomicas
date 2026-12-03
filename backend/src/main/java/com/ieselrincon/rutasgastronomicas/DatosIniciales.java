package com.ieselrincon.rutasgastronomicas;

import com.ieselrincon.rutasgastronomicas.dto.RegistroRequest;
import com.ieselrincon.rutasgastronomicas.models.Establecimiento;
import com.ieselrincon.rutasgastronomicas.models.Ruta;
import com.ieselrincon.rutasgastronomicas.models.Usuario;
import com.ieselrincon.rutasgastronomicas.models.Valoracion;
import com.ieselrincon.rutasgastronomicas.repositories.EstablecimientoRepository;
import com.ieselrincon.rutasgastronomicas.repositories.RutaRepository;
import com.ieselrincon.rutasgastronomicas.repositories.UsuarioRepository;
import com.ieselrincon.rutasgastronomicas.repositories.ValoracionRepository;
import com.ieselrincon.rutasgastronomicas.services.UsuarioService;
import java.time.LocalDate;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

// Se ejecuta al arrancar la aplicación. Si la base de datos está vacía,
// Inserta datos de ejemplo para que la app tenga contenido desde el principio.
// Los establecimientos me los he inventado.
@Component
public class DatosIniciales implements CommandLineRunner {
    private final UsuarioService usuarioService;
    private final UsuarioRepository usuarios;
    private final RutaRepository rutas;
    private final EstablecimientoRepository establecimientos;
    private final ValoracionRepository valoraciones;

    public DatosIniciales(UsuarioService usuarioService, UsuarioRepository usuarios, RutaRepository rutas,
                          EstablecimientoRepository establecimientos, ValoracionRepository valoraciones) {
        this.usuarioService = usuarioService;
        this.usuarios = usuarios;
        this.rutas = rutas;
        this.establecimientos = establecimientos;
        this.valoraciones = valoraciones;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (usuarios.count() > 0 || rutas.count() > 0 || establecimientos.count() > 0) {
            return;
        }

        // Usuarios de prueba para entrar en la app.
        Usuario ana = usuarioService.registrar(new RegistroRequest("Ana Pérez", "ana@ejemplo.com", "ana12345"));
        Usuario luis = usuarioService.registrar(new RegistroRequest("Luis Santana", "luis@ejemplo.com", "luis12345"));

        Establecimiento tasca = establecimientos.save(new Establecimiento(
                "Tasca La Catedral", "Plaza de Santa Ana, 3, Las Palmas de Gran Canaria",
                "Bar de tapas", "Papas arrugadas con mojo"));
        Establecimiento bodegon = establecimientos.save(new Establecimiento(
                "Bodegón El Pilar", "Calle Mendizábal, 20, Las Palmas de Gran Canaria",
                "Restaurante", "Ropa vieja canaria"));
        Establecimiento queseria = establecimientos.save(new Establecimiento(
                "Quesería Los Altos", "Calle Real, 8, Santa María de Guía",
                "Quesería", "Queso de flor"));
        Establecimiento bodega = establecimientos.save(new Establecimiento(
                "Bodega El Lentiscal", "Carretera del Centro, km 12, Santa Brígida",
                "Bodega", "Vino tinto de la casa"));
        Establecimiento dulceria = establecimientos.save(new Establecimiento(
                "Dulcería La Cumbre", "Avenida de los Almendros, 4, Tejeda",
                "Dulcería", "Bienmesabe"));
        Establecimiento cafeteria = establecimientos.save(new Establecimiento(
                "Cafetería El Valle", "Calle La Concepción, 15, Agaete",
                "Cafetería", "Café del valle de Agaete"));

        Ruta tapas = new Ruta("Tapas por Vegueta",
                "De bar en bar por el casco histórico de Las Palmas de Gran Canaria.",
                "Las Palmas de Gran Canaria", "Tapas", 18.0);
        tapas.getEstablecimientos().add(tasca);
        tapas.getEstablecimientos().add(bodegon);
        rutas.save(tapas);

        Ruta quesos = new Ruta("Quesos de Guía",
                "Queserías del norte de la isla para probar el queso de flor.",
                "Santa María de Guía", "Quesos", 15.0);
        quesos.getEstablecimientos().add(queseria);
        rutas.save(quesos);

        Ruta vinos = new Ruta("Vinos del Monte Lentiscal",
                "Visita a bodegas con cata de vinos de la isla.",
                "Santa Brígida", "Vinos", 25.0);
        vinos.getEstablecimientos().add(bodega);
        rutas.save(vinos);

        Ruta dulces = new Ruta("Dulces de la cumbre",
                "Dulcerías de Tejeda con la almendra como protagonista.",
                "Tejeda", "Dulces", 10.0);
        dulces.getEstablecimientos().add(dulceria);
        rutas.save(dulces);

        // Esta ruta repite establecimientos de las anteriores: por eso la relación es N:M.
        Ruta sabores = new Ruta("Sabores de Gran Canaria",
                "Una parada de cada zona para un día completo.",
                "Gran Canaria", "Variada", 40.0);
        sabores.getEstablecimientos().add(tasca);
        sabores.getEstablecimientos().add(queseria);
        sabores.getEstablecimientos().add(dulceria);
        sabores.getEstablecimientos().add(cafeteria);
        rutas.save(sabores);

        valoraciones.save(new Valoracion(5, "Ambiente genial y tapas muy ricas.", LocalDate.now(), ana, tapas));
        valoraciones.save(new Valoracion(4, "Muy recomendable, aunque los jueves hay mucha gente.", LocalDate.now(), luis, tapas));
        valoraciones.save(new Valoracion(4, "El queso de flor merece el viaje.", LocalDate.now(), ana, quesos));
        valoraciones.save(new Valoracion(5, "El bienmesabe está espectacular.", LocalDate.now(), luis, dulces));
    }
}
