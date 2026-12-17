# specs/plan.md — Plan técnico RE\MIN (Etapa 1)

## 1. Arquitectura
```mermaid
flowchart LR
  U[Navegador] --> W["Railway Website (frontend/dist)"]
  U -->|"HTTPS + Bearer JWT"| B["backend Spring Boot 4 (Docker)"]
  B -->|"red privada"| M[(MySQL)]
  B -->|"S3 API"| S[(Railway Bucket privado)]
```
Local: Vite `:5173` → backend `:8080` (H2 archivo `./data/remin`, uploads `./uploads`).

## 2. Estructura de carpetas
```
backend/
  mvnw, mvnw.cmd, .mvn/, pom.xml, Dockerfile, .dockerignore
  src/main/java/com/remin/
    ReminApplication.java
    common/config/     CorsConfig, ClockConfig, AppProperties (@ConfigurationProperties "app")
    common/security/   SecurityConfig, JwtService, JwtAuthFilter, UsuarioAutenticado, RestAuthEntryPoint, RestAccessDenied
    common/error/      ErrorResponse, ApiException(+NotFound, Conflict, BusinessRule), GlobalExceptionHandler
    common/web/        PaginaDto, HealthController
    common/seed/       DataSeeder, SvgPlaceholderFactory
    common/mail/       MailSimulado
    auth/              AuthController, AuthService, PerfilController, dto/
    empleado/          Empleado, ModificacionEmpleado, enums, repos, EmpleadoService, EmpleadoController, EmpleadoSpecs, dto/
    propiedad/         Propiedad, Imagen, ModificacionPropiedad, enums, repos, PropiedadService, CatalogoService,
                       PropiedadController, PropiedadSpecs, DiffBuilder, dto/
    storage/           StorageService, RecursoArchivo, LocalStorageService, S3StorageService, S3Config,
                       ArchivoValidator, ArchivoController
  src/main/resources/  application.properties, application-dev.properties, application-mysql.properties
  src/test/java/com/remin/...
frontend/
  package.json, vite.config.ts, tsconfig*.json, index.html, .env.example, public/_redirects
  src/main.tsx, App.tsx, index.css
  src/api/      client.ts (fetch + ApiError), auth.ts, empleados.ts, propiedades.ts, types.ts
  src/auth/     AuthContext.tsx, RequireAuth.tsx, RequireRole.tsx
  src/lib/      archivoUrl.ts, format.ts, validators.ts
  src/components/ Layout, Navbar, FieldError, AlertError, AlertInfo, ConfirmModal, Pagination,
                  PropiedadCard, PhotoGrid, PhotoUploader, EmpleadoForm, PropiedadForm, Spinner
  src/pages/    Login, OlvideClave, Catalogo, PropiedadNueva, PropiedadDetalle, PropiedadEditar,
                PropiedadHistorial, MiPerfil, CambiarClave, EmpleadosLista, EmpleadoNuevo,
                EmpleadoDetalle, EmpleadoEditar, EmpleadoEstado, NoAutorizado, NotFound
```

## 3. Modelo JPA (MySQL/H2 portable)
| Entidad / tabla | Claves y relaciones | Notas |
|---|---|---|
| `Empleado` / `empleado` | `id` IDENTITY | unique(documento), unique(email), unique(username); enums STRING; `fecha_ingreso` LocalDate |
| `ModificacionEmpleado` / `modificacion_empleado` | `@ManyToOne(LAZY) gerente → id_gerente`, `trabajador → id_trabajador_modificado` | `fecha` LocalDate, `hora` LocalTime, `descripcion_cambio` 1000 |
| `Propiedad` / `propiedad` | `@ManyToOne(LAZY) empleado → id_empleado`; `@OneToMany(mappedBy, cascade ALL, orphanRemoval) imagenes` | `precio` BigDecimal(15,2); `destacada` default false; índices (estado, fecha_publicacion), (destacada) |
| `Imagen` / `imagen` | `id_imagen` IDENTITY; `@ManyToOne propiedad → id_propiedad` | `ruta_imagen` 255, `es_principal` |
| `ModificacionPropiedad` / `modificacion_propiedad` | `id_modificacion` IDENTITY; FK empleado, propiedad | `detalle` 1000 |

