# Especificaciones BDD de las APIs REST — Mente en Casa

> **Proyecto:** Mente en Casa (Aplicación de apoyo emocional para estudiantes universitarios)  
> **Arquitectura:** DDD por Bounded Contexts (BC1–BC6) · Spring Boot 3.3.2 · Java 21  
> **Convención de pruebas:** Behavior-Driven Development (BDD — Gherkin `Given / When / Then`) ejecutable en Postman mediante `pm.test()` y `pm.expect()`.  
> **Entorno compartido Postman:** `MenteEnCasa-Local` (`{{base_url}} = http://localhost:8080`, `{{jwt_token}}`)

---

## 1. BC1 — Autenticación Institucional

```gherkin
Feature: Autenticación institucional de estudiantes (BC1)
  Como estudiante universitario
  Quiero autenticarme con mi código universitario y contraseña institucional
  Para acceder de forma segura a los servicios de apoyo emocional

  Background:
    Given el servicio backend está disponible en "{{base_url}}"
    And los encabezados HTTP incluyen "Content-Type: application/json"

  Scenario: Inicio de sesión institucional exitoso
    Given un estudiante registrado con código universitario "20214567" y contraseña válida
    When envía una petición POST a "/api/v1/auth/login" con sus credenciales institucionales e IP de origen
    Then el código de estado HTTP debe ser 200
    And la respuesta JSON debe contener un "id" de sesión válido y "activa" igual a true
    And el cliente guarda el identificador de sesión para futuras peticiones

  Scenario: Rechazo de inicio de sesión con código universitario inválido
    Given un código universitario con formato incorrecto "123"
    When envía una petición POST a "/api/v1/auth/login"
    Then el código de estado HTTP debe ser 400
    And no se debe registrar ni exponer la contraseña en texto plano en logs ni respuestas

  Scenario: Cierre de sesión institucional activo
    Given una sesión activa previamente autenticada con "{{sessionId}}"
    When envía una petición POST a "/api/v1/auth/logout" con el "sessionId"
    Then el código de estado HTTP debe ser 200
    And la sesión queda invalidada en el repositorio
```

---

## 2. BC2 — Seguimiento Emocional

```gherkin
Feature: Gestión de bitácora y seguimiento emocional (BC2)
  Como estudiante
  Quiero registrar mis emociones diarias y consultar resúmenes y patrones de estrés
  Para monitorear mi bienestar emocional a lo largo de la semana

  Background:
    Given el servicio backend está disponible en "{{base_url}}"
    And existe un estudiante identificado únicamente por su UUID "{{estudianteId}}"

  Scenario: Registrar una emoción válida en la bitácora del estudiante
    Given una fecha "2026-12-08", tipo "estres", escala 7 y descripción "Semana de exámenes finales"
    When envía una petición POST a "/api/seguimiento/bitacoras/{{estudianteId}}/emociones"
    Then el código de estado HTTP debe ser 201

  Scenario: Consultar el historial completo de emociones registradas
    Given que el estudiante tiene al menos una emoción registrada en su bitácora
    When envía una petición GET a "/api/seguimiento/bitacoras/{{estudianteId}}/historial"
    Then el código de estado HTTP debe ser 200
    And la respuesta JSON debe ser una lista no vacía de registros emocionales
    And cada elemento debe incluir "id", "fecha", "tipo", "valorEscala", "categoria" e "indicaEstres"

  Scenario: Consultar el historial emocional filtrado por rango de fechas
    Given un rango válido con "desde=2026-12-01" y "hasta=2026-12-31"
    When envía una petición GET a "/api/seguimiento/bitacoras/{{estudianteId}}/historial?desde=2026-12-01&hasta=2026-12-31"
    Then el código de estado HTTP debe ser 200
    And todos los registros devueltos deben pertenecer al rango solicitado

  Scenario: Obtener el resumen semanal emocional
    Given una fecha de referencia semanal "2026-12-08"
    When envía una petición GET a "/api/seguimiento/bitacoras/{{estudianteId}}/resumen-semanal?semana=2026-12-08"
    Then el código de estado HTTP debe ser 200
    And la respuesta JSON debe contener las métricas calculadas de la semana

  Scenario: Detectar patrones de estrés sostenido
    Given que la bitácora del estudiante contiene registros emocionales
    When envía una petición GET a "/api/seguimiento/bitacoras/{{estudianteId}}/patrones-estres"
    Then el código de estado HTTP debe ser 200
    And la respuesta JSON debe ser una lista de alertas o patrones detectados
```

---

## 3. BC3 — Soporte Chat Anónimo

