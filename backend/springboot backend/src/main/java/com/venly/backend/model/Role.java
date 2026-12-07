package com.venly.backend.model;

import com.fasterxml.jackson.annotation.JsonEnumDefaultValue;

/**
 * Roles disponibles en el sistema; se serializan por nombre en el archivo JSON.
 */
public enum Role {
    /** Cliente final: consulta la cartelera y compra entradas. */
    @JsonEnumDefaultValue
    CLIENTE,
    /** Gerente de sala: personal con permisos de gestión. */
    GERENTE,
    /** Jefe de la organización: personal con permisos de gestión. */
    JEFE;

    /** Indica si el rol pertenece al personal con permisos de gestión. */
    /** GERENTE and JEFE are organization staff with management permissions. */
    public boolean isStaff() {
        return this == GERENTE || this == JEFE;
    }
}
