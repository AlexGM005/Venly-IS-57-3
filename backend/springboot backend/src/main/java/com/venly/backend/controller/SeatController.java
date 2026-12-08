package com.venly.backend.controller;

import com.venly.backend.dto.SeatMapResponse;
import com.venly.backend.dto.SeatStatusRequest;
import com.venly.backend.service.SeatService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controlador REST del mapa de asientos: expone la ocupación de una función para elegir butacas.
 * Requiere el perfil solicitante en la cabecera de sesión y delega en SeatService.
 */
@RestController
@RequestMapping("/api/funciones")
public class SeatController {

    private static final String SESSION_HEADER = ProfileController.SESSION_HEADER;

    private final SeatService seatService;

    public SeatController(SeatService seatService) {
        this.seatService = seatService;
    }

    /** GET /api/funciones/{peliculaId}/asientos: devuelve el mapa de asientos con su estado de ocupación. */
    @GetMapping("/{peliculaId}/asientos")
    public ResponseEntity<SeatMapResponse> getSeatMap(@RequestHeader(SESSION_HEADER) Long requesterId,
                                                      @PathVariable Long peliculaId) {
        System.out.println("\n[VENLY TRACE - BACKEND] 🔵 Acción: Petición GET /api/funciones/{peliculaId}/asientos\nDe: SeatController.java -> Hacia: SeatServiceImpl.java");
        return ResponseEntity.ok(seatService.getSeatMap(requesterId, peliculaId));
    }

    /**
     * PUT /api/funciones/{peliculaId}/asientos/{codigo}: recibe desde venlyService.ts (frontend)
     * la orden del Staff para habilitar o deshabilitar un asiento y devuelve el mapa actualizado.
     */
    @PutMapping("/{peliculaId}/asientos/{codigo}")
    public ResponseEntity<SeatMapResponse> updateSeatStatus(@RequestHeader(SESSION_HEADER) Long requesterId,
                                                            @PathVariable Long peliculaId,
                                                            @PathVariable String codigo,
                                                            @RequestBody SeatStatusRequest request) {
        System.out.println("\n[VENLY TRACE - BACKEND] 🔵 Acción: Petición PUT /api/funciones/{peliculaId}/asientos/{codigo} (Staff)\nDe: SeatController.java -> Hacia: SeatServiceImpl.java");
        return ResponseEntity.ok(seatService.updateSeatStatus(requesterId, peliculaId, codigo, request.isHabilitado()));
    }
}
