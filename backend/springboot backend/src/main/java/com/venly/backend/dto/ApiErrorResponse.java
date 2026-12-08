package com.venly.backend.dto;

import java.util.Map;

/**
 * DTO de salida con el error devuelto por la API.
 * Agrupa el código HTTP, el mensaje general y los errores por campo.
 */
public class ApiErrorResponse {

    private int codigo;
    private String mensaje;
    private Map<String, String> errores;

    public ApiErrorResponse(int codigo, String mensaje, Map<String, String> errores) {
        this.codigo = codigo;
        this.mensaje = mensaje;
        this.errores = errores;
    }

    public int getCodigo() {
        return codigo;
    }

    public String getMensaje() {
        return mensaje;
    }

    public Map<String, String> getErrores() {
        return errores;
    }
}