```gherkin
Feature: Chat anónimo de apoyo psicológico (BC3)
  Como estudiante
  Quiero iniciar un chat anónimo con un psicólogo, intercambiar mensajes y cerrar la sesión
  Para recibir contención emocional sin exponer mi identidad personal

  Background:
    Given el servicio backend está disponible en "{{base_url}}"
    And existe un psicólogo identificado por UUID "{{psychologistId}}"

  Scenario: Iniciar una nueva sesión de chat anónimo
    Given el identificador de psicólogo "{{psychologistId}}"
    When envía una petición POST a "/api/support-chats"
    Then el código de estado HTTP debe ser 201
    And la respuesta JSON debe contener un "id" UUID, un "studentPseudonym" anónimo y "status" igual a "ACTIVE"
    And el cliente guarda "{{chatId}}" para los siguientes escenarios

  Scenario: Enviar un mensaje como estudiante en una sesión activa
    Given una sesión de chat activa "{{chatId}}"
    When envía una petición POST a "/api/support-chats/{{chatId}}/messages" con rol "STUDENT" y contenido no vacío
    Then el código de estado HTTP debe ser 200
    And la lista "messages" debe incrementarse incluyendo el mensaje enviado con rol "STUDENT"

  Scenario: Enviar un mensaje de respuesta como psicólogo
    Given una sesión de chat activa "{{chatId}}"
    When envía una petición POST a "/api/support-chats/{{chatId}}/messages" con rol "PSYCHOLOGIST"
    Then el código de estado HTTP debe ser 200
    And la lista "messages" debe contener la respuesta del psicólogo

  Scenario: Consultar el detalle de una sesión de chat por ID
    Given una sesión de chat existente "{{chatId}}"
    When envía una petición GET a "/api/support-chats/{{chatId}}"
    Then el código de estado HTTP debe ser 200
    And la respuesta JSON debe coincidir con el "id" solicitado y preservar el seudónimo anónimo

  Scenario: Listar sesiones activas asignadas a un psicólogo
    Given al menos una sesión activa para "{{psychologistId}}"
    When envía una petición GET a "/api/support-chats/psychologists/{{psychologistId}}/active"
    Then el código de estado HTTP debe ser 200
    And la respuesta JSON debe ser una lista de sesiones con "status" igual a "ACTIVE"

  Scenario: Cerrar una sesión de chat activa
    Given una sesión de chat activa "{{chatId}}"
    When envía una petición POST a "/api/support-chats/{{chatId}}/close"
    Then el código de estado HTTP debe ser 200
    And el campo "status" de la sesión debe cambiar a "CLOSED"
```

---

## 4. BC4 — Recomendaciones de Bienestar

```gherkin
Feature: Catálogo de recomendaciones y actividades de bienestar (BC4)
  Como estudiante o administrador de bienestar
  Quiero crear, consultar, filtrar y eliminar recomendaciones de autocuidado
  Para ofrecer recursos prácticos de salud mental organizados por categoría

  Background:
    Given el servicio backend está disponible en "{{base_url}}"

  Scenario: Crear una nueva recomendación de bienestar
    Given un título "Respiracion 4-7-8", contenido descriptivo y tipo "Bienestar"
    When envía una petición POST a "/api/recomendaciones"
    Then el código de estado HTTP debe ser 201
    And la respuesta JSON debe incluir "id", "titulo", "contenido", "tipo" y "creadoEn"
    And el cliente guarda "{{recomendacionId}}"

  Scenario: Listar todas las recomendaciones disponibles
    Given que existen recomendaciones registradas
    When envía una petición GET a "/api/recomendaciones"
    Then el código de estado HTTP debe ser 200
    And la respuesta JSON debe ser una lista con al menos un elemento

  Scenario: Filtrar recomendaciones por tipo
    Given el parámetro de consulta "tipo=Bienestar"
    When envía una petición GET a "/api/recomendaciones?tipo=Bienestar"
    Then el código de estado HTTP debe ser 200
    And todas las recomendaciones devueltas deben tener "tipo" igual a "Bienestar"

  Scenario: Consultar una recomendación específica por ID
    Given una recomendación existente "{{recomendacionId}}"
    When envía una petición GET a "/api/recomendaciones/{{recomendacionId}}"
    Then el código de estado HTTP debe ser 200
    And el campo "id" debe coincidir con "{{recomendacionId}}"

  Scenario: Eliminar una recomendación existente
    Given una recomendación existente "{{recomendacionId}}"
    When envía una petición DELETE a "/api/recomendaciones/{{recomendacionId}}"
    Then el código de estado HTTP debe ser 204
```

---

## 5. BC5 — Notificaciones y Recordatorios

