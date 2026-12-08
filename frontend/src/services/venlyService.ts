/**
 * venlyService.ts
 * Punto único de conexión entre el frontend y el backend de Venly.
 * Contiene el cliente HTTP base y todos los métodos de la API REST.
 */

import { getSessionProfileId } from '@/composables/useSession';
import type { ApiErrorResponse, LoginPayload, Profile, RegisterPayload, UpdateProfilePayload } from '@/types/profile';
import type { Movie, MoviePayload, Room } from '@/types/movie';
import type { CreateReservationPayload, Reservation, SeatMap } from '@/types/reservation';

// ─────────────────────────────────────────────
// HTTP CLIENT (infraestructura base)
// ─────────────────────────────────────────────

const API_BASE_URL = '/api';
const SESSION_HEADER = 'X-Perfil-Id';

/** Error HTTP tipado: conserva el código de estado y el cuerpo de error devuelto por el backend. */
export class HttpError extends Error {
  status: number;
  payload?: ApiErrorResponse;

  constructor(status: number, message: string, payload?: ApiErrorResponse) {
    super(message);
    this.name = 'HttpError';
    this.status = status;
    this.payload = payload;
  }
}

type UnauthorizedHandler = () => void;
let unauthorizedHandler: UnauthorizedHandler | null = null;

/** Se llama cuando una petición con sesión recibe 401 (el perfil almacenado ya no existe). */
export function onSessionRejected(handler: UnauthorizedHandler) {
  unauthorizedHandler = handler;
}

/** Opciones del cliente HTTP: método, cuerpo y si se envía la cabecera de sesión. */
interface RequestOptions {
  method?: 'GET' | 'POST' | 'PUT' | 'DELETE';
  body?: unknown;
  /** Envía la cabecera X-Perfil-Id de la sesión activa (por defecto true). */
  withSession?: boolean;
}

/**
 * Cliente HTTP base: arma las cabeceras (incluida X-Perfil-Id), ejecuta el fetch,
 * convierte los fallos en HttpError y avisa del 401 para cerrar la sesión.
 */
async function request<T>(path: string, options: RequestOptions = {}): Promise<T> {
  const { method = 'GET', body, withSession = true } = options;

  const destinoControlador = path.startsWith('/auth')
    ? 'AuthController.java'
    : path.startsWith('/perfiles')
      ? 'ProfileController.java'
      : path.startsWith('/funciones')
        ? 'SeatController.java'
        : path.startsWith('/reservas')
          ? 'ReservationController.java'
          : 'MovieController.java';

  console.log(`\n[VENLY TRACE - FRONTEND] 🔵 Acción: Petición ${method} ${path}\nDe: venlyService.ts -> Hacia: ${destinoControlador}`);

  const headers: Record<string, string> = { Accept: 'application/json' };
  if (body !== undefined) headers['Content-Type'] = 'application/json';

  const sessionId = withSession ? getSessionProfileId() : null;
  if (sessionId !== null) headers[SESSION_HEADER] = String(sessionId);

  let response: Response;
  try {
    response = await fetch(`${API_BASE_URL}${path}`, {
      method,
      headers,
      body: body === undefined ? undefined : JSON.stringify(body)
    });
  } catch {
    throw new HttpError(0, 'No se pudo conectar con el servidor. Verifique que el backend esté activo.');
  }

  if (!response.ok) {
    let payload: ApiErrorResponse | undefined;
    try {
      payload = (await response.json()) as ApiErrorResponse;
    } catch {
      payload = undefined;
    }
    if (response.status === 401 && sessionId !== null) unauthorizedHandler?.();
    throw new HttpError(response.status, payload?.mensaje ?? `Error inesperado (${response.status})`, payload);
  }

  if (response.status === 204) return undefined as T;
  return (await response.json()) as T;
}

/** Extrae un mensaje legible y errores por campo desde cualquier error lanzado. */
export function parseApiError(error: unknown, fallback: string): { message: string; fields: Record<string, string> } {
  if (error instanceof HttpError) {
    return { message: error.payload?.mensaje ?? error.message ?? fallback, fields: error.payload?.errores ?? {} };
  }
  return { message: fallback, fields: {} };
}

// ─────────────────────────────────────────────
// AUTH
// ─────────────────────────────────────────────

/** Crea el perfil y su contraseña en el backend; no envía cabecera de sesión. */
export function register(payload: RegisterPayload): Promise<Profile> {
  console.log('\n[VENLY TRACE - FRONTEND] 🔵 Acción: Registro de perfil y asignación de contraseña\nDe: venlyService.ts -> Hacia: AuthController.java');
  return request<Profile>('/auth/register', { method: 'POST', body: payload, withSession: false });
}

