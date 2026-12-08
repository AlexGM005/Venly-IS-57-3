package com.venly.backend.service;

import com.venly.backend.dto.CreateMovieRequest;
import com.venly.backend.dto.MovieResponse;
import com.venly.backend.dto.UpdateMovieRequest;
import com.venly.backend.model.Room;
import java.util.List;

/**
 * Contrato de gestión de la cartelera: alta, edición y consulta de películas y sus salas.
 */
public interface MovieService {

    // Registra una película nueva validando el rol del solicitante y la sala indicada.
    /** Only GERENTE and JEFE may create movies. */
    MovieResponse create(Long requesterId, CreateMovieRequest request);

    // Modifica una película existente; falla con 404 si el id no existe.
    /** Only GERENTE and JEFE may edit movies. */
    MovieResponse update(Long requesterId, Long movieId, UpdateMovieRequest request);

    // Devuelve la cartelera ordenada por id, con el nombre de la sala de cada película.
    /** Readable by everyone; when a requester id is sent it must belong to an existing profile. */
    List<MovieResponse> findAll(Long requesterId);

    // Devuelve una película por id; lanza 404 si no existe.
    MovieResponse findById(Long requesterId, Long movieId);

    // Lista las salas disponibles ordenadas por id.
    List<Room> findRooms();

    // Elimina una película por id; solo permitido para gerente o jefe.
    /** Only GERENTE and JEFE may delete movies. */
    void delete(Long requesterId, Long movieId);
}