```gherkin
Feature: Gestión de recordatorios programados (BC5)
  Como estudiante
  Quiero crear, listar, desactivar y eliminar recordatorios de autocuidado
  Para mantener hábitos constantes de registro emocional

  Background:
    Given el servicio backend está disponible en "{{base_url}}"
    And existe un estudiante identificado por UUID "{{estudianteId}}"

  Scenario: Crear un recordatorio programado exitosamente
    Given un estudiante "{{estudianteId}}", mensaje "Registrar estado emocional del dia" y fecha futura "2026-12-09T18:00:00"
    When envía una petición POST a "/api/notificaciones/recordatorios"
    Then el código de estado HTTP debe ser 201
    And la respuesta JSON debe contener "id", "estudianteId", "mensaje", "fechaProgramada" y "activo" igual a true
    And el cliente guarda "{{recordatorioId}}"

  Scenario: Listar recordatorios de un estudiante
    Given que el estudiante "{{estudianteId}}" tiene al menos un recordatorio registrado
    When envía una petición GET a "/api/notificaciones/recordatorios?estudianteId={{estudianteId}}"
    Then el código de estado HTTP debe ser 200
    And la respuesta JSON debe ser una lista no vacía donde cada recordatorio pertenece a "{{estudianteId}}"

  Scenario: Consultar un recordatorio específico por ID
    Given un recordatorio existente "{{recordatorioId}}"
    When envía una petición GET a "/api/notificaciones/recordatorios/{{recordatorioId}}"
    Then el código de estado HTTP debe ser 200
    And el campo "id" debe coincidir con "{{recordatorioId}}" y "activo" debe ser true

  Scenario: Desactivar un recordatorio activo
    Given un recordatorio activo "{{recordatorioId}}"
    When envía una petición PATCH a "/api/notificaciones/recordatorios/{{recordatorioId}}/desactivar"
    Then el código de estado HTTP debe ser 200
    And el campo "activo" debe cambiar a false

  Scenario: Eliminar un recordatorio existente
    Given un recordatorio existente "{{recordatorioId}}"
    When envía una petición DELETE a "/api/notificaciones/recordatorios/{{recordatorioId}}"
    Then el código de estado HTTP debe ser 204

  Scenario: Rechazar la creación de un recordatorio con mensaje vacío
    Given un payload con "mensaje" vacío ""
    When envía una petición POST a "/api/notificaciones/recordatorios"
    Then el código de estado HTTP debe ser 400
```

---

## 6. BC6 — Privacidad y Seguridad

```gherkin
Feature: Gestión de política de privacidad y consentimientos (BC6)
  Como estudiante
  Quiero consultar la política de privacidad vigente y registrar mi consentimiento informado
  Para garantizar el tratamiento transparente de mis datos emocionales

  Background:
    Given el servicio backend está disponible en "{{base_url}}"

  Scenario: Consultar política de privacidad y estado de consentimiento (Demo integrada)
    Given una política de privacidad versión "1.0"
    When envía una petición GET a "/api/modules/bc6-privacy-security"
    Then el código de estado HTTP debe ser 200
    And la respuesta JSON debe confirmar "boundedContext" igual a "BC6 - Privacidad y Seguridad"
    And debe incluir "politicaId", "version" y "estudianteAcepto" igual a true
```

---

## Estructura de la Colección Postman BDD

La colección [MenteEnCasa-APIs-BDD.postman_collection.json](file:///home/satome/Documentos/IS2/Proyecto/IngSoftware_Proyecto/postman/MenteEnCasa-APIs-BDD.postman_collection.json) implementa exactamente esta jerarquía:

```text
MenteEnCasa - APIs BDD (Colección)
├── Feature: BC1 - Autenticacion Institucional
│   ├── Scenario: Login institucional exitoso (200)
│   ├── Scenario: Rechazar codigo universitario invalido (400)
│   └── Scenario: Cerrar sesion institucional activa (200)
├── Feature: BC2 - Seguimiento Emocional
│   ├── Scenario: Registrar emocion valida en bitacora (201)
│   ├── Scenario: Consultar historial completo de emociones (200)
│   ├── Scenario: Consultar historial por rango de fechas (200)
│   ├── Scenario: Obtener resumen semanal emocional (200)
│   └── Scenario: Detectar patrones de estres sostenido (200)
├── Feature: BC3 - Soporte Chat Anonimo
│   ├── Scenario: Iniciar sesion de chat anonimo (201)
│   ├── Scenario: Enviar mensaje como estudiante (200)
│   ├── Scenario: Enviar mensaje como psicologo (200)
│   ├── Scenario: Consultar detalle del chat por ID (200)
│   ├── Scenario: Listar chats activos por psicologo (200)
│   └── Scenario: Cerrar sesion de chat activa (200)
├── Feature: BC4 - Recomendaciones de Bienestar
│   ├── Scenario: Crear recomendacion de bienestar (201)
│   ├── Scenario: Listar todas las recomendaciones (200)
│   ├── Scenario: Filtrar recomendaciones por tipo (200)
│   ├── Scenario: Consultar recomendacion por ID (200)
│   └── Scenario: Eliminar recomendacion existente (204)
├── Feature: BC5 - Notificaciones y Recordatorios
│   ├── Scenario: Crear recordatorio programado exitosamente (201)  <-- Ejemplo BDD destacado
│   ├── Scenario: Listar recordatorios por estudiante (200)
│   ├── Scenario: Consultar recordatorio por ID (200)
│   ├── Scenario: Desactivar recordatorio activo (200)
│   ├── Scenario: Eliminar recordatorio existente (204)
│   └── Scenario: Rechazar recordatorio con mensaje vacio (400)
└── Feature: BC6 - Privacidad y Seguridad
    └── Scenario: Consultar politica y consentimiento vigente (200)
```
