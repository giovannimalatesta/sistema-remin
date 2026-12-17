import { useEffect, useState, type FormEvent } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { ApiError } from '../api/client';
import { actualizarEmpleadoApi, obtenerEmpleadoApi } from '../api/empleados';
import type { Rol, TipoDocumento } from '../api/types';
import { AlertError } from '../components/AlertError';
import { EmpleadoForm } from '../components/EmpleadoForm';
import { Spinner } from '../components/Spinner';
import { validarEmpleado, type EmpleadoFormValues } from '../lib/validators';

export function EmpleadoEditar() {
  const { id } = useParams();
  const navigate = useNavigate();

  const [values, setValues] = useState<EmpleadoFormValues>({
    nombre: '',
    apellido: '',
    tipoDocumento: 'DNI',
    documento: '',
    telefono: '',
    email: '',
    username: '',
    rol: 'EMPLEADO',
    descripcionPersonal: '',
  });
  const [fotoActual, setFotoActual] = useState<string | null>(null);
  const [fotoNueva, setFotoNueva] = useState<File | null>(null);
  const [eliminarFoto, setEliminarFoto] = useState(false);

  const [cargando, setCargando] = useState(true);
  const [guardando, setGuardando] = useState(false);
  const [errores, setErrores] = useState<Record<string, string>>({});
  const [errorGlobal, setErrorGlobal] = useState<string | null>(null);

  useEffect(() => {
    if (!id) return;
    let activo = true;
    obtenerEmpleadoApi(id)
      .then((e) => {
        if (!activo) return;
        setValues({
          nombre: e.nombre,
          apellido: e.apellido,
          tipoDocumento: e.tipoDocumento,
          documento: e.documento,
          telefono: e.telefono ?? '',
          email: e.email,
          username: e.username,
          rol: e.rol,
          descripcionPersonal: e.descripcionPersonal ?? '',
        });
        setFotoActual(e.fotoPerfil);
      })
      .catch((err) => {
        if (activo) setErrorGlobal(err instanceof ApiError ? err.mensaje : 'No se pudo cargar el empleado');
      })
      .finally(() => {
        if (activo) setCargando(false);
      });
    return () => {
      activo = false;
    };
  }, [id]);

  function setCampo<K extends keyof EmpleadoFormValues>(campo: K, valor: EmpleadoFormValues[K]) {
    setValues((prev) => ({ ...prev, [campo]: valor }));
    setErrores((prev) => {
      const next = { ...prev };
      delete next[campo];
      return next;
    });
  }

  async function handleSubmit(e: FormEvent) {
    e.preventDefault();
    if (!id) return;
    setErrorGlobal(null);
    const errs = validarEmpleado(values, false);
    setErrores(errs);
    if (Object.keys(errs).length > 0) {
      setErrorGlobal('Hay errores en los datos ingresados. Revise los campos marcados');
      return;
    }
    setGuardando(true);
    try {
      const res = await actualizarEmpleadoApi(
        id,
        {
          nombre: values.nombre.trim(),
          apellido: values.apellido.trim(),
          tipoDocumento: values.tipoDocumento as TipoDocumento,
          documento: values.documento.trim(),
          telefono: values.telefono.trim(),
          email: values.email.trim(),
          username: values.username.trim(),
          rol: values.rol as Rol,
          descripcionPersonal: values.descripcionPersonal.trim(),
          eliminarFoto,
        },
        fotoNueva
      );
      navigate(`/personal/${res.empleado.id}`, { replace: true, state: { exito: res.mensaje } });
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

  if (cargando) return <Spinner texto="Cargando datos del empleado..." />;

  return (
    <div className="mx-auto max-w-3xl space-y-6">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold text-slate-900">Modificar empleado</h1>
        <Link to={`/personal/${id}`} className="btn-secondary">
          Volver al detalle
        </Link>
      </div>

      <form onSubmit={handleSubmit} className="card space-y-6 p-6" noValidate>
        <AlertError mensaje={errorGlobal} />
        <EmpleadoForm
          values={values}
          errores={errores}
          esAlta={false}
          fotoActualClave={fotoActual}
          fotoNueva={fotoNueva}
          eliminarFoto={eliminarFoto}
          onChange={setCampo}
          onFotoChange={setFotoNueva}
          onEliminarFotoChange={setEliminarFoto}
          onFotoError={(msg) => setErrores((p) => ({ ...p, foto: msg }))}
        />
        <div className="flex justify-end gap-3 border-t border-slate-200 pt-4">
          <Link to={`/personal/${id}`} className="btn-secondary">
            Cancelar
          </Link>
          <button type="submit" className="btn-primary" disabled={guardando}>
            {guardando ? 'Guardando...' : 'Guardar cambios'}
          </button>
        </div>
      </form>
    </div>
  );
}
