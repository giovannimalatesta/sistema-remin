import { useEffect, useState, type FormEvent } from 'react';
import { Link, useLocation, useSearchParams } from 'react-router-dom';
import { ApiError } from '../api/client';
import { listarEmpleadosApi } from '../api/empleados';
import type { EmpleadoResumenDto, PaginaDto } from '../api/types';
import { AlertError } from '../components/AlertError';
import { AlertInfo } from '../components/AlertInfo';
import { Pagination } from '../components/Pagination';
import { Spinner } from '../components/Spinner';
import { archivoUrl } from '../lib/archivoUrl';
import { iniciales } from '../lib/format';

export function EmpleadosLista() {
  const [searchParams, setSearchParams] = useSearchParams();
  const location = useLocation();
  const exito = (location.state as { exito?: string } | null)?.exito ?? null;

  const [nombre, setNombre] = useState(() => searchParams.get('nombre') || '');
  const [apellido, setApellido] = useState(() => searchParams.get('apellido') || '');
  const [email, setEmail] = useState(() => searchParams.get('email') || '');
  const [username, setUsername] = useState(() => searchParams.get('username') || '');

  const [datos, setDatos] = useState<PaginaDto<EmpleadoResumenDto> | null>(null);
  const [cargando, setCargando] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const page = Number(searchParams.get('page') || '0') || 0;

  useEffect(() => {
    let activo = true;
    setCargando(true);
    setError(null);
    listarEmpleadosApi({
      nombre: searchParams.get('nombre') || '',
      apellido: searchParams.get('apellido') || '',
      email: searchParams.get('email') || '',
      username: searchParams.get('username') || '',
      page,
      size: 20,
    })
      .then((res) => {
        if (activo) setDatos(res);
      })
      .catch((err) => {
        if (activo) setError(err instanceof ApiError ? err.mensaje : 'No se pudieron cargar los empleados');
      })
      .finally(() => {
        if (activo) setCargando(false);
      });
    return () => {
      activo = false;
    };
  }, [searchParams, page]);

  function buscar(e: FormEvent) {
    e.preventDefault();
    const next = new URLSearchParams();
    if (nombre.trim()) next.set('nombre', nombre.trim());
    if (apellido.trim()) next.set('apellido', apellido.trim());
    if (email.trim()) next.set('email', email.trim());
    if (username.trim()) next.set('username', username.trim());
    setSearchParams(next);
  }

  function limpiar() {
    setNombre('');
    setApellido('');
    setEmail('');
    setUsername('');
    setSearchParams(new URLSearchParams());
  }

  function cambiarPagina(nueva: number) {
    const next = new URLSearchParams(searchParams);
    next.set('page', String(nueva));
    setSearchParams(next);
  }

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-slate-900">Gestión de personal</h1>
          <p className="text-sm text-slate-500">Administración de usuarios internos de RE\MIN</p>
        </div>
        <Link to="/personal/nuevo" className="btn-primary">
          + Nuevo empleado
        </Link>
      </div>

      <AlertInfo mensaje={exito} variant="success" />
      <AlertError mensaje={error} />

      <form onSubmit={buscar} className="card grid grid-cols-1 gap-3 p-4 sm:grid-cols-2 lg:grid-cols-5">
        <input className="input" placeholder="Nombre" value={nombre} onChange={(e) => setNombre(e.target.value)} />
        <input className="input" placeholder="Apellido" value={apellido} onChange={(e) => setApellido(e.target.value)} />
        <input className="input" placeholder="Email" value={email} onChange={(e) => setEmail(e.target.value)} />
        <input className="input" placeholder="Usuario" value={username} onChange={(e) => setUsername(e.target.value)} />
        <div className="flex gap-2">
          <button type="submit" className="btn-primary flex-1">
            Buscar
          </button>
          <button type="button" className="btn-secondary" onClick={limpiar}>
            Limpiar
          </button>
        </div>
      </form>

      {cargando ? (
        <Spinner texto="Cargando personal..." />
      ) : !datos || datos.contenido.length === 0 ? (
        <div className="card p-10 text-center text-slate-500">No se encontraron empleados</div>
      ) : (
        <div className="card overflow-x-auto">
          <table className="w-full text-left text-sm">
            <thead className="border-b border-slate-200 bg-slate-50 text-xs uppercase text-slate-600">
              <tr>
                <th className="px-4 py-3">Empleado</th>
                <th className="px-4 py-3">Usuario</th>
                <th className="px-4 py-3">Email</th>
                <th className="px-4 py-3">Rol</th>
                <th className="px-4 py-3">Estado</th>
                <th className="px-4 py-3 text-right">Acciones</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {datos.contenido.map((emp) => {
                const avatar = archivoUrl(emp.fotoPerfil);
                return (
                  <tr key={emp.id} className="hover:bg-slate-50">
                    <td className="px-4 py-3">
                      <div className="flex items-center gap-3">
                        {avatar ? (
                          <img src={avatar} alt="" className="h-9 w-9 rounded-full object-cover" />
                        ) : (
                          <span className="flex h-9 w-9 items-center justify-center rounded-full bg-slate-800 text-xs font-bold text-white">
                            {iniciales(emp.nombre, emp.apellido)}
                          </span>
                        )}
                        <span className="font-medium text-slate-900">
                          {emp.apellido}, {emp.nombre}
                        </span>
                      </div>
                    </td>
                    <td className="px-4 py-3 text-slate-700">{emp.username}</td>
                    <td className="px-4 py-3 text-slate-600">{emp.email}</td>
                    <td className="px-4 py-3">
                      <span className="rounded-full bg-slate-100 px-2.5 py-0.5 text-xs font-semibold text-slate-700">
                        {emp.rol}
                      </span>
                    </td>
                    <td className="px-4 py-3">
                      <span
                        className={`rounded-full px-2.5 py-0.5 text-xs font-semibold ${
                          emp.estado === 'ACTIVO' ? 'bg-emerald-100 text-emerald-800' : 'bg-red-100 text-red-700'
                        }`}
                      >
                        {emp.estado}
                      </span>
                    </td>
                    <td className="whitespace-nowrap px-4 py-3 text-right">
                      <div className="inline-flex gap-2">
                        <Link to={`/personal/${emp.id}`} className="text-xs font-semibold text-emerald-700 hover:underline">
                          Ver detalle
                        </Link>
                        <Link to={`/personal/${emp.id}/editar`} className="text-xs font-semibold text-slate-700 hover:underline">
                          Modificar
                        </Link>
                        <Link to={`/personal/${emp.id}/estado`} className="text-xs font-semibold text-amber-700 hover:underline">
                          Estado
                        </Link>
                      </div>
                    </td>
                  </tr>
                );
              })}
            </tbody>
          </table>
          <div className="px-4 pb-4">
            <Pagination
              pagina={datos.pagina}
              totalPaginas={datos.totalPaginas}
              totalElementos={datos.totalElementos}
              tamanio={datos.tamanio}
              onChange={cambiarPagina}
            />
          </div>
        </div>
      )}
    </div>
  );
}
