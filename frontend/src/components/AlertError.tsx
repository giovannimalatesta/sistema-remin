export function AlertError({ mensaje }: { mensaje?: string | null }) {
  if (!mensaje) return null;
  return (
    <div
      role="alert"
      className="rounded-lg border border-red-300 bg-red-50 px-4 py-3 text-sm font-medium text-red-700"
    >
      {mensaje}
    </div>
  );
}
