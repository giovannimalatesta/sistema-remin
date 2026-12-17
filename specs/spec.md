# specs/spec.md — Especificación funcional RE\MIN (Etapa 1 / MVP)

Inmobiliaria RE\MIN, una sucursal (Santa Fe Capital). Usuarios internos únicamente.
Roles: `GERENTE` (todo) y `EMPLEADO` (catálogo, perfil propio).

---

## 1. Autenticación y perfil (RF30–RF33, RF36, RF37, RF39, RF40)

### AUTH-1 Login
- Entrada: `identificador` (username **o** email, sin distinguir mayúsculas en email) + `clave`.
- Éxito: token JWT + datos del usuario (id, nombre, apellido, username, rol, fotoPerfil). Redirige a `/catalogo`.
- Errores:
  - Campos vacíos → `"Debe ingresar usuario y contraseña"` (400).
  - Credenciales incorrectas → `"Usuario o contraseña incorrectos"` (401).
  - Usuario `INACTIVO` → `"El usuario se encuentra inactivo. Contacte al gerente"` (401).
- **CA:** login con username y con email funciona; inactivo no obtiene token.

### AUTH-2 Logout
- Elimina token en cliente y redirige a `/login`. (JWT stateless; expira en 8 h.)

### AUTH-3 Acceso y navegación
- `/` → `/login` sin sesión; `/catalogo` con sesión.
- Toda ruta interna sin sesión → `/login`.
- Si un usuario pasa a `INACTIVO` con token vigente, su siguiente request devuelve 401 y el front cierra sesión.
- `EMPLEADO` no ve el menú "Personal"; acceso directo a `/personal/*` muestra "No tiene permisos para acceder a esta sección"; API → 403 `"No tiene permisos para realizar esta acción"`.

### AUTH-4 Mi Perfil (RF36, RF37)
- Editable: nombre, apellido, teléfono, email, descripcionPersonal, fotoPerfil.
- No editable por uno mismo: username, documento, tipoDocumento, rol, estado, fechaIngreso.
- Mismas validaciones que GER1. Email único excluyéndose. Éxito: `"Sus datos han sido actualizados correctamente"`.
- No genera registro en `modificacion_empleado` (esa tabla audita acciones del gerente).

### AUTH-5 Cambio de contraseña (RF39)
- Campos: claveActual, claveNueva, confirmacion.
- claveActual incorrecta → `"La contraseña actual es incorrecta"` (campo `claveActual`).
- claveNueva 8–16 chars; confirmación igual → `"Las contraseñas no coinciden"`.
- claveNueva igual a la actual → `"La nueva contraseña debe ser distinta a la actual"`.
- Éxito: `"Contraseña actualizada correctamente"`.

### AUTH-6 Olvidé mi contraseña (RF40, simulado)
- En login, link "¿Olvidó su contraseña?" → ingresa email/username.
- Siempre responde `"Si el usuario existe, se envió un correo con instrucciones para restablecer la contraseña"` (no revela existencia).
- Si existe y está ACTIVO: log `[MAIL-SIMULADO]` con destinatario y asunto. Sin token real de reseteo (fuera de alcance).

### AUTH-7 Datos semilla (idempotente: solo si `empleado` está vacía)
| username | rol | clave default | env override |
|---|---|---|---|
| `gerente` | GERENTE | `Gerente123` | `SEED_GERENTE_PASSWORD` |
| `empleado` | EMPLEADO | `Empleado123` | `SEED_EMPLEADO_PASSWORD` |
- 10 propiedades de Santa Fe Capital (barrios: Candioti, Centro, Guadalupe, Barrio Sur, 7 Jefes, etc.), mezclando tipo/operación/moneda/estado; 6 `destacada=true` (incluyendo 1 ARCHIVADA para probar regla); 1 VENDIDA; ≥1 ARCHIVADA.
- Imágenes semilla: SVG placeholders generados y subidos por `StorageService` a `propiedades/` (funciona igual local y S3). Si falla la subida, la propiedad queda sin foto y el front muestra fallback.

---

