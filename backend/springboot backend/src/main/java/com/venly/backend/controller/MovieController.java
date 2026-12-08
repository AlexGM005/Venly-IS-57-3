package com.venly.backend.controller;

import com.venly.backend.dto.CreateMovieRequest;
import com.venly.backend.dto.MovieResponse;
import com.venly.backend.dto.UpdateMovieRequest;
import com.venly.backend.model.Room;
import com.venly.backend.service.MovieService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controlador REST del catálogo de películas: creación y edición (Gerente/Jefe), consulta de cartelera,
 * detalle por id y listado de salas para el formulario. Delega en MovieService.
 */
@RestController
@RequestMapping("/api/peliculas")
public class MovieController {

    private static final String SESSION_HEADER = ProfileController.SESSION_HEADER;

    private final MovieService movieService;

    public MovieController(MovieService movieService) {
        this.movieService = movieService;
    }

    /** POST /api/peliculas: registra una película validando el rol del solicitante y responde 201 con ella. */
    @PostMapping
    public ResponseEntity<MovieResponse> create(@RequestHeader(SESSION_HEADER) Long requesterId,
                                                @Valid @RequestBody CreateMovieRequest request) {
        System.out.println("\n[VENLY TRACE - BACKEND] 🔵 Acción: Petición POST /api/peliculas (Gerente/Jefe)\nDe: MovieController.java -> Hacia: MovieServiceImpl.java");
        return ResponseEntity.status(HttpStatus.CREATED).body(movieService.create(requesterId, request));
    }

    /** PUT /api/peliculas/{id}: actualiza los datos de una película existente y devuelve el resultado. */
    @PutMapping("/{id}")
    public ResponseEntity<MovieResponse> update(@RequestHeader(SESSION_HEADER) Long requesterId,
                                                @PathVariable Long id,
                                                @Valid @RequestBody UpdateMovieRequest request) {
        System.out.println("\n[VENLY TRACE - BACKEND] 🔵 Acción: Petición PUT /api/peliculas/{id} (Gerente/Jefe)\nDe: MovieController.java -> Hacia: MovieServiceImpl.java");
        return ResponseEntity.ok(movieService.update(requesterId, id, request));
    }

    /** GET /api/peliculas: devuelve la cartelera; el perfil es opcional y solo ajusta lo que se muestra. */
    @GetMapping // Petcion GET en controladores 
    public ResponseEntity<List<MovieResponse>> findAll(
            @RequestHeader(value = SESSION_HEADER, required = false) Long requesterId) {
        System.out.println("\n[VENLY TRACE - BACKEND] 🔵 Acción: Petición GET /api/peliculas (cartelera)\nDe: MovieController.java -> Hacia: MovieServiceImpl.java");
        return ResponseEntity.ok(movieService.findAll(requesterId));
    }

    /** GET /api/peliculas/salas: devuelve las salas disponibles para el selector del formulario de películas. */
    @GetMapping("/salas")
    public ResponseEntity<List<Room>> findRooms() {
        System.out.println("\n[VENLY TRACE - BACKEND] 🔵 Acción: Petición GET /api/peliculas/salas\nDe: MovieController.java -> Hacia: MovieServiceImpl.java");
        return ResponseEntity.ok(movieService.findRooms());
    }

    /** GET /api/peliculas/{id}: devuelve el detalle de una película o el error de negocio si no existe. */
    @GetMapping("/{id}")
    public ResponseEntity<MovieResponse> findById(
            @RequestHeader(value = SESSION_HEADER, required = false) Long requesterId,
            @PathVariable Long id) {
        System.out.println("\n[VENLY TRACE - BACKEND] 🔵 Acción: Petición GET /api/peliculas/{id}\nDe: MovieController.java -> Hacia: MovieServiceImpl.java");
        return ResponseEntity.ok(movieService.findById(requesterId, id));
    }

    /**
     * DELETE /api/peliculas/{id}: recibe la solicitud desde venlyService.ts (frontend) con X-Perfil-Id,
     * delega la validación de rol administrativo (Gerente/Jefe) y borrado en MovieServiceImpl
     * y responde 204 No Content.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @RequestHeader(SESSION_HEADER) Long requesterId,
            @PathVariable Long id) {
        System.out.println("\n[VENLY TRACE - BACKEND] 🔵 Acción: Petición DELETE /api/peliculas/{id} (Gerente/Jefe)\nDe: MovieController.java -> Hacia: MovieServiceImpl.java");
        movieService.delete(requesterId, id);
        return ResponseEntity.noContent().build();
    }
}
