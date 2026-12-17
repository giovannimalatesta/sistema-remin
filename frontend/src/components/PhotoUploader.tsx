import { useEffect, useMemo, useRef } from 'react';
import { validarArchivoImagen } from '../lib/validators';
import { FieldError } from './FieldError';

export function PhotoUploader({
  fotos,
  indicePrincipal,
  error,
  onChange,
  onSelectPrincipal,
  onError,
  maxRestantes = 20,
}: {
  fotos: File[];
  indicePrincipal: number;
  error?: string;
  onChange: (nuevas: File[]) => void;
  onSelectPrincipal: (idx: number) => void;
  onError: (msg: string | null) => void;
  maxRestantes?: number;
}) {
  const inputRef = useRef<HTMLInputElement>(null);

  const previews = useMemo(() => fotos.map((f) => URL.createObjectURL(f)), [fotos]);
  useEffect(() => {
    return () => previews.forEach((u) => URL.revokeObjectURL(u));
  }, [previews]);

  function handleFiles(files: FileList | null) {
    if (!files || files.length === 0) return;
    const arr = Array.from(files);
    if (fotos.length + arr.length > maxRestantes) {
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
    onChange([...fotos, ...arr]);
    if (inputRef.current) inputRef.current.value = '';
  }

  function quitar(idx: number) {
    const next = fotos.filter((_, i) => i !== idx);
    onChange(next);
    if (next.length === 0) {
      onSelectPrincipal(0);
    } else if (idx === indicePrincipal) {
      onSelectPrincipal(0);
    } else if (idx < indicePrincipal) {
      onSelectPrincipal(indicePrincipal - 1);
    }
  }

  return (
    <div className="space-y-3">
      <div className="flex flex-wrap items-center justify-between gap-2">
        <label className="label mb-0">Fotos de la propiedad (JPG, PNG, WEBP · máx. 5 MB c/u · hasta 20)</label>
        <button type="button" className="btn-secondary text-xs" onClick={() => inputRef.current?.click()}>
          + Seleccionar fotos
        </button>
        <input
          ref={inputRef}
          type="file"
          multiple
          accept=".jpg,.jpeg,.png,.webp,image/jpeg,image/png,image/webp"
          className="hidden"
          onChange={(e) => handleFiles(e.target.files)}
        />
      </div>

      <FieldError mensaje={error} />

      {fotos.length > 0 && (
        <div className="grid grid-cols-2 gap-3 md:grid-cols-4">
          {fotos.map((f, i) => (
            <div
              key={`${f.name}-${i}`}
              className={`relative overflow-hidden rounded-xl border bg-slate-100 ${
                i === indicePrincipal ? 'border-emerald-600 ring-2 ring-emerald-600/30' : 'border-slate-200'
              }`}
            >
              <img src={previews[i]} alt={f.name} className="aspect-[4/3] w-full object-cover" />
              <button
                type="button"
                onClick={() => quitar(i)}
                className="absolute top-1.5 right-1.5 flex h-6 w-6 items-center justify-center rounded-full bg-red-600 text-xs font-bold text-white shadow hover:bg-red-700"
                title="Quitar foto"
              >
                ×
              </button>
              <label className="flex cursor-pointer items-center gap-1.5 bg-white px-2 py-1.5 text-xs text-slate-700">
                <input
                  type="radio"
                  name="principal-alta"
                  checked={i === indicePrincipal}
                  onChange={() => onSelectPrincipal(i)}
                />
                <span>{i === indicePrincipal ? 'Principal' : 'Hacer principal'}</span>
              </label>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
