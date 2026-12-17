import { useEffect, useState } from 'react';
import { Link, useLocation, useParams } from 'react-router-dom';
import { ApiError } from '../api/client';
import { obtenerPropiedadApi } from '../api/propiedades';
import type { PropiedadDetalleDto } from '../api/types';
import { AlertError } from '../components/AlertError';
import { AlertInfo } from '../components/AlertInfo';
import { Spinner } from '../components/Spinner';
import { useAuth } from '../auth/AuthContext';
import { archivoUrl } from '../lib/archivoUrl';
import { formatFecha, formatPrecio, labelEstadoProp, labelOperacion, labelTipo } from '../lib/format';

export function PropiedadDetalle() {
  const { usuario } = useAuth();
  const { id } = useParams();
  const location = useLocation();
  const exito = (location.state as { exito?: string } | null)?.exito ?? null;

  const [prop, setProp] = useState<PropiedadDetalleDto | null>(null);
  const [fotoActiva, setFotoActiva] = useState<string | null>(null);
  const [cargando, setCargando] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (!id) return;
    let activo = true;
    setCargando(true);
    obtenerPropiedadApi(id)
      .then((p) => {
        if (!activo) return;
        setProp(p);
        setFotoActiva(p.fotoPrincipal ?? p.imagenes[0]?.ruta ?? null);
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

  if (cargando) return <Spinner texto="Cargando propiedad..." />;

  if (error || !prop) {
    return (
      <div className="mx-auto max-w-2xl space-y-4">
        <AlertError mensaje={error ?? 'La propiedad no existe'} />
        <Link to="/catalogo" className="btn-secondary">
          Volver al catálogo
        </Link>
      </div>
    );
  }

  const urlPrincipal = archivoUrl(fotoActiva);

  return (
    <div className="mx-auto max-w-5xl space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <Link to="/catalogo" className="text-sm font-medium text-emerald-700 hover:underline">
            ← Volver al catálogo
          </Link>
          <h1 className="mt-1 text-2xl font-bold text-slate-900">{prop.direccion}</h1>
        </div>
        {usuario && (
          <div className="flex flex-wrap gap-2">
            <Link to={`/propiedades/${prop.id}/historial`} className="btn-secondary">
              Consultar historial de propiedad
            </Link>
            <Link to={`/propiedades/${prop.id}/editar`} className="btn-primary">
              Modificar propiedad
            </Link>
          </div>
        )}
      </div>

      <AlertInfo mensaje={exito} variant="success" />

      <div className="grid grid-cols-1 gap-6 lg:grid-cols-12">
        {/* Galería */}
        <div className="space-y-3 lg:col-span-7">
          <div className="card overflow-hidden bg-slate-200">
            {urlPrincipal ? (
              <img src={urlPrincipal} alt={prop.direccion} className="aspect-[16/10] w-full object-cover" />
            ) : (
              <div className="flex aspect-[16/10] items-center justify-center text-slate-500">Sin foto</div>
            )}
          </div>
          {prop.imagenes.length > 1 && (
            <div className="grid grid-cols-4 gap-2 sm:grid-cols-5">
              {prop.imagenes.map((img) => {
                const u = archivoUrl(img.ruta);
                const activa = img.ruta === fotoActiva;
                return (
                  <button
                    key={img.id}
                    type="button"
                    onClick={() => setFotoActiva(img.ruta)}
                    className={`overflow-hidden rounded-lg border-2 transition ${
                      activa ? 'border-emerald-600' : 'border-transparent opacity-80 hover:opacity-100'
                    }`}
                  >
                    {u && <img src={u} alt="" className="aspect-[4/3] w-full object-cover" />}
                  </button>
                );
              })}
            </div>
          )}
        </div>

        {/* Ficha */}
        <div className="card space-y-4 p-6 lg:col-span-5">
          <div className="flex flex-wrap items-center gap-2">
            <span className="rounded-full bg-slate-900 px-3 py-1 text-xs font-semibold uppercase text-white">
              {labelOperacion(prop.operacion)}
            </span>
            <span className="rounded-full bg-emerald-100 px-3 py-1 text-xs font-semibold text-emerald-800">
              {labelEstadoProp(prop.estado)}
            </span>
            {prop.destacada && (
              <span className="rounded-full bg-amber-400 px-3 py-1 text-xs font-bold text-slate-900">★ Destacada</span>
            )}
          </div>

          <div className="text-3xl font-bold text-slate-900">{formatPrecio(prop.precio, prop.moneda)}</div>

          <dl className="grid grid-cols-2 gap-3 border-y border-slate-100 py-4 text-sm">
            <div>
              <dt className="text-slate-500">Tipo</dt>
              <dd className="font-semibold text-slate-900">{labelTipo(prop.tipo)}</dd>
            </div>
            <div>
              <dt className="text-slate-500">Moneda</dt>
              <dd className="font-semibold text-slate-900">{prop.moneda}</dd>
            </div>
            <div>
              <dt className="text-slate-500">Dormitorios</dt>
              <dd className="font-semibold text-slate-900">{prop.cantHabitaciones}</dd>
            </div>
            <div>
              <dt className="text-slate-500">Cocheras</dt>
              <dd className="font-semibold text-slate-900">{prop.cantCocheras}</dd>
            </div>
            <div>
              <dt className="text-slate-500">Fecha de publicación</dt>
              <dd className="font-semibold text-slate-900">{formatFecha(prop.fechaPublicacion)}</dd>
            </div>
            <div>
              <dt className="text-slate-500">Cargada por</dt>
              <dd className="font-semibold text-slate-900">{prop.creador.nombreCompleto}</dd>
            </div>
          </dl>

          <div>
            <h2 className="text-sm font-semibold text-slate-700">Descripción</h2>
            <p className="mt-1 whitespace-pre-line text-sm leading-relaxed text-slate-600">{prop.descripcion}</p>
          </div>
        </div>
      </div>
    </div>
  );
}
