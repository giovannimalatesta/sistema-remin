import { useEffect, useState } from 'react';
import { Link, useLocation, useParams } from 'react-router-dom';
import { ApiError } from '../api/client';
import { historialEmpleadoApi, obtenerEmpleadoApi } from '../api/empleados';
import type { EmpleadoDetalleDto, ModificacionEmpleadoDto } from '../api/types';
import { AlertError } from '../components/AlertError';
import { AlertInfo } from '../components/AlertInfo';
import { Spinner } from '../components/Spinner';
import { archivoUrl } from '../lib/archivoUrl';
import { formatFecha, formatHora, iniciales } from '../lib/format';

export function EmpleadoDetalle() {
  const { id } = useParams();
  const location = useLocation();
  const exito = (location.state as { exito?: string } | null)?.exito ?? null;

  const [emp, setEmp] = useState<EmpleadoDetalleDto | null>(null);
  const [historial, setHistorial] = useState<ModificacionEmpleadoDto[]>([]);
  const [cargando, setCargando] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (!id) return;
    let activo = true;
    Promise.all([obtenerEmpleadoApi(id), historialEmpleadoApi(id)])
      .then(([e, h]) => {
        if (!activo) return;
        setEmp(e);
        setHistorial(h);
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

  if (cargando) return <Spinner texto="Cargando empleado..." />;
  if (error || !emp) {
    return (
      <div className="mx-auto max-w-2xl space-y-4">
        <AlertError mensaje={error ?? 'El empleado no existe'} />
        <Link to="/personal" className="btn-secondary">
          Volver al listado
        </Link>
      </div>
    );
  }

  const avatar = archivoUrl(emp.fotoPerfil);

  return (
    <div className="mx-auto max-w-4xl space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <Link to="/personal" className="text-sm font-medium text-emerald-700 hover:underline">
            ← Volver al listado de personal
          </Link>
          <h1 className="mt-1 text-2xl font-bold text-slate-900">
            {emp.nombre} {emp.apellido}
          </h1>
        </div>
        <div className="flex gap-2">
          <Link to={`/personal/${emp.id}/editar`} className="btn-primary">
            Modificar
          </Link>
          <Link to={`/personal/${emp.id}/estado`} className="btn-secondary">
            Modificar estado
          </Link>
        </div>
      </div>

      <AlertInfo mensaje={exito} variant="success" />

      <div className="card space-y-6 p-6">
        <div className="flex flex-wrap items-center gap-4">
          {avatar ? (
            <img src={avatar} alt={emp.username} className="h-20 w-20 rounded-full object-cover ring-2 ring-slate-200" />
          ) : (
            <div className="flex h-20 w-20 items-center justify-center rounded-full bg-slate-800 text-2xl font-bold text-white">
              {iniciales(emp.nombre, emp.apellido)}
            </div>
          )}
          <div className="space-y-1">
            <div className="flex flex-wrap items-center gap-2">
              <span className="rounded-full bg-slate-100 px-2.5 py-0.5 text-xs font-semibold text-slate-700">
                {emp.rol}
              </span>
              <span
                className={`rounded-full px-2.5 py-0.5 text-xs font-semibold ${
                  emp.estado === 'ACTIVO' ? 'bg-emerald-100 text-emerald-800' : 'bg-red-100 text-red-700'
                }`}
              >
                {emp.estado}
              </span>
            </div>
            <p className="text-sm text-slate-500">@{emp.username}</p>
          </div>
        </div>

        <dl className="grid grid-cols-1 gap-4 border-t border-slate-100 pt-4 text-sm sm:grid-cols-2">
          <div>
            <dt className="text-slate-500">Documento</dt>
            <dd className="font-semibold text-slate-900">
              {emp.tipoDocumento} {emp.documento}
            </dd>
          </div>
          <div>
            <dt className="text-slate-500">Email</dt>
            <dd className="font-semibold text-slate-900">{emp.email}</dd>
          </div>
          <div>
            <dt className="text-slate-500">Teléfono</dt>
            <dd className="font-semibold text-slate-900">{emp.telefono || '—'}</dd>
          </div>
          <div>
            <dt className="text-slate-500">Fecha de ingreso</dt>
            <dd className="font-semibold text-slate-900">{formatFecha(emp.fechaIngreso)}</dd>
          </div>
          <div className="sm:col-span-2">
            <dt className="text-slate-500">Descripción personal</dt>
            <dd className="mt-1 whitespace-pre-line text-slate-700">{emp.descripcionPersonal || '—'}</dd>
          </div>
        </dl>
      </div>

      <div className="card p-6">
        <h2 className="mb-3 text-base font-semibold text-slate-900">Auditoría de modificaciones</h2>
        {historial.length === 0 ? (
          <p className="text-sm text-slate-500">Sin modificaciones registradas.</p>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-left text-sm">
              <thead className="border-b border-slate-200 text-xs uppercase text-slate-500">
                <tr>
                  <th className="py-2 pr-4">Fecha</th>
                  <th className="py-2 pr-4">Hora</th>
                  <th className="py-2 pr-4">Gerente</th>
                  <th className="py-2">Cambios</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100">
                {historial.map((h) => (
                  <tr key={h.id}>
                    <td className="whitespace-nowrap py-2 pr-4">{formatFecha(h.fecha)}</td>
                    <td className="whitespace-nowrap py-2 pr-4">{formatHora(h.hora)}</td>
                    <td className="whitespace-nowrap py-2 pr-4 font-medium">{h.gerente}</td>
                    <td className="py-2 text-slate-700">{h.detalle}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
}
