package com.venly.backend.service;

import com.venly.backend.dto.CreateReservationRequest;
import com.venly.backend.dto.ReservationResponse;
import java.util.List;

/**
 * Contrato de reservas: creación con pago simulado y consulta según el rol del solicitante.
 */
public interface ReservationService {

    // Registra una reserva confirmada tras validar asientos, tarjeta simulada y disponibilidad.
    /** Only CLIENTE may reserve; the simulated payment is validated before persisting. */
    ReservationResponse create(Long requesterId, CreateReservationRequest request);

    // Devuelve una reserva por id; el cliente solo accede a las suyas.
    /** CLIENTE only sees its own reservations; GERENTE and JEFE see any of them. */
    ReservationResponse findById(Long requesterId, Long reservaId);

    // Lista las reservas visibles para el solicitante, de la más reciente a la más antigua.
    /** CLIENTE gets only its own reservations, staff gets all of them (newest first). */
    List<ReservationResponse> findAll(Long requesterId);

    // Elimina una reserva por id; el cliente solo puede eliminar las suyas y el staff cualquiera.
    /** CLIENTE may delete only its own reservations; staff may delete any reservation. */
    void delete(Long requesterId, Long reservaId);
}
