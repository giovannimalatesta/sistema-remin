import { Link } from 'react-router-dom';

export function NotFound() {
  return (
    <div className="mx-auto max-w-md py-16 text-center">
      <div className="card space-y-4 p-8">
        <div className="text-4xl font-bold text-slate-400">404</div>
        <h1 className="text-xl font-bold text-slate-900">Página no encontrada</h1>
        <p className="text-sm text-slate-600">La ruta solicitada no existe en el sistema.</p>
        <Link to="/catalogo" className="btn-primary inline-flex">
          Ir al catálogo
        </Link>
      </div>
    </div>
  );
}
