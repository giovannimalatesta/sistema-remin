import { useState, type FormEvent } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { ApiError } from '../api/client';
import { crearPropiedadApi } from '../api/propiedades';
import type { Moneda, Operacion, TipoPropiedad } from '../api/types';
import { AlertError } from '../components/AlertError';
import { PhotoUploader } from '../components/PhotoUploader';
import { PropiedadForm } from '../components/PropiedadForm';
import { validarPropiedad, type PropiedadFormValues } from '../lib/validators';

export function PropiedadNueva() {
  const navigate = useNavigate();

  const [values, setValues] = useState<PropiedadFormValues>({
    tipo: 'CASA',
    direccion: '',
    cantHabitaciones: '2',
    cantCocheras: '1',
    descripcion: '',
    moneda: 'USD',
    precio: '',
    operacion: 'VENTA',
    estado: 'ACTIVA',
    destacada: false,
  });
  const [fotos, setFotos] = useState<File[]>([]);
  const [indicePrincipal, setIndicePrincipal] = useState(0);
  const [errores, setErrores] = useState<Record<string, string>>({});
  const [errorGlobal, setErrorGlobal] = useState<string | null>(null);
  const [guardando, setGuardando] = useState(false);

  function setCampo<K extends keyof PropiedadFormValues>(campo: K, valor: PropiedadFormValues[K]) {
    setValues((prev) => ({ ...prev, [campo]: valor }));
    setErrores((prev) => {
      const next = { ...prev };
      delete next[campo];
      return next;
    });
  }

  async function handleSubmit(e: FormEvent) {
    e.preventDefault();
    setErrorGlobal(null);
    const errs = validarPropiedad(values, { esAlta: true });
    if (fotos.length > 20) errs.fotos = 'Máximo 20 fotos por propiedad';
    setErrores(errs);
    if (Object.keys(errs).length > 0) {
      setErrorGlobal('Hay errores en los datos ingresados. Revise los campos marcados');
      return;
    }

    setGuardando(true);
    try {
      const res = await crearPropiedadApi(
        {
          tipo: values.tipo as TipoPropiedad,
          direccion: values.direccion.trim(),
          cantHabitaciones: Number(values.cantHabitaciones),
          cantCocheras: Number(values.cantCocheras),
          descripcion: values.descripcion.trim(),
          moneda: values.moneda as Moneda,
          precio: Number(values.precio),
          operacion: values.operacion as Operacion,
          estado: values.estado as 'ACTIVA' | 'ARCHIVADA',
          destacada: values.destacada,
          indicePrincipal,
        },
        fotos
      );
      navigate(`/propiedades/${res.propiedad.id}`, {
        replace: true,
        state: { exito: res.mensaje },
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

  return (
    <div className="mx-auto max-w-4xl space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-slate-900">Añadir propiedad</h1>
          <p className="text-sm text-slate-500">Complete los datos para incorporar la propiedad al catálogo</p>
        </div>
        <Link to="/catalogo" className="btn-secondary">
          Volver al catálogo
        </Link>
      </div>

      <form onSubmit={handleSubmit} className="card space-y-6 p-6" noValidate>
        <AlertError mensaje={errorGlobal} />

        <PropiedadForm values={values} errores={errores} esAlta={true} onChange={setCampo} />

        <div className="border-t border-slate-200 pt-5">
          <PhotoUploader
            fotos={fotos}
            indicePrincipal={indicePrincipal}
            error={errores.fotos}
            onChange={setFotos}
            onSelectPrincipal={setIndicePrincipal}
            onError={(msg) => setErrores((p) => (msg ? { ...p, fotos: msg } : { ...p, fotos: '' }))}
          />
        </div>

        <div className="flex justify-end gap-3 border-t border-slate-200 pt-4">
          <Link to="/catalogo" className="btn-secondary">
            Cancelar
          </Link>
          <button type="submit" className="btn-primary" disabled={guardando}>
            {guardando ? 'Guardando...' : 'Guardar propiedad'}
          </button>
        </div>
      </form>
    </div>
  );
}
