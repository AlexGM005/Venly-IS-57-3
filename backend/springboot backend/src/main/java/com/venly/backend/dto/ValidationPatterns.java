package com.venly.backend.dto;

/** Expresiones regulares compartidas por los DTO de entrada (alineadas con las validaciones del frontend). */
/** Regular expressions shared by request DTOs (kept in sync with the frontend validators). */
public final class ValidationPatterns {

    /** Nombre: solo letras (con acentos y ñ) y espacios. */
    public static final String NOMBRE = "^[a-zA-ZáéíóúÁÉÍÓÚüÜñÑ\\s]+$";
    /** Cédula: entre 6 y 12 dígitos, sin guiones ni puntos. */
    public static final String CEDULA = "^[0-9]{6,12}$";
    /** Teléfono: entre 10 y 15 dígitos. */
    public static final String TELEFONO = "^[0-9]{10,15}$";
    /** Contraseña: al menos una letra y un número. */
    public static final String CONTRASENA = "^(?=.*[A-Za-z])(?=.*[0-9]).+$";
    /** Horario: rango de 24 horas con formato HH:mm - HH:mm. */
    public static final String HORARIO = "^([01]\\d|2[0-3]):[0-5]\\d\\s*-\\s*([01]\\d|2[0-3]):[0-5]\\d$";
    /** Duración: formatos 2h 30min, 2h o 90min. */
    public static final String DURACION = "^(\\d{1,2}h( \\d{1,2}min)?|\\d{1,3}min)$";
    /** Clasificación: uno de los valores G, PG, PG-13, R o NC-17. */
    public static final String CLASIFICACION = "^(G|PG|PG-13|R|NC-17)$";

    private ValidationPatterns() {
    }
}
