import { Link } from 'react-router-dom';

export function NoAutorizado() {
  return (
    <div className="mx-auto max-w-md py-16 text-center">
      <div className="card space-y-4 p-8">
        <div className="text-4xl font-bold text-red-600">403</div>
        <h1 className="text-xl font-bold text-slate-900">Acceso restringido</h1>
        <p className="text-sm text-slate-600">No tiene permisos para acceder a esta sección</p>
        <Link to="/catalogo" className="btn-primary inline-flex">
          Volver al catálogo
        </Link>
      </div>
    </div>
  );
}