## 2. Gestión de personal — solo GERENTE (GER1–GER5, RF01, RF02, RF04–RF06, RF35)

### Validaciones comunes de empleado
| Campo | Regla | Mensaje |
|---|---|---|
| nombre, apellido | obligatorio, letras (incl. acentos, ñ, espacios), máx 50 | `"El nombre es obligatorio"` / `"El nombre solo puede contener letras"` / `"Máximo 50 caracteres"` (análogo apellido) |
| tipoDocumento | DNI, LC, PASAPORTE | `"Tipo de documento inválido"` |
| documento | obligatorio, alfanumérico, máx 30, único | `"El documento es obligatorio"` / `"El documento solo puede contener letras y números"` / `"Ya existe un empleado con ese documento"` (409) |
| email | obligatorio, formato, máx 120, único | `"El email es obligatorio"` / `"Formato de email inválido"` / `"Ya existe un empleado con ese email"` (409) |
| username | obligatorio, solo letras a-zA-Z, máx 15, único (case-insensitive) | `"El usuario es obligatorio"` / `"El usuario solo puede contener letras"` / `"Máximo 15 caracteres"` / `"El nombre de usuario ya está en uso"` (409) |
| clave | obligatorio en alta, 8–16 chars | `"La contraseña debe tener entre 8 y 16 caracteres"` |
| telefono | opcional, dígitos, espacios, `+`, `-`, máx 30 | `"Teléfono inválido"` |
| descripcionPersonal | opcional, máx 500 | `"Máximo 500 caracteres"` |
| fotoPerfil | opcional, jpg/jpeg/png/webp ≤5 MB | `"Formato de imagen no permitido"` / `"La imagen supera los 5 MB"` |
| rol | GERENTE o EMPLEADO (default EMPLEADO) | `"Rol inválido"` |

### GER1 Alta
- Formulario → modal de confirmación `"¿Confirma el alta del empleado?"` → POST.
- `estado=ACTIVO`, `fechaIngreso=hoy`. Éxito: `"Empleado registrado correctamente"`.
- **CA:** duplicado de documento/email/username devuelve 409 con error en el campo correspondiente (rojo).

### GER2 Consulta
- Filtros opcionales (contiene, case-insensitive): nombre, apellido, email, username; combinables con AND.
- Orden: ACTIVO primero, luego INACTIVO; dentro, apellido, nombre ASC.
- Página de 20; paginador visible solo si totalElementos > 20.
- Sin resultados: `"No se encontraron empleados"`.
- Acciones por fila: Ver detalle, Modificar, Modificar estado.

### GER3 Detalle
- Muestra todos los campos (excepto clave): incl. fechaIngreso, descripcionPersonal, fotoPerfil (o avatar con iniciales), estado, rol.

### GER4 Modificar
- Mismo formulario precargado (sin clave; username editable con validación).
- Unicidad excluye el propio id.
- Sin cambios reales → `"No se detectaron cambios"` (400) y no audita.
- Registra en `modificacion_empleado`: id_gerente (logueado), id_trabajador_modificado, fecha, hora, `descripcion_cambio` = `"campo: 'antes' → 'después'; ..."` (foto: `"fotoPerfil: actualizada"`).
- Éxito: `"Los datos del empleado han sido actualizados correctamente"`.
- El gerente **no** puede cambiar su propio rol a EMPLEADO (`"No puede quitarse a sí mismo el rol de gerente"`).

### GER5 Modificar estado
- Vista de solo lectura del empleado + switch ACTIVO/INACTIVO.
- Confirmación: `"¿Desea cambiar el estado del empleado?"`.
- A INACTIVO: bloquea login y requests. Un gerente no puede desactivarse a sí mismo (`"No puede desactivar su propio usuario"`).
- A ACTIVO: conserva username y clave; log `[MAIL-SIMULADO] to=<email> asunto="Restablecimiento de contraseña RE\MIN"`; UI muestra aviso azul/informativo `"Se simuló el envío de un correo de restablecimiento de contraseña a <email>"`.
- Audita: `"estado: 'ACTIVO' → 'INACTIVO'"`. Éxito: `"El estado del empleado ha sido actualizado"`.

