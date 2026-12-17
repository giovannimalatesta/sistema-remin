import { Link } from 'react-router-dom';
import type { PropiedadCardDto } from '../api/types';
import { useAuth } from '../auth/AuthContext';
import { archivoUrl } from '../lib/archivoUrl';
import { formatPrecio, labelEstadoProp, labelOperacion, labelTipo } from '../lib/format';

const ESTADO_BADGE = {
  ACTIVA: 'bg-emerald-100 text-emerald-800',
  ARCHIVADA: 'bg-amber-100 text-amber-800',
  VENDIDA: 'bg-slate-200 text-slate-700',
};

export function PropiedadCard({ propiedad }: { propiedad: PropiedadCardDto }) {
  const { usuario } = useAuth();
  const foto = archivoUrl(propiedad.fotoPrincipal);

  return (
    <article className="card group flex flex-col overflow-hidden transition hover:shadow-md">
      <div className="relative aspect-[16/10] w-full overflow-hidden bg-slate-200">
        {foto ? (
          <img
            src={foto}
            alt={propiedad.direccion}
            className="h-full w-full object-cover transition duration-300 group-hover:scale-105"
            loading="lazy"
          />
        ) : (
          <div className="flex h-full w-full items-center justify-center text-sm font-medium text-slate-500">
            Sin foto
          </div>
        )}

        <div className="absolute top-2.5 left-2.5 flex flex-wrap gap-1.5">
          <span className="rounded-full bg-slate-900/85 px-2.5 py-0.5 text-[11px] font-semibold uppercase tracking-wide text-white">
            {labelOperacion(propiedad.operacion)}
          </span>
          <span className={`rounded-full px-2.5 py-0.5 text-[11px] font-semibold ${ESTADO_BADGE[propiedad.estado]}`}>
            {labelEstadoProp(propiedad.estado)}
          </span>
        </div>

        {propiedad.destacada && (
          <span className="absolute top-2.5 right-2.5 rounded-full bg-amber-400 px-2.5 py-0.5 text-[11px] font-bold text-slate-900 shadow-sm">
            ★ Destacada
          </span>
        )}
      </div>

      <div className="flex flex-1 flex-col p-4">
        <div className="text-xs font-semibold uppercase tracking-wider text-emerald-700">
          {labelTipo(propiedad.tipo)}
        </div>
        <h3 className="mt-0.5 line-clamp-1 text-base font-semibold text-slate-900">{propiedad.direccion}</h3>
        <div className="mt-2 text-lg font-bold text-slate-900">
          {formatPrecio(propiedad.precio, propiedad.moneda)}
        </div>

        <div className="mt-2 flex items-center gap-4 text-xs text-slate-600">
          <span>
            {propiedad.cantHabitaciones} {propiedad.cantHabitaciones === 1 ? 'dorm.' : 'dorms.'}
          </span>
          <span>
            {propiedad.cantCocheras} {propiedad.cantCocheras === 1 ? 'cochera' : 'cocheras'}
          </span>
        </div>

        <div className="mt-4 flex flex-col gap-2 pt-3 border-t border-slate-100">
          <Link to={`/propiedades/${propiedad.id}`} className="btn-primary w-full py-1.5 text-xs">
            Ver propiedad detallada
          </Link>
          {usuario && (
            <Link to={`/propiedades/${propiedad.id}/editar`} className="btn-secondary w-full py-1.5 text-xs">
              Modificar propiedad
            </Link>
          )}
        </div>
      </div>
    </article>
  );
}
