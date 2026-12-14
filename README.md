# MenteEnCasa

**MenteEnCasa** es una aplicación web orientada al apoyo emocional de estudiantes universitarios. Permite autenticarse institucionalmente, registrar emociones diarias, consultar resúmenes semanales y patrones de estrés, acceder a soporte mediante chat anónimo, explorar recomendaciones de bienestar, gestionar recordatorios de autocuidado y administrar políticas de privacidad y consentimientos.

- **Curso:** Ingeniería de Software II — Proyecto Final 2026-B
- **Docente:** DSc. Edgar Sarmiento Calisaya
- **Stack principal:** Java 21 · Spring Boot 3.3.2 · Maven · JUnit 5 + Mockito · JaCoCo · SonarQube · Jenkins · Postman (BDD) · OpenAPI 3.0 / Swagger · Frontend SPA (HTML + CSS + JS)

---

## Índice

1. [Equipo de trabajo](#equipo-de-trabajo)
2. [Propósito del proyecto](#propósito-del-proyecto)
3. [Funcionalidades](#funcionalidades)
4. [Modelo de Dominio](#modelo-de-dominio)
5. [Visión General de Arquitectura](#visión-general-de-arquitectura)
6. [Módulos y Servicios REST (OpenAPI / Swagger)](#módulos-y-servicios-rest-openapi--swagger)
7. [Pipeline de CI/CD (Jenkins)](#pipeline-de-cicd-jenkins)
8. [Prácticas de Desarrollo Aplicadas](#prácticas-de-desarrollo-aplicadas)
9. [Gestión de Proyecto y Flujo de Git](#gestión-de-proyecto-y-flujo-de-git)
10. [Ejecución local](#ejecución-local)

---

## Equipo de trabajo

| Integrante | Rol / Bounded Context principal | Responsabilidades clave |
|---|---|---|
| **Canqui Ecos, Diego** | Líder · BC5 – Notificaciones + Común | Coordinación técnica, `DatosAuditoria` común, API `/api/v1/notificaciones`, pipeline CI/CD Jenkins + SonarQube y consolidación |
| **Huamani Sabina, Johan Diego** | BC1 – Autenticación | Credenciales institucionales, sesiones y autenticación (`/api/v1/auth`) |
| **Ramos Mamani, Rodrigo Abraham** | BC2 – Seguimiento Emocional | Bitácora emocional, historial, resumen semanal y detección de patrones (`/api/v1/seguimiento`) |
| **Villanueva Flores, Diego Mauricio** | BC3 – Soporte Chat + Frontend SPA | Chat anónimo estudiante–psicólogo (`/api/v1/support-chats`), extracción SPA (`frontend/`) y CORS |
| **Ramos Chambi, Luis Enrique** | BC4 – Recomendaciones y BC6 – Privacidad | Catálogo de recomendaciones (`/api/v1/recomendaciones`), políticas de privacidad y consentimientos (`/api/v1/privacidad`) |

---

## Propósito del proyecto

Brindar a los estudiantes universitarios una herramienta digital segura y modular que facilite el monitoreo de su estado emocional, la detección temprana de patrones de estrés, el acceso a recursos de bienestar y la comunicación anónima con soporte psicológico, evolucionada mediante prácticas de **Domain-Driven Design (DDD)**, **Clean Architecture**, **pruebas automatizadas** y **CI/CD**.

---

## Funcionalidades

### Funcionalidades de alto nivel (Casos de Uso)

- **Autenticación institucional (BC1):** registro público de usuarios (`ESTUDIANTE` y `PSICOLOGO`), inicio y cierre de sesión validando usuarios reales con contraseñas protegidas mediante hash `PBKDF2WithHmacSHA256` con sal aleatoria y emisión de JWT HS256 con rol.
- **Seguimiento emocional (BC2):** registro diario de emociones, consulta de historial, cálculo de resumen semanal y detección de patrones de estrés sostenido.
- **Soporte mediante chat anónimo (BC3):** creación de sesiones anónimas con pseudónimo, envío de mensajes, cierre de sesión y listado de sesiones activas por psicólogo.
- **Recomendaciones de bienestar (BC4):** creación, listado filtrado por tipo, consulta de actividades sugeridas y eliminación de recomendaciones.
- **Notificaciones y recordatorios (BC5):** programación, listado por estudiante, consulta por ID, desactivación y eliminación de recordatorios de autocuidado.
- **Privacidad y seguridad (BC6):** consulta de la política de privacidad vigente y registro de aceptación o rechazo de consentimientos por estudiante.

### Diagrama de Casos de Uso

![Diagrama de casos de uso](docs/uml/CasosUso.jpeg)

### Prototipo / GUI

![Prototipo de la interfaz](docs/uml/Prototipo.png)

---

## Modelo de Dominio

El sistema se organiza en seis **Bounded Contexts** (DDD) independientes que se comunican únicamente por identificadores (`UUID`, como `estudianteId`), sin referencias directas entre modelos de distintos módulos:

| Módulo / Bounded Context | Paquete base | Entidades, Agregados y VOs clave |
|---|---|---|
| **Común** | `pe.edu.unsa.menteencasa.comun` | `DatosAuditoria`, `CorsConfig` (CORS global único), `AutorizacionRequestHelper`, `AccesoDenegadoException` |
| **BC1 – Autenticación** | `pe.edu.unsa.menteencasa.autenticacion` | `Usuario`, `RolUsuario`, `Sesion`, `CredencialesInstitucionales`, `SesionFactory`, `Pbkdf2PasswordHasher`, `HmacJwtTokenProvider`, `JwtAuthenticationFilter`, `UsuarioConsultaApi` |
| **BC2 – Seguimiento Emocional** | `pe.edu.unsa.menteencasa.seguimiento` | `BitacoraEmocional`, `Emocion`, `EscalaEmocional`, `CategoriaEmocional`, `ResumenSemanal`, `AnalisisEmocionalService` |
| **BC3 – Soporte Chat** | `pe.edu.unsa.menteencasa.soportechat` | `ChatSession`, `Message`, `AnonymousPseudonym`, `ChatSessionStatus`, `SenderRole` |
| **BC4 – Recomendaciones** | `pe.edu.unsa.menteencasa.recomendaciones` | `Recomendacion`, `TiposRecomendacion`, `RecomendacionFactory`, `RecomendacionService` |
| **BC5 – Notificaciones** | `pe.edu.unsa.menteencasa.notificaciones` | `Recordatorio`, `RecordatorioRepository` |
| **BC6 – Privacidad y Seguridad** | `pe.edu.unsa.menteencasa.privacidad` | `PoliticaPrivacidad`, `Consentimiento`, `PoliticaPrivacidadRepository` |

### Diagrama de Clases

![Diagrama de clases del dominio](docs/uml/MenteenCasa.png)

---

## Visión General de Arquitectura

El proyecto evoluciona de una arquitectura monolítica por capas hacia un **Monolito Modular basado en DDD y Arquitectura Limpia (*Package by Feature*)**, con frontend desacoplado en `frontend/` consumiendo APIs REST JSON:

```text
src/main/java/pe/edu/unsa/menteencasa/
├── MenteEnCasaApplication.java  # Punto de entrada neutral del monolito Spring Boot
├── comun/                       # Kernel transversal (DatosAuditoria, CorsConfig, AutorizacionRequestHelper)
├── autenticacion/               # BC1 (api + JWT filter, application + UsuarioConsultaApi, domain, infrastructure)
├── seguimiento/                 # BC2 (api, application, domain, infrastructure)
├── soportechat/                 # BC3 (api, application, domain, infrastructure)
├── recomendaciones/             # BC4 (api, application, domain, infrastructure)
├── notificaciones/              # BC5 (api, application, domain, infrastructure)
└── privacidad/                  # BC6 (api, application + PrivacidadConsultaApi, domain, infrastructure)
frontend/                        # Cliente SPA desacoplado (HTML + CSS + JS)
```

### Comunicación desacoplada entre módulos y Autorización (`403`)

- **Contratos públicos en `application/` (sin acoplar `domain/` ni `infrastructure/`):**
  - `autenticacion/application/UsuarioConsultaApi` expone `UsuarioResumenDto` (`id`, `codigoUniversitario`, `nombreCompleto`, `rol`, `activo`) sin exponer hashes ni entidades internas.
  - **BC5 (`notificaciones`)** consulta `UsuarioConsultaApi` al crear recordatorios (`404` si el estudiante no existe).
  - **BC3 (`soportechat`)** consulta `UsuarioConsultaApi` al iniciar un chat (`404` si el psicólogo no existe, `400` si está inactivo o no tiene rol `PSICOLOGO`).
  - **BC6 (`privacidad`)** expone `PrivacidadConsultaApi` (`tieneConsentimientoVigente(estudianteId)`).
- **Autorización transversal sin acoplar BCs a `autenticacion.api`:**
  - `comun/AutorizacionRequestHelper` lee la identidad y rol propagados por `JwtAuthenticationFilter` y aplica rechazo **`403 Forbidden`**:
    - Propiedad del `estudianteId` en **BC2**, **BC5** (incluyendo operaciones por `{id}`) y **BC6** (`POST /consentimientos`).
    - Propiedad de `sessionId` en `POST /api/v1/auth/logout` (**BC1**).
    - Control por rol `PSICOLOGO` en **BC3** (impide que un `ESTUDIANTE` suplante `PSYCHOLOGIST` o liste chats activos ajenos) y **BC4** (`POST`/`DELETE` restringidos a `PSICOLOGO`; `GET` abierto a autenticados).

### Reglas de capas (Inversión de Dependencias)

- **`api`** *(Presentación)*: controladores `@RestController` bajo `/api/v1/**`, DTOs HTTP, configuración manual de beans (`@Configuration`/`@Bean`) y manejadores de errores (`@RestControllerAdvice`).
- **`application`**: servicios de aplicación (`*AppService`, `*AppServiceImpl`) y casos de uso; orquestan el dominio sin depender de detalles HTTP ni de persistencia concreta.
- **`domain`**: entidades, value objects, factories, servicios de dominio e **interfaces de repositorio**. No depende de Spring ni de ninguna otra capa.
- **`infrastructure`**: implementaciones concretas en memoria de los repositorios (`InMemory*Repository`), aisladas por módulo y seguras para acceso concurrente.

Flujo de dependencias: `api → application → domain ← infrastructure`.

### Diagrama de Paquetes y Clases

![Diagrama de paquetes y clases](docs/uml/MenteenCasa.png)

---

## Módulos y Servicios REST (OpenAPI / Swagger)

Todos los servicios REST exponen contratos JSON bajo el prefijo `/api/v1/**`, documentados bajo el estándar **OpenAPI 3.0.3** en [`docs/openapi/`](docs/openapi/) y validables en [Swagger Editor](https://editor.swagger.io/).

- Contrato maestro consolidado: [`docs/openapi/openapi.yaml`](docs/openapi/openapi.yaml)
- Contratos individuales: [`openapi-bc1.yaml`](docs/openapi/openapi-bc1.yaml), [`openapi-bc2.yaml`](docs/openapi/openapi-bc2.yaml), [`openapi-bc3.yaml`](docs/openapi/openapi-bc3.yaml), [`openapi-bc4.yaml`](docs/openapi/openapi-bc4.yaml), [`openapi-bc5.yaml`](docs/openapi/openapi-bc5.yaml), [`openapi-bc6.yaml`](docs/openapi/openapi-bc6.yaml).

### BC1 — Autenticación JWT y Usuarios (`/api/v1/auth`)
**Propósito:** Registrar usuarios reales con contraseñas protegidas (`PBKDF2WithHmacSHA256` + sal), emitir tokens JWT HS256 con rol (`ESTUDIANTE`/`PSICOLOGO`) y proteger los endpoints `/api/v1/**`.
- `POST /api/v1/auth/register` — Público (sin JWT). Body JSON (`codigoUniversitario`, `nombreCompleto`, `contrasena`, `rol`). Registra un usuario real (`201`), rechaza duplicados (`409`) o formato inválido (`400`).
- `POST /api/v1/auth/login` — Público (sin JWT). Body JSON (`codigoUniversitario`, `contrasena`, `ipOrigen`). Valida usuario activo + hash y emite JWT Bearer con rol (`200` / `401` genérico / `400`).
- `GET /api/v1/auth/me` — Header `Authorization: Bearer <token>`. Retorna los claims (incluyendo `rol`) del usuario autenticado (`200` / `401`).
- `POST /api/v1/auth/logout` — Header `Authorization: Bearer <token>`. Revoca el token JWT y cierra la sesión (`200` / `401` / `403` si intenta cerrar una sesión ajena / `404` si no existe).
- **Modelos clave:** `Usuario`, `RolUsuario`, `Sesion`, `Pbkdf2PasswordHasher`, `UsuarioConsultaApi`, `JwtClaims`, `HmacJwtTokenProvider`, `JwtAuthenticationFilter`.

#### Cuentas precargadas en memoria (para pruebas y exposición)

| Código | Nombre | Rol | Contraseña | UUID |
|---|---|---|---|---|
| `20214567` | Diego Canqui | `ESTUDIANTE` | `Password123*` | Determinístico por código |
| `20261234` | Diego Villanueva | `ESTUDIANTE` | `password` | Determinístico por código |
| `10000001` | Dr. Rodrigo Rogers Maslow | `PSICOLOGO` | `Psico123*` | `11111111-1111-1111-1111-111111111111` |
| `10000002` | Dr. Johan Jung Erikson | `PSICOLOGO` | `Psico123*` | `22222222-2222-2222-2222-222222222222` |
| `10000003` | Dr. Luis Pavlov Skinner | `PSICOLOGO` | `Psico123*` | `44444444-4444-4444-4444-444444444444` |

### BC2 — Seguimiento Emocional (`/api/v1/seguimiento`)
**Propósito:** Registrar emociones diarias, consultar el historial y calcular métricas semanales de bienestar.
- `POST /api/v1/seguimiento/{estudianteId}/emociones` — Path `estudianteId` (UUID) + Body JSON de emoción. Registra una emoción en la bitácora.
- `GET /api/v1/seguimiento/{estudianteId}/resumen-semanal` — Path `estudianteId` (UUID). Devuelve el resumen semanal calculado.
- `GET /api/v1/seguimiento/{estudianteId}/historial` — Path `estudianteId` (UUID). Lista el historial emocional registrado.
- `GET /api/v1/seguimiento/{estudianteId}/patrones-estres` — Path `estudianteId` (UUID). Evalúa patrones de estrés sostenido.
- **Modelos clave:** `BitacoraEmocional`, `Emocion`, `ResumenSemanal`, `EscalaEmocional`.

### BC3 — Soporte Chat (`/api/v1/support-chats`)
**Propósito:** Facilitar sesiones de chat anónimo entre estudiantes y psicólogos sin exponer identidad personal.
- `POST /api/v1/support-chats` — Body JSON (`psychologistId`). Inicia una nueva sesión de chat anónimo validando que el psicólogo exista y esté activo en BC1.
- `GET /api/v1/support-chats/{chatId}` — Path `chatId` (UUID). Obtiene el detalle y mensajes de una sesión.
- `POST /api/v1/support-chats/{chatId}/messages` — Path `chatId` (UUID) + Body JSON (`senderRole`, `content`). Envía un mensaje anónimo.
- `POST /api/v1/support-chats/{chatId}/close` — Path `chatId` (UUID). Cierra una sesión activa.
- `GET /api/v1/support-chats/psychologists/{psychologistId}/active` — Path `psychologistId` (UUID). Lista sesiones activas asignadas a un psicólogo.
- **Modelos clave:** `ChatSession`, `Message`, `AnonymousPseudonym`, `ChatSessionStatus`.

### BC4 — Recomendaciones (`/api/v1/recomendaciones`)
**Propósito:** Gestionar y filtrar el catálogo de recomendaciones y actividades de bienestar emocional.
- `GET /api/v1/recomendaciones` — Query opcional `tipo`. Lista recomendaciones disponibles.
- `POST /api/v1/recomendaciones` — Body JSON (`titulo`, `contenido`, `tipo`). Crea una nueva recomendación (requiere rol `PSICOLOGO`).
- `GET /api/v1/recomendaciones/actividades` — Lista actividades sugeridas ordenadas por título.
- `GET /api/v1/recomendaciones/titulos` — Query `tipo`. Devuelve títulos únicos en mayúsculas.
- `GET /api/v1/recomendaciones/{id}` — Path `id` (UUID). Consulta una recomendación por ID.
- `DELETE /api/v1/recomendaciones/{id}` — Path `id` (UUID). Elimina una recomendación (requiere rol `PSICOLOGO`).
- **Modelos clave:** `Recomendacion`, `TiposRecomendacion`, `RecomendacionResponse`.

### BC5 — Notificaciones (`/api/v1/notificaciones`)
**Propósito:** Programar y administrar recordatorios de autocuidado emocional para cada estudiante.
- `POST /api/v1/notificaciones` — Body JSON (`estudianteId`, `mensaje`, `fechaProgramada`). Crea un recordatorio (`201`).
- `GET /api/v1/notificaciones` — Query `estudianteId` (UUID). Lista los recordatorios del estudiante.
- `GET /api/v1/notificaciones/{id}` — Path `id` (UUID). Consulta un recordatorio por identificador (`200` / `404`).
- `PATCH /api/v1/notificaciones/{id}/desactivar` — Path `id` (UUID). Desactiva un recordatorio activo (`200` / `404`).
- `DELETE /api/v1/notificaciones/{id}` — Path `id` (UUID). Elimina un recordatorio (`204` / `404`).
- **Modelos clave:** `Recordatorio`, `CrearRecordatorioHttpRequest`, `RecordatorioResponse`.

### BC6 — Privacidad y Seguridad (`/api/v1/privacidad`)
**Propósito:** Exponer la política de privacidad vigente y registrar el consentimiento informado del estudiante.
- `GET /api/v1/privacidad/politica-vigente` — Retorna la política de privacidad vigente (`200` / `404`).
- `POST /api/v1/privacidad/consentimientos` — Body JSON (`estudianteId`, `aceptado`). Registra la aceptación o rechazo de la política vigente (`201` / `400`).
- **Modelos clave:** `PoliticaPrivacidad`, `Consentimiento`, `PoliticaPrivacidadResponse`.

---

## Pipeline de CI/CD (Jenkins)

El pipeline declarativo está definido en [`Jenkinsfile`](Jenkinsfile) y separa cada responsabilidad (SRP) en etapas independientes, con disparador automático ante nuevos commits (`pollSCM` / GitHub Webhook):

| # | Etapa en `Jenkinsfile` | Herramienta | Descripción e integración |
| :-: | :--- | :--- | :--- |
| 1 | **Checkout** | Git / GitHub | Descarga el código fuente y etiqueta el build con el hash corto del commit. |
| 2 | **Verify Environment** | Maven + JDK 21 | Valida que el agente cuente con Maven y Java 21 antes de compilar. |
| 3 | **Compile** | Maven (`clean test-compile`) | Compila fuentes principales y de prueba verificando dependencias en `pom.xml`. |
| 4 | **Unit Tests (JUnit + Mockito)** | JUnit 5 + Mockito | Ejecuta las pruebas unitarias, de controladores (`MockMvc`) e integración (`-DexcludedGroups=functional`) y publica JUnit XML en Jenkins. |
| 5 | **Coverage Report (JaCoCo)** | JaCoCo (`0.8.15`) | Genera `target/site/jacoco/jacoco.xml` con la cobertura de código para auditoría y SonarQube. |
| 6 | **Build Executable JAR** | Maven (`package -DskipTests`) | Empaqueta el JAR ejecutable de Spring Boot (`target/menteencasa-1.0.0.jar`). |
| 7 | **Static Analysis (SonarQube)** | SonarQube + `sonar-maven-plugin` | Ejecuta el análisis estático con credencial segura `sonar-token` (Secret Text) reportando bugs, vulnerabilidades, code smells y cobertura JaCoCo. |
| 8 | **Functional Tests (Selenium)** | JUnit 5 + Selenium | Ejecuta `MenteEnCasaSpaSeleniumTest` (`-Dgroups=functional`) sobre el SPA y publica resultados JUnit XML. |
| 9 | **Start Application** | Spring Boot JAR | Levanta el JAR empaquetado en `http://localhost:8080` y espera hasta que el servidor responda listo. |
| 10 | **API Tests (Postman / Newman)** | Postman BDD + Newman | Ejecuta la colección [`postman/MenteEnCasa-BC1-Autenticacion-BDD.postman_collection.json`](postman/MenteEnCasa-BC1-Autenticacion-BDD.postman_collection.json), publica JUnit XML y archiva los reportes (deteniendo el JAR en `post.always`). |

### Otras pruebas y evidencias del proyecto

- **Pruebas Funcionales (Selenium — Lab 06):** suite automatizada en [`labs/lab06-pruebas-funcionales/`](labs/lab06-pruebas-funcionales/) con evidencias documentadas en [`docs/lab06-evidencias.md`](docs/lab06-evidencias.md) y [`docs/Lab_06_Pruebas_Funcionales.pdf`](docs/Lab_06_Pruebas_Funcionales.pdf).
- **Especificaciones BDD de APIs y Smells:** documentadas en [`docs/bdd-apis-especificaciones.md`](docs/bdd-apis-especificaciones.md) y [`docs/tabla-smells-practica08.md`](docs/tabla-smells-practica08.md).

---

## Prácticas de Desarrollo Aplicadas

### 1. Domain-Driven Design (DDD)

- **Entidades** con identidad única (`UUID`) y comportamiento encapsulado, como `Recordatorio` (BC5):

```java
public class Recordatorio {
    private final UUID id;
    private final UUID estudianteId;
    private final String mensaje;
    private final LocalDateTime fechaProgramada;
    private boolean activo;

    public void desactivar() {
        this.activo = false;
    }
}
```

- **Value Objects** inmutables que garantizan sus invariantes en el constructor, como `CredencialesInstitucionales` (BC1) o `AnonymousPseudonym` (BC3).
- **Repositorios** definidos como interfaces puras en `domain` e implementados en `infrastructure` (`InMemoryRecordatorioRepository`, `InMemoryBitacoraEmocionalRepository`, `InMemoryRecomendacionRepository`, `InMemoryPoliticaPrivacidadRepository`).

### 2. Principios SOLID

- **SRP (Responsabilidad Única):** separación estricta entre controladores HTTP (`api`), orquestación (`application`), reglas de negocio (`domain`) y persistencia (`infrastructure`), así como etapas separadas en `Jenkinsfile`.
- **OCP (Abierto/Cerrado):** al depender de interfaces de repositorio, es posible sustituir la persistencia en memoria por JPA/PostgreSQL sin alterar el dominio.
- **ISP (Segregación de Interfaces):** interfaces específicas por caso de uso (`RecordatorioAppService`, `BitacoraEmocionalAppService`, `ChatSessionAppService`).
- **DIP (Inversión de Dependencias):** las capas de aplicación y API dependen de abstracciones de dominio, inyectadas manualmente mediante `@Configuration` y `@Bean`.

### 3. Clean Code, Seguridad y Convenciones

- Validaciones tempranas (*guard clauses*) con `Objects.requireNonNull(...)` y excepciones de dominio mapeadas a respuestas HTTP limpias (`400`, `404`).
- Colecciones expuestas como no modificables y repositorios en memoria seguros entre hilos (`ConcurrentHashMap`).
- **Seguridad y privacidad:** nunca se almacenan contraseñas en claro ni se registran datos emocionales o mensajes de chat en consola/logs; las credenciales de SonarQube se gestionan exclusivamente vía Jenkins Credentials Binding.
- Cobertura y calidad monitoreadas continuamente con **JUnit 5 + Mockito + JaCoCo + SonarQube**.

---

## Gestión de Proyecto y Flujo de Git

### Gestión de Tareas e Issues (Kanban)

El seguimiento de requisitos, mejoras (refactorizaciones / smells) y correcciones se realiza mediante **GitHub Projects** + **GitHub Issues** con el flujo:

`TO-DO` → `CURRENT ITERATION` → `IN PROGRESS` → `FIX VALIDATION` → `DONE`

Cada commit se vincula a su issue correspondiente mediante la convención `fix #<numero-issue>` para mantener trazabilidad completa entre tablero, issues, commits y Pull Requests. (Histórico inicial de planificación también documentado en [`docs/trello.md`](docs/trello.md)).

### Estrategia de Ramas

- **`main`** — código estable listo para entrega y release.
- **`development`** — rama de integración donde se fusionan los módulos y mejoras mediante Pull Request.
- **`feat/*`, `refactor/*`, `fix/*`, `chore/*`** — ramas de trabajo por módulo o tarea.

Flujo de integración: `feature/refactor → development → main`.

---

## Ejecución local

Requisitos: **JDK 21** y **Maven 3.9+**.

```bash
# Ejecutar pruebas unitarias y generar reporte de cobertura JaCoCo
mvn test

# Compilar y empaquetar el JAR ejecutable
mvn package

# Ejecutar la aplicación Spring Boot en http://localhost:8080
mvn spring-boot:run
```