---

## 3. Propiedades — GERENTE y EMPLEADO (EMP1–EMP5, RF03, RF07, RF08, RF13, RF34, RF42–RF44, RF50)

### Validaciones de propiedad
| Campo | Regla | Mensaje |
|---|---|---|
| tipo | CASA / DEPARTAMENTO | `"Debe seleccionar el tipo"` |
| direccion | obligatorio, máx 50, letras, números, espacios, `. , º ° - /` | `"La dirección es obligatoria"` / `"Máximo 50 caracteres"` / `"La dirección contiene caracteres inválidos"` |
| cantHabitaciones | entero 1..5 | `"Debe ser un número entre 1 y 5"` |
| cantCocheras | entero 0..5 | `"Debe ser un número entre 0 y 5"` |
| descripcion | obligatorio, máx 500 | `"La descripción es obligatoria"` / `"Máximo 500 caracteres"` |
| moneda | ARS / USD | `"Debe seleccionar la moneda"` |
| precio | > 0, máx 2 decimales, ≤ 999.999.999.999 | `"El precio debe ser mayor a 0"` |
| operacion | VENTA / ALQUILER | `"Debe seleccionar la operación"` |
| estado (alta) | ACTIVA / ARCHIVADA | `"Estado inválido"` |
| estado (edición) | ACTIVA / ARCHIVADA / VENDIDA | `"Estado inválido"` |
| fotos | jpg/jpeg/png/webp, ≤5 MB c/u, máx 20 por propiedad | `"Formato de imagen no permitido: <archivo>"` / `"La imagen <archivo> supera los 5 MB"` / `"Máximo 20 fotos por propiedad"` |

### EMP1 Catálogo
- Grilla responsive (1/2/3/4 columnas), **16 por página**.
- Tarjeta: foto principal (o fallback "Sin foto"), tipo, dirección, dormitorios, cocheras, moneda + precio formateado (`es-AR`), operación, badge estado, badge "Destacada", botones *Ver propiedad detallada* y *Modificar propiedad*.
- Filtros superiores: operación, tipo + *Buscar*.
- Filtros laterales: ordenar (`Precio alto a bajo` / `Precio bajo a alto` / `Subidas recientemente`), precioMin, precioMax, cantHabitaciones (1..5), estado (`ACTIVA`/`ARCHIVADA`/`VENDIDA`), moneda (`ARS`/`USD`).
- precioMin ≥ precioMax (ambos presentes) → `"El precio mínimo debe ser menor al máximo"` (cliente y servidor 400). Negativos → `"El precio debe ser mayor a 0"`.
- Sin resultados: `"No se encontraron propiedades"`.
- **Orden por defecto ("Subidas recientemente", sin otro orden explícito):** página 1 inicia con hasta 4 destacadas (más recientes por fecha_publicacion desc, id desc) que cumplan los filtros; luego el resto (incluidas las destacadas sobrantes) por fecha_publicacion desc, id desc. Sin duplicados entre páginas.
- Con orden por precio explícito: orden puro por precio (destacadas no se priorizan).

### EMP2 Añadir propiedad
- Campos de la tabla + `destacada` (checkbox) + subida múltiple con preview y elección de principal (si no elige, la primera es principal).
- `fechaPublicacion = hoy`, `id_empleado` = usuario logueado.
- Request `multipart/form-data` (parte `datos` JSON + partes `fotos[]`).
- Éxito: `"Propiedad añadida con éxito"` → redirige al detalle.
- El alta **no** genera registro en historial (el historial registra modificaciones). *(Decisión D5)*

### EMP3 Detalle (`/propiedades/:id`)
- Todos los campos, galería (principal grande + miniaturas), fechaPublicacion (solo lectura), destacada, creador (nombre).
- Botones *Consultar historial de propiedad* y *Modificar propiedad*. Id inexistente → `"La propiedad no existe"` (404).

