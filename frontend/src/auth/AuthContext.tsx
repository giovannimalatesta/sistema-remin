import { createContext, useCallback, useContext, useEffect, useState, type ReactNode } from 'react';
import { getPerfilApi, loginApi } from '../api/auth';
import { getStoredToken, setStoredToken, setUnauthorizedHandler } from '../api/client';
import type { UsuarioDto } from '../api/types';

interface AuthContextValue {
  usuario: UsuarioDto | null;
  cargando: boolean;
  avisoSesion: string | null;
  limpiarAvisoSesion: () => void;
  login: (identificador: string, clave: string) => Promise<UsuarioDto>;
  logout: (aviso?: string) => void;
  actualizarUsuario: (u: UsuarioDto) => void;
}

const AuthContext = createContext<AuthContextValue | undefined>(undefined);
const USER_KEY = 'remin_user';

export function AuthProvider({ children }: { children: ReactNode }) {
  const [usuario, setUsuario] = useState<UsuarioDto | null>(() => {
    const raw = localStorage.getItem(USER_KEY);
    if (!raw || !getStoredToken()) return null;
    try {
      return JSON.parse(raw) as UsuarioDto;
    } catch {
      return null;
    }
  });
  const [cargando, setCargando] = useState<boolean>(() => Boolean(getStoredToken()));
  const [avisoSesion, setAvisoSesion] = useState<string | null>(null);

  const logout = useCallback((aviso?: string) => {
    setStoredToken(null);
    localStorage.removeItem(USER_KEY);
    setUsuario(null);
    if (aviso) {
      setAvisoSesion(aviso);
    }
  }, []);

  useEffect(() => {
    setUnauthorizedHandler((msg) => logout(msg));
    return () => setUnauthorizedHandler(null);
  }, [logout]);

  useEffect(() => {
    const token = getStoredToken();
    if (!token) {
      setCargando(false);
      return;
    }
    let activo = true;
    getPerfilApi()
      .then((perfil) => {
        if (!activo) return;
        const u: UsuarioDto = {
          id: perfil.id,
          nombre: perfil.nombre,
          apellido: perfil.apellido,
          username: perfil.username,
          email: perfil.email,
          rol: perfil.rol,
          fotoPerfil: perfil.fotoPerfil,
        };
        setUsuario(u);
        localStorage.setItem(USER_KEY, JSON.stringify(u));
      })
      .catch(() => {
        // 401 ya dispara logout vía unauthorizedHandler
      })
      .finally(() => {
        if (activo) setCargando(false);
      });
    return () => {
      activo = false;
    };
  }, []);

  const login = useCallback(async (identificador: string, clave: string) => {
    const res = await loginApi(identificador, clave);
    setStoredToken(res.token);
    localStorage.setItem(USER_KEY, JSON.stringify(res.usuario));
    setAvisoSesion(null);
    setUsuario(res.usuario);
    return res.usuario;
  }, []);

  const actualizarUsuario = useCallback((u: UsuarioDto) => {
    setUsuario(u);
    localStorage.setItem(USER_KEY, JSON.stringify(u));
  }, []);

  const limpiarAvisoSesion = useCallback(() => setAvisoSesion(null), []);

  return (
    <AuthContext.Provider
      value={{ usuario, cargando, avisoSesion, limpiarAvisoSesion, login, logout, actualizarUsuario }}
    >
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth debe usarse dentro de AuthProvider');
  return ctx;
}
