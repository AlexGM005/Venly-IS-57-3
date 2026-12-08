package com.venly.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada del backend Venly: arranca la aplicación Spring Boot y carga el contexto
 * con los controladores, servicios y configuración del proyecto.
 */
@SpringBootApplication
public class VenlyApplication {

    /** Inicia la aplicación Spring Boot con los argumentos de línea de comandos recibidos. */
    public static void main(String[] args) {
        SpringApplication.run(VenlyApplication.class, args);
    }
}
