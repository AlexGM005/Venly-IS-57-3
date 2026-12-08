package com.venly.backend.controller;

import com.venly.backend.dto.ProfileResponse;
import com.venly.backend.dto.UpdateProfileRequest;
import com.venly.backend.service.ProfileService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controlador REST de perfiles: consulta y edición del perfil propio y consulta de perfiles para el Staff.
 * El perfil solicitante llega en la cabecera X-Perfil-Id y la lógica vive en ProfileService.
 */
@RestController
@RequestMapping("/api/perfiles")
public class ProfileController {

    static final String SESSION_HEADER = "X-Perfil-Id";

    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    /** GET /api/perfiles/me: devuelve el perfil del solicitante identificado por la cabecera de sesión. */
    @GetMapping("/me")
    public ResponseEntity<ProfileResponse> getMe(@RequestHeader(SESSION_HEADER) Long requesterId) {
        System.out.println("\n[VENLY TRACE - BACKEND] 🔵 Acción: Petición GET /api/perfiles/me\nDe: ProfileController.java -> Hacia: ProfileServiceImpl.java");
        return ResponseEntity.ok(profileService.getMe(requesterId));
    }

    /** PUT /api/perfiles/me: valida y aplica los cambios al perfil propio, devolviendo el perfil actualizado. */
    @PutMapping("/me") // Peticion PUT en controladores
    public ResponseEntity<ProfileResponse> updateMe(@RequestHeader(SESSION_HEADER) Long requesterId,
                                                    @Valid @RequestBody UpdateProfileRequest request) {
        System.out.println("\n[VENLY TRACE - BACKEND] 🔵 Acción: Petición PUT /api/perfiles/me\nDe: ProfileController.java -> Hacia: ProfileServiceImpl.java");
        return ResponseEntity.ok(profileService.updateMe(requesterId, request));
    }

    /** GET /api/perfiles: lista todos los perfiles; el servicio rechaza la petición si no es Staff. */
    @GetMapping
    public ResponseEntity<List<ProfileResponse>> getAll(@RequestHeader(SESSION_HEADER) Long requesterId) {
        System.out.println("\n[VENLY TRACE - BACKEND] 🔵 Acción: Petición GET /api/perfiles (solo Staff)\nDe: ProfileController.java -> Hacia: ProfileServiceImpl.java");
        return ResponseEntity.ok(profileService.getAll(requesterId));
    }

    /** GET /api/perfiles/{id}: devuelve un perfil concreto aplicando las reglas de visibilidad Cliente/Staff. */
    @GetMapping("/{id}")
    public ResponseEntity<ProfileResponse> getById(@PathVariable Long id,
                                                   @RequestHeader(SESSION_HEADER) Long requesterId) {
        System.out.println("\n[VENLY TRACE - BACKEND] 🔵 Acción: Petición GET /api/perfiles/{id} (Cliente vs Staff)\nDe: ProfileController.java -> Hacia: ProfileServiceImpl.java");
        return ResponseEntity.ok(profileService.getById(id, requesterId));
    }

    /**
     * DELETE /api/perfiles/me: recibe la solicitud desde venlyService.ts (frontend) con la cabecera
     * X-Perfil-Id, delega en ProfileServiceImpl para eliminar el propio perfil y responde 204 No Content.
     */
    @DeleteMapping("/me")
    public ResponseEntity<Void> deleteMe(@RequestHeader(SESSION_HEADER) Long requesterId) {
        System.out.println("\n[VENLY TRACE - BACKEND] 🔵 Acción: Petición DELETE /api/perfiles/me\nDe: ProfileController.java -> Hacia: ProfileServiceImpl.java");
        profileService.deleteMe(requesterId);
        return ResponseEntity.noContent().build();
    }

    /**
     * DELETE /api/perfiles/{id}: recibe la solicitud desde venlyService.ts (frontend) con X-Perfil-Id,
     * delega en ProfileServiceImpl (permite propio perfil o rol JEFE) y responde 204 No Content.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable Long id,
                                         @RequestHeader(SESSION_HEADER) Long requesterId) {
        System.out.println("\n[VENLY TRACE - BACKEND] 🔵 Acción: Petición DELETE /api/perfiles/{id}\nDe: ProfileController.java -> Hacia: ProfileServiceImpl.java");
        profileService.deleteById(id, requesterId);
        return ResponseEntity.noContent().build();
    }
}
