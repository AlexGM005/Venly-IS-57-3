package com.venly.backend.service.impl;

import com.venly.backend.dto.SeatDto;
import com.venly.backend.dto.SeatMapResponse;
import com.venly.backend.exception.BusinessException;
import com.venly.backend.model.Movie;
import com.venly.backend.model.Room;
import com.venly.backend.repository.MovieRepository;
import com.venly.backend.repository.ReservationRepository;
import com.venly.backend.repository.RoomRepository;
import com.venly.backend.service.SeatService;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
/**
 * Implementación del mapa de asientos: arma la grilla de la sala y marca los asientos ocupados.
 */
public class SeatServiceImpl implements SeatService {

    static final int COLUMNAS = 10;
    static final int MAX_ASIENTOS_POR_COMPRA = 4;
    static final double PRECIO_UNITARIO = 8.00;
    private static final String ESTADO_CONFIRMADA = "CONFIRMADA";
    private static final String DISPONIBLE = "DISPONIBLE";
    private static final String OCUPADO = "OCUPADO";
    private static final String DESHABILITADO = "DESHABILITADO";

    private final MovieRepository movieRepository;
    private final RoomRepository roomRepository;
    private final ReservationRepository reservationRepository;
    private final RequesterResolver requesterResolver;

    public SeatServiceImpl(MovieRepository movieRepository,
                           RoomRepository roomRepository,
                           ReservationRepository reservationRepository,
                           RequesterResolver requesterResolver) {
        this.movieRepository = movieRepository;
        this.roomRepository = roomRepository;
        this.reservationRepository = reservationRepository;
        this.requesterResolver = requesterResolver;
    }

    // Resuelve película y sala, recolecta los asientos reservados y arma el mapa de la función.
    @Override
    public SeatMapResponse getSeatMap(Long requesterId, Long peliculaId) {
        System.out.println("\n[VENLY TRACE - BACKEND] 🔵 Acción: Consulta del mapa de asientos de la función\nDe: SeatServiceImpl.java -> Hacia: JsonReservationRepository.java");
        requesterResolver.require(requesterId);
        Movie movie = movieRepository.findById(peliculaId)
                .orElseThrow(() -> fail(HttpStatus.NOT_FOUND, "Consulta del mapa de asientos", "Película no encontrada"));
        Room room = roomRepository.findById(movie.getSalaId())
                .orElseThrow(() -> fail(HttpStatus.NOT_FOUND, "Consulta del mapa de asientos", "Sala no encontrada"));

        int capacidad = room.getCapacidad() == null ? 0 : room.getCapacidad();
        Set<String> ocupados = reservationRepository.findByPeliculaId(peliculaId).stream()
                .filter(r -> ESTADO_CONFIRMADA.equals(r.getEstado()))
                .filter(r -> r.getAsientos() != null)
                .flatMap(r -> r.getAsientos().stream())
                .collect(Collectors.toSet());
        Set<String> deshabilitados = room.getAsientosDeshabilitados().stream()
                .map(String::toUpperCase)
                .collect(Collectors.toSet());

        SeatMapResponse response = new SeatMapResponse();
        response.setPeliculaId(movie.getId());
        response.setPeliculaTitulo(movie.getTitulo());
        response.setSalaNombre(room.getNombre());
        response.setHorario(movie.getHorario());
        response.setFilas(filas(capacidad));
        response.setColumnas(COLUMNAS);
        response.setMaxAsientosPorCompra(MAX_ASIENTOS_POR_COMPRA);
        response.setPrecioUnitario(PRECIO_UNITARIO);
        response.setAsientos(buildSeats(capacidad, ocupados, deshabilitados));
        System.out.println("\n[VENLY TRACE - BACKEND] 🟢 Acción: Consulta del mapa de asientos de la función\nDe: SeatServiceImpl.java -> Hacia: SeatController.java\nEstado: 200 (Éxito - Mapa de asientos generado)");
        return response;
    }

