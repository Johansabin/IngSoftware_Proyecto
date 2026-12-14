const DEFAULT_BASE_URL = 'http://localhost:8080';
const TOKEN_KEY = 'jwt_token';
const ESTUDIANTE_ID_KEY = 'estudiante_id';
const CODIGO_USUARIO_KEY = 'codigo_usuario';
const ROL_USUARIO_KEY = 'rol_usuario';
const NOMBRE_USUARIO_KEY = 'nombre_usuario';

export function getToken() { return localStorage.getItem(TOKEN_KEY) || ''; }
export function getEstudianteId() { return localStorage.getItem(ESTUDIANTE_ID_KEY) || ''; }
export function getCodigoUsuario() { return localStorage.getItem(CODIGO_USUARIO_KEY) || ''; }
export function getRol() { return localStorage.getItem(ROL_USUARIO_KEY) || ''; }
export function getNombreUsuario() { return localStorage.getItem(NOMBRE_USUARIO_KEY) || ''; }
export function isAuthenticated() { return Boolean(getToken()); }

export function clearSessionStorage() {
  localStorage.removeItem(TOKEN_KEY);
  localStorage.removeItem(ESTUDIANTE_ID_KEY);
  localStorage.removeItem(CODIGO_USUARIO_KEY);
  localStorage.removeItem(ROL_USUARIO_KEY);
  localStorage.removeItem(NOMBRE_USUARIO_KEY);
}

async function parseErrorMessage(response) {
  try {
    const data = await response.json();
    if (data && (data.mensaje || data.error)) return data.mensaje || data.error;
  } catch (_) {}
  return `Error HTTP ${response.status}`;
}

export async function login(codigoUniversitario, contrasena, { baseUrl = DEFAULT_BASE_URL } = {}) {
  const response = await fetch(`${baseUrl}/api/v1/auth/login`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ codigoUniversitario, contrasena, ipOrigen: '127.0.0.1' }),
  });
  if (!response.ok) throw new Error(await parseErrorMessage(response));
  const data = await response.json();
  const token = data.token || data.accessToken || '';
  if (token) localStorage.setItem(TOKEN_KEY, token);
  if (data.estudianteId) localStorage.setItem(ESTUDIANTE_ID_KEY, data.estudianteId);
  if (data.codigoUniversitario || data.codigoUsuario) {
    localStorage.setItem(CODIGO_USUARIO_KEY, data.codigoUniversitario || data.codigoUsuario);
  }
  if (data.rol) localStorage.setItem(ROL_USUARIO_KEY, data.rol);
  if (data.nombreCompleto) localStorage.setItem(NOMBRE_USUARIO_KEY, data.nombreCompleto);
  return data;
}

export async function obtenerUsuarioActual({ baseUrl = DEFAULT_BASE_URL } = {}) {
  const token = getToken();
  const response = await fetch(`${baseUrl}/api/v1/auth/me`, {
    method: 'GET',
    headers: token ? { Authorization: `Bearer ${token}` } : {},
  });
  if (response.status === 401) {
    clearSessionStorage();
    throw new Error('Sesión expirada o no autenticada.');
  }
  if (!response.ok) throw new Error(await parseErrorMessage(response));
  return response.json();
}

export async function logout({ baseUrl = DEFAULT_BASE_URL } = {}) {
  const token = getToken();
  try {
    if (token) {
      await fetch(`${baseUrl}/api/v1/auth/logout`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json', Authorization: `Bearer ${token}` },
        body: JSON.stringify({}),
      });
    }
  } finally {
    clearSessionStorage();
  }
}

export async function authFetch(url, options = {}) {
  const token = getToken();
  const headers = new Headers(options.headers || {});
  if (token) headers.set('Authorization', `Bearer ${token}`);
  const response = await fetch(url, { ...options, headers });
  if (response.status === 401) clearSessionStorage();
  return response;
}

function escapeHtml(text) {
  return String(text)
    .replaceAll('&', '&amp;').replaceAll('<', '&lt;')
    .replaceAll('>', '&gt;').replaceAll('"', '&quot;').replaceAll("'", '&#39;');
}

export function mountAuth(container, options = {}) {
  const config = {
    baseUrl: options.baseUrl || DEFAULT_BASE_URL,
    onAuthChange: typeof options.onAuthChange === 'function' ? options.onAuthChange : () => {},
  };

  function render() {
    const autenticado = isAuthenticated();
    container.innerHTML = `
      <section class="module-auth" aria-label="Autenticación Institucional">
        <header>
          <h2>Acceso Institucional UNSA (JWT)</h2>
          <p>Inicia sesión con tu código universitario de 8 dígitos.</p>
        </header>
        <div id="auth-status" role="status" aria-live="polite"></div>
        ${autenticado ? `
          <div id="auth-session-card">
            <p><strong>Estado:</strong> Sesión activa con JWT Bearer</p>
            <p><strong>Código Universitario:</strong> ${escapeHtml(getCodigoUsuario())}</p>
            <p><strong>ID Estudiante (UUID):</strong> ${escapeHtml(getEstudianteId())}</p>
            <button type="button" id="auth-verify-btn">Verificar Token (/me)</button>
            <button type="button" id="auth-logout-btn">Cerrar Sesión</button>
          </div>
        ` : `
          <form id="auth-login-form">
            <div>
              <label for="auth-codigo">Código Universitario (8 dígitos)</label>
              <input id="auth-codigo" name="codigoUniversitario" type="text" pattern="\\d{8}" maxlength="8" required placeholder="20214567" />
            </div>
            <div>
              <label for="auth-password">Contraseña Institucional</label>
              <input id="auth-password" name="contrasena" type="password" minlength="6" required placeholder="••••••••" />
            </div>
            <button type="submit">Iniciar Sesión</button>
          </form>
        `}
      </section>
    `;

    const statusEl = container.querySelector('#auth-status');
    const setStatus = (msg, isError = false) => {
      statusEl.textContent = msg;
      statusEl.dataset.state = isError ? 'error' : 'info';
    };

    const formEl = container.querySelector('#auth-login-form');
    if (formEl) {
      formEl.addEventListener('submit', async (e) => {
        e.preventDefault();
        setStatus('Autenticando...');
        try {
          const data = await login(
            container.querySelector('#auth-codigo').value.trim(),
            container.querySelector('#auth-password').value,
            config
          );
          config.onAuthChange(data);
          render();
        } catch (err) {
          setStatus(err.message, true);
        }
      });
    }

    const verifyBtn = container.querySelector('#auth-verify-btn');
    if (verifyBtn) {
      verifyBtn.addEventListener('click', async () => {
        setStatus('Verificando token JWT en /api/v1/auth/me...');
        try {
          const me = await obtenerUsuarioActual(config);
          setStatus(`Token válido para ${me.codigoUniversitario} (${me.estudianteId}).`);
        } catch (_) {
          config.onAuthChange(null);
          render();
        }
      });
    }

    const logoutBtn = container.querySelector('#auth-logout-btn');
    if (logoutBtn) {
      logoutBtn.addEventListener('click', async () => {
        setStatus('Cerrando sesión...');
        await logout(config);
        config.onAuthChange(null);
        render();
      });
    }
  }
  render();
}
