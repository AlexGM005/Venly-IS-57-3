package com.venly.backend.service;

import com.venly.backend.dto.SeatMapResponse;

/**
 * Contrato de consulta del mapa de asientos de una función.
 */
public interface SeatService {

    // Devuelve la sala, el horario y el estado de cada asiento de la película indicada.
    /** Seat map of the room assigned to the movie; any authenticated role may read it. */
    SeatMapResponse getSeatMap(Long requesterId, Long peliculaId);
}
