const API_URL = (import.meta.env.VITE_API_URL ?? 'http://localhost:8080').replace(/\/$/, '');

/** Pide una contraseña al backend. Lanza un Error con el mensaje del servidor si falla. */
export async function fetchPassword({ length, lower, upper, digits, symbols, excludeAmbiguous }) {
  const params = new URLSearchParams({ length, lower, upper, digits, symbols, excludeAmbiguous });

  let response;
  try {
    response = await fetch(`${API_URL}/api/passwords/generate?${params}`, { cache: 'no-store' });
  } catch {
    throw new Error('No se pudo conectar con el servidor. ¿Está el backend en marcha?');
  }

  const data = await response.json().catch(() => ({}));
  if (!response.ok) throw new Error(data.error || 'Ocurrió un error inesperado.');
  return data;
}
