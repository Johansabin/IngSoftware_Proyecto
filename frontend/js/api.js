/**
 * Cliente HTTP compartido para el SPA de MenteEnCasa.
 * Centraliza la URL base, el manejo del token JWT y el parseo de errores HTTP.
 */

export const DEFAULT_BASE_URL = 'http://localhost:8080';

export function getToken() {
  return localStorage.getItem('jwt_token') || '';
}

export function setToken(token) {
  if (token) {
    localStorage.setItem('jwt_token', token);
  }
}

export function clearToken() {
  localStorage.removeItem('jwt_token');
}

export function buildHeaders(includeJson = false, tokenProvider = getToken) {
  const headers = {};
  if (includeJson) {
    headers['Content-Type'] = 'application/json';
  }
  const token = typeof tokenProvider === 'function' ? tokenProvider() : getToken();
  if (token) {
    headers.Authorization = `Bearer ${token}`;
  }
  return headers;
}

export async function parseErrorMessage(response) {
  if (response.status === 401) {
    return 'Sesión expirada o no autenticada. Inicia sesión nuevamente.';
  }
  try {
    const data = await response.json();
    if (data && (data.detail || data.mensaje || data.error)) {
      return data.detail || data.mensaje || data.error;
    }
  } catch (_) {
    // Respuesta sin cuerpo JSON
  }
  return `Error HTTP ${response.status}`;
}

export async function apiRequest(path, { method = 'GET', body = null, baseUrl = DEFAULT_BASE_URL, tokenProvider = getToken } = {}) {
  const hasBody = body !== null && body !== undefined;
  const response = await fetch(`${baseUrl}${path}`, {
    method,
    headers: buildHeaders(hasBody, tokenProvider),
    body: hasBody ? JSON.stringify(body) : undefined,
  });

  if (!response.ok) {
    throw new Error(await parseErrorMessage(response));
  }

  if (response.status === 204) {
    return null;
  }

  const text = await response.text();
  return text ? JSON.parse(text) : null;
}