/** Valida correo y contraseña contra el backend y devuelve el perfil autenticado. */
export function login(payload: LoginPayload): Promise<Profile> {
  console.log('\n[VENLY TRACE - FRONTEND] 🔵 Acción: Solicitud de inicio de sesión\nDe: venlyService.ts -> Hacia: AuthController.java');
  return request<Profile>('/auth/login', { method: 'POST', body: payload, withSession: false });
}

// ─────────────────────────────────────────────
// PERFILES
// ─────────────────────────────────────────────

/** Recupera el perfil de la sesión activa usando la cabecera X-Perfil-Id. */
export function getMyProfile(): Promise<Profile> {
  console.log('\n[VENLY TRACE - FRONTEND] 🔵 Acción: Consulta de perfil propio\nDe: venlyService.ts -> Hacia: ProfileController.java');
  return request<Profile>('/perfiles/me');
}

/** Guarda los cambios del perfil propio (nombre, correo y teléfono). */
export function updateMyProfile(payload: UpdateProfilePayload): Promise<Profile> {
  console.log('\n[VENLY TRACE - FRONTEND] 🔵 Acción: Actualización de perfil propio\nDe: venlyService.ts -> Hacia: ProfileController.java');
  return request<Profile>('/perfiles/me', { method: 'PUT', body: payload });
}

/** Lista todos los perfiles; el backend solo lo permite al staff. */
export function getAllProfiles(): Promise<Profile[]> {
  console.log('\n[VENLY TRACE - FRONTEND] 🔵 Acción: Listado de perfiles (solo Staff)\nDe: venlyService.ts -> Hacia: ProfileController.java');
  return request<Profile[]>('/perfiles');
}

/** Obtiene un perfil por id; el backend decide qué campos ve un cliente. */
export function getProfileById(id: number): Promise<Profile> {
  console.log('\n[VENLY TRACE - FRONTEND] 🔵 Acción: Detalle de perfil por id (Cliente vs Staff)\nDe: venlyService.ts -> Hacia: ProfileController.java');
  return request<Profile>(`/perfiles/${id}`);
}

/**
 * Elimina el perfil propio de la sesión activa (Cliente, Gerente o Jefe).
 * Viene de MyProfileView.vue, envía DELETE /api/perfiles/me con X-Perfil-Id
 * hacia ProfileController.java y espera 204 No Content.
 */
export function deleteMyProfile(): Promise<void> {
  console.log('\n[VENLY TRACE - FRONTEND] 🔵 Acción: Eliminación de perfil propio (DELETE)\nDe: venlyService.ts -> Hacia: ProfileController.java');
  return request<void>('/perfiles/me', { method: 'DELETE' });
}

/**
 * Elimina un perfil del sistema por id (propio o desde el directorio del Jefe).
 * Viene de ProfileDirectoryView.vue, envía DELETE /api/perfiles/{id} con X-Perfil-Id
 * hacia ProfileController.java y espera 204 No Content.
 */
export function deleteProfile(id: number): Promise<void> {
  console.log('\n[VENLY TRACE - FRONTEND] 🔵 Acción: Eliminación de perfil por id (DELETE)\nDe: venlyService.ts -> Hacia: ProfileController.java');
  return request<void>(`/perfiles/${id}`, { method: 'DELETE' });
}

// ─────────────────────────────────────────────
// PELÍCULAS
// ─────────────────────────────────────────────

/** Límite y tipos aceptados para la imagen de una película (se validan antes de enviarla). */
export const MAX_IMAGE_BYTES = 10 * 1024 * 1024;
export const ALLOWED_IMAGE_TYPES = ['image/jpeg', 'image/png'] as const;

/** Devuelve la cartelera completa de películas. */
export function getMovies(): Promise<Movie[]> {
  console.log('\n[VENLY TRACE - FRONTEND] 🔵 Acción: Consulta de cartelera\nDe: venlyService.ts -> Hacia: MovieController.java');
  return request<Movie[]>('/peliculas');
}

/** Devuelve el detalle de una película concreta. */
export function getMovie(id: number): Promise<Movie> {
  console.log('\n[VENLY TRACE - FRONTEND] 🔵 Acción: Consulta de película por id\nDe: venlyService.ts -> Hacia: MovieController.java');
  return request<Movie>(`/peliculas/${id}`);
}

/** Crea una película, con su imagen opcional codificada en base64. */
export function createMovie(payload: MoviePayload): Promise<Movie> {
  console.log('\n[VENLY TRACE - FRONTEND] 🔵 Acción: Creación de película (Gerente/Jefe)\nDe: venlyService.ts -> Hacia: MovieController.java');
  return request<Movie>('/peliculas', { method: 'POST', body: payload });
}

