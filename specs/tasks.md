# specs/tasks.md — Plan de tareas RE\MIN (Etapa 1)

Convención: `- [ ]` pendiente / `- [x]` hecha. Cada tarea indica **Verif.** Comandos backend desde `backend/` (`.\mvnw.cmd` en Windows), frontend desde `frontend/`.

## A. Esqueleto
- [x] **T01** `.gitignore` raíz (`uploads/`, `data/`, `target/`, `node_modules/`, `dist/`, `.env*` excepto `.env.example`). **Verif.** `git check-ignore backend/uploads`.
- [x] **T02** Generar backend (Spring Initializr/start.spring.io, Boot 4.2.0 o última 4.x GA, Java 25, Maven Wrapper) con starters webmvc, data-jpa, validation, security, h2, h2console, mysql; tests webmvc-test, data-jpa-test, security-test. **Verif.** `.\mvnw.cmd -v`.
- [x] **T03** `application*.properties` (dev/mysql/test) + `HealthController`. **Verif.** `.\mvnw.cmd test` y `GET /api/health` → 200.
- [x] **T04** Crear frontend `npm create vite@latest` (react-ts), instalar `react-router-dom`, `tailwindcss @tailwindcss/vite`; `index.css` con `@import "tailwindcss";`; `.env.example`; `public/_redirects`. **Verif.** `npm run build`.
- [x] **T05** ⛳ Checkpoint: `.\mvnw.cmd test` + arranque backend dev + `npm run build`.

## B. Núcleo común backend
- [x] **T06** `ErrorResponse`, excepciones, `GlobalExceptionHandler`. **Verif.** `GlobalExceptionHandlerTest`.
- [x] **T07** `AppProperties`, `ClockConfig`, `CorsConfig` (CSV). **Verif.** compila + test CORS preflight.
- [x] **T08** `MailSimulado` (log estructurado). **Verif.** unit test con captura de log.

## C. Storage
- [x] **T09** `StorageService`, `RecursoArchivo`, `ArchivoValidator` (+ magic bytes). **Verif.** `ArchivoValidatorTest`.
- [x] **T10** `LocalStorageService` con anti path traversal. **Verif.** `LocalStorageServiceTest`.
- [x] **T11** `S3Config` + `S3StorageService` (condicional `s3`, url-connection-client). **Verif.** compila; test de contexto con `type=s3` y `@MockitoBean S3Client`.
- [x] **T12** `ArchivoController` (allowlist, regex, cache headers). **Verif.** MockMvc 200/404/400.

## D. Empleados y seguridad
- [x] **T13** Entidades `Empleado`, `ModificacionEmpleado`, enums, repositorios. **Verif.** `@DataJpaTest` unicidad.
- [x] **T14** `JwtService` (Nimbus HS256), `JwtAuthFilter`, entry points, `SecurityConfig`. **Verif.** test 401 sin token, 403 EMPLEADO en `/api/empleados`.
- [x] **T15** `AuthService`/`AuthController` login + olvide-clave. **Verif.** `AuthControllerTest` (ok, mala clave, inactivo, token de usuario desactivado → 401).
- [x] **T16** `DataSeeder` empleados (idempotente, env passwords). **Verif.** test: 2 corridas → 2 empleados.
- [x] **T17** `EmpleadoService` alta/consulta (Specs, orden ACTIVO primero, size 20)/detalle. **Verif.** `EmpleadoControllerTest` alta, 409 por campo, filtros.
- [x] **T18** Modificar empleado + `DiffBuilder` + auditoría. **Verif.** test: registro en `modificacion_empleado` con antes→después; sin cambios 400.
- [x] **T19** Cambio de estado + auditoría + mail simulado + reglas autoprotección. **Verif.** test.
- [x] **T20** Perfil propio + cambio de clave. **Verif.** `PerfilControllerTest`.

## E. Propiedades
- [x] **T21** Entidades `Propiedad`, `Imagen`, `ModificacionPropiedad`, repos. **Verif.** `@DataJpaTest`.
- [x] **T22** Alta multipart con fotos e índice principal. **Verif.** test 201 + archivos en TempDir + validaciones 400/415.
- [x] **T23** `CatalogoService` (filtros, defaults D2/D6, top-4 D1, orden precio). **Verif.** `CatalogoServiceTest` (6 destacadas → 4 primero; sin duplicados en páginas; VENDIDA oculta).
- [x] **T24** Detalle + historial. **Verif.** test 404 y orden desc.
- [x] **T25** Modificación (datos, fotos add/remove/principal, estado+motivo, auditoría única, borrado post-commit). **Verif.** `PropiedadControllerTest` casos sin motivo 400, con motivo 200 + historial.
- [x] **T26** Seed de 10 propiedades + SVG placeholders. **Verif.** arranque dev, `GET /api/propiedades` devuelve 9 (VENDIDA oculta) con ≤4 destacadas al inicio.

## F. Frontend
- [x] **T27** Base: tipos, `client.ts`/`ApiError`, `archivoUrl`, `format`, `validators`. **Verif.** `npm run build`.
- [x] **T28** `AuthContext`, guardas, router, `Layout`/`Navbar` responsive, `/` redirect. **Verif.** build.
- [x] **T29** Componentes UI (FieldError, AlertError/Info, ConfirmModal, Pagination, Spinner). **Verif.** build.
- [x] **T30** Login + Olvidé clave. **Verif.** manual login gerente.
- [x] **T31** Catálogo (grilla 16, filtros superior/lateral, aviso moneda, query string). **Verif.** manual.
- [x] **T32** PropiedadForm + Nueva (uploader con preview y principal). **Verif.** manual alta con foto.
- [x] **T33** Detalle (galería) + Historial. **Verif.** manual.
- [x] **T34** Editar (PhotoGrid 4 por fila, motivo condicional, confirmación reactivar VENDIDA). **Verif.** manual.
- [x] **T35** Mi Perfil + Cambiar clave. **Verif.** manual.
- [x] **T36** Personal: lista con filtros/paginación, nuevo (confirmación), detalle, editar, estado (switch + confirmación + aviso mail). **Verif.** manual + 403 con empleado.

## G. Despliegue y cierre
- [x] **T37** `backend/Dockerfile` + `.dockerignore`. **Verif.** `docker build -t remin-backend ./backend`.
- [x] **T38** `README.md` (local, credenciales semilla, Railway 4 servicios, variables, nota Flyway). **Verif.** revisión.
- [x] **T39** Verificación final: `.\mvnw.cmd test`, `npm run build`, docker build, flujo E2E de spec §6 con ambos servidores (HTTP/browser). **Verif.** reporte de convergencia vs spec.
