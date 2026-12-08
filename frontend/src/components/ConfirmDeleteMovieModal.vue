<script setup lang="ts">
/**
 * ConfirmDeleteMovieModal.vue
 * Aviso modal con la estética de Venly que solicita confirmación antes de eliminar una película.
 * Viene invocado desde MovieCatalogView.vue o MovieDetailView.vue y reutiliza BaseModal.vue;
 * al confirmar o cancelar, emite el evento correspondiente hacia la vista padre.
 */
import BaseModal from '@/components/BaseModal.vue';
import type { Movie } from '@/types/movie';

defineProps<{
  movie: Movie | null;
  deleting: boolean;
  error?: string;
}>();

const emit = defineEmits<{
  confirm: [];
  cancel: [];
}>();
</script>

<template>
  <BaseModal
    :open="movie !== null"
    title="Confirmar eliminación de película"
    @close="!deleting && emit('cancel')"
  >
    <div v-if="movie" class="space-y-5">
      <div class="rounded-xl border border-red-500/30 bg-red-500/10 p-4 text-sm text-red-200">
        <p class="font-semibold text-white">¿Estás seguro de que deseas eliminar esta película del catálogo?</p>
        <p class="mt-1 text-xs text-red-200/90">
          Esta acción es permanente y quitará la función de la cartelera.
        </p>
      </div>

      <dl class="grid grid-cols-1 gap-2.5 rounded-xl border border-venly-border bg-venly-bg/50 p-4 text-sm sm:grid-cols-2">
        <div>
          <dt class="text-xs uppercase tracking-wider text-venly-muted">Título</dt>
          <dd class="mt-0.5 font-semibold">{{ movie.titulo }}</dd>
        </div>
        <div>
          <dt class="text-xs uppercase tracking-wider text-venly-muted">Clasificación</dt>
          <dd class="mt-0.5 font-bold text-venly-gold">{{ movie.clasificacion }}</dd>
        </div>
        <div>
          <dt class="text-xs uppercase tracking-wider text-venly-muted">Sala y horario</dt>
          <dd class="mt-0.5 text-venly-muted">{{ movie.salaNombre }} · {{ movie.horario }}</dd>
        </div>
        <div>
          <dt class="text-xs uppercase tracking-wider text-venly-muted">Duración</dt>
          <dd class="mt-0.5 text-venly-muted">{{ movie.duracion }}</dd>
        </div>
      </dl>

      <div v-if="error" class="venly-alert-error" role="alert">{{ error }}</div>

      <div class="flex flex-wrap justify-end gap-3 pt-1">
        <button
          type="button"
          class="venly-btn-secondary"
          :disabled="deleting"
          @click="emit('cancel')"
        >
          Cancelar
        </button>
        <button
          type="button"
          class="venly-btn-primary"
          :disabled="deleting"
          @click="emit('confirm')"
        >
          {{ deleting ? 'Eliminando...' : '🗑️ Sí, eliminar película' }}
        </button>
      </div>
    </div>
  </BaseModal>
</template>
