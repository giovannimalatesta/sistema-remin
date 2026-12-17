import type { ErrorResponse } from './types';

export const API_BASE_URL = (import.meta.env.VITE_API_BASE_URL ?? '').replace(/\/+$/, '');
const TOKEN_KEY = 'remin_token';

export class ApiError extends Error {
  status: number;
  mensaje: string;
  erroresPorCampo: Record<string, string>;

  constructor(status: number, mensaje: string, erroresPorCampo: Record<string, string> = {}) {
    super(mensaje);
    this.name = 'ApiError';
    this.status = status;
    this.mensaje = mensaje;
    this.erroresPorCampo = erroresPorCampo;
  }
}

let unauthorizedHandler: ((mensaje?: string) => void) | null = null;

export function setUnauthorizedHandler(fn: ((mensaje?: string) => void) | null) {
  unauthorizedHandler = fn;
}

export function getStoredToken(): string | null {
  const token = localStorage.getItem(TOKEN_KEY);
  if (!token || !token.trim() || token === 'null' || token === 'undefined') {
    return null;
  }
  return token.trim();
}

export function setStoredToken(token: string | null) {
  if (token) {
    localStorage.setItem(TOKEN_KEY, token);
  } else {
    localStorage.removeItem(TOKEN_KEY);
  }
}

interface FetchOptions {
  method?: string;
  json?: unknown;
  form?: FormData;
  skipAuthRedirect?: boolean;
}

export async function apiFetch<T>(path: string, opts: FetchOptions = {}): Promise<T> {
  const headers: Record<string, string> = {};
  const token = getStoredToken();
  if (token) {
    headers['Authorization'] = `Bearer ${token}`;
  }

  let body: BodyInit | undefined;
  if (opts.json !== undefined) {
    headers['Content-Type'] = 'application/json';
    body = JSON.stringify(opts.json);
  } else if (opts.form !== undefined) {
    body = opts.form;
  }

  let res: Response;
  try {
    res = await fetch(`${API_BASE_URL}${path}`, {
      method: opts.method ?? 'GET',
      headers,
      body,
    });
  } catch {
    throw new ApiError(0, 'No se pudo conectar con el servidor. Verificá tu conexión.');
  }

  if (res.status === 204) {
    return undefined as T;
  }

  const text = await res.text();
  let parsed: unknown = null;
  if (text) {
    try {
      parsed = JSON.parse(text);
    } catch {
      parsed = null;
    }
  }

  if (!res.ok) {
    const err = parsed as Partial<ErrorResponse> | null;
    const mensaje = err?.mensaje || 'Ocurrió un error inesperado. Intente nuevamente';
    const campos = err?.erroresPorCampo ?? {};
    if (res.status === 401 && !opts.skipAuthRedirect && unauthorizedHandler) {
      unauthorizedHandler(mensaje);
    }
    throw new ApiError(res.status, mensaje, campos);
  }

  return parsed as T;
}