Unicidad de username case-insensitive: se guarda normalizado en minúsculas; email también en minúsculas.
`ddl-auto`: `dev` = `update` (H2 archivo), test = `create-drop`, `mysql` = `update`.

## 4. Contrato REST
Error: `{"mensaje": string, "erroresPorCampo": {campo: string}}`. Página: `{contenido, pagina, tamanio, totalElementos, totalPaginas}`.

### Público
| Método | Ruta | Request | Respuesta |
|---|---|---|---|
| GET | `/api/health` | — | 200 `{"status":"ok"}` |
| POST | `/api/auth/login` | `{identificador, clave}` | 200 `{token, usuario: UsuarioDto}` / 400 / 401 |
| POST | `/api/auth/olvide-clave` | `{identificador}` | 200 `{mensaje}` |
| GET | `/api/archivos/{carpeta}/{nombre}` | — | 200 bytes + Content-Type + Cache-Control / 404 |

`carpeta ∈ {propiedades, perfiles}`; `nombre` ~ `^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}\.(jpg|jpeg|png|webp|svg)$` (svg solo generado por seed; nunca aceptado en uploads; servido con `Content-Security-Policy: default-src 'none'; style-src 'unsafe-inline'`).

### Autenticado (cualquier rol)
| Método | Ruta | Request | Respuesta |
|---|---|---|---|
| GET | `/api/perfil` | — | 200 `EmpleadoDetalleDto` |
| PUT | `/api/perfil` | multipart: `datos` (PerfilUpdateDto JSON), `foto?`, `eliminarFoto?` | 200 `{mensaje, empleado}` |
| PUT | `/api/perfil/clave` | `{claveActual, claveNueva, confirmacion}` | 200 `{mensaje}` / 400 |
| GET | `/api/propiedades` | query: `operacion, tipo, estado, moneda, cantHabitaciones, precioMin, precioMax, orden(RECIENTES\|PRECIO_DESC\|PRECIO_ASC), page, size=16` | 200 `Pagina<PropiedadCardDto>` |
| GET | `/api/propiedades/{id}` | — | 200 `PropiedadDetalleDto` / 404 |
| POST | `/api/propiedades` | multipart: `datos` (PropiedadCreateDto), `fotos[]`, `indicePrincipal` | 201 `{mensaje, propiedad}` |
| PUT | `/api/propiedades/{id}` | multipart: `datos` (PropiedadUpdateDto incl. `motivo`, `imagenesEliminar[]`, `imagenPrincipalId?`, `indicePrincipalNueva?`), `fotos[]` | 200 `{mensaje, propiedad}` |
| GET | `/api/propiedades/{id}/historial` | — | 200 `[HistorialDto{fecha, hora, username, nombreCompleto, detalle}]` |

### Solo GERENTE
| Método | Ruta | Request | Respuesta |
|---|---|---|---|
| GET | `/api/empleados` | `nombre, apellido, email, username, page, size=20` | 200 `Pagina<EmpleadoResumenDto>` |
| GET | `/api/empleados/{id}` | — | 200 `EmpleadoDetalleDto` |
| POST | `/api/empleados` | multipart: `datos` (EmpleadoCreateDto), `foto?` | 201 `{mensaje, empleado}` / 409 |
| PUT | `/api/empleados/{id}` | multipart: `datos` (EmpleadoUpdateDto), `foto?`, `eliminarFoto?` | 200 `{mensaje, empleado}` |
| PATCH | `/api/empleados/{id}/estado` | `{estado}` | 200 `{mensaje, empleado, correoSimulado?: email}` |
| GET | `/api/empleados/{id}/historial` | — | 200 lista (extra útil para detalle) |

### DTOs principales
- `UsuarioDto{id, nombre, apellido, username, email, rol, fotoPerfil}`
- `EmpleadoDetalleDto` = Usuario + `tipoDocumento, documento, telefono, estado, fechaIngreso, descripcionPersonal`
- `PropiedadCardDto{id, tipo, direccion, cantHabitaciones, cantCocheras, moneda, precio, operacion, estado, destacada, fotoPrincipal, fechaPublicacion}`
- `PropiedadDetalleDto` = Card + `descripcion, imagenes[{id, ruta, esPrincipal}], creador{id, nombreCompleto}`

