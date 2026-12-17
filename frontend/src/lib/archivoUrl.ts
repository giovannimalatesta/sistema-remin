import { API_BASE_URL } from '../api/client';

export function archivoUrl(clave?: string | null): string | null {
  if (!clave) return null;
  return `${API_BASE_URL}/api/archivos/${clave}`;
}