/** Actualiza una película existente, incluida la decisión de quitar su imagen. */
export function updateMovie(id: number, payload: MoviePayload): Promise<Movie> {
  console.log('\n[VENLY TRACE - FRONTEND] 🔵 Acción: Edición de película (Gerente/Jefe)\nDe: venlyService.ts -> Hacia: MovieController.java');
  return request<Movie>(`/peliculas/${id}`, { method: 'PUT', body: payload });
}

/**
 * Elimina una película del catálogo por id (solo perfiles administrativos: Gerente/Jefe).
 * Viene de MovieCatalogView.vue o MovieDetailView.vue, envía DELETE /api/peliculas/{id}
 * con X-Perfil-Id hacia MovieController.java y espera 204 No Content.
 */
export function deleteMovie(id: number): Promise<void> {
  console.log('\n[VENLY TRACE - FRONTEND] 🔵 Acción: Eliminación de película (Gerente/Jefe)\nDe: venlyService.ts -> Hacia: MovieController.java');
  return request<void>(`/peliculas/${id}`, { method: 'DELETE' });
}

/** Lista las salas disponibles para asignar a una película. */
export function getRooms(): Promise<Room[]> {
  console.log('\n[VENLY TRACE - FRONTEND] 🔵 Acción: Consulta de salas disponibles\nDe: venlyService.ts -> Hacia: MovieController.java');
  return request<Room[]>('/peliculas/salas');
}

/** Construye una data URL para <img> a partir de la imagen base64 de la película (null si no tiene imagen). */
export function movieImageSrc(movie: Pick<Movie, 'imagenBase64' | 'imagenTipo'>): string | null {
  return movie.imagenBase64 && movie.imagenTipo ? `data:${movie.imagenTipo};base64,${movie.imagenBase64}` : null;
}

// ─────────────────────────────────────────────
// ASIENTOS
// ─────────────────────────────────────────────

/** Mapa de asientos de la función: ocupación, dimensiones, límite de compra y precio unitario. */
export function getSeatMap(peliculaId: number): Promise<SeatMap> {
  console.log('\n[VENLY TRACE - FRONTEND] 🔵 Acción: Consulta de mapa de asientos (GET)\nDe: venlyService.ts -> Hacia: SeatController.java');
  return request<SeatMap>(`/funciones/${peliculaId}/asientos`);
}

/**
 * Habilita o deshabilita un asiento de la sala desde el mapa de asientos del Staff.
 * Viene de SeatSelectionView.vue, envía PUT /api/funciones/{peliculaId}/asientos/{codigo}
 * hacia SeatController.java y devuelve el mapa de asientos actualizado.
 */
export function updateSeatStatus(peliculaId: number, codigo: string, habilitado: boolean): Promise<SeatMap> {
  console.log(`\n[VENLY TRACE - FRONTEND] 🔵 Acción: Cambio de estado de asiento ${codigo} (habilitado=${habilitado})\nDe: venlyService.ts -> Hacia: SeatController.java`);
  return request<SeatMap>(`/funciones/${peliculaId}/asientos/${encodeURIComponent(codigo)}`, {
    method: 'PUT',
    body: { habilitado }
  });
}

// ─────────────────────────────────────────────
// RESERVAS
// ─────────────────────────────────────────────

/** Registra la reserva con los asientos elegidos y los datos de pago simulados. */
export function createReservation(payload: CreateReservationPayload): Promise<Reservation> {
  console.log('\n[VENLY TRACE - FRONTEND] 🔵 Acción: Registro de reserva (POST)\nDe: venlyService.ts -> Hacia: ReservationController.java');
  return request<Reservation>('/reservas', { method: 'POST', body: payload });
}

/** Recupera una reserva por id para mostrar su comprobante. */
export function getReservation(id: number): Promise<Reservation> {
  console.log('\n[VENLY TRACE - FRONTEND] 🔵 Acción: Consulta de reserva por id (GET)\nDe: venlyService.ts -> Hacia: ReservationController.java');
  return request<Reservation>(`/reservas/${id}`);
}

/** Lista las reservas visibles para el perfil en sesión. */
export function listReservations(): Promise<Reservation[]> {
  console.log('\n[VENLY TRACE - FRONTEND] 🔵 Acción: Consulta de reservas (GET)\nDe: venlyService.ts -> Hacia: ReservationController.java');
  return request<Reservation[]>('/reservas');
}

/**
 * Elimina una reserva por id.
 * Viene de ReservationListView.vue o ReservationDetailView.vue, envía DELETE /api/reservas/{id}
 * con X-Perfil-Id hacia ReservationController.java y espera 204 No Content.
 */
export function deleteReservation(id: number): Promise<void> {
  console.log('\n[VENLY TRACE - FRONTEND] 🔵 Acción: Eliminación de reserva (DELETE)\nDe: venlyService.ts -> Hacia: ReservationController.java');
  return request<void>(`/reservas/${id}`, { method: 'DELETE' });
}
