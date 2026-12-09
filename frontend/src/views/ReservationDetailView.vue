<script setup lang="ts">
/**
 * ReservationDetailView.vue
 * Muestra el comprobante de una reserva con código QR, impresión y opción de eliminación.
 * Consulta y elimina la reserva mediante venlyService.ts hacia ReservationController.java.
 */
import { onMounted, ref } from 'vue';
import { useRouter } from 'vue-router';
import QRCode from 'qrcode';
import ConfirmDeleteReservationModal from '@/components/ConfirmDeleteReservationModal.vue';
import LoadingSpinner from '@/components/LoadingSpinner.vue';
import { parseApiError, getReservation, deleteReservation } from '@/services/venlyService';
import type { Reservation } from '@/types/reservation';

const props = defineProps<{ id: number }>();
const router = useRouter();

const reservation = ref<Reservation | null>(null);
const qrDataUrl = ref('');
const loading = ref(true);
const error = ref('');
const confirmOpen = ref(false);
const deleting = ref(false);
const deleteError = ref('');

/** Genera el código QR en texto legible con el código, película, sala, horario, asientos y total de la reserva. */
async function generateQr(res: Reservation) {
  const payload = [
    'VENLY - Comprobante de Reserva',
    `Codigo: ${res.codigo}`,
    `Reserva #: ${res.id}`,
    `Pelicula: ${res.peliculaTitulo}`,
    `Sala: ${res.salaNombre}`,
    `Horario: ${res.horario}`,
    `Asientos: ${res.asientos.join(', ')}`,
    `Total: ${formatMoney(res.total)}`,
    `Estado: ${res.estado}`,
  ].join('\n');
  qrDataUrl.value = await QRCode.toDataURL(payload, {
    width: 180,
    margin: 1,
    color: { dark: '#0f172a', light: '#ffffff' },
  });
}

function formatMoney(value: number): string {
  return `$${value.toFixed(2)}`;
}

function formatDate(value: string): string {
  const date = new Date(value);
  if (Number.isNaN(date.getTime())) return value;
  return new Intl.DateTimeFormat('es-VE', { dateStyle: 'long', timeStyle: 'short' }).format(date);
}

function printReceipt() {
  console.log("\n[VENLY TRACE - FRONTEND] 🔵 Acción: Impresión de comprobante de reserva\nDe: ReservationDetailView.vue -> Hacia: window.print");
  window.print();
}

/** Abre el aviso de confirmación de Venly antes de eliminar la reserva actual. */
function requestDelete() {
  deleteError.value = '';
  confirmOpen.value = true;
}

/** Cierra el aviso de confirmación sin eliminar la reserva. */
function cancelDelete() {
  if (deleting.value) return;
  confirmOpen.value = false;
  deleteError.value = '';
}

/** Envía la eliminación desde ReservationDetailView.vue hacia venlyService.ts -> ReservationController.java y vuelve al listado. */
async function confirmDelete() {
  if (!reservation.value || deleting.value) return;
  const target = reservation.value;

  console.log(`\n[VENLY TRACE - FRONTEND] 🔵 Acción: Eliminación de reserva ${target.codigo} (DELETE)\nDe: ReservationDetailView.vue -> Hacia: venlyService.ts`);
  deleting.value = true;
  deleteError.value = '';
  try {
    await deleteReservation(target.id);
    confirmOpen.value = false;
    console.log(`\n[VENLY TRACE - FRONTEND] 🟢 Acción: Reserva ${target.codigo} eliminada\nDe: venlyService.ts -> Hacia: ReservationDetailView.vue\nEstado: 204 (Sin Contenido - Redirigiendo a /reservas)`);
    await router.push({ name: 'reservas' });
  } catch (e) {
    deleteError.value = parseApiError(e, 'No se pudo eliminar la reserva.').message;
    console.log(`\n[VENLY TRACE - FRONTEND] 🔴 Acción: Error al eliminar reserva ${target.codigo}\nDe: venlyService.ts -> Hacia: ReservationDetailView.vue\nEstado: Error - ${deleteError.value}`);
  } finally {
    deleting.value = false;
  }
}

onMounted(async () => {
  console.log("\n[VENLY TRACE - FRONTEND] 🔵 Acción: Consulta de reserva por id (GET)\nDe: ReservationDetailView.vue -> Hacia: reservationService.ts");
  try {
    reservation.value = await getReservation(props.id);
    await generateQr(reservation.value);
    console.log("\n[VENLY TRACE - FRONTEND] 🟢 Acción: Comprobante de reserva cargado\nDe: ReservationDetailView.vue -> Hacia: reservationService.ts\nEstado: 200 (Éxito - Reserva obtenida correctamente)");
  } catch (e) {
    error.value = parseApiError(e, 'No se pudo cargar la reserva.').message;
    console.log("\n[VENLY TRACE - FRONTEND] 🔴 Acción: Error al consultar la reserva\nDe: ReservationDetailView.vue -> Hacia: reservationService.ts\nEstado: 400 (Solicitud Incorrecta - No se pudo obtener la reserva)");
  } finally {
    loading.value = false;
  }
});
</script>