### Manejo de errores (GlobalExceptionHandler)
| Excepción | HTTP |
|---|---|
| `MethodArgumentNotValidException`, `HandlerMethodValidationException`, `ConstraintViolation`, `BusinessRuleException`(con campos) | 400 |
| `BadCredentials`/`UsuarioInactivo` (+ `RestAuthEntryPoint`) | 401 |
| `AccessDenied` (+ `RestAccessDenied`) | 403 |
| `NotFoundException`, `NoResourceFoundException` | 404 |
| `ConflictException`, `DataIntegrityViolationException` | 409 |
| `MaxUploadSizeExceededException` | 413 |
| `ArchivoInvalidoException` | 415 |
| `Exception` | 500 (log ERROR) |
Los DTOs de entrada vía parte `datos` se validan manualmente con `Validator` para obtener `erroresPorCampo` idénticos.

## 5. Catálogo: algoritmo de destacadas (D1)
Con `orden=RECIENTES` (default):
1. `top = findDestacadas(filtros) order by fechaPublicacion desc, id desc limit 4` (Specification + `PageRequest.of(0,4)`).
2. `resto = find(filtros AND id NOT IN topIds) order by fechaPublicacion desc, id desc`.
3. Paginación lógica sobre lista virtual `top ++ resto`: offset = page*16. Página 0 → top + primeros (16−|top|) de resto; página p>0 → resto offset `p*16 − |top|`. `total = |top| + count(resto)`.
Con `PRECIO_*`: Specification + Sort por precio, id.
Estado default `IN (ACTIVA, ARCHIVADA)`.

## 6. StorageService
```java
public interface StorageService {
  String guardar(MultipartFile archivo, String carpeta);
  String guardarBytes(byte[] bytes, String carpeta, String extension, String contentType); // seed
  RecursoArchivo leer(String clave);   // record RecursoArchivo(InputStream stream, String contentType, long tamanio)
  void eliminar(String clave);
}
```
- `ArchivoValidator`: carpeta en allowlist; extensión ∈ {jpg,jpeg,png,webp}; MIME ∈ {image/jpeg,image/png,image/webp}; tamaño ≤ 5 MB; no vacío; verificación de magic bytes (JPEG FFD8, PNG 89504E47, WEBP RIFF..WEBP).
- `LocalStorageService` (`app.storage.type=local`): `root = Path.of(app.storage.local-dir).toAbsolutePath().normalize()`; `resolved.normalize().startsWith(root)` o excepción.
- `S3StorageService` (`app.storage.type=s3`): `S3Client.builder().region(Region.of(region)).endpointOverride(URI.create(endpoint)).credentialsProvider(StaticCredentialsProvider.create(AwsBasicCredentials.create(key, secret))).serviceConfiguration(S3Configuration.builder().pathStyleAccessEnabled(false).build())`. `putObject` con contentType; `getObject` → stream; `deleteObject`. Usar cliente HTTP `url-connection-client` (excluir netty/apache para menos RAM).
- Propiedades: `app.storage.s3.bucket=${BUCKET:}`, `access-key=${ACCESS_KEY_ID:}`, `secret-key=${SECRET_ACCESS_KEY:}`, `region=${REGION:auto}`, `endpoint=${ENDPOINT:}`.
- Borrado post-commit con `TransactionSynchronization.afterCommit`.

## 7. Autenticación
- `POST /login` → `AuthService` busca por username (lower) o email (lower); `BCryptPasswordEncoder.matches`; si INACTIVO → 401.
- JWT HS256 con `io.jsonwebtoken:jjwt-api/impl/jackson` 0.12.x (o Nimbus vía `spring-security-oauth2-jose`; **decisión: Nimbus** — `NimbusJwtEncoder/Decoder` con `SecretKeySpec`, evitando conflicto Jackson 2/3). Claims: `sub=id`, `rol`, `exp=8h`.
- `JwtAuthFilter` (OncePerRequestFilter): valida token, carga empleado por id, si INACTIVO → 401 `"El usuario se encuentra inactivo. Contacte al gerente"`; setea `UsuarioAutenticado` con authority `ROLE_<rol>`.
- `SecurityConfig`: stateless, csrf off, cors, rutas públicas, `/api/empleados/**` → `hasRole("GERENTE")`, resto `authenticated()`.
- Secreto: `app.jwt.secret=${APP_JWT_SECRET:}`; `dev` define fallback; validación al arrancar (`@PostConstruct`) longitud ≥ 32.

