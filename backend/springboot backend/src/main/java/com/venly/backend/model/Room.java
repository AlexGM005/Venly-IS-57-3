package com.venly.backend.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidad de sala que se persiste en el archivo JSON del proyecto.
 * Define el nombre, la capacidad y los asientos deshabilitados fuera de servicio.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Room {

    private Long id;
    private String nombre;
    private Integer capacidad;
    private List<String> asientosDeshabilitados = new ArrayList<>();

    public Room() {
    }

    public Room(Long id, String nombre, Integer capacidad) {
        this.id = id;
        this.nombre = nombre;
        this.capacidad = capacidad;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Integer getCapacidad() {
        return capacidad;
    }

    public void setCapacidad(Integer capacidad) {
        this.capacidad = capacidad;
    }

    public List<String> getAsientosDeshabilitados() {
        return asientosDeshabilitados == null ? List.of() : asientosDeshabilitados;
    }

    public void setAsientosDeshabilitados(List<String> asientosDeshabilitados) {
        this.asientosDeshabilitados = asientosDeshabilitados == null ? new ArrayList<>() : new ArrayList<>(asientosDeshabilitados);
    }
}
