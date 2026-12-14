/**
 * Módulo SPA de Notificaciones y Recordatorios (BC5).
 * Consume /api/v1/notificaciones mediante fetch con cabecera Authorization: Bearer <token>.
 * Diseñado para integrarse con frontend/index.html y frontend/js/api.js (Persona 4)
 * y con el token JWT emitido por BC1 (Persona 2).
 */

const DEFAULT_BASE_URL = 'http://localhost:8080';
const ENDPOINT = '/api/v1/notificaciones';

function defaultGetToken() {
  return localStorage.getItem('jwt_token') || '';
}

function buildHeaders(getToken, includeJson = false) {
  const headers = {};
  if (includeJson) {
    headers['Content-Type'] = 'application/json';
  }
  const token = typeof getToken === 'function' ? getToken() : defaultGetToken();
  if (token) {
    headers.Authorization = `Bearer ${token}`;
  }
  return headers;
}

async function parseErrorMessage(response) {
  if (response.status === 401) {
    return 'Sesión expirada o no autenticada. Inicia sesión nuevamente.';
  }
  try {
    const data = await response.json();
    if (data && data.error) {
      return data.error;
    }
  } catch (_) {
    // Respuesta sin cuerpo JSON
  }
  return `Error HTTP ${response.status}`;
}

export async function listarRecordatorios(estudianteId, { baseUrl = DEFAULT_BASE_URL, getToken = defaultGetToken } = {}) {
  const url = `${baseUrl}${ENDPOINT}?estudianteId=${encodeURIComponent(estudianteId)}`;
  const response = await fetch(url, {
    method: 'GET',
    headers: buildHeaders(getToken),
  });
  if (!response.ok) {
    throw new Error(await parseErrorMessage(response));
  }
  return response.json();
}

export async function crearRecordatorio(payload, { baseUrl = DEFAULT_BASE_URL, getToken = defaultGetToken } = {}) {
  const response = await fetch(`${baseUrl}${ENDPOINT}`, {
    method: 'POST',
    headers: buildHeaders(getToken, true),
    body: JSON.stringify(payload),
  });
  if (!response.ok) {
    throw new Error(await parseErrorMessage(response));
  }
  return response.json();
}

export async function desactivarRecordatorio(id, { baseUrl = DEFAULT_BASE_URL, getToken = defaultGetToken } = {}) {
  const response = await fetch(`${baseUrl}${ENDPOINT}/${encodeURIComponent(id)}/desactivar`, {
    method: 'PATCH',
    headers: buildHeaders(getToken),
  });
  if (!response.ok) {
    throw new Error(await parseErrorMessage(response));
  }
  return response.json();
}

export async function eliminarRecordatorio(id, { baseUrl = DEFAULT_BASE_URL, getToken = defaultGetToken } = {}) {
  const response = await fetch(`${baseUrl}${ENDPOINT}/${encodeURIComponent(id)}`, {
    method: 'DELETE',
    headers: buildHeaders(getToken),
  });
  if (!response.ok) {
    throw new Error(await parseErrorMessage(response));
  }
}

function escapeHtml(text) {
  return String(text)
    .replaceAll('&', '&amp;')
    .replaceAll('<', '&lt;')
    .replaceAll('>', '&gt;')
    .replaceAll('"', '&quot;')
    .replaceAll("'", '&#39;');
}

/**
 * Monta la vista de Notificaciones dentro de un contenedor DOM del SPA.
 * @param {HTMLElement} container
 * @param {{ baseUrl?: string, getToken?: () => string, estudianteId?: string }} options
 */
