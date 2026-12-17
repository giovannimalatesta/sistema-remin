export function Pagination({
  pagina,
  totalPaginas,
  totalElementos,
  tamanio,
  onChange,
}: {
  pagina: number;
  totalPaginas: number;
  totalElementos: number;
  tamanio: number;
  onChange: (nuevaPagina: number) => void;
}) {
  if (totalElementos <= tamanio || totalPaginas <= 1) return null;

  return (
    <div className="mt-6 flex flex-wrap items-center justify-between gap-3 border-t border-slate-200 pt-4 text-sm">
      <span className="text-slate-600">
        Página <strong className="text-slate-900">{pagina + 1}</strong> de{' '}
        <strong className="text-slate-900">{totalPaginas}</strong> ({totalElementos} resultados)
      </span>
      <div className="flex items-center gap-2">
        <button
          type="button"
          className="btn-secondary px-3 py-1.5"
          disabled={pagina <= 0}
          onClick={() => onChange(pagina - 1)}
        >
          Anterior
        </button>
        <button
          type="button"
          className="btn-secondary px-3 py-1.5"
          disabled={pagina + 1 >= totalPaginas}
          onClick={() => onChange(pagina + 1)}
        >
          Siguiente
        </button>
      </div>
    </div>
  );
}
