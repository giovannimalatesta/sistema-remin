type Variant = 'info' | 'success' | 'warning';

const STYLES: Record<Variant, string> = {
  info: 'border-sky-300 bg-sky-50 text-sky-800',
  success: 'border-emerald-300 bg-emerald-50 text-emerald-800',
  warning: 'border-amber-300 bg-amber-50 text-amber-800',
};

export function AlertInfo({
  mensaje,
  variant = 'info',
}: {
  mensaje?: string | null;
  variant?: Variant;
}) {
  if (!mensaje) return null;
  return (
    <div role="status" className={`rounded-lg border px-4 py-3 text-sm font-medium ${STYLES[variant]}`}>
      {mensaje}
    </div>
  );
}
