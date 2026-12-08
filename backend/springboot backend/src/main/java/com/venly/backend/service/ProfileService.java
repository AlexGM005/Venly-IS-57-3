package com.venly.backend.service;

import com.venly.backend.dto.ProfileResponse;
import com.venly.backend.dto.UpdateProfileRequest;
import java.util.List;

/**
 * Contrato de consulta y edición de perfiles, con las restricciones por rol del sistema.
 */
public interface ProfileService {

    // Devuelve el perfil del solicitante autenticado; lanza 401 si la sesión no es válida.
    ProfileResponse getMe(Long requesterId);

    // Actualiza los datos editables del propio perfil y rechaza correos ya usados.
    /** Updates nombre, correo and teléfono of the requester's own profile. */
    ProfileResponse updateMe(Long requesterId, UpdateProfileRequest request);

    // Lista todos los perfiles ordenados por id; solo para gerente o jefe.
    /** Only GERENTE and JEFE may list every profile. */
    List<ProfileResponse> getAll(Long requesterId);

    // Devuelve un perfil por id aplicando la restricción cliente frente a staff.
    /** CLIENTE may only read its own profile; GERENTE and JEFE may read any profile. */
    ProfileResponse getById(Long id, Long requesterId);

    // Elimina el propio perfil del solicitante autenticado (cualquier rol).
    /** Deletes the requester's own profile regardless of role. */
    void deleteMe(Long requesterId);

    // Elimina un perfil por id: cualquier usuario puede eliminar el suyo y el JEFE puede eliminar cualquiera.
    /** Users may delete their own profile; JEFE may delete any profile in the system. */
    void deleteById(Long id, Long requesterId);
}
