import { useEffect, useMemo, useRef } from 'react';
import type { ImagenDto } from '../api/types';
import { archivoUrl } from '../lib/archivoUrl';
import { validarArchivoImagen } from '../lib/validators';
import { FieldError } from './FieldError';

export function PhotoGrid({
  existentes,
  eliminadasIds,
  nuevas,
  principalExistenteId,
  principalNuevaIdx,
  error,
  onToggleEliminar,
  onAgregarNuevas,
  onQuitarNueva,
  onElegirPrincipalExistente,
  onElegirPrincipalNueva,
  onError,
}: {
  existentes: ImagenDto[];
  eliminadasIds: number[];
  nuevas: File[];
  principalExistenteId: number | null;
  principalNuevaIdx: number | null;
  error?: string;
  onToggleEliminar: (id: number) => void;
  onAgregarNuevas: (files: File[]) => void;
  onQuitarNueva: (idx: number) => void;
  onElegirPrincipalExistente: (id: number) => void;
  onElegirPrincipalNueva: (idx: number) => void;
  onError: (msg: string | null) => void;
}) {
  const inputRef = useRef<HTMLInputElement>(null);
  const previews = useMemo(() => nuevas.map((f) => URL.createObjectURL(f)), [nuevas]);
  useEffect(() => () => previews.forEach((u) => URL.revokeObjectURL(u)), [previews]);

  const activasCount = existentes.filter((img) => !eliminadasIds.includes(img.id)).length;

  function handleAdd(files: FileList | null) {
    if (!files || files.length === 0) return;
    const arr = Array.from(files);
    if (activasCount + nuevas.length + arr.length > 20) {
      onError('Máximo 20 fotos por propiedad');
      return;
    }
    for (const f of arr) {
      const err = validarArchivoImagen(f);
      if (err) {
        onError(err);
        return;
      }
    }
    onError(null);
    onAgregarNuevas(arr);
    if (inputRef.current) inputRef.current.value = '';
  }

  return (
    <div className="space-y-3">
      <div className="flex flex-wrap items-center justify-between gap-2">
        <label className="label mb-0">
          Galería de fotos ({activasCount + nuevas.length}/20)
        </label>
        <button type="button" className="btn-secondary text-xs" onClick={() => inputRef.current?.click()}>
          + Añadir más fotos
        </button>
        <input
          ref={inputRef}
          type="file"
          multiple
          accept=".jpg,.jpeg,.png,.webp,image/jpeg,image/png,image/webp"
          className="hidden"
          onChange={(e) => handleAdd(e.target.files)}
        />
      </div>

      <FieldError mensaje={error} />

      {existentes.length === 0 && nuevas.length === 0 ? (
        <p className="rounded-lg border border-dashed border-slate-300 p-6 text-center text-sm text-slate-500">
          Esta propiedad no tiene fotos cargadas.
        </p>
      ) : (
        <div className="grid grid-cols-2 gap-3 md:grid-cols-4">
          {existentes.map((img) => {
            const marcada = eliminadasIds.includes(img.id);
            const esPrincipal = !marcada && principalNuevaIdx === null && principalExistenteId === img.id;
            const url = archivoUrl(img.ruta);
            return (
              <div
                key={img.id}
                className={`relative overflow-hidden rounded-xl border bg-slate-100 ${
                  marcada
                    ? 'border-red-400 opacity-50'
                    : esPrincipal
                      ? 'border-emerald-600 ring-2 ring-emerald-600/30'
                      : 'border-slate-200'
                }`}
              >
                {url && <img src={url} alt="" className="aspect-[4/3] w-full object-cover" />}
                <button
                  type="button"
                  onClick={() => onToggleEliminar(img.id)}
                  className={`absolute top-1.5 right-1.5 flex h-6 w-6 items-center justify-center rounded-full text-xs font-bold text-white shadow ${
                    marcada ? 'bg-slate-700 hover:bg-slate-800' : 'bg-red-600 hover:bg-red-700'
                  }`}
                  title={marcada ? 'Restaurar foto' : 'Marcar para eliminar'}
                >
                  {marcada ? '↺' : '×'}
                </button>
                <div className="bg-white px-2 py-1.5 text-xs">
                  {marcada ? (
                    <span className="font-medium text-red-600">Se eliminará al guardar</span>
                  ) : (
                    <label className="flex cursor-pointer items-center gap-1.5 text-slate-700">
                      <input
                        type="radio"
                        name="principal-edit"
                        checked={esPrincipal}
                        onChange={() => onElegirPrincipalExistente(img.id)}
                      />
                      <span>{esPrincipal ? 'Principal' : 'Hacer principal'}</span>
                    </label>
                  )}
                </div>
              </div>
            );
          })}

          {nuevas.map((f, idx) => {
            const esPrincipal = principalNuevaIdx === idx;
            return (
              <div
                key={`nueva-${f.name}-${idx}`}
                className={`relative overflow-hidden rounded-xl border bg-slate-100 ${
                  esPrincipal ? 'border-emerald-600 ring-2 ring-emerald-600/30' : 'border-emerald-300'
                }`}
              >
                <img src={previews[idx]} alt={f.name} className="aspect-[4/3] w-full object-cover" />
                <span className="absolute top-1.5 left-1.5 rounded bg-emerald-700 px-1.5 py-0.5 text-[10px] font-semibold text-white">
                  Nueva
                </span>
                <button
                  type="button"
                  onClick={() => onQuitarNueva(idx)}
                  className="absolute top-1.5 right-1.5 flex h-6 w-6 items-center justify-center rounded-full bg-red-600 text-xs font-bold text-white shadow hover:bg-red-700"
                  title="Quitar foto"
                >
                  ×
                </button>
                <label className="flex cursor-pointer items-center gap-1.5 bg-white px-2 py-1.5 text-xs text-slate-700">
                  <input
                    type="radio"
                    name="principal-edit"
                    checked={esPrincipal}
                    onChange={() => onElegirPrincipalNueva(idx)}
                  />
                  <span>{esPrincipal ? 'Principal' : 'Hacer principal'}</span>
                </label>
              </div>
            );
          })}
        </div>
      )}
    </div>
  );
}
