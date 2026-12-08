<script setup lang="ts">
/**
 * ConfirmDeleteReservationModal.vue
 * Aviso modal con la estética de Venly que solicita confirmación antes de eliminar una reserva.
 * Viene invocado desde ReservationListView.vue o ReservationDetailView.vue y reutiliza BaseModal.vue;
 * al confirmar o cancelar, emite el evento correspondiente hacia la vista padre.
 */
import BaseModal from '@/components/BaseModal.vue';
import type { Reservation } from '@/types/reservation';

defineProps<{
  reservation: Reservation | null;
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
    :open="reservation !== null"
    title="Confirmar eliminación de reserva"
    @close="!deleting && emit('cancel')"
  >
    <div v-if="reservation" class="space-y-5">
      <div class="rounded-xl border border-red-500/30 bg-red-500/10 p-4 text-sm text-red-200">
        <p class="font-semibold text-white">¿Estás seguro de que deseas eliminar esta reserva?</p>
        <p class="mt-1 text-xs text-red-200/90">
          Esta acción no se puede deshacer y liberará inmediatamente los asientos ocupados para la función.
        </p>
      </div>

      <dl class="grid grid-cols-1 gap-2.5 rounded-xl border border-venly-border bg-venly-bg/50 p-4 text-sm sm:grid-cols-2">
        <div>
          <dt class="text-xs uppercase tracking-wider text-venly-muted">Código</dt>
          <dd class="mt-0.5 font-mono font-bold text-venly-gold">{{ reservation.codigo }}</dd>
        </div>
        <div>
          <dt class="text-xs uppercase tracking-wider text-venly-muted">Película</dt>
          <dd class="mt-0.5 font-semibold">{{ reservation.peliculaTitulo }}</dd>
        </div>
        <div>
          <dt class="text-xs uppercase tracking-wider text-venly-muted">Sala y horario</dt>
          <dd class="mt-0.5 text-venly-muted">{{ reservation.salaNombre }} · {{ reservation.horario }}</dd>
        </div>
        <div>
          <dt class="text-xs uppercase tracking-wider text-venly-muted">Asientos</dt>
          <dd class="mt-0.5 font-semibold text-venly-accent">{{ reservation.asientos.join(', ') }}</dd>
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
          {{ deleting ? 'Eliminando...' : '🗑️ Sí, eliminar reserva' }}
        </button>
      </div>
    </div>
  </BaseModal>
</template>
