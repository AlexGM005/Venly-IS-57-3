package com.venly.backend.exception;

import org.springframework.http.HttpStatus;

/**
 * Excepción de negocio del dominio: transporta el mensaje y el estado HTTP que el manejador global
 * usará para construir la respuesta de error de la API.
 */
public class BusinessException extends RuntimeException {

    private final HttpStatus status;

    /** Construye la excepción con el estado HTTP que se devolverá al cliente y el mensaje de negocio. */
    public BusinessException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    /** Devuelve el estado HTTP asociado al error de negocio. */
    public HttpStatus getStatus() {
        return status;
    }
}
