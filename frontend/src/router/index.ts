import { createRouter, createWebHistory } from 'vue-router';
import { useSession } from '@/composables/useSession';

/**
 * Metadatos de ruta tipados: marcan rutas públicas, rutas solo para staff
 * y el título que se muestra en la pestaña del navegador.
 */
declare module 'vue-router' {
  interface RouteMeta {
    /** Accessible without session; logged-in users are sent to the menu. */
    guestOnly?: boolean;
    /** Only GERENTE and JEFE. */
    staffOnly?: boolean;
    title?: string;
  }
}

/**
 * Router de la aplicación: historial HTML5, scroll al inicio en cada navegación
 * y todas las vistas cargadas de forma diferida.
 */
const router = createRouter({
  history: createWebHistory(),
  scrollBehavior: () => ({ top: 0 }),
  routes: [
    // Raíz: redirige al menú principal.
    { path: '/', redirect: '/menu' },
    // Login de clientes; solo accesible sin sesión.
    { 
      path: '/login', 
      name: 'login', 
      component: () => import('@/views/LoginView.vue'), 
      meta: { guestOnly: true, title: 'Ingresar' } 
    },
    // Acceso gerencial; solo accesible sin sesión.
    { 
      path: '/admin-login', 
      name: 'admin-login', 
      component: () => import('@/views/AdminLoginView.vue'), 
      meta: { guestOnly: true, title: 'Acceso Gerencial' } 
    },
    // Registro de perfil nuevo; solo accesible sin sesión.
    { 
      path: '/crear-perfil', 
      name: 'crear-perfil', 
      component: () => import('@/views/CreateProfileView.vue'), 
      meta: { guestOnly: true, title: 'Crear perfil' } 
    },
    { 
      // Alta de gerente; requiere sesión (el backend valida el rol).
      path: '/registro-gerente',
      name: 'registro-gerente',
      component: () => import('@/views/RegistrarGerenteView.vue'), 
      meta: { requiresAuth: true, title: 'Registrar gerente' } 
    },
    // Menú principal tras iniciar sesión.
    { 
      path: '/menu', 
      name: 'menu', 
      component: () => import('@/views/MainMenuView.vue'), 
      meta: { title: 'Menú principal' } 
    },
    // Perfil del usuario en sesión.
    { 
      path: '/perfil', 
      name: 'mi-perfil', 
      component: () => import('@/views/MyProfileView.vue'), 
      meta: { title: 'Mi perfil' } 
    },
    // Directorio de perfiles; solo GERENTE y JEFE.
    {
      path: '/perfiles',
      name: 'perfiles',
      component: () => import('@/views/ProfileDirectoryView.vue'),
      meta: { staffOnly: true, title: 'Gestión de perfiles' }
    },
    { 
      // Cartelera de películas.
      path: '/peliculas', 
      name: 'peliculas', 
      component: () => import('@/views/MovieCatalogView.vue'), 
      meta: { title: 'Películas' } 
    },
    {
      // Alta de película; solo GERENTE y JEFE.
      path: '/peliculas/nueva',
      name: 'pelicula-nueva',
      component: () => import('@/views/MovieFormView.vue'),
      meta: { staffOnly: true, title: 'Añadir película' }
    },
    {
      // Detalle de película; el id numérico se pasa como prop.
      path: '/peliculas/:id(\\d+)',
      name: 'pelicula-detalle',
      component: () => import('@/views/MovieDetailView.vue'),
      props: (route) => ({ id: Number(route.params.id) }),
      meta: { title: 'Detalle de película' }
    },
    {
      // Edición de película; solo GERENTE y JEFE.
      path: '/peliculas/:id(\\d+)/editar',
      name: 'pelicula-editar',
      component: () => import('@/views/MovieFormView.vue'),
      props: (route) => ({ id: Number(route.params.id) }),
      meta: { staffOnly: true, title: 'Editar película' }
    },
    {
      // Mapa de asientos de la función elegida.
      path: '/peliculas/:id(\\d+)/asientos',
      name: 'seleccion-asientos',
      component: () => import('@/views/SeatSelectionView.vue'),
      props: (route) => ({ id: Number(route.params.id) }),
      meta: { title: 'Selección de asientos' }
    },
    {
      // Pago simulado de la reserva en curso.
      path: '/peliculas/:id(\\d+)/pago',
      name: 'pago',
      component: () => import('@/views/PaymentView.vue'),
      props: (route) => ({ id: Number(route.params.id) }),
      meta: { title: 'Pago simulado' }
    },
    {
      // Listado de reservas del usuario en sesión.
      path: '/reservas',
      name: 'reservas',
      component: () => import('@/views/ReservationListView.vue'),
      meta: { title: 'Reservas' }
    },
    {
      // Comprobante de una reserva concreta.
      path: '/reservas/:id(\\d+)',
      name: 'reserva-detalle',
      component: () => import('@/views/ReservationDetailView.vue'),
      props: (route) => ({ id: Number(route.params.id) }),
      meta: { title: 'Comprobante de reserva' }
    },
    // Cualquier ruta desconocida vuelve al menú.
    { path: '/:pathMatch(.*)*', redirect: '/menu' }
  ]
});

/**
 * Guard global de navegación: exige sesión salvo en rutas guestOnly, expulsa a
 * los usuarios con sesión de las rutas guestOnly y limita staffOnly a GERENTE y JEFE.
 */
router.beforeEach((to) => {
  const { isLoggedIn, isStaff } = useSession();
  if (!isLoggedIn.value && !to.meta.guestOnly) return { name: 'login' };
  if (isLoggedIn.value && to.meta.guestOnly) return { name: 'menu' };
  if (to.meta.staffOnly && !isStaff.value) return { name: 'menu' };
  return true;
});

/** Tras cada navegación actualiza el título del documento con el de la ruta. */
router.afterEach((to) => {
  document.title = to.meta.title ? `${to.meta.title} · Venly` : 'Venly';
});

export default router;