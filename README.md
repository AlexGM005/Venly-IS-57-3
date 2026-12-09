# Venly IS-57-3 · Release 1

Proyecto académico **Venly v2.0**: aplicación de cine con frontend (Vue 3) y backend (Spring Boot) separados, y persistencia en un archivo JSON local.

## 1) Estilo Arquitectónico

Venly utiliza una arquitectura **Cliente–Servidor desacoplada en capas**:

```text
Frontend (Vue 3 SPA :5173) ── HTTP/JSON (venlyService.ts) ──▶ Backend REST (Spring Boot :8080) ──▶ data/Base.json
```

- El **Frontend** nunca accede directamente a los datos; toda comunicación pasa por un puente HTTP único (`venlyService.ts`) mediante proxy `/api` → `http://localhost:8080`, enviando la cabecera `X-Perfil-Id` en rutas protegidas.
- El **Backend** organiza las responsabilidades en capas independientes con inyección de dependencias, contratos por interfaz y manejo centralizado de errores.
- La **Persistencia** opera sobre un único almacén local (`data/Base.json`) protegido contra condiciones de carrera.

## 2) Stack Tecnológico

- **Frontend:** Vue 3 (`<script setup>`), Vite, TypeScript, Vue Router, Tailwind CSS y `qrcode`.
- **Backend:** Java 21, Spring Boot 4.1.2 (Web MVC REST), Bean Validation y `spring-security-crypto` (BCrypt).
- **Persistencia:** `data/Base.json` serializado con Jackson (colecciones `Perfiles`, `Peliculas`, `Salas` y `Reservas`).

## 3) Estructura y Capas

```text
Venly-IS-57-3/
├── backend/springboot backend/
│   ├── data/Base.json
│   └── src/main/java/com/venly/backend/
│       ├── config/        AppConfig (CORS, BCrypt, Jackson) · SecurityProperties · OrganizationKeyProvider
│       ├── controller/    AuthController · ProfileController · MovieController · SeatController · ReservationController
│       ├── service/       Interfaces de negocio + impl/ (*ServiceImpl, RequesterResolver, ProfileMapper)
│       ├── repository/    JsonDataStore (ReentrantLock + ATOMIC_MOVE) · *Repository / Json*Repository
│       ├── model/         Profile · Role · Movie · Room · Reservation
│       ├── dto/           Requests, Responses, ApiErrorResponse · ValidationPatterns
│       └── exception/     BusinessException · GlobalExceptionHandler
└── frontend/src/
    ├── services/          venlyService.ts (cliente HTTP único)
    ├── composables/       useSession.ts (sesión en localStorage) · useBooking.ts (flujo de reserva)
    ├── router/            index.ts (rutas y guardias por sesión y rol)
    ├── types/             profile.ts · movie.ts · reservation.ts
    ├── utils/             validators.ts
    ├── components/        Componentes reutilizables y modales de confirmación
    └── views/             Vistas de autenticación, menú, perfiles, cartelera, asientos y reservas
```

### Responsabilidad de cada capa

1. **Presentación y Cliente (`frontend/`):** Vistas Vue, estado local reactivo (`useSession`, `useBooking`) y puente REST único (`venlyService.ts`).
2. **Entrada REST y Errores (`controller/`, `exception/`):** Exponen los endpoints HTTP, validan contratos con `@Valid` y delegan en los servicios. `GlobalExceptionHandler` (`@RestControllerAdvice`) captura excepciones y devuelve un `ApiErrorResponse` JSON uniforme.
3. **Lógica de Negocio y Seguridad (`service/`, `config/`):** Implementan reglas de dominio, cifrado con BCrypt (`OrganizationKeyProvider`, `AppConfig`), control de sesión/roles (`RequesterResolver`) y mapeo seguro (`ProfileMapper`).
4. **Acceso a Datos (`repository/`):** DAOs desacoplados por interfaz (`*Repository` → `Json*Repository`) encargados de consultas y validaciones atómicas de unicidad y disponibilidad de asientos.
5. **Persistencia (`JsonDataStore`, `data/Base.json`):** Serializa accesos concurrentes mediante `ReentrantLock` y garantiza integridad con escritura atómica (`Base.json.tmp` → `ATOMIC_MOVE`).


## 4) Arranque Rápido

```bash
# Backend (puerto 8080)
cd "backend/springboot backend"
./mvnw spring-boot:run

# Frontend (puerto 5173)
cd frontend
npm install
npm run dev
```
