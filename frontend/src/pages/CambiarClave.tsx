import { useState, type FormEvent } from 'react';
import { Link } from 'react-router-dom';
import { cambiarClaveApi } from '../api/auth';
import { ApiError } from '../api/client';
import { AlertError } from '../components/AlertError';
import { AlertInfo } from '../components/AlertInfo';
import { FieldError } from '../components/FieldError';
import { validarCambioClave } from '../lib/validators';

export function CambiarClave() {
  const [claveActual, setClaveActual] = useState('');
  const [claveNueva, setClaveNueva] = useState('');
  const [confirmacion, setConfirmacion] = useState('');
  const [errores, setErrores] = useState<Record<string, string>>({});
  const [errorGlobal, setErrorGlobal] = useState<string | null>(null);
  const [exito, setExito] = useState<string | null>(null);
  const [guardando, setGuardando] = useState(false);

  async function handleSubmit(e: FormEvent) {
    e.preventDefault();
    setErrorGlobal(null);
    setExito(null);
    const errs = validarCambioClave(claveActual, claveNueva, confirmacion);
    setErrores(errs);
    if (Object.keys(errs).length > 0) {
      setErrorGlobal('Hay errores en los datos ingresados. Revise los campos marcados');
      return;
    }
    setGuardando(true);
    try {
      const res = await cambiarClaveApi(claveActual, claveNueva, confirmacion);
      setExito(res.mensaje);
      setClaveActual('');
      setClaveNueva('');
      setConfirmacion('');
    } catch (err) {
      if (err instanceof ApiError) {
        setErrorGlobal(err.mensaje);
        setErrores(err.erroresPorCampo);
      } else {
        setErrorGlobal('Ocurrió un error inesperado. Intente nuevamente');
      }
    } finally {
      setGuardando(false);
    }
  }

  return (
    <div className="mx-auto max-w-lg space-y-6">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold text-slate-900">Cambiar contraseña</h1>
        <Link to="/perfil" className="btn-secondary">
          Volver al perfil
        </Link>
      </div>

      <form onSubmit={handleSubmit} className="card space-y-4 p-6" noValidate>
        <AlertError mensaje={errorGlobal} />
        <AlertInfo mensaje={exito} variant="success" />

        <div>
          <label htmlFor="c-actual" className="label">
            Contraseña actual *
          </label>
          <input
            id="c-actual"
            type="password"
            className={`input ${errores.claveActual ? 'input-error' : ''}`}
            value={claveActual}
            onChange={(e) => setClaveActual(e.target.value)}
          />
          <FieldError mensaje={errores.claveActual} />
        </div>

        <div>
          <label htmlFor="c-nueva" className="label">
            Nueva contraseña (8 a 16 caracteres) *
          </label>
          <input
            id="c-nueva"
            type="password"
            maxLength={16}
            className={`input ${errores.claveNueva ? 'input-error' : ''}`}
            value={claveNueva}
            onChange={(e) => setClaveNueva(e.target.value)}
          />
          <FieldError mensaje={errores.claveNueva} />
        </div>

        <div>
          <label htmlFor="c-conf" className="label">
            Confirmar nueva contraseña *
          </label>
          <input
            id="c-conf"
            type="password"
            maxLength={16}
            className={`input ${errores.confirmacion ? 'input-error' : ''}`}
            value={confirmacion}
            onChange={(e) => setConfirmacion(e.target.value)}
          />
          <FieldError mensaje={errores.confirmacion} />
        </div>

        <div className="flex justify-end pt-2">
          <button type="submit" className="btn-primary" disabled={guardando}>
            {guardando ? 'Actualizando...' : 'Actualizar contraseña'}
          </button>
        </div>
      </form>
    </div>
  );
}
