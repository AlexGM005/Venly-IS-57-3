package com.venly.backend.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Entidad de película (función) que se persiste en el archivo JSON del proyecto.
 * Incluye los datos de la cartelera, la imagen en base64 y la sala donde se proyecta.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Movie {

    private Long id;
    private String titulo;
    private String horario;
    private String duracion;
    private String sinopsis;
    private String clasificacion;
    /** Imagen del póster codificada en base64, tal como se guarda en el JSON. */
    private String imagenBase64;
    /** Tipo MIME de la imagen (por ejemplo image/png) para reconstruir el data URL. */
    private String imagenTipo;
    /** Identificador de la sala donde se proyecta la función. */
    private Long salaId;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getHorario() { return horario; }
    public void setHorario(String horario) { this.horario = horario; }

    public String getDuracion() { return duracion; }
    public void setDuracion(String duracion) { this.duracion = duracion; }

    public String getSinopsis() { return sinopsis; }
    public void setSinopsis(String sinopsis) { this.sinopsis = sinopsis; }

    public String getClasificacion() { return clasificacion; }
    public void setClasificacion(String clasificacion) { this.clasificacion = clasificacion; }

    public String getImagenBase64() { return imagenBase64; }
    public void setImagenBase64(String imagenBase64) { this.imagenBase64 = imagenBase64; }

    public String getImagenTipo() { return imagenTipo; }
    public void setImagenTipo(String imagenTipo) { this.imagenTipo = imagenTipo; }

    public Long getSalaId() { return salaId; }
    public void setSalaId(Long salaId) { this.salaId = salaId; }
}
