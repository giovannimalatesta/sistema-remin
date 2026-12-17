import { useEffect, useState, type FormEvent } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { ApiError } from '../api/client';
import { actualizarPropiedadApi, obtenerPropiedadApi } from '../api/propiedades';
import type { EstadoPropiedad, ImagenDto, Moneda, Operacion, TipoPropiedad } from '../api/types';
import { AlertError } from '../components/AlertError';
import { ConfirmModal } from '../components/ConfirmModal';
import { PhotoGrid } from '../components/PhotoGrid';
import { PropiedadForm } from '../components/PropiedadForm';
import { Spinner } from '../components/Spinner';
import { validarPropiedad, type PropiedadFormValues } from '../lib/validators';

export function PropiedadEditar() {
  const { id } = useParams();
  const navigate = useNavigate();

  const [cargando, setCargando] = useState(true);
  const [estadoAnterior, setEstadoAnterior] = useState<EstadoPropiedad>('ACTIVA');
  const [fechaPublicacion, setFechaPublicacion] = useState('');
  const [values, setValues] = useState<PropiedadFormValues>({
    tipo: 'CASA',
    direccion: '',
    cantHabitaciones: '1',
    cantCocheras: '0',
    descripcion: '',
    moneda: 'USD',
    precio: '',
    operacion: 'VENTA',
    estado: 'ACTIVA',
    destacada: false,
    motivo: '',
  });
  const [existentes, setExistentes] = useState<ImagenDto[]>([]);
  const [eliminadasIds, setEliminadasIds] = useState<number[]>([]);
  const [nuevas, setNuevas] = useState<File[]>([]);
  const [principalExistenteId, setPrincipalExistenteId] = useState<number | null>(null);
  const [principalNuevaIdx, setPrincipalNuevaIdx] = useState<number | null>(null);

  const [errores, setErrores] = useState<Record<string, string>>({});
  const [errorGlobal, setErrorGlobal] = useState<string | null>(null);
  const [guardando, setGuardando] = useState(false);
  const [modalReactivar, setModalReactivar] = useState(false);

  useEffect(() => {
    if (!id) return;
    let activo = true;
    obtenerPropiedadApi(id)
      .then((p) => {
        if (!activo) return;
        setEstadoAnterior(p.estado);
        setFechaPublicacion(p.fechaPublicacion);
        setValues({
          tipo: p.tipo,
          direccion: p.direccion,
          cantHabitaciones: String(p.cantHabitaciones),
          cantCocheras: String(p.cantCocheras),
          descripcion: p.descripcion,
          moneda: p.moneda,
          precio: String(p.precio),
          operacion: p.operacion,
          estado: p.estado,
          destacada: p.destacada,
          motivo: '',
        });
        setExistentes(p.imagenes);
        const principal = p.imagenes.find((img) => img.esPrincipal) ?? p.imagenes[0] ?? null;
        setPrincipalExistenteId(principal ? principal.id : null);
      })
      .catch((err) => {
        if (activo) setErrorGlobal(err instanceof ApiError ? err.mensaje : 'No se pudo cargar la propiedad');
      })
      .finally(() => {
        if (activo) setCargando(false);
      });
    return () => {
      activo = false;
    };
  }, [id]);

  function setCampo<K extends keyof PropiedadFormValues>(campo: K, valor: PropiedadFormValues[K]) {
    setValues((prev) => ({ ...prev, [campo]: valor }));
    setErrores((prev) => {
      const next = { ...prev };
      delete next[campo];
      return next;
    });
  }

  function toggleEliminar(imgId: number) {
    setEliminadasIds((prev) => {
      const existe = prev.includes(imgId);
      const next = existe ? prev.filter((x) => x !== imgId) : [...prev, imgId];
      if (!existe && principalExistenteId === imgId) {
        const otra = existentes.find((x) => !next.includes(x.id));
        setPrincipalExistenteId(otra ? otra.id : null);
        if (!otra && nuevas.length > 0) setPrincipalNuevaIdx(0);
      }
      return next;
    });
  }

  function handleSubmit(e: FormEvent) {
    e.preventDefault();
    setErrorGlobal(null);
    const errs = validarPropiedad(values, { esAlta: false, estadoAnterior });
    setErrores(errs);
    if (Object.keys(errs).length > 0) {
      setErrorGlobal('Hay errores en los datos ingresados. Revise los campos marcados');
      return;
    }

    // D2: cambiar desde VENDIDA a otro estado pide confirmación extra
    if (estadoAnterior === 'VENDIDA' && values.estado !== 'VENDIDA') {
      setModalReactivar(true);
      return;
    }
    void ejecutarGuardado();
  }

  async function ejecutarGuardado() {
    if (!id) return;
    setModalReactivar(false);
    setGuardando(true);
    setErrorGlobal(null);
    try {
      const res = await actualizarPropiedadApi(
        id,
        {
          tipo: values.tipo as TipoPropiedad,
          direccion: values.direccion.trim(),
          cantHabitaciones: Number(values.cantHabitaciones),
          cantCocheras: Number(values.cantCocheras),
          descripcion: values.descripcion.trim(),
          moneda: values.moneda as Moneda,
          precio: Number(values.precio),
          operacion: values.operacion as Operacion,
          estado: values.estado as EstadoPropiedad,
          destacada: values.destacada,
          motivo: (values.motivo ?? '').trim(),
          imagenesEliminar: eliminadasIds,
          imagenPrincipalId: principalNuevaIdx === null ? principalExistenteId : null,
          indicePrincipalNueva: principalNuevaIdx,
        },
        nuevas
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

  if (cargando) return <Spinner texto="Cargando datos de la propiedad..." />;

  return (
    <div className="mx-auto max-w-4xl space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h1 className="text-2xl font-bold text-slate-900">Modificar propiedad</h1>
          <p className="text-sm text-slate-500">Todos los cambios quedan registrados en el historial</p>
        </div>
        <Link to={`/propiedades/${id}`} className="btn-secondary">
          Volver al detalle
        </Link>
      </div>

      <form onSubmit={handleSubmit} className="card space-y-6 p-6" noValidate>
        <AlertError mensaje={errorGlobal} />

        <PropiedadForm
          values={values}
          errores={errores}
          esAlta={false}
          estadoAnterior={estadoAnterior}
          fechaPublicacion={fechaPublicacion}
          onChange={setCampo}
        />

        <div className="border-t border-slate-200 pt-5">
          <PhotoGrid
            existentes={existentes}
            eliminadasIds={eliminadasIds}
            nuevas={nuevas}
            principalExistenteId={principalExistenteId}
            principalNuevaIdx={principalNuevaIdx}
            error={errores.fotos}
            onToggleEliminar={toggleEliminar}
            onAgregarNuevas={(arr) => {
              const prevLen = nuevas.length;
              setNuevas((p) => [...p, ...arr]);
              if (principalExistenteId === null && principalNuevaIdx === null && prevLen === 0) {
                setPrincipalNuevaIdx(0);
              }
            }}
            onQuitarNueva={(idx) => {
              setNuevas((p) => p.filter((_, i) => i !== idx));
              if (principalNuevaIdx === idx) setPrincipalNuevaIdx(null);
              else if (principalNuevaIdx !== null && idx < principalNuevaIdx) setPrincipalNuevaIdx(principalNuevaIdx - 1);
            }}
            onElegirPrincipalExistente={(imgId) => {
              setPrincipalExistenteId(imgId);
              setPrincipalNuevaIdx(null);
            }}
            onElegirPrincipalNueva={(idx) => {
              setPrincipalNuevaIdx(idx);
              setPrincipalExistenteId(null);
            }}
            onError={(msg) => setErrores((p) => (msg ? { ...p, fotos: msg } : { ...p, fotos: '' }))}
          />
        </div>

        <div className="flex justify-end gap-3 border-t border-slate-200 pt-4">
          <Link to={`/propiedades/${id}`} className="btn-secondary">
            Cancelar
          </Link>
          <button type="submit" className="btn-primary" disabled={guardando}>
            {guardando ? 'Guardando...' : 'Guardar cambios'}
          </button>
        </div>
      </form>

      <ConfirmModal
        abierto={modalReactivar}
        titulo="Reactivar propiedad vendida"
        mensaje="La propiedad figura como vendida. ¿Desea reactivarla?"
        confirmarTexto="Sí, reactivar"
        cargando={guardando}
        onConfirmar={() => void ejecutarGuardado()}
        onCancelar={() => setModalReactivar(false)}
      />
    </div>
  );
}
