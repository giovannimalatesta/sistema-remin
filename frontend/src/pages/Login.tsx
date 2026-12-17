import { useState, type FormEvent } from 'react';
import { Link, Navigate, useNavigate } from 'react-router-dom';
import { ApiError } from '../api/client';
import { useAuth } from '../auth/AuthContext';
import { AlertError } from '../components/AlertError';

export function Login() {
  const { usuario, login, avisoSesion, limpiarAvisoSesion } = useAuth();
  const navigate = useNavigate();

  const [identificador, setIdentificador] = useState('');
  const [clave, setClave] = useState('');
  const [error, setError] = useState<string | null>(null);
  const [enviando, setEnviando] = useState(false);

  if (usuario) {
    return <Navigate to="/catalogo" replace />;
  }

  async function handleSubmit(e: FormEvent) {
    e.preventDefault();
    setError(null);
    limpiarAvisoSesion();
    if (!identificador.trim() || !clave.trim()) {
      setError('Debe ingresar usuario y contraseña');
      return;
    }
    setEnviando(true);
    try {
      await login(identificador.trim(), clave);
      navigate('/catalogo', { replace: true });
    } catch (err) {
      if (err instanceof ApiError) {
        setError(err.mensaje);
      } else {
        setError('Ocurrió un error inesperado. Intente nuevamente');
      }
    } finally {
      setEnviando(false);
    }
  }

  return (
    <div className="flex min-h-screen items-center justify-center bg-gradient-to-br from-slate-900 via-slate-800 to-emerald-950 px-4 py-12">
      <div className="card animate-fade-up w-full max-w-md p-8">
        <div className="mb-6 text-center">
          <h1 className="font-display text-3xl font-bold tracking-widest text-slate-900">RE\MIN</h1>
          <p className="mt-1 text-sm text-slate-500">Inmobiliaria — Sucursal Santa Fe Capital</p>
        </div>

        <form onSubmit={handleSubmit} className="space-y-4" noValidate>
          <AlertError mensaje={error || avisoSesion} />

          <div>
            <label htmlFor="identificador" className="label">
              Usuario o email
            </label>
            <input
              id="identificador"
              type="text"
              autoComplete="username"
              value={identificador}
              onChange={(e) => setIdentificador(e.target.value)}
              className="input"
              placeholder="gerente o gerente@remin.com.ar"
              autoFocus
            />
          </div>

          <div>
            <label htmlFor="clave" className="label">
              Contraseña
            </label>
            <input
              id="clave"
              type="password"
              autoComplete="current-password"
              value={clave}
              onChange={(e) => setClave(e.target.value)}
              className="input"
              placeholder="••••••••"
            />
          </div>

          <button type="submit" className="btn-primary w-full py-2.5" disabled={enviando}>
            {enviando ? 'Ingresando...' : 'Iniciar sesión'}
          </button>

          <div className="pt-2 text-center">
            <Link to="/olvide-clave" className="text-sm font-medium text-emerald-700 hover:text-emerald-800 hover:underline">
              ¿Olvidó su contraseña?
            </Link>
          </div>
        </form>
      </div>
    </div>
  );
}
