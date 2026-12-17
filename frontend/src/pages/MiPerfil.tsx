import { useEffect, useState, type FormEvent } from 'react';
import { Link } from 'react-router-dom';
import { actualizarPerfilApi, getPerfilApi } from '../api/auth';
import { ApiError } from '../api/client';
import type { EmpleadoDetalleDto } from '../api/types';
import { useAuth } from '../auth/AuthContext';
import { AlertError } from '../components/AlertError';
import { AlertInfo } from '../components/AlertInfo';
import { FieldError } from '../components/FieldError';
import { Spinner } from '../components/Spinner';
import { archivoUrl } from '../lib/archivoUrl';
import { formatFecha, iniciales } from '../lib/format';
import { validarArchivoImagen, validarPerfil } from '../lib/validators';

export function MiPerfil() {
  const { actualizarUsuario } = useAuth();
  const [perfil, setPerfil] = useState<EmpleadoDetalleDto | null>(null);
  const [nombre, setNombre] = useState('');
  const [apellido, setApellido] = useState('');
  const [telefono, setTelefono] = useState('');
  const [email, setEmail] = useState('');
  const [descripcionPersonal, setDescripcionPersonal] = useState('');
  const [foto, setFoto] = useState<File | null>(null);
  const [preview, setPreview] = useState<string | null>(null);
  const [eliminarFoto, setEliminarFoto] = useState(false);

  const [cargando, setCargando] = useState(true);
  const [guardando, setGuardando] = useState(false);
  const [errores, setErrores] = useState<Record<string, string>>({});
  const [errorGlobal, setErrorGlobal] = useState<string | null>(null);
  const [exito, setExito] = useState<string | null>(null);

  useEffect(() => {
    let activo = true;
    getPerfilApi()
      .then((p) => {
        if (!activo) return;
        setPerfil(p);
        setNombre(p.nombre);
        setApellido(p.apellido);
        setTelefono(p.telefono ?? '');
        setEmail(p.email);
        setDescripcionPersonal(p.descripcionPersonal ?? '');
      })
      .catch((err) => {
        if (activo) setErrorGlobal(err instanceof ApiError ? err.mensaje : 'No se pudo cargar su perfil');
      })
      .finally(() => {
        if (activo) setCargando(false);
      });
    return () => {
      activo = false;
    };
  }, []);

  useEffect(() => {
    if (!foto) {
      setPreview(null);
      return;
    }
    const url = URL.createObjectURL(foto);
    setPreview(url);
    return () => URL.revokeObjectURL(url);
  }, [foto]);

  function handleFile(file?: File) {
    if (!file) return;
    const err = validarArchivoImagen(file);
    if (err) {
      setErrores((p) => ({ ...p, foto: err }));
      return;
    }
    setErrores((p) => ({ ...p, foto: '' }));
    setFoto(file);
    setEliminarFoto(false);
  }

  async function handleSubmit(e: FormEvent) {
    e.preventDefault();
    setErrorGlobal(null);
    setExito(null);
    const errs = validarPerfil({ nombre, apellido, telefono, email, descripcionPersonal });
    setErrores(errs);
    if (Object.keys(errs).length > 0) {
      setErrorGlobal('Hay errores en los datos ingresados. Revise los campos marcados');
      return;
    }
    setGuardando(true);
    try {
      const res = await actualizarPerfilApi(
        {
          nombre: nombre.trim(),
          apellido: apellido.trim(),
          telefono: telefono.trim(),
          email: email.trim(),
          descripcionPersonal: descripcionPersonal.trim(),
          eliminarFoto,
        },
        foto
      );
      setPerfil(res.empleado);
      setFoto(null);
      setEliminarFoto(false);
      setExito(res.mensaje);
      actualizarUsuario({
        id: res.empleado.id,
        nombre: res.empleado.nombre,
        apellido: res.empleado.apellido,
        username: res.empleado.username,
        email: res.empleado.email,
        rol: res.empleado.rol,
        fotoPerfil: res.empleado.fotoPerfil,
      });
    } catch (err) {
      if (err instanceof ApiError) {
        setErrorGlobal(err.mensaje);
        setErrores(err.erroresPorCampo);
      } else {
        setErrorGlobal('Ocurrió un error inesperado. Intente nuevamente');
      }
    } finally {
      setGuardando(false);
    }
  }

  if (cargando) return <Spinner texto="Cargando perfil..." />;
  if (!perfil) return <AlertError mensaje={errorGlobal} />;

  const fotoActual = preview ?? (eliminarFoto ? null : archivoUrl(perfil.fotoPerfil));

  return (
    <div className="mx-auto max-w-3xl space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h1 className="text-2xl font-bold text-slate-900">Mi perfil</h1>
          <p className="text-sm text-slate-500">Actualice sus datos personales y de contacto</p>
        </div>
        <Link to="/perfil/clave" className="btn-secondary">
          Cambiar contraseña
        </Link>
      </div>

      <form onSubmit={handleSubmit} className="card space-y-6 p-6" noValidate>
        <AlertError mensaje={errorGlobal} />
        <AlertInfo mensaje={exito} variant="success" />

        {/* Foto de perfil */}
        <div className="flex flex-wrap items-center gap-4">
          {fotoActual ? (
            <img src={fotoActual} alt="Perfil" className="h-20 w-20 rounded-full object-cover ring-2 ring-slate-200" />
          ) : (
            <div className="flex h-20 w-20 items-center justify-center rounded-full bg-emerald-700 text-2xl font-bold text-white">
              {iniciales(nombre, apellido)}
            </div>
          )}
          <div className="space-y-1.5">
            <div className="flex flex-wrap gap-2">
              <label className="btn-secondary cursor-pointer text-xs">
                Cambiar foto
                <input
                  type="file"
                  accept=".jpg,.jpeg,.png,.webp,image/jpeg,image/png,image/webp"
                  className="hidden"
                  onChange={(e) => handleFile(e.target.files?.[0])}
                />
              </label>
              {(perfil.fotoPerfil || foto) && !eliminarFoto && (
                <button
                  type="button"
                  className="btn-secondary text-xs text-red-600"
                  onClick={() => {
                    setFoto(null);
                    setEliminarFoto(true);
                  }}
                >
                  Quitar foto
                </button>
              )}
            </div>
            <FieldError mensaje={errores.foto} />
          </div>
        </div>

        {/* Campos editables */}
        <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
          <div>
            <label htmlFor="p-nombre" className="label">
              Nombre *
            </label>
            <input
              id="p-nombre"
              className={`input ${errores.nombre ? 'input-error' : ''}`}
              value={nombre}
              onChange={(e) => setNombre(e.target.value)}
            />
            <FieldError mensaje={errores.nombre} />
          </div>
          <div>
            <label htmlFor="p-apellido" className="label">
              Apellido *
            </label>
            <input
              id="p-apellido"
              className={`input ${errores.apellido ? 'input-error' : ''}`}
              value={apellido}
              onChange={(e) => setApellido(e.target.value)}
            />
            <FieldError mensaje={errores.apellido} />
          </div>
          <div>
            <label htmlFor="p-email" className="label">
              Email *
            </label>
            <input
              id="p-email"
              type="email"
              className={`input ${errores.email ? 'input-error' : ''}`}
              value={email}
              onChange={(e) => setEmail(e.target.value)}
            />
            <FieldError mensaje={errores.email} />
          </div>
          <div>
            <label htmlFor="p-tel" className="label">
              Teléfono
            </label>
            <input
              id="p-tel"
              className={`input ${errores.telefono ? 'input-error' : ''}`}
              value={telefono}
              onChange={(e) => setTelefono(e.target.value)}
            />
            <FieldError mensaje={errores.telefono} />
          </div>
          <div className="sm:col-span-2">
            <label htmlFor="p-desc" className="label">
              Descripción personal ({descripcionPersonal.length}/500)
            </label>
            <textarea
              id="p-desc"
              rows={3}
              maxLength={500}
              className={`input ${errores.descripcionPersonal ? 'input-error' : ''}`}
              value={descripcionPersonal}
              onChange={(e) => setDescripcionPersonal(e.target.value)}
            />
            <FieldError mensaje={errores.descripcionPersonal} />
          </div>
        </div>

        {/* Datos no editables */}
        <div className="grid grid-cols-2 gap-3 rounded-xl bg-slate-50 p-4 text-sm sm:grid-cols-3">
          <div>
            <span className="block text-xs text-slate-500">Usuario</span>
            <strong className="text-slate-800">{perfil.username}</strong>
          </div>
          <div>
            <span className="block text-xs text-slate-500">Documento</span>
            <strong className="text-slate-800">
              {perfil.tipoDocumento} {perfil.documento}
            </strong>
          </div>
          <div>
            <span className="block text-xs text-slate-500">Rol</span>
            <strong className="text-slate-800">{perfil.rol}</strong>
          </div>
          <div>
            <span className="block text-xs text-slate-500">Estado</span>
            <strong className="text-slate-800">{perfil.estado}</strong>
          </div>
          <div>
            <span className="block text-xs text-slate-500">Fecha de ingreso</span>
            <strong className="text-slate-800">{formatFecha(perfil.fechaIngreso)}</strong>
          </div>
        </div>

        <div className="flex justify-end">
          <button type="submit" className="btn-primary" disabled={guardando}>
            {guardando ? 'Guardando...' : 'Guardar cambios'}
          </button>
        </div>
      </form>
    </div>
  );
}
