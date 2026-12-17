# AGENTS.md — Constitución del repositorio RE\MIN (Etapa 1)

> Invariantes permanentes. Todo agente/humano que modifique este repo DEBE respetarlas.
> Fuente de verdad funcional: `specs/spec.md`. Técnica: `specs/plan.md`. Tareas: `specs/tasks.md`.
> Ante conflicto con `docs_referencia/`, manda `specs/spec.md` (Etapa 1).

## 1. Método de trabajo (SDD)
- No escribir código sin que exista el requerimiento en `specs/spec.md` y la tarea en `specs/tasks.md`.
- Cambios de alcance: primero actualizar spec → plan → tasks, luego código.
- Marcar tareas completadas en `specs/tasks.md` (`- [x]`) en el mismo cambio que las implementa.
- Cada tarea termina con su comando de verificación en verde.

## 2. Estructura del monorepo
```
/AGENTS.md  /README.md  /.gitignore  /specs/  /docs_referencia/ (solo lectura)
/backend/   Spring Boot 4 (Maven Wrapper)
/frontend/  React 19 + Vite 8 + TS + Tailwind v4
```
Monolito: sin microservicios, sin colas, sin módulos extra.

## 3. Stack exacto (no cambiar sin actualizar specs)
| Capa | Tecnología |
|---|---|
| JDK | Java 25 LTS (Temurin 25 en Docker) |
| Backend | Spring Boot 4.2.0, Maven Wrapper `mvnw` (no hay `mvn` global) |
| Persistencia | Spring Data JPA / Hibernate; H2 (perfil `dev`), MySQL 8.4+ (perfil `mysql`) |
| Seguridad | Spring Security + JWT HS256 (`APP_JWT_SECRET`), BCrypt |
| Storage | `StorageService` → `LocalStorageService` / `S3StorageService` (AWS SDK v2 `software.amazon.awssdk:s3`) |
| Frontend | React 19, Vite 8, TypeScript estricto, `react-router-dom`, Node 22 |
| Estilos | Tailwind CSS v4 vía `@tailwindcss/vite`; `@import "tailwindcss";` en `src/index.css`; SIN `tailwind.config.js` ni `postcss.config.*` |

## 4. Reglas Spring Boot 4 (NO usar convenciones de Boot 3)
- Starters modulares: `spring-boot-starter-webmvc`, `-data-jpa`, `-validation`, `-security`.
- Tests: `spring-boot-starter-webmvc-test`, `spring-boot-starter-data-jpa-test`, `spring-security-test` (scope test).
- Usar `@MockitoBean` / `@MockitoSpyBean`. PROHIBIDO `@MockBean` / `@SpyBean`.
- Verificar paquetes Boot 4 de `@DataJpaTest` y `@AutoConfigureMockMvc` (módulos `org.springframework.boot.data.jpa.test.autoconfigure` / `org.springframework.boot.webmvc.test.autoconfigure`) antes de importarlos; compilar para confirmar.
- Jackson 3: si se importa directamente, usar `tools.jackson.*` (anotaciones siguen en `com.fasterxml.jackson.annotation`).
- Consola H2 solo en `dev` y con su starter Boot 4 explícito (`spring-boot-h2console`).
- Prohibido SQL nativo; solo JPQL/Criteria/Specifications portables H2↔MySQL.
- Enums siempre `@Enumerated(EnumType.STRING)`.
- `spring.jpa.open-in-view=false`.

## 5. Convenciones backend
- Paquete raíz `com.remin`. Por feature: `auth`, `empleado`, `propiedad`, `storage`, `common` (config, error, security, seed).
- Capas: `Controller` (solo HTTP + `@Valid`) → `Service` (`@Transactional`, reglas) → `Repository`.
- Controllers NUNCA exponen entidades: siempre DTOs (`record`).
- Nombres de dominio en español (`Empleado`, `Propiedad`, `guardar`, `eliminar`).
- Auditoría: toda modificación de empleado → `modificacion_empleado`; toda modificación de propiedad → `modificacion_propiedad`, en la misma transacción.
- Fechas/horas en zona `America/Argentina/Buenos_Aires` (inyectar `Clock` para testear).
- Correo: NO SMTP. Simular con log estructurado `[MAIL-SIMULADO] to=... asunto=... ` nivel INFO.

