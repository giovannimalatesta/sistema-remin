import { Outlet } from 'react-router-dom';
import type { Rol } from '../api/types';
import { useAuth } from './AuthContext';
import { NoAutorizado } from '../pages/NoAutorizado';

export function RequireRole({ rol }: { rol: Rol }) {
  const { usuario } = useAuth();
  if (!usuario || usuario.rol !== rol) {
    return <NoAutorizado />;
  }
  return <Outlet />;
}
