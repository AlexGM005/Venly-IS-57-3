package com.venly.backend.repository;

import com.venly.backend.model.Room;
import java.util.List;
import java.util.Optional;

/**
 * Contrato de persistencia de salas.
 * Solo expone consultas de lectura, ya que las salas se siembran automáticamente al arrancar.
 */
public interface RoomRepository {

    // Busca una sala por su id; vacío si no existe.
    Optional<Room> findById(Long id);

    // Devuelve todas las salas almacenadas.
    List<Room> findAll();

    // Habilita o deshabilita un asiento de la sala de forma atómica.
    Room setSeatDisabled(Long roomId, String seatCode, boolean disabled);
}
