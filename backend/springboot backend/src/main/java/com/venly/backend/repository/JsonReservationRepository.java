package com.venly.backend.repository;

import com.fasterxml.jackson.core.type.TypeReference;
import com.venly.backend.exception.BusinessException;
import com.venly.backend.model.Reservation;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Repository;

/**
 * Implementación de ReservationRepository sobre la colección "Reservas" del archivo JSON local.
 * Usa JsonDataStore y Jackson para leer y escribir la colección dentro de data/Base.json.
 */
/** Reservation persistence backed by the "Reservas" collection of the JSON data store. */
@Repository
public class JsonReservationRepository implements ReservationRepository {

    private static final String COLLECTION_KEY = "Reservas";
    private static final String ESTADO_CONFIRMADA = "CONFIRMADA";
    private static final TypeReference<List<Reservation>> RESERVATION_LIST_TYPE = new TypeReference<>() {
    };

    private final JsonDataStore dataStore;

    // Inyecta el almacén JSON compartido por todos los repositorios.
    public JsonReservationRepository(JsonDataStore dataStore) {
        this.dataStore = dataStore;
    }

    // Inserta la reserva en el JSON con el siguiente id incremental disponible.
    @Override
    public Reservation save(Reservation reservation) {
        System.out.println("\n[VENLY TRACE - BACKEND] 🔵 Acción: Inserción de nueva reserva\nDe: JsonReservationRepository.java -> Hacia: data/Base.json");
        return dataStore.insert(COLLECTION_KEY, RESERVATION_LIST_TYPE, reservation, Reservation::getId, Reservation::setId);
    }

    // Dentro del lock del almacén, descarta asientos ya confirmados para la misma función y luego inserta.
    @Override
    public Reservation saveIfSeatsAvailable(Reservation reservation) {
        System.out.println("\n[VENLY TRACE - BACKEND] 🔵 Acción: Verificación atómica de disponibilidad de asientos\nDe: JsonReservationRepository.java -> Hacia: data/Base.json");
        return dataStore.updateCollection(COLLECTION_KEY, RESERVATION_LIST_TYPE, reservations -> {
            List<String> conflictos = reservations.stream()
                    .filter(r -> ESTADO_CONFIRMADA.equals(r.getEstado()))
                    .filter(r -> Objects.equals(r.getPeliculaId(), reservation.getPeliculaId()))
                    .filter(r -> r.getAsientos() != null)
                    .flatMap(r -> r.getAsientos().stream())
                    .filter(asiento -> reservation.getAsientos().contains(asiento))
                    .distinct()
                    .sorted()
                    .toList();
            if (!conflictos.isEmpty()) {
                System.out.println("\n[VENLY TRACE - BACKEND] 🔴 Acción: Verificación atómica de disponibilidad de asientos\nDe: JsonReservationRepository.java\nEstado: 409 (Conflicto - Los asientos " + String.join(", ", conflictos) + " ya no están disponibles)");
                throw new BusinessException(HttpStatus.CONFLICT,
                        "Los asientos " + String.join(", ", conflictos) + " ya no están disponibles");
            }
            long nextId = reservations.stream()
                    .map(Reservation::getId)
                    .filter(Objects::nonNull)
                    .max(Long::compareTo)
                    .orElse(0L) + 1;
            reservation.setId(nextId);
            reservations.add(reservation);
            System.out.println("\n[VENLY TRACE - BACKEND] 🟢 Acción: Verificación atómica de disponibilidad de asientos\nDe: JsonReservationRepository.java -> Hacia: data/Base.json\nEstado: 201 (Creado - Reserva " + reservation.getCodigo() + " guardada)");
            return reservation;
        });
    }

    // Lee la colección del JSON y filtra por id; vacío si el id es nulo o no existe.
    @Override
    public Optional<Reservation> findById(Long id) {
        System.out.println("\n[VENLY TRACE - BACKEND] 🔵 Acción: Consulta de reserva por id\nDe: JsonReservationRepository.java -> Hacia: data/Base.json");
        if (id == null) {
            return Optional.empty();
        }
        return findAll().stream().filter(r -> Objects.equals(r.getId(), id)).findFirst();
    }

    // Carga desde el JSON la colección completa de reservas.
    @Override
    public List<Reservation> findAll() {
        System.out.println("\n[VENLY TRACE - BACKEND] 🔵 Acción: Listado completo de reservas\nDe: JsonReservationRepository.java -> Hacia: data/Base.json");
        return dataStore.getCollection(COLLECTION_KEY, RESERVATION_LIST_TYPE);
    }

    // Filtra en memoria las reservas cuya función coincide con el id indicado.
    @Override
    public List<Reservation> findByPeliculaId(Long peliculaId) {
        System.out.println("\n[VENLY TRACE - BACKEND] 🔵 Acción: Consulta de reservas por función\nDe: JsonReservationRepository.java -> Hacia: data/Base.json");
        if (peliculaId == null) {
            return List.of();
        }
        return findAll().stream().filter(r -> Objects.equals(r.getPeliculaId(), peliculaId)).toList();
    }

    // Elimina la reserva de forma atómica dentro del lock del almacén JSON.
    @Override
    public boolean deleteById(Long id) {
        System.out.println("\n[VENLY TRACE - BACKEND] 🔵 Acción: Eliminación de reserva por id\nDe: JsonReservationRepository.java -> Hacia: data/Base.json");
        if (id == null) {
            return false;
        }
        return dataStore.updateCollection(COLLECTION_KEY, RESERVATION_LIST_TYPE,
                reservations -> reservations.removeIf(r -> Objects.equals(r.getId(), id)));
    }
}
