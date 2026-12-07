/** Roles del sistema; GERENTE y JEFE son el staff con permisos de gestión. */
export type Role = 'CLIENTE' | 'GERENTE' | 'JEFE';

/** Perfil autenticado que se guarda como sesión simulada en localStorage. */
export interface Profile {
  id: number;
  nombre: string;
  cedula: string;
  correo: string;
  telefono: string;
  rol: Role;
}

/** Datos del formulario de creación de perfil. */
export interface RegisterPayload {
  nombre: string;
  cedula: string;
  correo: string;
  telefono: string;
  contrasena: string;
  rol: Role;
  /** Solo para roles staff: clave de organización que valida el backend. */
  claveOrganizacion?: string;
}

/** Credenciales del inicio de sesión. */
export interface LoginPayload {
  correo: string;
  contrasena: string;
}

/** Campos editables del perfil propio. */
export interface UpdateProfilePayload {
  nombre: string;
  correo: string;
  telefono: string;
}

/** Cuerpo de error estándar que devuelve el backend. */
export interface ApiErrorResponse {
  codigo: number;
  mensaje: string;
  /** Errores por campo, indexados por el nombre del campo. */
  errores?: Record<string, string> | null;
}
