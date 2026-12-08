package com.venly.backend.dto;

/**
 * DTO de salida con un asiento del mapa de sala.
 * Indica el código del asiento y si está libre u ocupado.
 */
public class SeatDto {

    private String codigo;
    private String estado;

    public SeatDto() {
    }

    public SeatDto(String codigo, String estado) {
        this.codigo = codigo;
        this.estado = estado;
    }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}
