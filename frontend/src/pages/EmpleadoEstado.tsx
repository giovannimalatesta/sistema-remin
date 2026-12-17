import { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { ApiError } from '../api/client';
import { cambiarEstadoEmpleadoApi, obtenerEmpleadoApi } from '../api/empleados';
import type { EmpleadoDetalleDto, EstadoEmpleado } from '../api/types';
import { AlertError } from '../components/AlertError';
import { AlertInfo } from '../components/AlertInfo';
import { ConfirmModal } from '../components/ConfirmModal';
import { Spinner } from '../components/Spinner';
import { formatFecha } from '../lib/format';

export function EmpleadoEstado() {
  const { id } = useParams();
  const [emp, setEmp] = useState<EmpleadoDetalleDto | null>(null);
  const [estadoObjetivo, setEstadoObjetivo] = useState<EstadoEmpleado>('ACTIVO');
  const [cargando, setCargando] = useState(true);
  const [guardando, setGuardando] = useState(false);
  const [modalAbierto, setModalAbierto] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [exito, setExito] = useState<string | null>(null);
  const [avisoMail, setAvisoMail] = useState<string | null>(null);

  useEffect(() => {
    if (!id) return;
    let activo = true;
    obtenerEmpleadoApi(id)
      .then((e) => {
        if (!activo) return;
        setEmp(e);
        setEstadoObjetivo(e.estado);
      })
      .catch((err) => {
        if (activo) setError(err instanceof ApiError ? err.mensaje : 'No se pudo cargar el empleado');
      })
      .finally(() => {
        if (activo) setCargando(false);
      });
    return () => {
      activo = false;
    };
  }, [id]);

  async function confirmarCambio() {
    if (!id) return;
    setGuardando(true);
    setError(null);
    setExito(null);
    setAvisoMail(null);
    try {
      const res = await cambiarEstadoEmpleadoApi(id, estadoObjetivo);
      setEmp(res.empleado);
      setEstadoObjetivo(res.empleado.estado);
      setExito(res.mensaje);
      if (res.correoSimulado) {
        setAvisoMail(`Se simuló el envío de un correo de restablecimiento de contraseña a ${res.correoSimulado}`);
      }
    } catch (err) {
      setError(err instanceof ApiError ? err.mensaje : 'Ocurrió un error inesperado. Intente nuevamente');
    } finally {
      setGuardando(false);
      setModalAbierto(false);
    }
  }

  if (cargando) return <Spinner texto="Cargando empleado..." />;
  if (!emp) {
    return (
      <div className="mx-auto max-w-2xl space-y-4">
        <AlertError mensaje={error ?? 'El empleado no existe'} />
        <Link to="/personal" className="btn-secondary">
          Volver al listado
        </Link>
      </div>
    );
  }

  const hayCambio = estadoObjetivo !== emp.estado;

  return (
    <div className="mx-auto max-w-2xl space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <Link to="/personal" className="text-sm font-medium text-emerald-700 hover:underline">
            ← Volver al listado
          </Link>
          <h1 className="mt-1 text-2xl font-bold text-slate-900">Modificar estado del empleado</h1>
        </div>
      </div>

      <AlertError mensaje={error} />
      <AlertInfo mensaje={exito} variant="success" />
      <AlertInfo mensaje={avisoMail} variant="info" />

      <div className="card space-y-6 p-6">
        <dl className="grid grid-cols-1 gap-3 text-sm sm:grid-cols-2">
          <div>
            <dt className="text-slate-500">Nombre completo</dt>
            <dd className="font-semibold text-slate-900">
              {emp.nombre} {emp.apellido}
            </dd>
          </div>
          <div>
            <dt className="text-slate-500">Usuario</dt>
            <dd className="font-semibold text-slate-900">@{emp.username}</dd>
          </div>
          <div>
            <dt className="text-slate-500">Email</dt>
            <dd className="font-semibold text-slate-900">{emp.email}</dd>
          </div>
          <div>
            <dt className="text-slate-500">Rol / Ingreso</dt>
            <dd className="font-semibold text-slate-900">
              {emp.rol} · {formatFecha(emp.fechaIngreso)}
            </dd>
          </div>
        </dl>

        <div className="flex flex-wrap items-center justify-between gap-4 rounded-xl border border-slate-200 bg-slate-50 p-4">
          <div>
            <div className="text-sm font-semibold text-slate-900">Estado de la cuenta</div>
            <p className="text-xs text-slate-500">
              Los empleados inactivos no pueden iniciar sesión ni operar en el sistema.
            </p>
          </div>
          <label className="inline-flex cursor-pointer items-center gap-3">
            <input
              type="checkbox"
              className="sr-only peer"
              checked={estadoObjetivo === 'ACTIVO'}
              onChange={(e) => setEstadoObjetivo(e.target.checked ? 'ACTIVO' : 'INACTIVO')}
            />
            <div className="relative h-6 w-11 rounded-full bg-red-400 transition peer-checked:bg-emerald-600 after:absolute after:top-0.5 after:left-0.5 after:h-5 after:w-5 after:rounded-full after:bg-white after:transition peer-checked:after:translate-x-5" />
            <span
              className={`text-sm font-bold ${
                estadoObjetivo === 'ACTIVO' ? 'text-emerald-700' : 'text-red-600'
              }`}
            >
              {estadoObjetivo}
            </span>
          </label>
        </div>

        <div className="flex justify-end gap-3">
          <Link to={`/personal/${emp.id}`} className="btn-secondary">
            Cancelar
          </Link>
          <button
            type="button"
            className="btn-primary"
            disabled={!hayCambio || guardando}
            onClick={() => setModalAbierto(true)}
          >
            Guardar estado
          </button>
        </div>
      </div>

      <ConfirmModal
        abierto={modalAbierto}
        titulo="Confirmar cambio de estado"
        mensaje="¿Desea cambiar el estado del empleado?"
        confirmarTexto="Confirmar"
        peligroso={estadoObjetivo === 'INACTIVO'}
        cargando={guardando}
        onConfirmar={() => void confirmarCambio()}
        onCancelar={() => setModalAbierto(false)}
      />
    </div>
  );
}
