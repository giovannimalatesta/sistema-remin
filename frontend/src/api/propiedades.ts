import { apiFetch, getStoredToken } from './client';
import type {
  EstadoPropiedad,
  HistorialPropiedadDto,
  Moneda,
  Operacion,
  OrdenCatalogo,
  PaginaDto,
  PropiedadCardDto,
  PropiedadDetalleDto,
  PropiedadRespuesta,
  TipoPropiedad,
} from './types';

export interface PropiedadesFiltros {
  operacion?: Operacion | '';
  tipo?: TipoPropiedad | '';
  estado?: EstadoPropiedad | '';
  moneda?: Moneda | '';
  cantHabitaciones?: string;
  precioMin?: string;
  precioMax?: string;
  orden?: OrdenCatalogo;
  page?: number;
  size?: number;
}

export function listarPropiedadesApi(filtros: PropiedadesFiltros = {}) {
  const q = new URLSearchParams();
  if (filtros.operacion) q.set('operacion', filtros.operacion);
  if (filtros.tipo) q.set('tipo', filtros.tipo);
  if (filtros.estado) q.set('estado', filtros.estado);
  if (filtros.moneda) q.set('moneda', filtros.moneda);
  if (filtros.cantHabitaciones) q.set('cantHabitaciones', filtros.cantHabitaciones);
  if (filtros.precioMin) q.set('precioMin', filtros.precioMin);
  if (filtros.precioMax) q.set('precioMax', filtros.precioMax);
  q.set('orden', filtros.orden || 'RECIENTES');
  q.set('page', String(filtros.page ?? 0));
  q.set('size', String(filtros.size ?? 16));
  return apiFetch<PaginaDto<PropiedadCardDto>>(`/api/propiedades?${q.toString()}`, {
    skipAuthRedirect: !getStoredToken(),
  });
}

export function obtenerPropiedadApi(id: number | string) {
  return apiFetch<PropiedadDetalleDto>(`/api/propiedades/${id}`, {
    skipAuthRedirect: !getStoredToken(),
  });
}

export function historialPropiedadApi(id: number | string) {
  return apiFetch<HistorialPropiedadDto[]>(`/api/propiedades/${id}/historial`);
}

export interface PropiedadCreatePayload {
  tipo: TipoPropiedad;
  direccion: string;
  cantHabitaciones: number;
  cantCocheras: number;
  descripcion: string;
  moneda: Moneda;
  precio: number;
  operacion: Operacion;
  estado: 'ACTIVA' | 'ARCHIVADA';
  destacada: boolean;
  indicePrincipal: number;
}

export function crearPropiedadApi(datos: PropiedadCreatePayload, fotos: File[]) {
  const form = new FormData();
  form.append('datos', new Blob([JSON.stringify(datos)], { type: 'application/json' }));
  for (const f of fotos) {
    form.append('fotos', f);
  }
  return apiFetch<PropiedadRespuesta>('/api/propiedades', { method: 'POST', form });
}

export interface PropiedadUpdatePayload {
  tipo: TipoPropiedad;
  direccion: string;
  cantHabitaciones: number;
  cantCocheras: number;
  descripcion: string;
  moneda: Moneda;
  precio: number;
  operacion: Operacion;
  estado: EstadoPropiedad;
  destacada: boolean;
  motivo: string;
  imagenesEliminar: number[];
  imagenPrincipalId: number | null;
  indicePrincipalNueva: number | null;
}

export function actualizarPropiedadApi(id: number | string, datos: PropiedadUpdatePayload, nuevasFotos: File[]) {
  const form = new FormData();
  form.append('datos', new Blob([JSON.stringify(datos)], { type: 'application/json' }));
  for (const f of nuevasFotos) {
    form.append('fotos', f);
  }
  return apiFetch<PropiedadRespuesta>(`/api/propiedades/${id}`, { method: 'PUT', form });
}
