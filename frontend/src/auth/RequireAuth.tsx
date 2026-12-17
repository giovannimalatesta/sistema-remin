import { Navigate, Outlet, useLocation } from 'react-router-dom';
import { useAuth } from './AuthContext';
import { Spinner } from '../components/Spinner';

export function RequireAuth() {
  const { usuario, cargando } = useAuth();
  const location = useLocation();

  if (cargando) {
    return (
      <div className="flex min-h-screen items-center justify-center">
        <Spinner texto="Verificando sesión..." />
      </div>
    );
  }
  if (!usuario) {
    return <Navigate to="/login" replace state={{ from: location }} />;
  }
  return <Outlet />;
}
