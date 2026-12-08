package com.venly.backend.service.impl;

import com.venly.backend.dto.ProfileResponse;
import com.venly.backend.dto.UpdateProfileRequest;
import com.venly.backend.exception.BusinessException;
import com.venly.backend.model.Profile;
import com.venly.backend.model.Role;
import com.venly.backend.repository.ProfileRepository;
import com.venly.backend.service.ProfileService;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
/**
 * Implementación de perfiles: resuelve la sesión y aplica las reglas de acceso por rol.
 */
public class ProfileServiceImpl implements ProfileService {

    private final ProfileRepository profileRepository;
    private final RequesterResolver requesterResolver;

    public ProfileServiceImpl(ProfileRepository profileRepository, RequesterResolver requesterResolver) {
        this.profileRepository = profileRepository;
        this.requesterResolver = requesterResolver;
    }

    // Resuelve el perfil de la sesión y lo devuelve sin el hash de contraseña.
    @Override
    public ProfileResponse getMe(Long requesterId) {
        System.out.println("\n[VENLY TRACE - BACKEND] 🔵 Acción: Consulta de perfil propio\nDe: ProfileServiceImpl.java -> Hacia: RequesterResolver.java");
        return ProfileMapper.toResponse(requesterResolver.require(requesterId));
    }

    // Actualiza nombre, correo y teléfono del propio perfil y delega el control de duplicados.
    @Override
    public ProfileResponse updateMe(Long requesterId, UpdateProfileRequest request) {
        System.out.println("\n[VENLY TRACE - BACKEND] 🔵 Acción: Actualización de perfil propio\nDe: ProfileServiceImpl.java -> Hacia: JsonProfileRepository.java");
        Profile profile = requesterResolver.require(requesterId);
        profile.setNombre(ProfileMapper.normalizeName(request.getNombre()));
        profile.setCorreo(request.getCorreo().trim().toLowerCase());
        profile.setTelefono(request.getTelefono().trim());
        // La verificación de correo duplicado (excluyendo el propio perfil) se
        // realiza de forma atómica dentro de JsonProfileRepository.update().
        return ProfileMapper.toResponse(profileRepository.update(profile));
    }

    // Exige rol staff y devuelve todos los perfiles ordenados por id.
    @Override
    public List<ProfileResponse> getAll(Long requesterId) {
        System.out.println("\n[VENLY TRACE - BACKEND] 🔵 Acción: Listado de perfiles (solo Staff)\nDe: ProfileServiceImpl.java -> Hacia: JsonProfileRepository.java");
        requesterResolver.requireStaff(requesterId, "Solo un gerente o jefe puede consultar el listado de perfiles");
        return profileRepository.findAll().stream()
                .sorted(Comparator.comparing(Profile::getId))
                .map(ProfileMapper::toResponse)
                .toList();
    }

    // Permite el acceso al propio perfil o a cualquier perfil si el rol es staff; si no, 403.
    @Override
    public ProfileResponse getById(Long id, Long requesterId) {
        System.out.println("\n[VENLY TRACE - BACKEND] 🔵 Acción: Verificación de restricción Cliente vs Staff\nDe: ProfileServiceImpl.java -> Hacia: JsonProfileRepository.java");
        Profile requester = requesterResolver.require(requesterId);
        boolean isOwnProfile = Objects.equals(requester.getId(), id);
        if (!isOwnProfile && (requester.getRol() == null || !requester.getRol().isStaff())) {
            System.out.println("\n[VENLY TRACE - BACKEND] 🔴 Acción: Verificación de restricción Cliente vs Staff\nDe: ProfileServiceImpl.java\nEstado: 403 (Prohibido - Rol sin permisos)");
            throw new BusinessException(HttpStatus.FORBIDDEN, "Un cliente solo puede consultar su propio perfil");
        }
        System.out.println("\n[VENLY TRACE - BACKEND] 🟢 Acción: Verificación de restricción Cliente vs Staff\nDe: ProfileServiceImpl.java -> Hacia: JsonProfileRepository.java\nEstado: 200 (Éxito - Acceso autorizado)");
        return profileRepository.findById(id)
                .map(ProfileMapper::toResponse)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Perfil no encontrado"));
    }

    /**
     * Viene desde ProfileController.java (DELETE /api/perfiles/me): resuelve al solicitante
     * con RequesterResolver.java y delega en JsonProfileRepository.java para eliminar su propio
     * perfil de data/Base.json (aplica a Cliente, Gerente y Jefe).
     */
    @Override
    public void deleteMe(Long requesterId) {
        System.out.println("\n[VENLY TRACE - BACKEND] 🔵 Acción: Eliminación de perfil propio\nDe: ProfileServiceImpl.java -> Hacia: JsonProfileRepository.java");
        Profile requester = requesterResolver.require(requesterId);
        profileRepository.deleteById(requester.getId());
        System.out.println("\n[VENLY TRACE - BACKEND] 🟢 Acción: Eliminación de perfil propio\nDe: ProfileServiceImpl.java -> Hacia: ProfileController.java\nEstado: 204 (Sin Contenido - Perfil " + requester.getId() + " eliminado)");
    }

    /**
     * Viene desde ProfileController.java (DELETE /api/perfiles/{id}): resuelve al solicitante,
     * verifica que el perfil exista (404 si no) y que sea el propio perfil o que el solicitante
     * tenga rol JEFE (403 si otro rol intenta borrar un perfil ajeno), y delega en JsonProfileRepository.java.
     */
    @Override
    public void deleteById(Long id, Long requesterId) {
        System.out.println("\n[VENLY TRACE - BACKEND] 🔵 Acción: Eliminación de perfil por id (Propio vs Jefe)\nDe: ProfileServiceImpl.java -> Hacia: JsonProfileRepository.java");
        Profile requester = requesterResolver.require(requesterId);
        boolean isOwnProfile = Objects.equals(requester.getId(), id);
        if (!isOwnProfile && requester.getRol() != Role.JEFE) {
            System.out.println("\n[VENLY TRACE - BACKEND] 🔴 Acción: Verificación de permisos para eliminar perfil\nDe: ProfileServiceImpl.java\nEstado: 403 (Prohibido - Solo el jefe puede eliminar perfiles de otros usuarios)");
            throw new BusinessException(HttpStatus.FORBIDDEN, "Solo el jefe puede eliminar perfiles de otros usuarios");
        }
        profileRepository.findById(id)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Perfil no encontrado"));
        profileRepository.deleteById(id);
        System.out.println("\n[VENLY TRACE - BACKEND] 🟢 Acción: Eliminación de perfil por id\nDe: ProfileServiceImpl.java -> Hacia: ProfileController.java\nEstado: 204 (Sin Contenido - Perfil " + id + " eliminado)");
    }
}
