package com.venly.backend.repository;

import com.venly.backend.model.Reservation;
import java.util.List;
import java.util.Optional;

/**
 * Contrato de persistencia de reservas.
 * Incluye el alta con verificación atómica de asientos y las consultas por id y por función.
 */
public interface ReservationRepository {

    // Inserta la reserva en el almacén asignándole un id incremental nuevo.
    /** Inserts the reservation assigning a new incremental id. */
    Reservation save(Reservation reservation);

    // Inserta la reserva solo si sus asientos siguen libres; la comprobación y el alta son atómicas.
    /**
     * Inserts the reservation only when none of its seats is already taken by a confirmed reservation
     * of the same movie; the check and the insert happen atomically.
     */
    Reservation saveIfSeatsAvailable(Reservation reservation);

    // Busca una reserva por su id; vacío si no existe.
    Optional<Reservation> findById(Long id);

    // Devuelve todas las reservas almacenadas.
    List<Reservation> findAll();

    // Devuelve las reservas asociadas a una función (película) concreta.
    List<Reservation> findByPeliculaId(Long peliculaId);

    // Elimina una reserva por su id; devuelve true si existía y fue eliminada.
    boolean deleteById(Long id);
}
