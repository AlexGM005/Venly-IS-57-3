package com.venly.backend.repository;

import com.fasterxml.jackson.core.type.TypeReference;
import com.venly.backend.exception.BusinessException;
import com.venly.backend.model.Room;
import jakarta.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.LongStream;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Repository;

/**
 * Implementación de RoomRepository sobre la colección "Salas" del archivo JSON local.
 * Usa JsonDataStore y Jackson, y siembra las 5 salas por defecto cuando la colección está vacía.
 */
/** Room persistence backed by the "Salas" collection; seeds the 5 default rooms when the collection is empty. */
@Repository
public class JsonRoomRepository implements RoomRepository {

    private static final String COLLECTION_KEY = "Salas";
    private static final int DEFAULT_ROOMS = 5;
    private static final int DEFAULT_CAPACITY = 120;
    private static final TypeReference<List<Room>> ROOM_LIST_TYPE = new TypeReference<>() {
    };

    private final JsonDataStore dataStore;

    // Inyecta el almacén JSON compartido por todos los repositorios.
    public JsonRoomRepository(JsonDataStore dataStore) {
        this.dataStore = dataStore;
    }

    // Al arrancar, escribe en el JSON las salas 1 a 5 (capacidad 120) solo si la colección está vacía.
    @PostConstruct
    void seedDefaultRooms() {
        dataStore.updateCollection(COLLECTION_KEY, ROOM_LIST_TYPE, rooms -> {
            if (rooms.isEmpty()) {
                LongStream.rangeClosed(1, DEFAULT_ROOMS)
                        .forEach(i -> rooms.add(new Room(i, "Sala " + i, DEFAULT_CAPACITY)));
            }
            return null;
        });
    }

    // Lee la colección del JSON y filtra por id; vacío si el id es nulo o no existe.
    @Override
    public Optional<Room> findById(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return findAll().stream().filter(r -> Objects.equals(r.getId(), id)).findFirst();
    }

    // Carga desde el JSON la colección completa de salas.
    @Override
    public List<Room> findAll() {
        return dataStore.getCollection(COLLECTION_KEY, ROOM_LIST_TYPE);
    }

    /**
     * Viene desde SeatServiceImpl.java: adquiere el lock de JsonDataStore y agrega o quita
     * el código de asiento en la lista asientosDeshabilitados de la sala en data/Base.json.
     */
    @Override
    public Room setSeatDisabled(Long roomId, String seatCode, boolean disabled) {
        System.out.println("\n[VENLY TRACE - BACKEND] 🔵 Acción: Actualización de asiento " + seatCode + " (deshabilitado=" + disabled + ")\nDe: JsonRoomRepository.java -> Hacia: data/Base.json");
        return dataStore.updateCollection(COLLECTION_KEY, ROOM_LIST_TYPE, rooms -> {
            Room room = rooms.stream()
                    .filter(r -> Objects.equals(r.getId(), roomId))
                    .findFirst()
                    .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Sala no encontrada"));
            List<String> updated = new ArrayList<>(room.getAsientosDeshabilitados());
            if (disabled) {
                if (!updated.contains(seatCode)) {
                    updated.add(seatCode);
                }
            } else {
                updated.removeIf(code -> Objects.equals(code, seatCode));
            }
            room.setAsientosDeshabilitados(updated);
            return room;
        });
    }
}
