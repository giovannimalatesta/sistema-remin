import { apiFetch } from './client';
import type {
  EmpleadoDetalleDto,
  EmpleadoRespuesta,
  EmpleadoResumenDto,
  EstadoEmpleado,
  ModificacionEmpleadoDto,
  PaginaDto,
  Rol,
  TipoDocumento,
} from './types';

export interface EmpleadosFiltros {
  nombre?: string;
  apellido?: string;
  email?: string;
  username?: string;
  page?: number;
  size?: number;
}

export function listarEmpleadosApi(filtros: EmpleadosFiltros = {}) {
  const q = new URLSearchParams();
  if (filtros.nombre?.trim()) q.set('nombre', filtros.nombre.trim());
  if (filtros.apellido?.trim()) q.set('apellido', filtros.apellido.trim());
  if (filtros.email?.trim()) q.set('email', filtros.email.trim());
  if (filtros.username?.trim()) q.set('username', filtros.username.trim());
  q.set('page', String(filtros.page ?? 0));
  q.set('size', String(filtros.size ?? 20));
  return apiFetch<PaginaDto<EmpleadoResumenDto>>(`/api/empleados?${q.toString()}`);
}

export function obtenerEmpleadoApi(id: number | string) {
  return apiFetch<EmpleadoDetalleDto>(`/api/empleados/${id}`);
}

export function historialEmpleadoApi(id: number | string) {
  return apiFetch<ModificacionEmpleadoDto[]>(`/api/empleados/${id}/historial`);
}

export interface EmpleadoCreatePayload {
  nombre: string;
  apellido: string;
  tipoDocumento: TipoDocumento;
  documento: string;
  telefono: string;
  email: string;
  username: string;
  clave: string;
  rol: Rol;
  descripcionPersonal: string;
}

export function crearEmpleadoApi(datos: EmpleadoCreatePayload, foto?: File | null) {
  const form = new FormData();
  form.append('datos', new Blob([JSON.stringify(datos)], { type: 'application/json' }));
  if (foto) {
    form.append('foto', foto);
  }
  return apiFetch<EmpleadoRespuesta>('/api/empleados', { method: 'POST', form });
}

export interface EmpleadoUpdatePayload {
  nombre: string;
  apellido: string;
  tipoDocumento: TipoDocumento;
  documento: string;
  telefono: string;
  email: string;
  username: string;
  rol: Rol;
  descripcionPersonal: string;
  eliminarFoto: boolean;
}

export function actualizarEmpleadoApi(id: number | string, datos: EmpleadoUpdatePayload, foto?: File | null) {
  const form = new FormData();
  form.append('datos', new Blob([JSON.stringify(datos)], { type: 'application/json' }));
  if (foto) {
    form.append('foto', foto);
  }
  return apiFetch<EmpleadoRespuesta>(`/api/empleados/${id}`, { method: 'PUT', form });
}

export function cambiarEstadoEmpleadoApi(id: number | string, estado: EstadoEmpleado) {
  return apiFetch<EmpleadoRespuesta>(`/api/empleados/${id}/estado`, {
    method: 'PATCH',
    json: { estado },
  });
}
