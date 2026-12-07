import { computed, ref } from 'vue';
import type { Profile, Role } from '@/types/profile';

const STORAGE_KEY = 'venly.session';
const ROLES: Role[] = ['CLIENTE', 'GERENTE', 'JEFE'];

/** Lee el perfil guardado en localStorage y lo descarta si no tiene una forma válida. */
function readStoredProfile(): Profile | null {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (!raw) return null;
    const parsed = JSON.parse(raw) as Partial<Profile>;
    const valid = typeof parsed.id === 'number' && typeof parsed.nombre === 'string' && ROLES.includes(parsed.rol as Role);
    return valid ? (parsed as Profile) : null;
  } catch {
    return null;
  }
}

// Module-level state: one simulated session (the profile stored in localStorage) shared by the whole app.
const currentUser = ref<Profile | null>(readStoredProfile());

/** Id used for the X-Perfil-Id header; read by the HTTP client on every request. */
export function getSessionProfileId(): number | null {
  return currentUser.value?.id ?? null;
}

/**
 * Sesión simulada compartida por toda la app: expone el perfil activo, los
 * indicadores de sesión y rol, y las acciones para guardar o cerrar la sesión.
 */
export function useSession() {
  const isLoggedIn = computed(() => currentUser.value !== null);
  const isStaff = computed(() => currentUser.value?.rol === 'GERENTE' || currentUser.value?.rol === 'JEFE');
  const firstName = computed(() => currentUser.value?.nombre.split(' ')[0] ?? '');

  /** Saves the profile returned by login/register (or an updated profile) as the active session. */
  function setSession(profile: Profile) {
    currentUser.value = profile;
    localStorage.setItem(STORAGE_KEY, JSON.stringify(profile));
  }

  /** Cierra la sesión: limpia el estado en memoria y la entrada de localStorage. */
  function logout() {
    console.log("\n[VENLY TRACE - FRONTEND] 🔴 Acción: Limpieza de sesión local (localStorage)\nDe: useSession.ts -> Hacia: localStorage\nEstado: 200 (Éxito - Sesión cerrada correctamente)");
    currentUser.value = null;
    localStorage.removeItem(STORAGE_KEY);
  }

  return { currentUser, isLoggedIn, isStaff, firstName, setSession, logout };
}
