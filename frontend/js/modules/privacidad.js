// Vista SPA de BC6 - Privacidad.
// mount(contenedor, { api, estudianteId }); ver el contrato en recomendaciones.js.
// estudianteId lo entrega el shell desde la sesión (JWT); no se escribe a mano.

const BASE = '/api/v1/privacidad';

export function mount(contenedor, { api, estudianteId }) {
  contenedor.innerHTML = `
    <section class="modulo">
      <h2>Privacidad de tus datos</h2>
      <article>
        <h3 data-id="version"></h3>
        <p data-id="contenido"></p>
      </article>
      <button type="button" data-id="aceptar" disabled>Acepto la política</button>
      <button type="button" data-id="rechazar" disabled>No acepto / revocar</button>
      <p data-id="estado" class="status" role="status">Cargando...</p>
    </section>`;

  const $ = (id) => contenedor.querySelector(`[data-id="${id}"]`);
  const botones = [$('aceptar'), $('rechazar')];
  const habilitar = (si) => botones.forEach((b) => { b.disabled = !si; });

  function mostrarError(error) {
    const mensajes = { 401: 'Tu sesión expiró. Vuelve a iniciar sesión.' };
    $('estado').classList.add('error');
    $('estado').textContent = mensajes[error.status] || error.detail || 'No se pudo completar la operación.';
  }

  async function registrar(aceptado) {
    habilitar(false);
    try {
      await api(`${BASE}/consentimientos`, { method: 'POST', body: { estudianteId, aceptado } });
      $('estado').classList.remove('error');
      $('estado').textContent = aceptado
        ? 'Registramos que aceptas la política.'
        : 'Registramos que no aceptas la política.';
    } catch (error) {
      mostrarError(error);
    } finally {
      habilitar(true);
    }
  }

  $('aceptar').addEventListener('click', () => registrar(true));
  $('rechazar').addEventListener('click', () => registrar(false));

  api(`${BASE}/politica-vigente`)
    .then((politica) => {
      $('version').textContent = `Política de privacidad, versión ${politica.version}`;
      $('contenido').textContent = politica.contenido;
      $('estado').textContent = estudianteId ? '' : 'Inicia sesión para registrar tu decisión.';
      habilitar(Boolean(estudianteId));
    })
    .catch(mostrarError);
}
