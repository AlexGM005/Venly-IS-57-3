package com.venly.backend.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Entidad de perfil de usuario que se persiste en el archivo JSON del proyecto.
 * Conserva los datos personales, el rol asignado y la contraseña ya cifrada.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Profile {

    private Long id;
    private String nombre;
    private String cedula;
    private String correo;
    private String telefono;
    /** Contraseña almacenada como hash; nunca se expone en las respuestas. */
    private String passwordHash;
    private Role rol;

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

    public String getCedula() {
        return cedula;
    }

    public void setCedula(String cedula) {
        this.cedula = cedula;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public Role getRol() {
        return rol;
    }

    public void setRol(Role rol) {
        this.rol = rol;
    }
}
