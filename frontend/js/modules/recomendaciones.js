// Vista SPA de BC4 - Recomendaciones.
// Contrato con el shell:
//   mount(contenedor, { api })
//   api(ruta, { method, body }) devuelve el JSON (o null en 204) y lanza
//   un Error con { status, detail } si la respuesta no es 2xx.
// El token Bearer lo agrega api(); esta vista nunca lo toca.

const BASE = '/api/v1/recomendaciones';

export function mount(contenedor, { api, rol } = {}) {
  const puedeGestionar = !rol || rol === 'PSICOLOGO';
  contenedor.innerHTML = `
    <section class="modulo">
      <h2>Recomendaciones de bienestar</h2>
      <form data-id="filtro">
        <label>Filtrar por tipo
          <input name="tipo" list="bc4-tipos" placeholder="Todos">
        </label>
        <button type="submit">Filtrar</button>
        <button type="button" data-id="todas">Ver todas</button>
        <button type="button" data-id="actividades">Actividades sugeridas</button>
      </form>
      <datalist id="bc4-tipos"><option value="CONSEJO"><option value="ACTIVIDAD"></datalist>
      <p data-id="estado" class="status" role="status"></p>
      <ul data-id="lista"></ul>
      ${puedeGestionar ? `
        <h3>Nueva recomendación</h3>
        <form data-id="nueva">
          <label>Título <input name="titulo" required></label>
          <label>Contenido <textarea name="contenido" required></textarea></label>
          <label>Tipo <input name="tipo" list="bc4-tipos" required></label>
          <button type="submit">Guardar</button>
        </form>
      ` : '<p class="role-hint">Solo el equipo de psicología puede publicar o eliminar recomendaciones.</p>'}
    </section>`;

  const $ = (id) => contenedor.querySelector(`[data-id="${id}"]`);
  const estado = $('estado');
  const lista = $('lista');
  let rutaActual = BASE;
  let ultimaConsulta = 0;

  // textContent y no innerHTML: el texto lo escriben usuarios (evita XSS).
  function crear(etiqueta, texto) {
    const nodo = document.createElement(etiqueta);
    nodo.textContent = texto;
    return nodo;
  }

  function tarjeta(r) {
    const item = document.createElement('li');
    item.append(crear('strong', r.titulo), crear('small', r.tipo), crear('p', r.contenido));
    if (puedeGestionar) {
      const borrar = crear('button', 'Eliminar');
      borrar.type = 'button';
      borrar.setAttribute('aria-label', `Eliminar ${r.titulo}`);
      borrar.addEventListener('click', () =>
        ejecutar(async () => {
          await api(`${BASE}/${encodeURIComponent(r.id)}`, { method: 'DELETE' });
          await cargar(rutaActual);
        }));
      item.append(borrar);
    }
    return item;
  }

  async function cargar(ruta) {
    rutaActual = ruta;
    const consulta = ++ultimaConsulta;
    estado.classList.remove('error');
    estado.textContent = 'Cargando...';
    lista.replaceChildren();
    const datos = await api(ruta);
    if (consulta !== ultimaConsulta) return; // llegó tarde: hay un filtro más nuevo
    lista.replaceChildren(...datos.map(tarjeta));
    estado.textContent = datos.length ? `${datos.length} resultado(s)` : 'No hay recomendaciones.';
  }

  async function ejecutar(accion) {
    try {
      estado.classList.remove('error');
      await accion();
    } catch (error) {
      estado.classList.add('error');
      estado.textContent = error.status === 401
        ? 'Tu sesión expiró. Vuelve a iniciar sesión.'
        : error.detail || 'No se pudo completar la operación.';
    }
  }

  $('filtro').addEventListener('submit', (evento) => {
    evento.preventDefault();
    const tipo = evento.target.elements.tipo.value.trim();
    ejecutar(() => cargar(tipo ? `${BASE}?tipo=${encodeURIComponent(tipo)}` : BASE));
  });
  $('todas').addEventListener('click', () => {
    $('filtro').reset();
    ejecutar(() => cargar(BASE));
  });
  $('actividades').addEventListener('click', () => ejecutar(() => cargar(`${BASE}/actividades`)));
  const formNueva = $('nueva');
  if (formNueva) {
    formNueva.addEventListener('submit', (evento) => {
      evento.preventDefault();
      const formulario = evento.target;
      const boton = formulario.querySelector('button');
      boton.disabled = true; // evita duplicados por doble clic
      ejecutar(async () => {
        await api(BASE, { method: 'POST', body: Object.fromEntries(new FormData(formulario)) });
        formulario.reset();
        $('filtro').reset();
        await cargar(BASE);
      }).finally(() => { boton.disabled = false; });
    });
  }

  ejecutar(() => cargar(BASE));
}
