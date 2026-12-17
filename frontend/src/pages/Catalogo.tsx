import { useEffect, useState, type FormEvent } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import { ApiError } from '../api/client';
import { listarPropiedadesApi } from '../api/propiedades';
import type {
  EstadoPropiedad,
  Moneda,
  Operacion,
  OrdenCatalogo,
  PaginaDto,
  PropiedadCardDto,
  TipoPropiedad,
} from '../api/types';
import { AlertError } from '../components/AlertError';
import { AlertInfo } from '../components/AlertInfo';
import { FieldError } from '../components/FieldError';
import { Pagination } from '../components/Pagination';
import { PropiedadCard } from '../components/PropiedadCard';
import { Spinner } from '../components/Spinner';
import { useAuth } from '../auth/AuthContext';
import { validarFiltrosCatalogo } from '../lib/validators';

export function Catalogo() {
  const { usuario } = useAuth();
  const [searchParams, setSearchParams] = useSearchParams();

  // Estado del formulario de filtros sincronizado con query string
  const [operacion, setOperacion] = useState<Operacion | ''>(() => (searchParams.get('operacion') as Operacion) || '');
  const [tipo, setTipo] = useState<TipoPropiedad | ''>(() => (searchParams.get('tipo') as TipoPropiedad) || '');
  const [estado, setEstado] = useState<EstadoPropiedad | ''>(() => (searchParams.get('estado') as EstadoPropiedad) || '');
  const [moneda, setMoneda] = useState<Moneda | ''>(() => (searchParams.get('moneda') as Moneda) || '');
  const [cantHabitaciones, setCantHabitaciones] = useState(() => searchParams.get('cantHabitaciones') || '');
  const [precioMin, setPrecioMin] = useState(() => searchParams.get('precioMin') || '');
  const [precioMax, setPrecioMax] = useState(() => searchParams.get('precioMax') || '');
  const [orden, setOrden] = useState<OrdenCatalogo>(() => (searchParams.get('orden') as OrdenCatalogo) || 'RECIENTES');

  const [datos, setDatos] = useState<PaginaDto<PropiedadCardDto> | null>(null);
  const [cargando, setCargando] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [erroresCampos, setErroresCampos] = useState<Record<string, string>>({});
  const [filtrosMovil, setFiltrosMovil] = useState(false);

  const page = Number(searchParams.get('page') || '0') || 0;
  const ordenActivo = (searchParams.get('orden') as OrdenCatalogo) || 'RECIENTES';
  const monedaActiva = (searchParams.get('moneda') as Moneda) || '';

  useEffect(() => {
    let activo = true;
    setCargando(true);
    setError(null);

    listarPropiedadesApi({
      operacion: (searchParams.get('operacion') as Operacion) || '',
      tipo: (searchParams.get('tipo') as TipoPropiedad) || '',
      estado: usuario ? ((searchParams.get('estado') as EstadoPropiedad) || '') : '',
      moneda: (searchParams.get('moneda') as Moneda) || '',
      cantHabitaciones: searchParams.get('cantHabitaciones') || '',
      precioMin: searchParams.get('precioMin') || '',
      precioMax: searchParams.get('precioMax') || '',
      orden: (searchParams.get('orden') as OrdenCatalogo) || 'RECIENTES',
      page,
      size: 16,
    })
      .then((res) => {
        if (activo) setDatos(res);
      })
      .catch((err) => {
        if (!activo) return;
        if (err instanceof ApiError) {
          setError(err.mensaje);
          setErroresCampos(err.erroresPorCampo);
        } else {
          setError('Ocurrió un error inesperado. Intente nuevamente');
        }
      })
      .finally(() => {
        if (activo) setCargando(false);
      });

    return () => {
      activo = false;
    };
  }, [searchParams, page, usuario]);

  function aplicarFiltros(e?: FormEvent) {
    if (e) e.preventDefault();
    const errs = validarFiltrosCatalogo(precioMin, precioMax);
    setErroresCampos(errs);
    if (Object.keys(errs).length > 0) {
      setError(Object.values(errs)[0]);
      return;
    }
    setError(null);
    const next = new URLSearchParams();
    if (operacion) next.set('operacion', operacion);
    if (tipo) next.set('tipo', tipo);
    if (estado) next.set('estado', estado);
    if (moneda) next.set('moneda', moneda);
    if (cantHabitaciones) next.set('cantHabitaciones', cantHabitaciones);
    if (precioMin.trim()) next.set('precioMin', precioMin.trim());
    if (precioMax.trim()) next.set('precioMax', precioMax.trim());
    if (orden && orden !== 'RECIENTES') next.set('orden', orden);
    setSearchParams(next);
    setFiltrosMovil(false);
  }

  function limpiarFiltros() {
    setOperacion('');
    setTipo('');
    setEstado('');
    setMoneda('');
    setCantHabitaciones('');
    setPrecioMin('');
    setPrecioMax('');
    setOrden('RECIENTES');
    setErroresCampos({});
    setError(null);
    setSearchParams(new URLSearchParams());
  }

  function cambiarPagina(nueva: number) {
    const next = new URLSearchParams(searchParams);
    next.set('page', String(nueva));
    setSearchParams(next);
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }

  const mostrarAvisoMonedas =
    (ordenActivo === 'PRECIO_DESC' || ordenActivo === 'PRECIO_ASC') && !monedaActiva;

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-slate-900">Catálogo de propiedades</h1>
          <p className="text-sm text-slate-500">
            {usuario ? 'Cartera interna de RE\\MIN — Santa Fe Capital' : 'Propiedades disponibles en RE\\MIN — Santa Fe Capital'}
          </p>
        </div>
        {usuario && (
          <Link to="/propiedades/nueva" className="btn-primary">
            + Añadir propiedad
          </Link>
        )}
      </div>

      {/* Filtros superiores */}
      <form onSubmit={aplicarFiltros} className="card flex flex-wrap items-end gap-3 p-4">
        <div className="min-w-[160px] flex-1">
          <label htmlFor="f-op" className="label">
            Operación
          </label>
          <select id="f-op" className="input" value={operacion} onChange={(e) => setOperacion(e.target.value as Operacion | '')}>
            <option value="">Todas</option>
            <option value="VENTA">Venta</option>
            <option value="ALQUILER">Alquiler</option>
          </select>
        </div>
        <div className="min-w-[160px] flex-1">
          <label htmlFor="f-tipo" className="label">
            Tipo de propiedad
          </label>
          <select id="f-tipo" className="input" value={tipo} onChange={(e) => setTipo(e.target.value as TipoPropiedad | '')}>
            <option value="">Todos</option>
            <option value="CASA">Casa</option>
            <option value="DEPARTAMENTO">Departamento</option>
          </select>
        </div>
        <div className="flex gap-2">
          <button type="submit" className="btn-primary">
            Buscar
          </button>
          <button
            type="button"
            className="btn-secondary lg:hidden"
            onClick={() => setFiltrosMovil((v) => !v)}
          >
            {filtrosMovil ? 'Ocultar filtros' : 'Más filtros'}
          </button>
        </div>
      </form>

      <div className="grid grid-cols-1 gap-6 lg:grid-cols-12">
        {/* Filtros laterales */}
        <aside className={`lg:col-span-3 ${filtrosMovil ? 'block' : 'hidden lg:block'}`}>
          <form onSubmit={aplicarFiltros} className="card space-y-4 p-4">
            <h2 className="text-sm font-semibold uppercase tracking-wider text-slate-700">Filtros avanzados</h2>

            <div>
              <label htmlFor="f-orden" className="label">
                Ordenar por
              </label>
              <select
                id="f-orden"
                className="input"
                value={orden}
                onChange={(e) => setOrden(e.target.value as OrdenCatalogo)}
              >
                <option value="RECIENTES">Subidas recientemente</option>
                <option value="PRECIO_DESC">Precio alto a bajo</option>
                <option value="PRECIO_ASC">Precio bajo a alto</option>
              </select>
            </div>

            <div>
              <label htmlFor="f-moneda" className="label">
                Moneda
              </label>
              <select id="f-moneda" className="input" value={moneda} onChange={(e) => setMoneda(e.target.value as Moneda | '')}>
                <option value="">Todas (ARS y USD)</option>
                <option value="USD">USD</option>
                <option value="ARS">ARS</option>
              </select>
            </div>

            <div className="grid grid-cols-2 gap-2">
              <div>
                <label htmlFor="f-min" className="label">
                  Precio mín.
                </label>
                <input
                  id="f-min"
                  type="number"
                  min="1"
                  step="any"
                  className={`input ${erroresCampos.precioMin ? 'input-error' : ''}`}
                  value={precioMin}
                  onChange={(e) => setPrecioMin(e.target.value)}
                  placeholder="Desde"
                />
              </div>
              <div>
                <label htmlFor="f-max" className="label">
                  Precio máx.
                </label>
                <input
                  id="f-max"
                  type="number"
                  min="1"
                  step="any"
                  className={`input ${erroresCampos.precioMax ? 'input-error' : ''}`}
                  value={precioMax}
                  onChange={(e) => setPrecioMax(e.target.value)}
                  placeholder="Hasta"
                />
              </div>
            </div>
            <FieldError mensaje={erroresCampos.precioMin || erroresCampos.precioMax} />

            <div>
              <label htmlFor="f-hab" className="label">
                Dormitorios
              </label>
              <select
                id="f-hab"
                className="input"
                value={cantHabitaciones}
                onChange={(e) => setCantHabitaciones(e.target.value)}
              >
                <option value="">Cualquiera</option>
                {[1, 2, 3, 4, 5].map((n) => (
                  <option key={n} value={n}>
                    {n} {n === 1 ? 'dormitorio' : 'dormitorios'}
                  </option>
                ))}
              </select>
            </div>

            {usuario && (
              <div>
                <label htmlFor="f-estado" className="label">
                  Estado
                </label>
                <select
                  id="f-estado"
                  className="input"
                  value={estado}
                  onChange={(e) => setEstado(e.target.value as EstadoPropiedad | '')}
                >
                  <option value="">Activas y archivadas</option>
                  <option value="ACTIVA">Activa</option>
                  <option value="ARCHIVADA">Archivada</option>
                  <option value="VENDIDA">Vendida</option>
                </select>
              </div>
            )}

            <div className="flex flex-col gap-2 pt-2">
              <button type="submit" className="btn-primary w-full">
                Aplicar filtros
              </button>
              <button type="button" className="btn-secondary w-full" onClick={limpiarFiltros}>
                Limpiar
              </button>
            </div>
          </form>
        </aside>

        {/* Resultados */}
        <section className="space-y-4 lg:col-span-9">
          <AlertError mensaje={error} />

          {mostrarAvisoMonedas && (
            <AlertInfo
              variant="warning"
              mensaje="Se están ordenando precios en ARS y USD juntos; filtre por moneda para una comparación precisa"
            />
          )}

          {cargando ? (
            <Spinner texto="Cargando propiedades..." />
          ) : !datos || datos.contenido.length === 0 ? (
            <div className="card p-10 text-center text-slate-500">No se encontraron propiedades</div>
          ) : (
            <>
              <div className="grid grid-cols-1 gap-5 sm:grid-cols-2 md:grid-cols-3 xl:grid-cols-4">
                {datos.contenido.map((prop) => (
                  <PropiedadCard key={prop.id} propiedad={prop} />
                ))}
              </div>
              <Pagination
                pagina={datos.pagina}
                totalPaginas={datos.totalPaginas}
                totalElementos={datos.totalElementos}
                tamanio={datos.tamanio}
                onChange={cambiarPagina}
              />
            </>
          )}
        </section>
      </div>
    </div>
  );
}