    /**
     * Viene desde SeatController.java (PUT /api/funciones/{peliculaId}/asientos/{codigo}):
     * exige rol Staff (Gerente/Jefe), valida que el asiento exista y no esté ocupado por una reserva,
     * persiste el bloqueo/habilitación en JsonRoomRepository.java y devuelve el mapa actualizado.
     */
    @Override
    public SeatMapResponse updateSeatStatus(Long requesterId, Long peliculaId, String codigo, boolean habilitado) {
        System.out.println("\n[VENLY TRACE - BACKEND] 🔵 Acción: Cambio de estado de asiento (habilitado=" + habilitado + ")\nDe: SeatServiceImpl.java -> Hacia: JsonRoomRepository.java");
        requesterResolver.requireStaff(requesterId, "Solo un gerente o jefe puede habilitar o deshabilitar asientos");
        Movie movie = movieRepository.findById(peliculaId)
                .orElseThrow(() -> fail(HttpStatus.NOT_FOUND, "Cambio de estado de asiento", "Película no encontrada"));
        Room room = roomRepository.findById(movie.getSalaId())
                .orElseThrow(() -> fail(HttpStatus.NOT_FOUND, "Cambio de estado de asiento", "Sala no encontrada"));

        String codigoNorm = codigo == null ? "" : codigo.trim().toUpperCase();
        int capacidad = room.getCapacidad() == null ? 0 : room.getCapacidad();
        boolean existeEnSala = buildSeats(capacidad, Set.of(), Set.of()).stream()
                .anyMatch(s -> s.getCodigo().equals(codigoNorm));
        if (!existeEnSala) {
            throw fail(HttpStatus.BAD_REQUEST, "Cambio de estado de asiento", "El asiento " + codigoNorm + " no existe en esta sala");
        }

        if (!habilitado) {
            boolean ocupado = reservationRepository.findByPeliculaId(peliculaId).stream()
                    .filter(r -> ESTADO_CONFIRMADA.equals(r.getEstado()))
                    .filter(r -> r.getAsientos() != null)
                    .anyMatch(r -> r.getAsientos().contains(codigoNorm));
            if (ocupado) {
                throw fail(HttpStatus.CONFLICT, "Cambio de estado de asiento",
                        "No se puede deshabilitar el asiento " + codigoNorm + " porque ya tiene una reserva confirmada");
            }
        }

        roomRepository.setSeatDisabled(room.getId(), codigoNorm, !habilitado);
        return getSeatMap(requesterId, peliculaId);
    }

    private static int filas(int capacidad) {
        return (int) Math.ceil(capacidad / (double) COLUMNAS);
    }

    /** Builds "A1".."A10", "B1".. and so on, never exceeding the room capacity. */
    private static List<SeatDto> buildSeats(int capacidad, Set<String> ocupados, Set<String> deshabilitados) {
        List<SeatDto> asientos = new ArrayList<>();
        int generados = 0;
        for (int fila = 0; fila < filas(capacidad) && generados < capacidad; fila++) {
            char letra = (char) ('A' + fila);
            for (int columna = 1; columna <= COLUMNAS && generados < capacidad; columna++) {
                String codigo = letra + String.valueOf(columna);
                String estado = ocupados.contains(codigo)
                        ? OCUPADO
                        : (deshabilitados.contains(codigo) ? DESHABILITADO : DISPONIBLE);
                asientos.add(new SeatDto(codigo, estado));
                generados++;
            }
        }
        return asientos;
    }

    private static BusinessException fail(HttpStatus status, String traza, String mensaje) {
        System.out.println("\n[VENLY TRACE - BACKEND] 🔴 Acción: " + traza
                + "\nDe: SeatServiceImpl.java\nEstado: " + status.value()
                + " (" + motivo(status) + " - " + mensaje + ")");
        return new BusinessException(status, mensaje);
    }

    private static String motivo(HttpStatus status) {
        return switch (status.value()) {
            case 201 -> "Creado";
            case 400 -> "Solicitud Incorrecta";
            case 402 -> "Pago Requerido";
            case 403 -> "Prohibido";
            case 404 -> "No Encontrado";
            case 409 -> "Conflicto";
            default -> status.getReasonPhrase();
        };
    }
}
