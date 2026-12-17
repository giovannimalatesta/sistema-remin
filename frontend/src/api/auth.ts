import { apiFetch } from './client';
import type { EmpleadoDetalleDto, EmpleadoRespuesta, LoginResponse, MensajeDto } from './types';

export function loginApi(identificador: string, clave: string) {
  return apiFetch<LoginResponse>('/api/auth/login', {
    method: 'POST',
    json: { identificador, clave },
    skipAuthRedirect: true,
  });
}

export function olvideClaveApi(identificador: string) {
  return apiFetch<MensajeDto>('/api/auth/olvide-clave', {
    method: 'POST',
    json: { identificador },
    skipAuthRedirect: true,
  });
}

export function getPerfilApi() {
  return apiFetch<EmpleadoDetalleDto>('/api/perfil');
}

export interface PerfilUpdatePayload {
  nombre: string;
  apellido: string;
  telefono: string;
  email: string;
  descripcionPersonal: string;
  eliminarFoto: boolean;
}

export function actualizarPerfilApi(datos: PerfilUpdatePayload, foto?: File | null) {
  const form = new FormData();
  form.append('datos', new Blob([JSON.stringify(datos)], { type: 'application/json' }));
  if (foto) {
    form.append('foto', foto);
  }
  return apiFetch<EmpleadoRespuesta>('/api/perfil', { method: 'PUT', form });
}

export function cambiarClaveApi(claveActual: string, claveNueva: string, confirmacion: string) {
  return apiFetch<MensajeDto>('/api/perfil/clave', {
    method: 'PUT',
    json: { claveActual, claveNueva, confirmacion },
  });
}
