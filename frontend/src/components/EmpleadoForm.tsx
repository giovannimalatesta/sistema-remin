import { useEffect, useState } from 'react';
import { archivoUrl } from '../lib/archivoUrl';
import { iniciales } from '../lib/format';
import { validarArchivoImagen, type EmpleadoFormValues } from '../lib/validators';
import { FieldError } from './FieldError';

export function EmpleadoForm({
  values,
  errores,
  esAlta,
  fotoActualClave,
  fotoNueva,
  eliminarFoto,
  onChange,
  onFotoChange,
  onEliminarFotoChange,
  onFotoError,
}: {
  values: EmpleadoFormValues;
  errores: Record<string, string>;
  esAlta: boolean;
  fotoActualClave?: string | null;
  fotoNueva: File | null;
  eliminarFoto: boolean;
  onChange: <K extends keyof EmpleadoFormValues>(campo: K, valor: EmpleadoFormValues[K]) => void;
  onFotoChange: (file: File | null) => void;
  onEliminarFotoChange: (v: boolean) => void;
  onFotoError: (msg: string) => void;
}) {
  const [preview, setPreview] = useState<string | null>(null);

  useEffect(() => {
    if (!fotoNueva) {
      setPreview(null);
      return;
    }
    const url = URL.createObjectURL(fotoNueva);
    setPreview(url);
    return () => URL.revokeObjectURL(url);
  }, [fotoNueva]);

  const avatar = preview ?? (eliminarFoto ? null : archivoUrl(fotoActualClave));

  function handleFile(file?: File) {
    if (!file) return;
    const err = validarArchivoImagen(file);
    if (err) {
      onFotoError(err);
      return;
    }
    onFotoError('');
    onFotoChange(file);
    onEliminarFotoChange(false);
  }

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center gap-4">
        {avatar ? (
          <img src={avatar} alt="Foto perfil" className="h-20 w-20 rounded-full object-cover ring-2 ring-slate-200" />
        ) : (
          <div className="flex h-20 w-20 items-center justify-center rounded-full bg-slate-800 text-xl font-bold text-white">
            {iniciales(values.nombre, values.apellido)}
          </div>
        )}
        <div className="space-y-1.5">
          <div className="flex flex-wrap gap-2">
            <label className="btn-secondary cursor-pointer text-xs">
              {avatar ? 'Cambiar foto' : 'Subir foto de perfil'}
              <input
                type="file"
                accept=".jpg,.jpeg,.png,.webp,image/jpeg,image/png,image/webp"
                className="hidden"
                onChange={(e) => handleFile(e.target.files?.[0])}
              />
            </label>
            {avatar && (
              <button
                type="button"
                className="btn-secondary text-xs text-red-600"
                onClick={() => {
                  onFotoChange(null);
                  onEliminarFotoChange(true);
                }}
              >
                Quitar foto
              </button>
            )}
          </div>
          <FieldError mensaje={errores.foto} />
        </div>
      </div>

      <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
        <div>
          <label htmlFor="e-nombre" className="label">
            Nombre *
          </label>
          <input
            id="e-nombre"
            maxLength={50}
            className={`input ${errores.nombre ? 'input-error' : ''}`}
            value={values.nombre}
            onChange={(e) => onChange('nombre', e.target.value)}
          />
          <FieldError mensaje={errores.nombre} />
        </div>

        <div>
          <label htmlFor="e-apellido" className="label">
            Apellido *
          </label>
          <input
            id="e-apellido"
            maxLength={50}
            className={`input ${errores.apellido ? 'input-error' : ''}`}
            value={values.apellido}
            onChange={(e) => onChange('apellido', e.target.value)}
          />
          <FieldError mensaje={errores.apellido} />
        </div>

        <div>
          <label htmlFor="e-tipodoc" className="label">
            Tipo de documento *
          </label>
          <select
            id="e-tipodoc"
            className={`input ${errores.tipoDocumento ? 'input-error' : ''}`}
            value={values.tipoDocumento}
            onChange={(e) => onChange('tipoDocumento', e.target.value)}
          >
            <option value="DNI">DNI</option>
            <option value="LC">LC</option>
            <option value="PASAPORTE">Pasaporte</option>
          </select>
          <FieldError mensaje={errores.tipoDocumento} />
        </div>

        <div>
          <label htmlFor="e-doc" className="label">
            Documento *
          </label>
          <input
            id="e-doc"
            maxLength={30}
            className={`input ${errores.documento ? 'input-error' : ''}`}
            value={values.documento}
            onChange={(e) => onChange('documento', e.target.value)}
          />
          <FieldError mensaje={errores.documento} />
        </div>

        <div>
          <label htmlFor="e-email" className="label">
            Email *
          </label>
          <input
            id="e-email"
            type="email"
            maxLength={120}
            className={`input ${errores.email ? 'input-error' : ''}`}
            value={values.email}
            onChange={(e) => onChange('email', e.target.value)}
          />
          <FieldError mensaje={errores.email} />
        </div>

        <div>
          <label htmlFor="e-tel" className="label">
            Teléfono
          </label>
          <input
            id="e-tel"
            maxLength={30}
            className={`input ${errores.telefono ? 'input-error' : ''}`}
            value={values.telefono}
            onChange={(e) => onChange('telefono', e.target.value)}
          />
          <FieldError mensaje={errores.telefono} />
        </div>

        <div>
          <label htmlFor="e-user" className="label">
            Usuario (solo letras, máx. 15) *
          </label>
          <input
            id="e-user"
            maxLength={15}
            className={`input ${errores.username ? 'input-error' : ''}`}
            value={values.username}
            onChange={(e) => onChange('username', e.target.value)}
          />
          <FieldError mensaje={errores.username} />
        </div>

        <div>
          <label htmlFor="e-rol" className="label">
            Rol *
          </label>
          <select
            id="e-rol"
            className={`input ${errores.rol ? 'input-error' : ''}`}
            value={values.rol}
            onChange={(e) => onChange('rol', e.target.value)}
          >
            <option value="EMPLEADO">Empleado</option>
            <option value="GERENTE">Gerente</option>
          </select>
          <FieldError mensaje={errores.rol} />
        </div>

        {esAlta && (
          <div className="sm:col-span-2">
            <label htmlFor="e-clave" className="label">
              Contraseña inicial (8 a 16 caracteres) *
            </label>
            <input
              id="e-clave"
              type="password"
              maxLength={16}
              className={`input ${errores.clave ? 'input-error' : ''}`}
              value={values.clave ?? ''}
              onChange={(e) => onChange('clave', e.target.value)}
            />
            <FieldError mensaje={errores.clave} />
          </div>
        )}

        <div className="sm:col-span-2">
          <label htmlFor="e-desc" className="label">
            Descripción personal ({values.descripcionPersonal.length}/500)
          </label>
          <textarea
            id="e-desc"
            rows={3}
            maxLength={500}
            className={`input ${errores.descripcionPersonal ? 'input-error' : ''}`}
            value={values.descripcionPersonal}
            onChange={(e) => onChange('descripcionPersonal', e.target.value)}
          />
          <FieldError mensaje={errores.descripcionPersonal} />
        </div>
      </div>
    </div>
  );
}
