import { useState, type FormEvent } from 'react';
import { Link } from 'react-router-dom';
import { olvideClaveApi } from '../api/auth';
import { ApiError } from '../api/client';
import { AlertError } from '../components/AlertError';
import { AlertInfo } from '../components/AlertInfo';

export function OlvideClave() {
  const [identificador, setIdentificador] = useState('');
  const [mensaje, setMensaje] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [enviando, setEnviando] = useState(false);

  async function handleSubmit(e: FormEvent) {
    e.preventDefault();
    setError(null);
    setMensaje(null);
    if (!identificador.trim()) {
      setError('Debe ingresar su usuario o email');
      return;
    }
    setEnviando(true);
    try {
      const res = await olvideClaveApi(identificador.trim());
      setMensaje(res.mensaje);
    } catch (err) {
      setError(err instanceof ApiError ? err.mensaje : 'Ocurrió un error inesperado. Intente nuevamente');
    } finally {
      setEnviando(false);
    }
  }

  return (
    <div className="flex min-h-screen items-center justify-center bg-gradient-to-br from-slate-900 via-slate-800 to-emerald-950 px-4 py-12">
      <div className="card animate-fade-up w-full max-w-md p-8">
        <div className="mb-6 text-center">
          <h1 className="font-display text-3xl font-bold tracking-widest text-slate-900">RE\MIN</h1>
          <p className="mt-1 text-sm text-slate-500">Recuperar contraseña</p>
        </div>

        <form onSubmit={handleSubmit} className="space-y-4" noValidate>
          <AlertError mensaje={error} />
          <AlertInfo mensaje={mensaje} variant="info" />

          <div>
            <label htmlFor="identificador" className="label">
              Usuario o email registrado
            </label>
            <input
              id="identificador"
              type="text"
              value={identificador}
              onChange={(e) => setIdentificador(e.target.value)}
              className="input"
              placeholder="usuario o correo@remin.com.ar"
              autoFocus
            />
          </div>

          <button type="submit" className="btn-primary w-full py-2.5" disabled={enviando}>
            {enviando ? 'Enviando...' : 'Enviar instrucciones'}
          </button>

          <div className="pt-2 text-center">
            <Link to="/login" className="text-sm font-medium text-emerald-700 hover:underline">
              Volver al inicio de sesión
            </Link>
          </div>
        </form>
      </div>
    </div>
  );
}
