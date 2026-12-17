import { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { ApiError } from '../api/client';
import { historialPropiedadApi, obtenerPropiedadApi } from '../api/propiedades';
import type { HistorialPropiedadDto, PropiedadDetalleDto } from '../api/types';
import { AlertError } from '../components/AlertError';
import { Spinner } from '../components/Spinner';
import { formatFecha, formatHora } from '../lib/format';

export function PropiedadHistorial() {
  const { id } = useParams();
  const [prop, setProp] = useState<PropiedadDetalleDto | null>(null);
  const [historial, setHistorial] = useState<HistorialPropiedadDto[]>([]);
  const [cargando, setCargando] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (!id) return;
    let activo = true;
    setCargando(true);
    Promise.all([obtenerPropiedadApi(id), historialPropiedadApi(id)])
      .then(([p, h]) => {
        if (!activo) return;
        setProp(p);
        setHistorial(h);
      })
      .catch((err) => {
        if (activo) setError(err instanceof ApiError ? err.mensaje : 'Ocurrió un error inesperado. Intente nuevamente');
      })
      .finally(() => {
        if (activo) setCargando(false);
      });
    return () => {
      activo = false;
    };
  }, [id]);

  if (cargando) return <Spinner texto="Cargando historial..." />;

  return (
    <div className="mx-auto max-w-5xl space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <Link to={`/propiedades/${id}`} className="text-sm font-medium text-emerald-700 hover:underline">
            ← Volver a la propiedad
          </Link>
          <h1 className="mt-1 text-2xl font-bold text-slate-900">
            Historial de modificaciones {prop ? `— ${prop.direccion}` : ''}
          </h1>
        </div>
      </div>

      <AlertError mensaje={error} />

      {!error && historial.length === 0 ? (
        <div className="card p-8 text-center text-slate-500">Esta propiedad aún no registra modificaciones</div>
      ) : (
        !error && (
          <div className="card overflow-x-auto">
            <table className="w-full text-left text-sm">
              <thead className="border-b border-slate-200 bg-slate-50 text-xs uppercase text-slate-600">
                <tr>
                  <th className="px-4 py-3">Fecha</th>
                  <th className="px-4 py-3">Hora</th>
                  <th className="px-4 py-3">Usuario</th>
                  <th className="px-4 py-3">Detalle</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100">
                {historial.map((item) => (
                  <tr key={item.id} className="hover:bg-slate-50">
                    <td className="whitespace-nowrap px-4 py-3 font-medium text-slate-900">
                      {formatFecha(item.fecha)}
                    </td>
                    <td className="whitespace-nowrap px-4 py-3 text-slate-600">{formatHora(item.hora)}</td>
                    <td className="whitespace-nowrap px-4 py-3 text-slate-700">
                      <span className="font-semibold">{item.username}</span> – {item.nombreCompleto}
                    </td>
                    <td className="px-4 py-3 text-slate-700">{item.detalle}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )
      )}
    </div>
  );
}
