package com.venly.backend.repository;

import com.venly.backend.model.Profile;
import java.util.List;
import java.util.Optional;

/**
 * Contrato de persistencia de perfiles de usuario.
 * Define el alta, la actualización y las búsquedas por id, correo y cédula.
 */
public interface ProfileRepository {

    // Inserta el perfil en el almacén asignándole un id incremental nuevo.
    /** Inserts the profile assigning a new incremental id. */
    Profile save(Profile profile);

    // Reemplaza el perfil existente que coincide por id.
    /** Replaces an existing profile (matched by id). */
    Profile update(Profile profile);

    // Busca un perfil por su id; vacío si no existe.
    Optional<Profile> findById(Long id);

    // Busca un perfil por su correo normalizado; vacío si no existe.
    Optional<Profile> findByCorreo(String correo);

    // Busca un perfil por su cédula normalizada; vacío si no existe.
    Optional<Profile> findByCedula(String cedula);

    // Devuelve todos los perfiles almacenados.
    List<Profile> findAll();

    // Elimina un perfil por su id; devuelve true si existía y fue eliminado.
    boolean deleteById(Long id);
}
