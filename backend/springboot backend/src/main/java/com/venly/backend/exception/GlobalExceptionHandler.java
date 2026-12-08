package com.venly.backend.exception;

import com.venly.backend.dto.ApiErrorResponse;
import java.util.LinkedHashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * Manejador global de errores de la API: traduce las excepciones de Spring y de negocio a un
 * ApiErrorResponse uniforme con su estado HTTP, evitando fugas de trazas al cliente.
 */
@RestControllerAdvice 
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /** Convierte los fallos de @Valid en un 400 con el mapa campo -> mensaje de cada restricción incumplida. */
    @ExceptionHandler(MethodArgumentNotValidException.class) // Metodo de captura y manejo de excepciones
    public ResponseEntity<ApiErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new LinkedHashMap<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            errors.putIfAbsent(fieldError.getField(), fieldError.getDefaultMessage());
        }
        return build(HttpStatus.BAD_REQUEST, "Error de validación", errors);
    }

    /** Devuelve el error de negocio con el estado HTTP y el mensaje que trae la propia excepción. */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiErrorResponse> handleBusiness(BusinessException ex) {
        return build(ex.getStatus(), ex.getMessage(), null);
    }

    /** Responde 401 cuando falta la cabecera de sesión obligatoria en un endpoint protegido. */
    @ExceptionHandler(MissingRequestHeaderException.class)
    public ResponseEntity<ApiErrorResponse> handleMissingHeader(MissingRequestHeaderException ex) {
        return build(HttpStatus.UNAUTHORIZED, "Debe iniciar sesión para realizar esta acción", null);
    }

    /** Responde 400 cuando un parámetro no se puede convertir al tipo esperado, indicando su nombre. */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        return build(HttpStatus.BAD_REQUEST, "El valor de '" + ex.getName() + "' no es válido", null);
    }

    /** Responde 400 cuando el cuerpo de la petición no se puede deserializar al DTO esperado. */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiErrorResponse> handleUnreadable(HttpMessageNotReadableException ex) {
        return build(HttpStatus.BAD_REQUEST, "El cuerpo de la petición no es válido", null);
    }

    /** Responde 405 cuando la ruta existe pero no admite el método HTTP utilizado. */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiErrorResponse> handleMethod(HttpRequestMethodNotSupportedException ex) {
        return build(HttpStatus.METHOD_NOT_ALLOWED, "Método HTTP no permitido", null);
    }

    /** Responde 404 cuando la ruta solicitada no corresponde a ningún recurso conocido. */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleNotFound(NoResourceFoundException ex) {
        return build(HttpStatus.NOT_FOUND, "Recurso no encontrado", null);
    }

    /** Red de seguridad para cualquier excepción no controlada: registra el error y responde 500 con su causa. */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleUnexpected(Exception ex) {
        log.error("Error no controlado", ex);
        // Expose the real cause so devs can diagnose — safe for a local dev project.
        String detail = ex.getClass().getSimpleName() + ": " + ex.getMessage();
        Throwable cause = ex.getCause();
        if (cause != null) {
            detail += " → " + cause.getClass().getSimpleName() + ": " + cause.getMessage();
        }
        return build(HttpStatus.INTERNAL_SERVER_ERROR, detail, null);
    }

    private static ResponseEntity<ApiErrorResponse> build(HttpStatus status, String message, Map<String, String> errors) {
        return ResponseEntity.status(status).body(new ApiErrorResponse(status.value(), message, errors));
    }
}
