export function ConfirmModal({
  abierto,
  titulo = 'Confirmar acción',
  mensaje,
  confirmarTexto = 'Confirmar',
  cancelarTexto = 'Cancelar',
  cargando = false,
  peligroso = false,
  onConfirmar,
  onCancelar,
}: {
  abierto: boolean;
  titulo?: string;
  mensaje: string;
  confirmarTexto?: string;
  cancelarTexto?: string;
  cargando?: boolean;
  peligroso?: boolean;
  onConfirmar: () => void;
  onCancelar: () => void;
}) {
  if (!abierto) return null;
  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/50 p-4 backdrop-blur-xs">
      <div className="card animate-fade-up w-full max-w-md p-6">
        <h3 className="text-lg font-semibold text-slate-900">{titulo}</h3>
        <p className="mt-2 text-sm text-slate-600">{mensaje}</p>
        <div className="mt-6 flex justify-end gap-3">
          <button type="button" className="btn-secondary" onClick={onCancelar} disabled={cargando}>
            {cancelarTexto}
          </button>
          <button
            type="button"
            className={peligroso ? 'btn-danger' : 'btn-primary'}
            onClick={onConfirmar}
            disabled={cargando}
          >
            {cargando ? 'Procesando...' : confirmarTexto}
          </button>
        </div>
      </div>
    </div>
  );
}
