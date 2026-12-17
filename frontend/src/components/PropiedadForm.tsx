import type { EstadoPropiedad } from '../api/types';
import { formatFecha } from '../lib/format';
import type { PropiedadFormValues } from '../lib/validators';
import { FieldError } from './FieldError';

export function PropiedadForm({
  values,
  errores,
  esAlta,
  estadoAnterior,
  fechaPublicacion,
  onChange,
}: {
  values: PropiedadFormValues;
  errores: Record<string, string>;
  esAlta: boolean;
  estadoAnterior?: EstadoPropiedad;
  fechaPublicacion?: string;
  onChange: <K extends keyof PropiedadFormValues>(campo: K, valor: PropiedadFormValues[K]) => void;
}) {
  const estadoCambio = !esAlta && estadoAnterior !== undefined && values.estado !== estadoAnterior;

  return (
    <div className="grid grid-cols-1 gap-4 md:grid-cols-2">
      <div>
        <label htmlFor="tipo" className="label">
          Tipo *
        </label>
        <select
          id="tipo"
          className={`input ${errores.tipo ? 'input-error' : ''}`}
          value={values.tipo}
          onChange={(e) => onChange('tipo', e.target.value)}
        >
          <option value="CASA">Casa</option>
          <option value="DEPARTAMENTO">Departamento</option>
        </select>
        <FieldError mensaje={errores.tipo} />
      </div>

      <div>
        <label htmlFor="operacion" className="label">
          Operación *
        </label>
        <select
          id="operacion"
          className={`input ${errores.operacion ? 'input-error' : ''}`}
          value={values.operacion}
          onChange={(e) => onChange('operacion', e.target.value)}
        >
          <option value="VENTA">Venta</option>
          <option value="ALQUILER">Alquiler</option>
        </select>
        <FieldError mensaje={errores.operacion} />
      </div>

      <div className="md:col-span-2">
        <label htmlFor="direccion" className="label">
          Dirección *
        </label>
        <input
          id="direccion"
          type="text"
          maxLength={50}
          className={`input ${errores.direccion ? 'input-error' : ''}`}
          value={values.direccion}
          onChange={(e) => onChange('direccion', e.target.value)}
          placeholder="Ej: Bv. Gálvez 1450"
        />
        <FieldError mensaje={errores.direccion} />
      </div>

      <div>
        <label htmlFor="cantHabitaciones" className="label">
          Dormitorios (1 a 5) *
        </label>
        <input
          id="cantHabitaciones"
          type="number"
          min={1}
          max={5}
          className={`input ${errores.cantHabitaciones ? 'input-error' : ''}`}
          value={values.cantHabitaciones}
          onChange={(e) => onChange('cantHabitaciones', e.target.value)}
        />
        <FieldError mensaje={errores.cantHabitaciones} />
      </div>

      <div>
        <label htmlFor="cantCocheras" className="label">
          Cocheras (0 a 5) *
        </label>
        <input
          id="cantCocheras"
          type="number"
          min={0}
          max={5}
          className={`input ${errores.cantCocheras ? 'input-error' : ''}`}
          value={values.cantCocheras}
          onChange={(e) => onChange('cantCocheras', e.target.value)}
        />
        <FieldError mensaje={errores.cantCocheras} />
      </div>

      <div>
        <label htmlFor="moneda" className="label">
          Moneda *
        </label>
        <select
          id="moneda"
          className={`input ${errores.moneda ? 'input-error' : ''}`}
          value={values.moneda}
          onChange={(e) => onChange('moneda', e.target.value)}
        >
          <option value="USD">USD</option>
          <option value="ARS">ARS</option>
        </select>
        <FieldError mensaje={errores.moneda} />
      </div>

      <div>
        <label htmlFor="precio" className="label">
          Precio *
        </label>
        <input
          id="precio"
          type="number"
          min="0.01"
          step="0.01"
          className={`input ${errores.precio ? 'input-error' : ''}`}
          value={values.precio}
          onChange={(e) => onChange('precio', e.target.value)}
          placeholder="Ej: 150000"
        />
        <FieldError mensaje={errores.precio} />
      </div>

      <div>
        <label htmlFor="estado" className="label">
          Estado *
        </label>
        <select
          id="estado"
          className={`input ${errores.estado ? 'input-error' : ''}`}
          value={values.estado}
          onChange={(e) => onChange('estado', e.target.value)}
        >
          <option value="ACTIVA">Activa</option>
          <option value="ARCHIVADA">Archivada</option>
          {!esAlta && <option value="VENDIDA">Vendida</option>}
        </select>
        <FieldError mensaje={errores.estado} />
      </div>

      {!esAlta && (
        <div>
          <label htmlFor="fechaPublicacion" className="label">
            Fecha de publicación
          </label>
          <input
            id="fechaPublicacion"
            type="text"
            className="input"
            value={formatFecha(fechaPublicacion)}
            disabled
          />
        </div>
      )}

      {!esAlta && (
        <div className="md:col-span-2">
          <label htmlFor="motivo" className="label">
            Motivo del cambio de estado {estadoCambio ? '*' : '(habilitado si cambia el estado)'}
          </label>
          <input
            id="motivo"
            type="text"
            maxLength={300}
            disabled={!estadoCambio}
            className={`input ${errores.motivo ? 'input-error' : ''}`}
            value={values.motivo ?? ''}
            onChange={(e) => onChange('motivo', e.target.value)}
            placeholder={estadoCambio ? 'Indique el motivo del cambio de estado...' : 'Sin cambio de estado'}
          />
          <FieldError mensaje={errores.motivo} />
        </div>
      )}

      <div className="md:col-span-2">
        <label htmlFor="descripcion" className="label">
          Descripción * ({values.descripcion.length}/500)
        </label>
        <textarea
          id="descripcion"
          rows={4}
          maxLength={500}
          className={`input ${errores.descripcion ? 'input-error' : ''}`}
          value={values.descripcion}
          onChange={(e) => onChange('descripcion', e.target.value)}
          placeholder="Describa las características principales de la propiedad..."
        />
        <FieldError mensaje={errores.descripcion} />
      </div>

      <div className="md:col-span-2">
        <label className="inline-flex cursor-pointer items-center gap-2 text-sm font-medium text-slate-700">
          <input
            type="checkbox"
            checked={values.destacada}
            onChange={(e) => onChange('destacada', e.target.checked)}
            className="h-4 w-4 rounded border-slate-300 text-emerald-700 focus:ring-emerald-600"
          />
          <span>Marcar como propiedad destacada</span>
        </label>
      </div>
    </div>
  );
}
