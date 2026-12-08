package com.venly.backend.repository;

import com.venly.backend.model.Movie;
import java.util.List;
import java.util.Optional;

/**
 * Contrato de persistencia del catálogo de películas.
 * Define el alta, la actualización y las consultas por id y el listado completo.
 */
public interface MovieRepository {

    // Inserta la película en el almacén asignándole un id incremental nuevo.
    /** Inserts the movie assigning a new incremental id. */
    Movie save(Movie movie);

    // Reemplaza la película existente que coincide por id.
    /** Replaces an existing movie (matched by id). */
    Movie update(Movie movie);

    // Busca una película por su id; vacío si no existe.
    Optional<Movie> findById(Long id);

    // Devuelve todas las películas almacenadas.
    List<Movie> findAll();

    // Elimina una película por su id; devuelve true si existía y fue eliminada.
    boolean deleteById(Long id);
}
