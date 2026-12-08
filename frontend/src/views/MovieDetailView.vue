<script setup lang="ts">
/**
 * MovieDetailView.vue
 * Muestra el detalle técnico de una película, acceso a selección de asientos y,
 * para perfiles administrativos (Gerente/Jefe), edición y eliminación con confirmación.
 * Toda comunicación pasa por venlyService.ts hacia MovieController.java.
 */
import { computed, onMounted, ref } from 'vue';
import { useRouter } from 'vue-router';
import ConfirmDeleteMovieModal from '@/components/ConfirmDeleteMovieModal.vue';
import LoadingSpinner from '@/components/LoadingSpinner.vue';
import { useSession } from '@/composables/useSession';
import { parseApiError, getMovie, deleteMovie, movieImageSrc } from '@/services/venlyService';
import type { Movie } from '@/types/movie';

const props = defineProps<{ id: number }>();
const router = useRouter();
const { isStaff } = useSession();

const movie = ref<Movie | null>(null);
const loading = ref(true);
const error = ref('');
const confirmOpen = ref(false);
const deleting = ref(false);
const deleteError = ref('');
const imageSrc = computed(() => (movie.value ? movieImageSrc(movie.value) : null));

function goToSeats() {
  console.log("\n[VENLY TRACE - FRONTEND] 🔵 Acción: Ir a la selección de asientos\nDe: MovieDetailView.vue -> Hacia: SeatSelectionView.vue");
  if (!movie.value) return;
  router.push({ name: 'seleccion-asientos', params: { id: movie.value.id } });
}

/** Abre el aviso de confirmación de Venly antes de eliminar la película actual. */
function requestDelete() {
  deleteError.value = '';
  confirmOpen.value = true;
}

/** Cierra el aviso de confirmación sin eliminar la película. */
function cancelDelete() {
  if (deleting.value) return;
  confirmOpen.value = false;
  deleteError.value = '';
}

/** Envía la eliminación desde MovieDetailView.vue hacia venlyService.ts -> MovieController.java y vuelve al catálogo. */
async function confirmDelete() {
  if (!movie.value || deleting.value) return;
  const target = movie.value;

  console.log(`\n[VENLY TRACE - FRONTEND] 🔵 Acción: Eliminación de película #${target.id} (DELETE)\nDe: MovieDetailView.vue -> Hacia: venlyService.ts`);
  deleting.value = true;
  deleteError.value = '';
  try {
    await deleteMovie(target.id);
    confirmOpen.value = false;
    console.log(`\n[VENLY TRACE - FRONTEND] 🟢 Acción: Película #${target.id} eliminada\nDe: venlyService.ts -> Hacia: MovieDetailView.vue\nEstado: 204 (Sin Contenido - Redirigiendo a /peliculas)`);
    await router.push({ name: 'peliculas' });
  } catch (e) {
    deleteError.value = parseApiError(e, 'No se pudo eliminar la película.').message;
    console.log(`\n[VENLY TRACE - FRONTEND] 🔴 Acción: Error al eliminar película #${target.id}\nDe: venlyService.ts -> Hacia: MovieDetailView.vue\nEstado: Error - ${deleteError.value}`);
  } finally {
    deleting.value = false;
  }
}

onMounted(async () => {
  console.log("\n[VENLY TRACE - FRONTEND] 🔵 Acción: Solicitud de detalle de película\nDe: MovieDetailView.vue -> Hacia: movieService.ts");
  try {
    movie.value = await getMovie(props.id);
  } catch (e) {
    error.value = parseApiError(e, 'No se pudo cargar la película.').message;
  } finally {
    loading.value = false;
  }
});
</script>

<template>
  <section class="mx-auto max-w-5xl animate-fade-up">
    <RouterLink to="/peliculas" class="mb-6 inline-flex items-center gap-1 text-sm text-venly-muted hover:text-venly-text">← Volver al catálogo</RouterLink>

    <div v-if="loading" class="venly-card flex items-center justify-center gap-3 p-12 text-venly-muted"><LoadingSpinner /> Cargando película…</div>
    <div v-else-if="error" class="venly-alert-error" role="alert">{{ error }}</div>

    <article v-else-if="movie" class="venly-card overflow-hidden md:grid md:grid-cols-[minmax(0,320px)_1fr]">
      <div class="relative aspect-[2/3] bg-gradient-to-br from-venly-card via-venly-surface to-venly-bg">
        <img v-if="imageSrc" :src="imageSrc" :alt="`Póster de ${movie.titulo}`" class="h-full w-full object-cover" />
        <div v-else class="flex h-full flex-col items-center justify-center gap-2 text-venly-muted">
          <span class="text-6xl opacity-70">🎬</span>
          <span class="text-xs uppercase tracking-widest">Sin póster</span>
        </div>
      </div>
      <div class="flex flex-col p-6 sm:p-8">
        <div class="flex flex-wrap items-center gap-2">
          <span class="rounded-md bg-black/60 px-2.5 py-0.5 text-sm font-bold text-venly-gold ring-1 ring-venly-gold/50">{{ movie.clasificacion }}</span>
          <span class="text-sm text-venly-muted">Película #{{ movie.id }}</span>
        </div>
        <h1 class="mt-3 text-3xl font-extrabold sm:text-4xl">{{ movie.titulo }}</h1>

        <dl class="mt-6 grid grid-cols-1 gap-3 sm:grid-cols-3">
          <div class="rounded-xl border border-venly-border bg-venly-bg/50 p-4">
            <dt class="text-xs uppercase tracking-wider text-venly-muted">🕒 Horario</dt>
            <dd class="mt-1 font-semibold">{{ movie.horario }}</dd>
          </div>
          <div class="rounded-xl border border-venly-border bg-venly-bg/50 p-4">
            <dt class="text-xs uppercase tracking-wider text-venly-muted">⏱️ Duración</dt>
            <dd class="mt-1 font-semibold">{{ movie.duracion }}</dd>
          </div>
          <div class="rounded-xl border border-venly-border bg-venly-bg/50 p-4">
            <dt class="text-xs uppercase tracking-wider text-venly-muted">📍 Sala</dt>
            <dd class="mt-1 font-semibold">{{ movie.salaNombre }}</dd>
          </div>
        </dl>

        <h2 class="mt-8 text-sm font-semibold uppercase tracking-wider text-venly-gold">Sinopsis</h2>
        <p class="mt-2 whitespace-pre-line leading-relaxed text-gray-300">{{ movie.sinopsis }}</p>

        <div class="mt-auto flex flex-wrap items-center gap-3 pt-8">
          <button v-if="!isStaff" type="button" class="venly-btn-primary" @click="goToSeats">🎟️ Comprar entradas</button>
          <template v-else>
            <button type="button" class="venly-btn-secondary" @click="goToSeats">Consultar asientos</button>
            <RouterLink :to="{ name: 'pelicula-editar', params: { id: movie.id } }" class="venly-btn-primary">✏️ Editar película</RouterLink>
          </template>
        </div>

        <div v-if="isStaff" class="mt-6 flex justify-end border-t border-venly-border/60 pt-4">
          <button
            type="button"
            class="rounded-lg border border-red-500/40 bg-red-500/10 px-4 py-2 text-xs font-semibold text-red-300 transition hover:bg-red-500/20"
            @click="requestDelete"
          >
            🗑️ Eliminar película
          </button>
        </div>
      </div>
    </article>

    <ConfirmDeleteMovieModal
      :movie="confirmOpen ? movie : null"
      :deleting="deleting"
      :error="deleteError"
      @confirm="confirmDelete"
      @cancel="cancelDelete"
    />
  </section>
</template>
