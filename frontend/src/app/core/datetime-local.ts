/** Convertit un Instant ISO (UTC) en valeur pour <input type="datetime-local"> (heure locale du navigateur). */
export function toLocalInput(iso: string | null | undefined): string {
  if (!iso) return '';
  const d = new Date(iso);
  const pad = (n: number) => String(n).padStart(2, '0');
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}T${pad(d.getHours())}:${pad(d.getMinutes())}`;
}

/** Convertit une valeur de <input type="datetime-local"> en Instant ISO (UTC), ou null si vide. */
export function fromLocalInput(value: string): string | null {
  return value ? new Date(value).toISOString() : null;
}
