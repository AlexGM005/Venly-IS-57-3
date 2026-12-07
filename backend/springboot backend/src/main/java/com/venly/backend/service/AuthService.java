package com.venly.backend.service;

import com.venly.backend.dto.CreateProfileRequest;
import com.venly.backend.dto.LoginRequest;
import com.venly.backend.dto.ProfileResponse;

/**
 * Contrato de autenticación del sistema: alta de perfiles y validación de credenciales.
 */
public interface AuthService {

    // Registra un perfil nuevo y devuelve su representación pública sin el hash de contraseña.
    /** Creates a profile (CLIENTE by default; GERENTE/JEFE require the organization key). */
    ProfileResponse register(CreateProfileRequest request);

    // Verifica correo y contraseña contra el hash guardado; si falla lanza 401.
    /** Validates e-mail and password; returns the profile or fails with 401. */
    ProfileResponse login(LoginRequest request);
}
