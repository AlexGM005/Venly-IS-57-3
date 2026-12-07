/** Clasificación por edades que acepta el backend. */
export type Clasificacion = 'G' | 'PG' | 'PG-13' | 'R' | 'NC-17';

/** Tipos MIME permitidos para la imagen de la película. */
export type ImageType = 'image/jpeg' | 'image/png';

/** Película tal como la devuelve el backend, con su sala y su imagen opcional. */
export interface Movie {
  id: number;
  titulo: string;
  /** Hora de la función tal como la envía el backend. */
  horario: string;
  /** Duración en formato libre, por ejemplo "120 min". */
  duracion: string;
  sinopsis: string;
  clasificacion: Clasificacion;
  /** Imagen ya codificada en base64; null si la película no tiene imagen. */
  imagenBase64: string | null;
  /** MIME de la imagen; junto a imagenBase64 forma la data URL. */
  imagenTipo: ImageType | null;
  /** Sala asignada a la función. */
  salaId: number;
  /** Nombre de la sala, ya resuelto por el backend. */
  salaNombre: string;
}

/** Datos que envía el formulario de alta o edición de película. */
export interface MoviePayload {
  titulo: string;
  horario: string;
  duracion: string;
  sinopsis: string;
  clasificacion: Clasificacion | '';
  /** null mientras el formulario no elige una sala. */
  salaId: number | null;
  imagenBase64?: string | null;
  imagenTipo?: ImageType | null;
  /** Only for edition: removes the current image when no new one is sent. */
  quitarImagen?: boolean;
}

/** Sala de cine con su capacidad de asientos. */
export interface Room {
  id: number;
  nombre: string;
  capacidad: number;
}
