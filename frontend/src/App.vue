<script setup lang="ts">
/**
 * App.vue
 * Estructura base de la aplicación: cabecera, vista activa del router y pie de página.
 */
import AppHeader from '@/components/AppHeader.vue';
</script>

<template>
  <div class="flex min-h-screen flex-col bg-transparent text-venly-text">
    <!-- Cabecera de navegación compartida por todas las vistas -->
    <AppHeader class="print:hidden" />
    <!-- Contenido principal: renderiza la vista activa del router con transición -->
    <main class="flex-1 px-4 py-8 sm:py-12 print:py-0">
      <RouterView v-slot="{ Component, route }">
        <Transition name="page" mode="out-in">
          <component :is="Component" :key="route.path" />
        </Transition>
      </RouterView>
    </main>
    <!-- Pie de página con el año actual -->
    <footer class="border-t border-venly-border/60 py-5 text-center text-xs text-venly-muted print:hidden">
      © {{ new Date().getFullYear() }} Venly · Tu experiencia de cine
    </footer>
  </div>
</template>
