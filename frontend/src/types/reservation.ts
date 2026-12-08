/** Estados posibles de un asiento dentro del mapa de la función. */
export type SeatStatus = 'DISPONIBLE' | 'OCUPADO' | 'DESHABILITADO';

/** Asiento individual identificado por su código, por ejemplo "A1". */
export interface Seat {
  codigo: string;
  estado: SeatStatus;
}

/** Mapa de asientos de una función junto a sus datos de venta. */
export interface SeatMap {
  peliculaId: number;
  peliculaTitulo: string;
  salaNombre: string;
  horario: string;
  /** Dimensiones de la sala usadas para dibujar la cuadrícula. */
  filas: number;
  columnas: number;
  /** Límite de asientos que se pueden comprar en una sola reserva. */
  maxAsientosPorCompra: number;
  /** Precio por asiento usado para calcular el total. */
  precioUnitario: number;
  /** Lista completa de asientos con su estado actual. */
  asientos: Seat[];
}

/** Datos enviados al registrar la reserva, incluido el pago simulado. */
export interface CreateReservationPayload {
  peliculaId: number;
  asientos: string[];
  titular: string;
  /** Datos de la tarjeta simulada; el backend solo conserva los últimos 4 dígitos. */
  numeroTarjeta: string;
  vencimiento: string;
  cvv: string;
}

/** Reserva confirmada que se muestra en el listado y en el comprobante. */
export interface Reservation {
  id: number;
  /** Código legible de la reserva. */
  codigo: string;
  perfilId: number;
  peliculaId: number;
  peliculaTitulo: string;
  salaNombre: string;
  horario: string;
  asientos: string[];
  cantidad: number;
  precioUnitario: number;
  total: number;
  metodoPago: string;
  /** Últimos cuatro dígitos de la tarjeta usada en el pago simulado. */
  tarjetaUltimos4: string;
  /** Estado de la reserva según el backend. */
  estado: string;
  /** Fecha de creación de la reserva. */
  fechaCreacion: string;
}