### EMP4 Historial (`/propiedades/:id/historial`)
- Tabla: fecha (dd/mm/aaaa), hora (HH:mm), usuario (`username` – Nombre Apellido), detalle. Orden fecha+hora desc, id desc.
- Sin registros: `"Esta propiedad aún no registra modificaciones"`.

### EMP5 Modificar propiedad
- Formulario precargado; fotos en grilla de **4 por fila** (2 en móvil) con botón `X` (marca para eliminar), *Añadir más fotos*, selector de principal (radio).
- `motivo`: deshabilitado salvo que el estado cambie; entonces obligatorio (máx 300) → `"Debe indicar el motivo del cambio de estado"`.
- `fechaPublicacion`: solo lectura.
- Debe quedar ≥ 0 fotos; si se elimina la principal y quedan fotos, la primera restante pasa a principal automáticamente.
- Sin ningún cambio (datos ni fotos) → `"No se detectaron cambios"` (400), sin registro.
- Cada guardado válido crea **un** registro en `modificacion_propiedad` con `detalle` concatenado:
  - campos: `"precio: '120000' → '115000'; destacada: 'No' → 'Sí'"`
  - fotos: `"fotos: +2 agregadas, -1 eliminadas; principal cambiada"`
  - estado: `"estado: 'ACTIVA' → 'VENDIDA' (motivo: <motivo>)"`
  - Truncado seguro a 1000 caracteres.
- Archivos eliminados se borran del storage **después** del commit (si falla el borrado físico, solo log WARN).
- Éxito: `"Los datos han sido modificados exitosamente"`.

---

## 4. Casos borde — decisiones propuestas (requieren confirmación)
| # | Caso | Propuesta |
|---|---|---|
| D1 | >4 destacadas | Se priorizan las 4 más recientes (fecha_publicacion desc, id desc) que cumplan filtros; las demás siguen en el orden general con su badge. |
| D2 | VENDIDA | Oculta del catálogo por defecto (default = ACTIVA + ARCHIVADA); visible con filtro estado `VENDIDA`. Detalle/historial accesibles. Editable, pero cambiar de VENDIDA a otro estado exige confirmación extra `"La propiedad figura como vendida. ¿Desea reactivarla?"` + motivo. |
| D3 | Orden por precio con ARS y USD mezclados | Filtro opcional `moneda`. Si se ordena por precio sin moneda: aviso amarillo `"Se están ordenando precios en ARS y USD juntos; filtre por moneda para una comparación precisa"`. Sin conversión de divisas. |
| D4 | fecha_publicacion en EMP5 | Solo lectura, autoasignada en el alta. |
| D5 | Historial en el alta | El alta no crea registro; el historial vacío muestra mensaje informativo. |
| D6 | Filtro estado por defecto | Sin filtro → ACTIVA + ARCHIVADA. |
| D7 | Destacada en ARCHIVADA/VENDIDA | Se permite marcarla, pero solo puede ocupar el top-4 si cumple los filtros activos. |

## 5. RNF
- **RNF #6:** errores en rojo debajo del campo + alerta global; validación cliente y servidor; JSON `{"mensaje","erroresPorCampo"}`.
- **RNF #9:** responsive escritorio/tablet/móvil; paleta sobria profesional.
- Error 500: `"Ocurrió un error inesperado. Intente nuevamente"`.
- Archivo > límite multipart: `"El archivo supera el tamaño máximo permitido"` (413).

## 6. Criterios de aceptación end-to-end
1. Login `gerente` → ve catálogo con destacadas primero (≤4).
2. Alta de empleado `jperez` → aparece en la lista; duplicado da 409 en rojo.
3. Desactivar `jperez` → no puede loguear (mensaje inactivo); reactivar → log `[MAIL-SIMULADO]` y aviso en UI.
4. Login `empleado` → `/personal` inaccesible (403/mensaje).
5. Alta de propiedad con 2 fotos → `"Propiedad añadida con éxito"`, fotos visibles vía `/api/archivos/...`.
6. Modificar precio + estado a VENDIDA sin motivo → error rojo; con motivo → éxito y desaparece del catálogo por defecto.
7. Historial muestra el registro con antes→después y motivo.
