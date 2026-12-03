package com.ieselrincon.rutasgastronomicas.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "rutas")
public class Ruta {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
    @Column(name = "nombre", length = 100, nullable = false)
    private String nombre;

    @Size(max = 500, message = "La descripción no puede superar los 500 caracteres")
    @Column(name = "descripcion", length = 500)
    private String descripcion;

    @NotBlank(message = "La ubicación es obligatoria")
    @Size(max = 80, message = "La ubicación no puede superar los 80 caracteres")
    @Column(name = "ubicacion", length = 80, nullable = false)
    private String ubicacion;

    // Tapas, quesos, vinos, dulces...
    @NotBlank(message = "La temática es obligatoria")
    @Size(max = 40, message = "La temática no puede superar los 40 caracteres")
    @Column(name = "tematica", length = 40, nullable = false)
    private String tematica;

    @NotNull(message = "El precio medio es obligatorio")
    @PositiveOrZero(message = "El precio medio no puede ser negativo")
    @Column(name = "precio_medio", nullable = false)
    private Double precioMedio;

    // Relación N:M. Se configura aquí, en Ruta (el lado propietario):
    // aquí se define la tabla intermedia ruta_establecimiento.
    // Es un Set para que un establecimiento no se repita en la misma ruta.
    @ManyToMany
    @JoinTable(
            name = "ruta_establecimiento",
            joinColumns = @JoinColumn(name = "ruta_id"),
            inverseJoinColumns = @JoinColumn(name = "establecimiento_id"))
    @OrderBy("nombre")
    private Set<Establecimiento> establecimientos = new HashSet<>();

    // La clave ajena (ruta_id) está en Valoracion, en su atributo "ruta".
    // Las más recientes salen primero.
    @JsonIgnore
    @OneToMany(mappedBy = "ruta")
    @OrderBy("id DESC")
    private List<Valoracion> valoraciones = new ArrayList<>();

    public Ruta() { }

    public Ruta(String nombre, String descripcion, String ubicacion, String tematica, Double precioMedio) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.ubicacion = ubicacion;
        this.tematica = tematica;
        this.precioMedio = precioMedio;
    }

    // No es una columna: se calcula con las valoraciones de la ruta
    // y se envía en el JSON como "valoracionMedia".
    public Double getValoracionMedia() {
        if (valoraciones.isEmpty()) {
            return null;
        }
        int suma = 0;
        for (Valoracion valoracion : valoraciones) {
            suma += valoracion.getPuntuacion();
        }
        return (double) suma / valoraciones.size();
    }

    // Tampoco es una columna: se envía en el JSON como "numeroValoraciones".
    public int getNumeroValoraciones() {
        return valoraciones.size();
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public String getUbicacion() { return ubicacion; }
    public void setUbicacion(String ubicacion) { this.ubicacion = ubicacion; }
    public String getTematica() { return tematica; }
    public void setTematica(String tematica) { this.tematica = tematica; }
    public Double getPrecioMedio() { return precioMedio; }
    public void setPrecioMedio(Double precioMedio) { this.precioMedio = precioMedio; }
    public Set<Establecimiento> getEstablecimientos() { return establecimientos; }
    public void setEstablecimientos(Set<Establecimiento> establecimientos) { this.establecimientos = establecimientos; }
    public List<Valoracion> getValoraciones() { return valoraciones; }
    public void setValoraciones(List<Valoracion> valoraciones) { this.valoraciones = valoraciones; }
}
