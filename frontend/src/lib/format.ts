import type { EstadoPropiedad, Moneda, Operacion, TipoPropiedad } from '../api/types';

export function formatPrecio(precio: number, moneda: Moneda): string {
  const formatted = new Intl.NumberFormat('es-AR', {
    minimumFractionDigits: 0,
    maximumFractionDigits: 2,
  }).format(precio);
  return moneda === 'USD' ? `USD ${formatted}` : `$ ${formatted}`;
}

export function formatFecha(isoDate?: string | null): string {
  if (!isoDate) return '—';
  const [y, m, d] = isoDate.split('-');
  if (!y || !m || !d) return isoDate;
  return `${d}/${m}/${y}`;
}

export function formatHora(isoTime?: string | null): string {
  if (!isoTime) return '—';
  return isoTime.slice(0, 5);
}

export function iniciales(nombre?: string, apellido?: string): string {
  const a = (nombre ?? '').trim()[0] ?? '';
  const b = (apellido ?? '').trim()[0] ?? '';
  return (a + b).toUpperCase() || '?';
}

export function labelTipo(tipo: TipoPropiedad): string {
  return tipo === 'CASA' ? 'Casa' : 'Departamento';
}

export function labelOperacion(op: Operacion): string {
  return op === 'VENTA' ? 'Venta' : 'Alquiler';
}

export function labelEstadoProp(estado: EstadoPropiedad): string {
  switch (estado) {
    case 'ACTIVA':
      return 'Activa';
    case 'ARCHIVADA':
      return 'Archivada';
    case 'VENDIDA':
      return 'Vendida';
  }
}
