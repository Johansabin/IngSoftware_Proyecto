/**
 * Módulo SPA de Soporte Chat Anónimo (BC3).
 * Consume /api/v1/support-chats mediante el cliente compartido frontend/js/api.js.
 */

import { DEFAULT_BASE_URL, apiRequest, getToken } from '../api.js';

const ENDPOINT = '/api/v1/support-chats';

export async function startChat(psychologistId, { baseUrl = DEFAULT_BASE_URL, tokenProvider = getToken } = {}) {
  return apiRequest(ENDPOINT, {
    method: 'POST',
    body: { psychologistId },
    baseUrl,
    tokenProvider,
  });
}

export async function sendMessage(chatId, content, senderRole, { baseUrl = DEFAULT_BASE_URL, tokenProvider = getToken } = {}) {
  return apiRequest(`${ENDPOINT}/${encodeURIComponent(chatId)}/messages`, {
    method: 'POST',
    body: { content, senderRole },
    baseUrl,
    tokenProvider,
  });
}

export async function closeChat(chatId, { baseUrl = DEFAULT_BASE_URL, tokenProvider = getToken } = {}) {
  return apiRequest(`${ENDPOINT}/${encodeURIComponent(chatId)}/close`, {
    method: 'POST',
    baseUrl,
    tokenProvider,
  });
}

export async function getChat(chatId, { baseUrl = DEFAULT_BASE_URL, tokenProvider = getToken } = {}) {
  return apiRequest(`${ENDPOINT}/${encodeURIComponent(chatId)}`, {
    method: 'GET',
    baseUrl,
    tokenProvider,
  });
}

export async function loadActiveChats(psychologistId, { baseUrl = DEFAULT_BASE_URL, tokenProvider = getToken } = {}) {
  return apiRequest(`${ENDPOINT}/psychologists/${encodeURIComponent(psychologistId)}/active`, {
    method: 'GET',
    baseUrl,
    tokenProvider,
  });
}

function escapeHtml(text) {
  return String(text ?? '')
    .replaceAll('&', '&amp;')
    .replaceAll('<', '&lt;')
    .replaceAll('>', '&gt;')
    .replaceAll('"', '&quot;')
    .replaceAll("'", '&#39;');
}

function renderChatCard(chat) {
  const messages = (chat.messages || []).map(message => `
    <div class="message">
      <strong>${escapeHtml(message.senderRole)}</strong>
      <div>${escapeHtml(message.content)}</div>
      <small>${escapeHtml(message.sentAt)}</small>
    </div>
  `).join('');

  return `
    <div class="chat-card">
      <strong>Chat ${escapeHtml(chat.id)}</strong>
      <div>Estudiante: ${escapeHtml(chat.studentPseudonym)}</div>
      <div>Psicologo: ${escapeHtml(chat.psychologistId)}</div>
      <div>Estado: ${escapeHtml(chat.status)}</div>
      ${messages || '<p>Sin mensajes todavia.</p>'}
    </div>
  `;
}

/**
 * Monta la vista de Soporte Chat Anónimo dentro de un contenedor DOM del SPA.
 * @param {HTMLElement} container
 * @param {{ baseUrl?: string, getToken?: () => string }} options
 */
export function mountChat(container, options = {}) {
  const config = {
    baseUrl: options.baseUrl || DEFAULT_BASE_URL,
    tokenProvider: options.getToken || getToken,
  };

  container.innerHTML = `
    <section class="module-chat" aria-label="Soporte Chat Anonimo">
      <div class="app-header">
        <p class="app-title">Soporte Chat</p>
        <p class="app-subtitle">Sesion anonima con psicologo</p>
      </div>

      <label for="psychologistId">ID de Psicologo (UUID)</label>
      <input id="psychologistId" class="input" value="22222222-2222-2222-2222-222222222222">
      <button id="btnStartChat" class="action" type="button">Crear chat</button>

      <label for="chatId">Chat ID</label>
      <input id="chatId" class="input" placeholder="Chat ID">

      <label for="senderRole">Rol</label>
      <select id="senderRole" class="input">
        <option value="STUDENT">Estudiante</option>
        <option value="PSYCHOLOGIST">Psicologo</option>
      </select>

      <label for="content">Mensaje</label>
      <textarea id="content" class="input">Hola, necesito apoyo.</textarea>

      <button id="btnSendMessage" class="action secondary-action" type="button">Enviar mensaje</button>
      <button id="btnLoadActiveChats" class="action" type="button">Ver chats activos</button>
      <button id="btnCloseChat" class="action danger-action" type="button">Cerrar chat</button>

      <div id="chatStatus" class="status" role="status" aria-live="polite">Listo para crear una sesion.</div>
      <div id="chatResult"></div>
    </section>
  `;

  const psychologistInput = container.querySelector('#psychologistId');
  const chatIdInput = container.querySelector('#chatId');
  const senderRoleSelect = container.querySelector('#senderRole');
  const contentInput = container.querySelector('#content');
  const chatStatus = container.querySelector('#chatStatus');
  const chatResult = container.querySelector('#chatResult');

  container.querySelector('#btnStartChat').addEventListener('click', async () => {
    try {
      const chat = await startChat(psychologistInput.value.trim(), config);
      chatIdInput.value = chat.id;
      chatResult.innerHTML = renderChatCard(chat);
      chatStatus.textContent = 'Chat creado correctamente.';
    } catch (error) {
      chatStatus.textContent = error.message;
    }
  });

  container.querySelector('#btnSendMessage').addEventListener('click', async () => {
    try {
      const chat = await sendMessage(
        chatIdInput.value.trim(),
        contentInput.value,
        senderRoleSelect.value,
        config
      );
      chatResult.innerHTML = renderChatCard(chat);
      chatStatus.textContent = 'Mensaje enviado correctamente.';
    } catch (error) {
      chatStatus.textContent = error.message;
    }
  });

  container.querySelector('#btnLoadActiveChats').addEventListener('click', async () => {
    try {
      const chats = await loadActiveChats(psychologistInput.value.trim(), config);
      chatResult.innerHTML = chats.length
        ? chats.map(renderChatCard).join('')
        : '<p>No hay chats activos para este psicologo.</p>';
      chatStatus.textContent = 'Consulta completada.';
    } catch (error) {
      chatStatus.textContent = error.message;
    }
  });

  container.querySelector('#btnCloseChat').addEventListener('click', async () => {
    try {
      const chat = await closeChat(chatIdInput.value.trim(), config);
      chatResult.innerHTML = renderChatCard(chat);
      chatStatus.textContent = 'Chat cerrado correctamente.';
    } catch (error) {
      chatStatus.textContent = error.message;
    }
  });
}
