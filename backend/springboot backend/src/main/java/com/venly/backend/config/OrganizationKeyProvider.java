package com.venly.backend.config;

import jakarta.annotation.PostConstruct;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Componente que resuelve una sola vez al arrancar el hash BCrypt de la clave de organización:
 * usa VENLY_ORG_KEY_HASH si está definido; si no, hashea la clave por defecto en texto plano (clave de prueba).
 */

@Component // Crea el @Bean automaticamente (es el estandar para servicios,validadores...)
public class OrganizationKeyProvider {

    private final SecurityProperties properties;
    private final PasswordEncoder passwordEncoder;
    private String organizationKeyHash;

    public OrganizationKeyProvider(SecurityProperties properties, PasswordEncoder passwordEncoder) {
        this.properties = properties;
        this.passwordEncoder = passwordEncoder;
    }

    /** Tras construir el bean, fija el hash configurado o genera uno a partir de la clave por defecto. */
    @PostConstruct //Se ejecuta DESPUÉS de que el constructor ya inyectó las dependencias al @Bean"
    void init() {
        String configuredHash = properties.getOrganizationKeyHash();
        if (configuredHash != null && !configuredHash.isBlank()) {
            organizationKeyHash = configuredHash.trim();
            return;
        }
        String defaultKey = properties.getOrganizationKeyDefault();
        if (defaultKey != null && !defaultKey.isBlank()) {
            organizationKeyHash = passwordEncoder.encode(defaultKey);
        }
    }

    /** Devuelve el hash BCrypt de la clave de organización usado para validar el registro de Staff. */
    public String getOrganizationKeyHash() {
        return organizationKeyHash;
    }
}
