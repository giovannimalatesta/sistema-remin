import { useState, type FormEvent } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { ApiError } from '../api/client';
import { crearEmpleadoApi } from '../api/empleados';
import type { Rol, TipoDocumento } from '../api/types';
import { AlertError } from '../components/AlertError';
import { ConfirmModal } from '../components/ConfirmModal';
import { EmpleadoForm } from '../components/EmpleadoForm';
import { validarEmpleado, type EmpleadoFormValues } from '../lib/validators';

export function EmpleadoNuevo() {
  const navigate = useNavigate();

  const [values, setValues] = useState<EmpleadoFormValues>({
    nombre: '',
    apellido: '',
    tipoDocumento: 'DNI',
    documento: '',
    telefono: '',
    email: '',
    username: '',
    clave: '',
    rol: 'EMPLEADO',
    descripcionPersonal: '',
  });
  const [foto, setFoto] = useState<File | null>(null);
  const [errores, setErrores] = useState<Record<string, string>>({});
  const [errorGlobal, setErrorGlobal] = useState<string | null>(null);
  const [modalAbierto, setModalAbierto] = useState(false);
  const [guardando, setGuardando] = useState(false);

  function setCampo<K extends keyof EmpleadoFormValues>(campo: K, valor: EmpleadoFormValues[K]) {
    setValues((prev) => ({ ...prev, [campo]: valor }));
    setErrores((prev) => {
      const next = { ...prev };
      delete next[campo];
      return next;
    });
  }

  function handleSubmit(e: FormEvent) {
    e.preventDefault();
    setErrorGlobal(null);
    const errs = validarEmpleado(values, true);
    setErrores(errs);
    if (Object.keys(errs).length > 0) {
      setErrorGlobal('Hay errores en los datos ingresados. Revise los campos marcados');
      return;
    }
    setModalAbierto(true);
  }

  async function confirmarAlta() {
    setGuardando(true);
    setErrorGlobal(null);
    try {
      const res = await crearEmpleadoApi(
        {
          nombre: values.nombre.trim(),
          apellido: values.apellido.trim(),
          tipoDocumento: values.tipoDocumento as TipoDocumento,
          documento: values.documento.trim(),
          telefono: values.telefono.trim(),
          email: values.email.trim(),
          username: values.username.trim(),
          clave: values.clave ?? '',
          rol: values.rol as Rol,
          descripcionPersonal: values.descripcionPersonal.trim(),
        },
        foto
      );
      navigate('/personal', { replace: true, state: { exito: res.mensaje } });
    } catch (err) {
      setModalAbierto(false);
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

  return (
    <div className="mx-auto max-w-3xl space-y-6">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold text-slate-900">Alta de empleado</h1>
        <Link to="/personal" className="btn-secondary">
          Volver al listado
        </Link>
      </div>

      <form onSubmit={handleSubmit} className="card space-y-6 p-6" noValidate>
        <AlertError mensaje={errorGlobal} />
        <EmpleadoForm
          values={values}
          errores={errores}
          esAlta={true}
          fotoNueva={foto}
          eliminarFoto={false}
          onChange={setCampo}
          onFotoChange={setFoto}
          onEliminarFotoChange={() => {}}
          onFotoError={(msg) => setErrores((p) => ({ ...p, foto: msg }))}
        />
        <div className="flex justify-end gap-3 border-t border-slate-200 pt-4">
          <Link to="/personal" className="btn-secondary">
            Cancelar
          </Link>
          <button type="submit" className="btn-primary">
            Registrar empleado
          </button>
        </div>
      </form>

      <ConfirmModal
        abierto={modalAbierto}
        titulo="Confirmar alta"
        mensaje="¿Confirma el alta del empleado?"
        confirmarTexto="Sí, registrar"
        cargando={guardando}
        onConfirmar={() => void confirmarAlta()}
        onCancelar={() => setModalAbierto(false)}
      />
    </div>
  );
}
