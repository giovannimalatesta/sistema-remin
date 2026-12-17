import { useState } from 'react';
import { Link, NavLink, useNavigate } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext';
import { archivoUrl } from '../lib/archivoUrl';
import { iniciales } from '../lib/format';

export function Navbar() {
  const { usuario, logout } = useAuth();
  const navigate = useNavigate();
  const [menuAbierto, setMenuAbierto] = useState(false);

  const avatar = usuario ? archivoUrl(usuario.fotoPerfil) : null;
  const linkClass = ({ isActive }: { isActive: boolean }) =>
    `rounded-lg px-3 py-2 text-sm font-medium transition ${
      isActive ? 'bg-emerald-700 text-white' : 'text-slate-200 hover:bg-slate-800 hover:text-white'
    }`;

  function handleLogout() {
    logout();
    navigate('/login', { replace: true });
  }

  return (
    <header className="sticky top-0 z-40 border-b border-slate-800 bg-slate-900 text-white shadow-sm">
      <div className="mx-auto flex max-w-7xl items-center justify-between px-4 py-3 sm:px-6">
        <div className="flex items-center gap-6">
          <Link to="/catalogo" className="flex items-center gap-2">
            <span className="font-display text-xl font-bold tracking-widest text-gold-400">RE\MIN</span>
            <span className="hidden text-xs uppercase tracking-wider text-slate-400 sm:inline">Santa Fe</span>
          </Link>

          <nav className="hidden items-center gap-1 md:flex">
            <NavLink to="/catalogo" className={linkClass}>
              Catálogo
            </NavLink>
            {usuario && (
              <NavLink to="/propiedades/nueva" className={linkClass}>
                Añadir propiedad
              </NavLink>
            )}
            {usuario?.rol === 'GERENTE' && (
              <NavLink to="/personal" className={linkClass}>
                Personal
              </NavLink>
            )}
          </nav>
        </div>

        <div className="hidden items-center gap-3 md:flex">
          {usuario ? (
            <>
              <NavLink
                to="/perfil"
                className="flex items-center gap-2.5 rounded-lg px-2.5 py-1.5 text-sm text-slate-200 transition hover:bg-slate-800"
              >
                {avatar ? (
                  <img src={avatar} alt={usuario.username} className="h-8 w-8 rounded-full object-cover ring-1 ring-slate-600" />
                ) : (
                  <span className="flex h-8 w-8 items-center justify-center rounded-full bg-emerald-700 text-xs font-bold text-white">
                    {iniciales(usuario.nombre, usuario.apellido)}
                  </span>
                )}
                <div className="text-left leading-tight">
                  <div className="font-medium text-white">
                    {usuario.nombre} {usuario.apellido}
                  </div>
                  <div className="text-[11px] uppercase tracking-wider text-gold-400">{usuario.rol}</div>
                </div>
              </NavLink>
              <button
                type="button"
                onClick={handleLogout}
                className="rounded-lg border border-slate-700 px-3 py-1.5 text-xs font-medium text-slate-200 transition hover:bg-slate-800 hover:text-white"
              >
                Cerrar sesión
              </button>
            </>
          ) : (
            <Link to="/login" className="btn-primary text-xs">
              Iniciar sesión
            </Link>
          )}
        </div>

        <button
          type="button"
          onClick={() => setMenuAbierto((v) => !v)}
          className="rounded-lg p-2 text-slate-200 hover:bg-slate-800 md:hidden"
          aria-label="Abrir menú"
        >
          <svg className="h-6 w-6" fill="none" stroke="currentColor" strokeWidth={2} viewBox="0 0 24 24">
            {menuAbierto ? (
              <path strokeLinecap="round" strokeLinejoin="round" d="M6 18L18 6M6 6l12 12" />
            ) : (
              <path strokeLinecap="round" strokeLinejoin="round" d="M4 6h16M4 12h16M4 18h16" />
            )}
          </svg>
        </button>
      </div>

      {menuAbierto && (
        <div className="border-t border-slate-800 bg-slate-900 px-4 py-3 md:hidden">
          <div className="flex flex-col gap-1">
            <NavLink to="/catalogo" className={linkClass} onClick={() => setMenuAbierto(false)}>
              Catálogo
            </NavLink>
            {usuario ? (
              <>
                <NavLink to="/propiedades/nueva" className={linkClass} onClick={() => setMenuAbierto(false)}>
                  Añadir propiedad
                </NavLink>
                {usuario.rol === 'GERENTE' && (
                  <NavLink to="/personal" className={linkClass} onClick={() => setMenuAbierto(false)}>
                    Personal
                  </NavLink>
                )}
                <NavLink to="/perfil" className={linkClass} onClick={() => setMenuAbierto(false)}>
                  Mi Perfil ({usuario.username})
                </NavLink>
                <button
                  type="button"
                  onClick={handleLogout}
                  className="mt-2 rounded-lg border border-slate-700 px-3 py-2 text-left text-sm font-medium text-slate-200 hover:bg-slate-800"
                >
                  Cerrar sesión
                </button>
              </>
            ) : (
              <Link
                to="/login"
                onClick={() => setMenuAbierto(false)}
                className="btn-primary mt-2 w-full justify-center"
              >
                Iniciar sesión
              </Link>
            )}
          </div>
        </div>
      )}
    </header>
  );
}