## 6. Convenciones API REST
- Prefijo `/api`. JSON camelCase. Paginación: `page` (0-based), `size`; respuesta `{contenido, pagina, tamanio, totalElementos, totalPaginas}`.
- Públicos únicamente: `POST /api/auth/login`, `GET /api/health`, `GET /api/archivos/**`.
- `/api/empleados/**` → solo `GERENTE` (EMPLEADO recibe 403).
- Códigos: 200, 201 (alta), 204 (sin cuerpo), 400 (validación), 401 (no autenticado/credenciales/inactivo), 403, 404, 409 (duplicado), 413 (archivo grande), 415 (tipo inválido), 500.
- **Formato de error único** (siempre, vía `@RestControllerAdvice` + entry points de seguridad):
  ```json
  {"mensaje": "texto legible en español", "erroresPorCampo": {"campo": "error"}}
  ```
  `erroresPorCampo` es `{}` si no aplica. Nunca exponer stacktraces.

## 7. Almacenamiento (`StorageService`)
- Firma: `String guardar(MultipartFile, String carpeta)`, `RecursoArchivo leer(String clave)`, `void eliminar(String clave)`.
- Carpetas permitidas: `propiedades`, `perfiles`. Extensiones: jpg, jpeg, png, webp (MIME y extensión). Máx 5 MB.
- Clave = `<carpeta>/<uuid>.<ext>`. En BD se guarda SOLO la clave (nunca BLOB ni URL absoluta).
- Selección por `app.storage.type` (`local` | `s3`) con `@ConditionalOnProperty`.
- Local: raíz `./uploads`, normalizar y verificar que el path resultante quede dentro de la raíz.
- S3 (Railway Bucket): env `BUCKET`, `ACCESS_KEY_ID`, `SECRET_ACCESS_KEY`, `REGION` (default `auto`), `ENDPOINT`; virtual-hosted-style (`pathStyleAccessEnabled(false)`).
- Imágenes se sirven solo por proxy `GET /api/archivos/{carpeta}/{nombre}` (allowlist + regex UUID), `Cache-Control: public, max-age=86400`.
- Frontend arma URLs con helper `archivoUrl(clave)` usando `import.meta.env.VITE_API_BASE_URL`.

## 8. Seguridad
- Stateless, CSRF deshabilitado (API con Bearer), CORS desde `app.cors.allowed-origins` (CSV, sin barra final).
- JWT: `APP_JWT_SECRET` (≥32 bytes). Fallback solo en `dev`; en `mysql` falla al arrancar si falta.
- Cada request autenticado recarga el empleado: si `INACTIVO` → 401.
- Claves con BCrypt; nunca se devuelven en DTOs ni se loguean.
- Secretos solo por variables de entorno; nunca commitear `.env`.

## 9. Frontend
- `src/api/` (cliente fetch tipado + manejo de error con `ApiError`), `src/auth/` (contexto, guardas por rol), `src/pages/`, `src/components/`, `src/lib/`.
- Token JWT en `localStorage`; 401 → logout y redirección a `/login`.
- Rutas: `/` → `/login` o `/catalogo` según sesión. Sin páginas públicas salvo `/login`.
- **RNF #6:** todo error (cliente o servidor) en rojo: debajo del campo (`text-red-600`) y alerta global (`bg-red-50 border-red-300 text-red-700`). Validación cliente espejo de la del servidor.
- **RNF #9:** responsive mobile-first (sm/md/lg). Paleta sobria: slate/neutros + acento (ej. `emerald-700`/dorado suave).
- Mensajes de éxito exactos según `specs/spec.md`.
- Sin URLs `localhost` hardcodeadas fuera de `.env.example`.

## 10. Despliegue (Railway)
- 4 servicios: Website (`frontend/`, estático), backend (`backend/Dockerfile`), MySQL, Bucket.
- Backend escucha `${SERVER_PORT:${PORT:8080}}`; JVM `-XX:MaxRAMPercentage=75.0 -XX:+ExitOnOutOfMemoryError`.
- Hikari `maximum-pool-size=5`. `ddl-auto=update` (documentar migración futura a Flyway).
- `frontend/public/_redirects`: `/* /index.html 200`.

## 11. Restricciones de alcance (negativas, estrictas)
- NO: Cliente, Visita, Factura, RenglonFactura, Documento/PDF.
- NO: catálogo público, SMTP, proveedores externos, microservicios, colas.
- NO: columna `id_gerente` en `empleado`.

## 12. Definición de "terminado"
- `./mvnw test` verde, `npm run build` sin errores TS, `docker build -t remin-backend ./backend` OK.
- README actualizado con variables de Railway y credenciales semilla.
