package com.venly.backend.controller;

import com.venly.backend.dto.CreateProfileRequest;
import com.venly.backend.dto.LoginRequest;
import com.venly.backend.dto.ProfileResponse;
import com.venly.backend.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controlador REST de autenticación: expone el registro y el inicio de sesión de perfiles.
 * Delega toda la lógica en AuthService y devuelve el perfil resultante como ProfileResponse.
 */
@RestController
@RequestMapping("/api/auth") // Mapeo de peticiones a controladores
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /** POST /api/auth/register: valida el cuerpo, crea el perfil en AuthService y responde 201 con el perfil. */
    @PostMapping("/register") //Realiza peticiones POST en controladores
    public ResponseEntity<ProfileResponse> register(@Valid @RequestBody CreateProfileRequest request) {
        System.out.println("\n[VENLY TRACE - BACKEND] 🔵 Acción: Petición POST /api/auth/register\nDe: AuthController.java -> Hacia: AuthServiceImpl.java");
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    /** POST /api/auth/login: verifica credenciales en AuthService y responde 200 con el perfil autenticado. */
    @PostMapping("/login")
    public ResponseEntity<ProfileResponse> login(@Valid @RequestBody LoginRequest request) {
        System.out.println("\n[VENLY TRACE - BACKEND] 🔵 Acción: Petición POST /api/auth/login\nDe: AuthController.java -> Hacia: AuthServiceImpl.java");
        return ResponseEntity.ok(authService.login(request));
    }
}
