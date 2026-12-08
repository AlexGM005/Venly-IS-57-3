package com.venly.backend.dto;

/**
 * Cuerpo de petición para habilitar o deshabilitar un asiento desde el mapa de asientos del Staff.
 */
public class SeatStatusRequest {

    private boolean habilitado;

    public boolean isHabilitado() {
        return habilitado;
    }

    public void setHabilitado(boolean habilitado) {
        this.habilitado = habilitado;
    }
}
