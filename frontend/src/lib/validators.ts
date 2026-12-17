import type { EstadoPropiedad } from '../api/types';

const RE_LETRAS = /^[\p{L} ]*$/u;
const RE_ALFANUM = /^[A-Za-z0-9]*$/;
const RE_USERNAME = /^[A-Za-z]*$/;
const RE_TELEFONO = /^[0-9+\- ]*$/;
const RE_EMAIL = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
const RE_DIRECCION = /^[\p{L}0-9 .,º°\-/]*$/u;

const ALLOWED_EXT = new Set(['jpg', 'jpeg', 'png', 'webp']);
const ALLOWED_MIME = new Set(['image/jpeg', 'image/png', 'image/webp']);
export const MAX_IMAGE_BYTES = 5 * 1024 * 1024;

export function validarArchivoImagen(file: File): string | null {
  const ext = file.name.split('.').pop()?.toLowerCase() ?? '';
  if (!ALLOWED_EXT.has(ext) || (file.type && !ALLOWED_MIME.has(file.type.toLowerCase()))) {
    return `Formato de imagen no permitido: ${file.name}`;
  }
  if (file.size > MAX_IMAGE_BYTES) {
    return `La imagen ${file.name} supera los 5 MB`;
  }
  return null;
}

export interface EmpleadoFormValues {
  nombre: string;
  apellido: string;
  tipoDocumento: string;
  documento: string;
  telefono: string;
  email: string;
  username: string;
  clave?: string;
  rol: string;
  descripcionPersonal: string;
}

export function validarEmpleado(v: EmpleadoFormValues, esAlta: boolean): Record<string, string> {
  const e: Record<string, string> = {};
  if (!v.nombre.trim()) e.nombre = 'El nombre es obligatorio';
  else if (v.nombre.length > 50) e.nombre = 'Máximo 50 caracteres';
  else if (!RE_LETRAS.test(v.nombre)) e.nombre = 'El nombre solo puede contener letras';

  if (!v.apellido.trim()) e.apellido = 'El apellido es obligatorio';
  else if (v.apellido.length > 50) e.apellido = 'Máximo 50 caracteres';
  else if (!RE_LETRAS.test(v.apellido)) e.apellido = 'El apellido solo puede contener letras';

  if (!['DNI', 'LC', 'PASAPORTE'].includes(v.tipoDocumento)) e.tipoDocumento = 'Tipo de documento inválido';

  if (!v.documento.trim()) e.documento = 'El documento es obligatorio';
  else if (v.documento.length > 30) e.documento = 'Máximo 30 caracteres';
  else if (!RE_ALFANUM.test(v.documento.trim())) e.documento = 'El documento solo puede contener letras y números';

  if (v.telefono.trim()) {
    if (v.telefono.length > 30) e.telefono = 'Máximo 30 caracteres';
    else if (!RE_TELEFONO.test(v.telefono)) e.telefono = 'Teléfono inválido';
  }

  if (!v.email.trim()) e.email = 'El email es obligatorio';
  else if (v.email.length > 120) e.email = 'Máximo 120 caracteres';
  else if (!RE_EMAIL.test(v.email.trim())) e.email = 'Formato de email inválido';

  if (!v.username.trim()) e.username = 'El usuario es obligatorio';
  else if (v.username.length > 15) e.username = 'Máximo 15 caracteres';
  else if (!RE_USERNAME.test(v.username.trim())) e.username = 'El usuario solo puede contener letras';

  if (esAlta) {
    const clave = v.clave ?? '';
    if (clave.length < 8 || clave.length > 16) {
      e.clave = 'La contraseña debe tener entre 8 y 16 caracteres';
    }
  }

  if (!['GERENTE', 'EMPLEADO'].includes(v.rol)) e.rol = 'Rol inválido';
  if (v.descripcionPersonal.length > 500) e.descripcionPersonal = 'Máximo 500 caracteres';

  return e;
}

export function validarPerfil(v: {
  nombre: string;
  apellido: string;
  telefono: string;
  email: string;
  descripcionPersonal: string;
}): Record<string, string> {
  const e: Record<string, string> = {};
  if (!v.nombre.trim()) e.nombre = 'El nombre es obligatorio';
  else if (v.nombre.length > 50) e.nombre = 'Máximo 50 caracteres';
  else if (!RE_LETRAS.test(v.nombre)) e.nombre = 'El nombre solo puede contener letras';

  if (!v.apellido.trim()) e.apellido = 'El apellido es obligatorio';
  else if (v.apellido.length > 50) e.apellido = 'Máximo 50 caracteres';
  else if (!RE_LETRAS.test(v.apellido)) e.apellido = 'El apellido solo puede contener letras';

  if (v.telefono.trim()) {
    if (v.telefono.length > 30) e.telefono = 'Máximo 30 caracteres';
    else if (!RE_TELEFONO.test(v.telefono)) e.telefono = 'Teléfono inválido';
  }

  if (!v.email.trim()) e.email = 'El email es obligatorio';
  else if (v.email.length > 120) e.email = 'Máximo 120 caracteres';
  else if (!RE_EMAIL.test(v.email.trim())) e.email = 'Formato de email inválido';

  if (v.descripcionPersonal.length > 500) e.descripcionPersonal = 'Máximo 500 caracteres';
  return e;
}