## 8. Configuración
`application.properties`: puerto, perfil, multipart (5MB/30MB), `app.cors.allowed-origins`, `spring.jpa.open-in-view=false`, `spring.jackson.time-zone`, `app.zona=America/Argentina/Buenos_Aires`, seed passwords.
`application-dev.properties`: H2 file `jdbc:h2:file:./data/remin;MODE=MySQL`, consola `/h2-console` (permitida solo en dev en SecurityConfig), `app.storage.type=local`, fallback JWT.
`application-mysql.properties`: URL/credenciales según prompt, hikari 5, `ddl-auto=update`, `app.storage.type=${APP_STORAGE_TYPE:s3}`.
Tests: `src/test/resources/application-test.properties` H2 memoria, storage local en dir temporal.

## 9. Frontend
- `vite.config.ts`: `plugins: [react(), tailwindcss()]`.
- `client.ts`: `apiFetch<T>(path, {method, json?, form?})` → agrega Bearer, parsea error a `ApiError{status, mensaje, erroresPorCampo}`; 401 en ruta protegida → `logout()`.
- Router: `/login`, `/olvide-clave`, protegidas bajo `<RequireAuth><Layout/>`: `/catalogo`, `/propiedades/nueva`, `/propiedades/:id`, `/propiedades/:id/editar`, `/propiedades/:id/historial`, `/perfil`, `/perfil/clave`, y bajo `<RequireRole rol="GERENTE">`: `/personal`, `/personal/nuevo`, `/personal/:id`, `/personal/:id/editar`, `/personal/:id/estado`.
- Estado de filtros del catálogo sincronizado con query string (`useSearchParams`).
- Diseño: fondo `slate-50`, navbar `slate-900`, acento `emerald-700`, tipografía Inter (Google Fonts), tarjetas con `rounded-2xl shadow-sm hover:shadow-md transition`, skeleton loaders.

## 10. Testing (backend)
| Test | Tipo |
|---|---|
| `LocalStorageServiceTest` | unit (TempDir): guardar/leer/eliminar, path traversal, extensión/MIME/tamaño |
| `ArchivoValidatorTest` | unit |
| `DiffBuilderTest` | unit |
| `CatalogoServiceTest` | `@DataJpaTest`-like/`@SpringBootTest`: top-4 destacadas, paginación sin duplicados, VENDIDA oculta |
| `AuthControllerTest` | `@SpringBootTest + @AutoConfigureMockMvc`: login ok, inactivo 401, token de inactivo 401 |
| `EmpleadoControllerTest` | alta, duplicado 409, EMPLEADO 403, modificación audita, estado audita + log mail |
| `PropiedadControllerTest` | alta multipart, validaciones 400, cambio estado sin motivo 400, con motivo crea historial |
| `GlobalExceptionHandlerTest` | formato JSON de error |
| `HealthControllerTest` | 200 |

## 11. Despliegue Railway
- **Backend Dockerfile:** stage 1 `eclipse-temurin:25-jdk` → `./mvnw -B -DskipTests package`; stage 2 `eclipse-temurin:25-jre` (alpine si disponible), usuario `app`, `ENTRYPOINT ["java","-XX:MaxRAMPercentage=75.0","-XX:+ExitOnOutOfMemoryError","-jar","/app/app.jar"]`. Railway: Root Directory `backend`.
- **Variables backend:** `SPRING_PROFILES_ACTIVE=mysql`, `APP_JWT_SECRET`, `APP_CORS_ALLOWED_ORIGINS=https://<website>.up.railway.app`, `MYSQLHOST/PORT/DATABASE/USER/PASSWORD` (referencias `${{MySQL.*}}`), `BUCKET/ACCESS_KEY_ID/SECRET_ACCESS_KEY/REGION/ENDPOINT` (referencias `${{Bucket.*}}`), opcional `SEED_*`. Healthcheck path `/api/health`.
- **Website:** Root `frontend`, build `npm run build`, output `dist`, var `VITE_API_BASE_URL=https://<backend>.up.railway.app` (build-time).
- **Riesgo:** Spring Boot 4.2.0 — si la versión exacta no está publicada en Maven Central al implementar, usar la última 4.x GA disponible y documentarlo.