<template>
  <section class="mx-auto max-w-3xl animate-fade-up">
    <RouterLink :to="{ name: 'reservas' }" class="mb-6 inline-flex items-center gap-1 text-sm text-venly-muted hover:text-venly-text print:hidden">← Volver a las reservas</RouterLink>

    <div v-if="loading" class="venly-card flex items-center justify-center gap-3 p-12 text-venly-muted"><LoadingSpinner /> Cargando reserva...</div>
    <div v-else-if="error" class="venly-alert-error" role="alert">{{ error }}</div>

    <article v-else-if="reservation" class="venly-card overflow-hidden">
      <header class="border-b border-venly-border bg-venly-bg/40 p-6 sm:p-8">
        <p class="mb-2 text-xs font-semibold uppercase tracking-[0.3em] text-venly-gold">Comprobante de reserva</p>
        <div class="flex flex-wrap items-center justify-between gap-3">
          <h1 class="text-2xl font-extrabold sm:text-3xl">{{ reservation.codigo }}</h1>
          <span class="rounded-md bg-emerald-500/15 px-3 py-1 text-sm font-semibold text-emerald-300 ring-1 ring-emerald-500/40">{{ reservation.estado }}</span>
        </div>
        <p class="mt-2 text-sm text-venly-muted">Emitido el {{ formatDate(reservation.fechaCreacion) }}</p>
      </header>

      <div class="p-6 sm:p-8">
        <dl class="grid grid-cols-1 gap-3 sm:grid-cols-2">
          <div class="rounded-xl border border-venly-border bg-venly-bg/50 p-4">
            <dt class="text-xs uppercase tracking-wider text-venly-muted">🎬 Película</dt>
            <dd class="mt-1 font-semibold">{{ reservation.peliculaTitulo }}</dd>
          </div>

            <div class="rounded-xl border border-venly-border bg-venly-bg/50 p-4">
            <dt class="text-xs uppercase tracking-wider text-venly-muted">👤 Perfil</dt>
            <dd class="mt-1 font-semibold">{{ reservation.perfilId }}</dd>
          </div>

          <div class="rounded-xl border border-venly-border bg-venly-bg/50 p-4">
            <dt class="text-xs uppercase tracking-wider text-venly-muted">📍 Sala</dt>
            <dd class="mt-1 font-semibold">{{ reservation.salaNombre }}</dd>
          </div>
          <div class="rounded-xl border border-venly-border bg-venly-bg/50 p-4">
            <dt class="text-xs uppercase tracking-wider text-venly-muted">🕒 Horario</dt>
            <dd class="mt-1 font-semibold">{{ reservation.horario }}</dd>
          </div>
          <div class="rounded-xl border border-venly-border bg-venly-bg/50 p-4">
            <dt class="text-xs uppercase tracking-wider text-venly-muted">💳 Tarjeta</dt>
            <dd class="mt-1 font-semibold">**** {{ reservation.tarjetaUltimos4 }}</dd>
          </div>
        </dl>

        <div class="mt-6 rounded-xl border border-venly-border bg-venly-bg/50 p-4">
          <p class="text-xs uppercase tracking-wider text-venly-muted">Asientos ({{ reservation.cantidad }})</p>
          <div class="mt-2 flex flex-wrap gap-1.5">
            <span v-for="codigo in reservation.asientos" :key="codigo" class="rounded-md bg-venly-accent/20 px-2 py-0.5 text-sm font-semibold text-venly-accent ring-1 ring-venly-accent/40">{{ codigo }}</span>
          </div>
        </div>

        <div class="mt-6 flex flex-wrap items-center justify-between gap-3 border-t border-venly-border pt-4">
          <div class="text-sm text-venly-muted">
            {{ reservation.cantidad }} × {{ formatMoney(reservation.precioUnitario) }} · {{ reservation.metodoPago }}
          </div>
          <div class="text-right">
            <p class="text-xs uppercase tracking-wider text-venly-muted">Total</p>
            <p class="text-2xl font-extrabold text-venly-gold">{{ formatMoney(reservation.total) }}</p>
          </div>
        </div>

        <div class="mt-6 flex flex-col items-center rounded-xl border border-venly-border bg-white p-4 text-slate-900">
          <img
            v-if="qrDataUrl"
            :src="qrDataUrl"
            :alt="`Código QR de la reserva ${reservation.codigo}`"
            class="h-40 w-40"
          />
          <p class="mt-2 font-mono text-xs font-semibold tracking-[0.25em] text-slate-800">{{ reservation.codigo }}</p>
        </div>

        <div class="mt-8 flex flex-wrap gap-3 print:hidden">
          <button type="button" class="venly-btn-primary" @click="printReceipt">🖨️ Imprimir</button>
          <button
            type="button"
            :disabled="deleting"
            class="rounded-xl border border-red-500/40 bg-red-500/10 px-4 py-2.5 text-sm font-semibold text-red-300 transition hover:bg-red-500/20 disabled:opacity-50"
            @click="requestDelete"
          >
            🗑️ Eliminar reserva
          </button>
          <RouterLink :to="{ name: 'reservas' }" class="venly-btn-secondary">Volver</RouterLink>
        </div>
      </div>
    </article>

    <ConfirmDeleteReservationModal
      :reservation="confirmOpen ? reservation : null"
      :deleting="deleting"
      :error="deleteError"
      @confirm="confirmDelete"
      @cancel="cancelDelete"
    />
  </section>
</template>