export function validarCambioClave(claveActual: string, claveNueva: string, confirmacion: string): Record<string, string> {
  const e: Record<string, string> = {};
  if (!claveActual.trim()) e.claveActual = 'Debe ingresar la contraseña actual';
  if (claveNueva.length < 8 || claveNueva.length > 16) {
    e.claveNueva = 'La contraseña debe tener entre 8 y 16 caracteres';
  } else if (claveNueva === claveActual) {
    e.claveNueva = 'La nueva contraseña debe ser distinta a la actual';
  }
  if (confirmacion !== claveNueva) {
    e.confirmacion = 'Las contraseñas no coinciden';
  }
  return e;
}

export interface PropiedadFormValues {
  tipo: string;
  direccion: string;
  cantHabitaciones: string;
  cantCocheras: string;
  descripcion: string;
  moneda: string;
  precio: string;
  operacion: string;
  estado: string;
  destacada: boolean;
  motivo?: string;
}

export function validarPropiedad(
  v: PropiedadFormValues,
  opts: { esAlta: boolean; estadoAnterior?: EstadoPropiedad }
): Record<string, string> {
  const e: Record<string, string> = {};
  if (!['CASA', 'DEPARTAMENTO'].includes(v.tipo)) e.tipo = 'Debe seleccionar el tipo';

  if (!v.direccion.trim()) e.direccion = 'La dirección es obligatoria';
  else if (v.direccion.length > 50) e.direccion = 'Máximo 50 caracteres';
  else if (!RE_DIRECCION.test(v.direccion)) e.direccion = 'La dirección contiene caracteres inválidos';

  const hab = Number(v.cantHabitaciones);
  if (!Number.isInteger(hab) || hab < 1 || hab > 5) e.cantHabitaciones = 'Debe ser un número entre 1 y 5';

  const coch = Number(v.cantCocheras);
  if (v.cantCocheras === '' || !Number.isInteger(coch) || coch < 0 || coch > 5) {
    e.cantCocheras = 'Debe ser un número entre 0 y 5';
  }

  if (!v.descripcion.trim()) e.descripcion = 'La descripción es obligatoria';
  else if (v.descripcion.length > 500) e.descripcion = 'Máximo 500 caracteres';

  if (!['ARS', 'USD'].includes(v.moneda)) e.moneda = 'Debe seleccionar la moneda';

  const precioNum = Number(v.precio);
  if (!v.precio.trim() || Number.isNaN(precioNum) || precioNum <= 0) {
    e.precio = 'El precio debe ser mayor a 0';
  } else if (precioNum > 999999999999) {
    e.precio = 'El precio supera el máximo permitido';
  } else if (!/^\d+(\.\d{1,2})?$/.test(v.precio.trim())) {
    e.precio = 'El precio debe tener como máximo 2 decimales';
  }

  if (!['VENTA', 'ALQUILER'].includes(v.operacion)) e.operacion = 'Debe seleccionar la operación';

  const estadosValidos = opts.esAlta ? ['ACTIVA', 'ARCHIVADA'] : ['ACTIVA', 'ARCHIVADA', 'VENDIDA'];
  if (!estadosValidos.includes(v.estado)) e.estado = 'Estado inválido';

  if (!opts.esAlta && opts.estadoAnterior && v.estado !== opts.estadoAnterior) {
    const motivo = (v.motivo ?? '').trim();
    if (!motivo) e.motivo = 'Debe indicar el motivo del cambio de estado';
    else if (motivo.length > 300) e.motivo = 'Máximo 300 caracteres';
  }

  return e;
}

export function validarFiltrosCatalogo(precioMin: string, precioMax: string): Record<string, string> {
  const e: Record<string, string> = {};
  const min = precioMin.trim() ? Number(precioMin) : null;
  const max = precioMax.trim() ? Number(precioMax) : null;
  if (min !== null && (Number.isNaN(min) || min <= 0)) e.precioMin = 'El precio debe ser mayor a 0';
  if (max !== null && (Number.isNaN(max) || max <= 0)) e.precioMax = 'El precio debe ser mayor a 0';
  if (min !== null && max !== null && min > 0 && max > 0 && min >= max) {
    e.precioMin = 'El precio mínimo debe ser menor al máximo';
  }
  return e;
}
