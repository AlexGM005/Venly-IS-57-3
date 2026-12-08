<script setup lang="ts">
/**
 * ConfirmDeleteProfileModal.vue
 * Aviso modal con la estética de Venly que solicita confirmación antes de eliminar un perfil.
 * Viene invocado desde MyProfileView.vue o ProfileDirectoryView.vue y reutiliza BaseModal.vue;
 * al confirmar o cancelar, emite el evento correspondiente hacia la vista padre.
 */
import BaseModal from '@/components/BaseModal.vue';
import RoleBadge from '@/components/RoleBadge.vue';
import type { Profile } from '@/types/profile';

defineProps<{
  profile: Profile | null;
  isOwnProfile?: boolean;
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
    :open="profile !== null"
    title="Confirmar eliminación de perfil"
    @close="!deleting && emit('cancel')"
  >
    <div v-if="profile" class="space-y-5">
      <div class="rounded-xl border border-red-500/30 bg-red-500/10 p-4 text-sm text-red-200">
        <p class="font-semibold text-white">
          {{ isOwnProfile ? '¿Estás seguro de que deseas eliminar tu perfil?' : '¿Estás seguro de que deseas eliminar este perfil?' }}
        </p>
        <p class="mt-1 text-xs text-red-200/90">
          {{
            isOwnProfile
              ? 'Esta acción es permanente, eliminará tu cuenta del sistema y cerrará tu sesión actual.'
              : 'Esta acción es permanente y eliminará el perfil seleccionado del sistema.'
          }}
        </p>
      </div>

      <dl class="grid grid-cols-1 gap-2.5 rounded-xl border border-venly-border bg-venly-bg/50 p-4 text-sm sm:grid-cols-2">
        <div>
          <dt class="text-xs uppercase tracking-wider text-venly-muted">Nombre</dt>
          <dd class="mt-0.5 font-semibold">{{ profile.nombre }}</dd>
        </div>
        <div>
          <dt class="text-xs uppercase tracking-wider text-venly-muted">Rol</dt>
          <dd class="mt-1"><RoleBadge :role="profile.rol" size="sm" /></dd>
        </div>
        <div>
          <dt class="text-xs uppercase tracking-wider text-venly-muted">Cédula</dt>
          <dd class="mt-0.5 text-venly-muted">{{ profile.cedula }}</dd>
        </div>
        <div>
          <dt class="text-xs uppercase tracking-wider text-venly-muted">Correo</dt>
          <dd class="mt-0.5 break-all text-venly-muted">{{ profile.correo }}</dd>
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
          {{ deleting ? 'Eliminando...' : '🗑️ Sí, eliminar perfil' }}
        </button>
      </div>
    </div>
  </BaseModal>
</template>
