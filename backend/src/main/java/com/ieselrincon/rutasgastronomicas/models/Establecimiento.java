package com.ieselrincon.rutasgastronomicas.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "establecimientos")
public class Establecimiento {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
    @Column(name = "nombre", length = 100, nullable = false)
    private String nombre;

    @NotBlank(message = "La dirección es obligatoria")
    @Size(max = 150, message = "La dirección no puede superar los 150 caracteres")
    @Column(name = "direccion", length = 150, nullable = false)
    private String direccion;

    // Bar de tapas, restaurante, bodega, quesería...
    @NotBlank(message = "El tipo es obligatorio")
    @Size(max = 40, message = "El tipo no puede superar los 40 caracteres")
    @Column(name = "tipo", length = 40, nullable = false)
    private String tipo;

    // Lo que se recomienda probar. Puede quedar vacío.
    @Size(max = 150, message = "La especialidad no puede superar los 150 caracteres")
    @Column(name = "especialidad", length = 150)
    private String especialidad;

    // Rutas en las que aparece. La tabla intermedia de esta relación N:M se define en Ruta.
    @JsonIgnore
    @ManyToMany(mappedBy = "establecimientos")
    private Set<Ruta> rutas = new HashSet<>();

    public Establecimiento() { }

    public Establecimiento(String nombre, String direccion, String tipo, String especialidad) {
        this.nombre = nombre;
        this.direccion = direccion;
        this.tipo = tipo;
        this.especialidad = especialidad;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public String getEspecialidad() { return especialidad; }
    public void setEspecialidad(String especialidad) { this.especialidad = especialidad; }
    public Set<Ruta> getRutas() { return rutas; }
    public void setRutas(Set<Ruta> rutas) { this.rutas = rutas; }
}