export function mountNotificaciones(container, options = {}) {
  const config = {
    baseUrl: options.baseUrl || DEFAULT_BASE_URL,
    getToken: options.getToken || defaultGetToken,
    estudianteId: options.estudianteId || localStorage.getItem('estudiante_id') || '',
  };

  container.innerHTML = `
    <section class="module-notificaciones" aria-label="Notificaciones y Recordatorios">
      <header>
        <h2>Recordatorios de Autocuidado</h2>
        <p>Programa recordatorios para mantener tus hábitos de registro emocional.</p>
      </header>

      <div id="notif-status" class="status" role="status" aria-live="polite"></div>

      <form id="notif-form">
        <div>
          <label for="notif-estudiante-id">ID de Estudiante (UUID)</label>
          <input id="notif-estudiante-id" name="estudianteId" type="text" required
                 value="${escapeHtml(config.estudianteId)}"
                 placeholder="11111111-1111-1111-1111-111111111111" />
        </div>
        <div>
          <label for="notif-mensaje">Mensaje</label>
          <input id="notif-mensaje" name="mensaje" type="text" required
                 placeholder="Registrar estado emocional del día" />
        </div>
        <div>
          <label for="notif-fecha">Fecha y hora programada</label>
          <input id="notif-fecha" name="fechaProgramada" type="datetime-local" required />
        </div>
        <button type="submit">Crear recordatorio</button>
        <button type="button" id="notif-refresh">Actualizar lista</button>
      </form>

      <div id="notif-list" aria-live="polite"></div>
    </section>
  `;

  const statusEl = container.querySelector('#notif-status');
  const formEl = container.querySelector('#notif-form');
  const estudianteInput = container.querySelector('#notif-estudiante-id');
  const mensajeInput = container.querySelector('#notif-mensaje');
  const fechaInput = container.querySelector('#notif-fecha');
  const refreshBtn = container.querySelector('#notif-refresh');
  const listEl = container.querySelector('#notif-list');

  const manana = new Date(Date.now() + 24 * 60 * 60 * 1000);
  const pad = (n) => String(n).padStart(2, '0');
  fechaInput.value = `${manana.getFullYear()}-${pad(manana.getMonth() + 1)}-${pad(manana.getDate())}T09:00`;

  function setStatus(message, isError = false) {
    statusEl.textContent = message;
    statusEl.dataset.state = isError ? 'error' : 'info';
    statusEl.classList.toggle('error', isError);
  }

  async function cargarLista() {
    const estudianteId = estudianteInput.value.trim();
    if (!estudianteId) {
      listEl.innerHTML = '<p>Ingresa un UUID de estudiante para consultar sus recordatorios.</p>';
      return;
    }

    setStatus('Cargando recordatorios...');
    try {
      const recordatorios = await listarRecordatorios(estudianteId, config);
      if (!recordatorios.length) {
        listEl.innerHTML = '<p>No hay recordatorios registrados todavía.</p>';
        setStatus('');
        return;
      }

      listEl.innerHTML = `
        <ul>
          ${recordatorios
            .map(
              (item) => `
            <li data-id="${escapeHtml(item.id)}">
              <div class="notif-header">
                <strong>${escapeHtml(item.mensaje)}</strong>
                <small>${item.activo ? 'Activo' : 'Inactivo'}</small>
              </div>
              <p class="notif-date">${escapeHtml(String(item.fechaProgramada || '').replace('T', ' '))}</p>
              <div class="notif-actions">
                ${
                  item.activo
                    ? `<button type="button" data-action="desactivar" data-id="${escapeHtml(item.id)}">Desactivar</button>`
                    : ''
                }
                <button type="button" data-action="eliminar" data-id="${escapeHtml(item.id)}">Eliminar</button>
              </div>
            </li>
          `
            )
            .join('')}
        </ul>
      `;
      setStatus('');
    } catch (err) {
      setStatus(err.message, true);
    }
  }

  formEl.addEventListener('submit', async (event) => {
    event.preventDefault();
    const estudianteId = estudianteInput.value.trim();
    const mensaje = mensajeInput.value.trim();
    const rawFecha = fechaInput.value;
    const fechaProgramada = rawFecha.length === 16 ? `${rawFecha}:00` : rawFecha;

    setStatus('Creando recordatorio...');
    try {
      await crearRecordatorio({ estudianteId, mensaje, fechaProgramada }, config);
      mensajeInput.value = '';
      setStatus('Recordatorio creado correctamente.');
      await cargarLista();
    } catch (err) {
      setStatus(err.message, true);
    }
  });

  refreshBtn.addEventListener('click', () => {
    cargarLista();
  });

  listEl.addEventListener('click', async (event) => {
    const button = event.target.closest('button[data-action]');
    if (!button) {
      return;
    }
    const { action, id } = button.dataset;
    try {
      if (action === 'desactivar') {
        setStatus('Desactivando recordatorio...');
        await desactivarRecordatorio(id, config);
        setStatus('Recordatorio desactivado.');
      } else if (action === 'eliminar') {
        setStatus('Eliminando recordatorio...');
        await eliminarRecordatorio(id, config);
        setStatus('Recordatorio eliminado.');
      }
      await cargarLista();
    } catch (err) {
      setStatus(err.message, true);
    }
  });

  if (config.estudianteId) {
    cargarLista();
  }
}
