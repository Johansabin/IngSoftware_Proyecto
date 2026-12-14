# Orientación del Proyecto y Auditoría del Módulo BC2 — Seguimiento Emocional

> **Rama auditada:** `development` (commit `801938b` — *Merge PR #80 `refactor/practica08-bc5-comun`*)  
> **Stack:** Java 21 · Spring Boot 3.3.2 · Maven · JUnit 5 + Mockito · JaCoCo 0.8.15 · SonarQube · Jenkins  
> **Línea base de pruebas (`mvn test`):** **203 tests** ejecutados, **0 fallos**, **0 errores**, **0 omitidos** (52 tests propios de BC2).

---

## 1. Arquitectura y Paquetes Actuales

### 1.1. Panorama general del repositorio

El repositorio se encuentra en una **arquitectura híbrida de transición** entre el esquema original (*Package by Layer* en carpetas raíz de `src/main/java`) y la arquitectura objetivo (*Package by Feature* bajo `pe.edu.unsa.menteencasa.<modulo>`), siguiendo como referencia la migración ya completada de **BC5 (`notificaciones`)** y el módulo transversal **`comun`**:

```text
src/main/java/
├── pe/edu/unsa/menteencasa/
│   ├── comun/                        # ✅ Núcleo compartido (DatosAuditoria inmutable)
│   └── notificaciones/               # ✅ BC5 ya migrado (referencia de Bloque 1)
│       ├── api/                      #    Controller, DTOs HTTP, NotificacionesConfiguration
│       ├── application/              #    AppService, AppServiceImpl, Request DTO, NotFoundException
│       ├── domain/                   #    Recordatorio, RecordatorioRepository
│       └── infrastructure/           #    InMemoryRecordatorioRepository
│
├── domain/                           # ⚠️ Legacy (Package by Layer) — BC1, BC2, BC3, BC4, BC6
│   ├── BC1_Autenticacion/
│   ├── BC2_SeguimientoEmocional/     # ← Estado actual del dominio de BC2
│   ├── BC3_SoporteChat/
│   ├── BC4_Recomendaciones/
│   └── BC6_PrivacidadSeguridad/
├── application/                      # ⚠️ Legacy — BC2, BC3, BC4, BC6
│   └── BC2_SeguimientoEmocional/     # ← Estado actual de aplicación de BC2
├── infrastructure/                   # ⚠️ Legacy — BC1, BC2, BC3, BC4, BC6
│   └── BC2_SeguimientoEmocional/     # ← Estado actual de infraestructura de BC2
└── presentation/                     # ⚠️ Legacy — BC1, BC3, BC4 (BC2 NO tiene capa propia)
    └── BC3_SupportChat/
        ├── MenteEnCasaSupportChatApplication.java  # Main Spring Boot (scanBasePackages limitado)
        └── MenteEnCasaModulesController.java       # Endpoint demo /api/modules/bc2-emotional-tracking
```

> **Elementos independientes a preservar intactos:**
> - `labs/lab06-pruebas-funcionales/` y `docs/lab06-evidencias.md`, `docs/Lab_06_Pruebas_Funcionales.pdf` (Laboratorio 06 de pruebas funcionales con Selenium/JUnit 6, completamente independiente del `pom.xml` raíz).
> - Nota informativa: existe una carpeta residual `test/` en la raíz (`Modulo3*Test.java`) fuera de `src/test/java/` que Maven no compila ni ejecuta.

### 1.2. Qué existe hoy de `BC2` / `pe.edu.unsa.menteencasa.seguimiento`

- **El paquete `pe.edu.unsa.menteencasa.seguimiento` aún NO existe** (ni en `src/main/java` ni en `src/test/java`).
- **No existe capa `presentation` ni `api` dedicada para BC2** (sin controlador REST propio, sin DTOs HTTP y sin clase `@Configuration` de cableado de beans). La única exposición HTTP actual de BC2 es el método de demostración `emotionalTrackingDemo()` (`GET /api/modules/bc2-emotional-tracking`) dentro de `presentation.BC3_SupportChat.MenteEnCasaModulesController`.
- **Anomalía de paquete en `domain/`:** todos los archivos dentro de `src/main/java/domain/BC2_SeguimientoEmocional/` declaran `package BC2_SeguimientoEmocional;` (sin el prefijo `domain.`), mientras que `application` declara `package application.BC2_SeguimientoEmocional;` e `infrastructure` declara `package infrastructure.BC2_SeguimientoEmocional;`.

### 1.3. Inventario de clases, servicios y pruebas de BC2

#### Capa de Dominio (`src/main/java/domain/BC2_SeguimientoEmocional/` — `package BC2_SeguimientoEmocional`)

| Clase / Interfaz | Rol DDD | Responsabilidad actual |
|---|---|---|
| `BitacoraEmocional` | Aggregate Root | Acumula `List<Emocion>` por `estudianteId` (`UUID`), mantiene `DatosAuditoria` y calcula/almacena `Map<LocalDate, ResumenSemanal>` usando estilo *Cookbook* (campos de trabajo mutables). |
| `Emocion` | Entidad / Registro | Registro inmutable (`id`, `fecha`, `tipo`, `escala`, `descripcion`). Expone `indicaEstres()` y `getValorEscala()` delegando en `EscalaEmocional`. |
| `EscalaEmocional` | Value Object | Intensidad entera validada en `[1..10]` con categorización interna (`BAJO` 1-3, `MEDIO` 4-7, `ALTO` 8-10) y `esAlta()`. |
| `ResumenSemanal` | Value Object | Resultado inmutable (`promedioEstres`, `diasDePaz`, `semanaInicio`). |
| `BitacoraEmocionalFactory` | Factory | Método estático `crearParaEstudiante(UUID)` con constructor privado. |
| `BitacoraEmocionalRepository` | Puerto (Repository) | Contrato de persistencia: `guardar(BitacoraEmocional)`, `buscarPorEstudiante(UUID)`, `buscarPorRangoFecha(UUID, LocalDate, LocalDate)`. |
| `AnalisisEmocionalService` | Domain Service | Implementado con estilo *Pipeline* (`Function` + `andThen`). Expone `generarResumen(BitacoraEmocional, LocalDate)` y `detectarPatronesDeEstres(BitacoraEmocional)` (umbral: `MINIMO_DIAS_PATRON = 3`). Registra eventos genéricos mediante SLF4J `Logger`. |
| `DatosAuditoria` | Value Object local (duplicado) | Copia local **mutable** con `Clock` y zona `America/Lima` (`marcarModificacion()`, `getFechaCreacion()`, `getFechaActualizacion()`). |

#### Capa de Aplicación (`src/main/java/application/BC2_SeguimientoEmocional/` — `package application.BC2_SeguimientoEmocional`)

| Clase / Interfaz | Responsabilidad actual |
|---|---|
| `BitacoraEmocionalAppService` | Interfaz de casos de uso: `registrarEmocion(UUID, Emocion)`, `obtenerResumenSemanal(UUID, LocalDate)`, `obtenerHistorial(UUID)`. |
| `BitacoraEmocionalAppServiceImpl` | Orquesta los 3 casos de uso inyectando `BitacoraEmocionalRepository` por constructor (DIP). **No integra `AnalisisEmocionalService`** ni expone `buscarPorRangoFecha(...)`. |
| `BitacoraNotFoundException` | Excepción `RuntimeException` lanzada en `obtenerResumenSemanal` cuando el estudiante no tiene bitácora. |

#### Capa de Infraestructura (`src/main/java/infrastructure/BC2_SeguimientoEmocional/` — `package infrastructure.BC2_SeguimientoEmocional`)

| Clase | Responsabilidad actual |
|---|---|
| `InMemoryBitacoraEmocionalRepository` | Adaptador en memoria basado en `HashMap<UUID, BitacoraEmocional>` y Stream API para `buscarPorRangoFecha(...)`. |

#### Pruebas Unitarias Actuales de BC2 (52 tests en verde)

- `src/test/java/BC2_SeguimientoEmocional/`:
  - `BitacoraEmocionalTest` (10) · `AnalisisEmocionalServiceTest` (4) · `ResumenSemanalTest` (4) · `EmocionTest` (6) · `EscalaEmocionalTest` (5) · `BitacoraEmocionalFactoryTest` (2) · `InMemoryBitacoraEmocionalRepositoryTest` (11 — *ubicado en el paquete de dominio en vez de `infrastructure`*).
- `src/test/java/application/BC2_SeguimientoEmocional/`:
  - `BitacoraEmocionalAppServiceImplTest` (10, con Mockito).
- Referencia indirecta: `src/test/java/presentation/BC3_SupportChat/SupportChatPresentationTest.java` prueba `MenteEnCasaModulesController.emotionalTrackingDemo()`.

---

## 2. Estado de Reglas del Bloque 1 para BC2

| Regla del Bloque 1 | Estado | Evidencia en el repositorio |
|---|---|---|
| **1. Migración a `pe.edu.unsa.menteencasa.seguimiento` (`api`, `application`, `domain`, `infrastructure`)** | ❌ **Pendiente (0%)** | No existe el paquete `pe.edu.unsa.menteencasa.seguimiento`. Las clases siguen en `domain/`, `application/` e `infrastructure/BC2_SeguimientoEmocional/`, y falta crear completamente la capa `api`. |
| **2. Sin dependencias directas a otros Bounded Contexts (solo `UUID`)** | ✅ **Cumple (saliente)** / ⚠️ **1 acoplamiento entrante externo** | Ninguna clase de BC2 importa otros BCs; el estudiante se referencia solo por `UUID estudianteId`. Sin embargo, `presentation.BC3_SupportChat.MenteEnCasaModulesController` (líneas 7–10) importa 4 clases del dominio de BC2 para su endpoint demo; habrá que actualizar esos imports al mover el paquete. |
| **3. Uso de `pe.edu.unsa.menteencasa.comun.DatosAuditoria` (sin duplicados locales)** | ❌ **Pendiente (duplicado local)** | Existe `src/main/java/domain/BC2_SeguimientoEmocional/DatosAuditoria.java`, distinto de `pe.edu.unsa.menteencasa.comun.DatosAuditoria` (ya adoptado por BC4 y BC5). |
| **4. Sin `System.out.println` (especialmente con datos emocionales)** | ✅ **Cumple (0 ocurrencias)** | No queda ningún `System.out` ni `System.err` en `AnalisisEmocionalService`, BC2 ni el resto de `src/`. Desde el commit `47a5b8f` (`fix #48`), `AnalisisEmocionalService` usa SLF4J `Logger` con mensajes genéricos y conteos agregados, sin exponer emociones ni resúmenes (validado por `AnalisisEmocionalServiceTest`). |

### Detalle de brechas del Bloque 1

1. **Qué falta mover a `pe.edu.unsa.menteencasa.seguimiento`:**
   - **`domain`**: mover `BitacoraEmocional`, `Emocion`, `EscalaEmocional`, `ResumenSemanal`, `BitacoraEmocionalFactory`, `BitacoraEmocionalRepository`, `AnalisisEmocionalService` (7 archivos) y **eliminar** `DatosAuditoria.java` local.
   - **`application`**: mover `BitacoraEmocionalAppService`, `BitacoraEmocionalAppServiceImpl`, `BitacoraNotFoundException` (3 archivos).
   - **`infrastructure`**: mover `InMemoryBitacoraEmocionalRepository` (1 archivo).
   - **`api`** *(por crear)*: `BitacoraEmocionalController`, DTOs HTTP (`RegistrarEmocionHttpRequest`, `EmocionResponse`, `ResumenSemanalResponse`) y `SeguimientoConfiguration` (análoga a `NotificacionesConfiguration` de BC5).
   - **Tests**: migrar los 8 archivos de test a `src/test/java/pe/edu/unsa/menteencasa/seguimiento/{domain,application,infrastructure,api}/`.

2. **Diferencias clave al reemplazar `DatosAuditoria` local por `pe.edu.unsa.menteencasa.comun.DatosAuditoria`:**
   - **Mutabilidad:** el `DatosAuditoria` local es mutable (`auditoria.marcarModificacion()`); el compartido es **inmutable** (`this.auditoria = this.auditoria.actualizar()`). En `BitacoraEmocional`, el campo `auditoria` deberá pasar de `private final DatosAuditoria` a `private DatosAuditoria` (igual que en `Recordatorio` de BC5).
   - **API de getters:** `getFechaCreacion()` / `getFechaActualizacion()` pasan a `getCreadoEn()` / `getActualizadoEn()` (impacta `BitacoraEmocionalTest` líneas 53–54).
   - **Zona horaria:** el local usa `ZoneId.of("America/Lima")`; el compartido usa `ZoneOffset.UTC` (y ofrece sobrecarga con `Clock` para pruebas deterministas).

---

## 3. Smells Detectados y Plan de Refactoring

### 3.1. Catálogo de smells de diseño y arquitectura en BC2

#### A. Smells de arquitectura y modularización
1. **Package-Directory Mismatch:** `src/main/java/domain/BC2_SeguimientoEmocional/*.java` declara `package BC2_SeguimientoEmocional;` en lugar de coincidir con la ruta del sistema de archivos.
2. **Arquitectura Package-by-Layer y capa `api` inexistente:** BC2 no sigue el estándar *Package by Feature* (`pe.edu.unsa.menteencasa.seguimiento`) ni expone API REST propia. Adicionalmente, `MenteEnCasaSupportChatApplication` fija `scanBasePackages = {"presentation.BC3_SupportChat"}`, por lo que los nuevos paquetes `pe.edu.unsa.menteencasa.*` no se escanean automáticamente en tiempo de ejecución si no se amplía `scanBasePackages` o se unifica la clase de arranque.
3. **Duplicación de `DatosAuditoria`:** existencia de copia local mutable en lugar de `pe.edu.unsa.menteencasa.comun.DatosAuditoria`.
4. **Fuga de objetos de dominio en la capa de aplicación:** `BitacoraEmocionalAppService` recibe `Emocion` directamente en lugar de un comando/request DTO de aplicación (ej. `RegistrarEmocionRequest` como hace BC5 con `CrearRecordatorioRequest`), acoplando a los clientes externos a la construcción de entidades y value objects del dominio.

#### B. Smells de diseño y código en el dominio e infraestructura
5. **Cómputo muerto y métodos `void` en `AnalisisEmocionalService`:**
   - `generarResumen(BitacoraEmocional, LocalDate)` (líneas 37–52) construye un `ResumenSemanal` y **descarta el resultado** sin retornarlo ni persistirlo; solo escribe un log.
   - `detectarPatronesDeEstres(BitacoraEmocional)` (líneas 58–79) calcula `List<String> patrones` y **descarta la lista**, limitándose a loguear `patrones.size()`.
   - Además, `AnalisisEmocionalService` está **desconectado** de `BitacoraEmocionalAppServiceImpl` (ningún caso de uso lo invoca).
6. **Duplicación de lógica de dominio (DRY / Divergent Logic):**
   - `AnalisisEmocionalService` (líneas 81–118) y `BitacoraEmocional` (líneas 91–140) implementan por separado `inicioDeSemana`, filtrado de registros de la semana, cálculo de promedio de estrés y conteo de días de paz. Cualquier cambio de regla de negocio obliga a editar ambas clases.
7. **Temporary Fields y falta de thread-safety en `BitacoraEmocional`:**
   - Los 4 campos mutables `semanaInicioEnCalculo`, `registrosSemanaEnCalculo`, `promedioEstresEnCalculo` y `diasDePazEnCalculo` (líneas 37–40) solo existen como variables intermedias del estilo *Cookbook* dentro de `calcularResumenSemanal(LocalDate)`. Mantienen estado residual entre llamadas e impiden uso concurrente seguro.
8. **Semántica de `equals`/`hashCode` incorrecta para Value Object en `ResumenSemanal`:**
   - `ResumenSemanal` (líneas 45–60) implementa igualdad comparando **solo `semanaInicio`**, ignorando `promedioEstres` y `diasDePaz`. En DDD, un Value Object se compara por todos sus atributos (de lo contrario dos resúmenes con promedios distintos se consideran iguales).
9. **Violación de CQS y retorno de `null`:**
   - `BitacoraEmocionalAppServiceImpl.obtenerResumenSemanal(...)` (líneas 43–52) tiene nombre de consulta pero muta la entidad (`calcularResumenSemanal`) y vuelve a guardar en el repositorio.
   - `BitacoraEmocional.obtenerResumen(LocalDate)` (línea 134) retorna `null` en vez de `Optional<ResumenSemanal>`.
10. **Primitive Obsession y validaciones incompletas:**
    - `Emocion.tipo` es un `String` sin normalización (`trim`/`toLowerCase`), por lo que `"estres"` y `"Estres"` se agrupan como emociones distintas en `AnalisisEmocionalService.contarPorTipo()`.
    - `EscalaEmocional.categoria` usa constantes `String` (`"BAJO"`, `"MEDIO"`, `"ALTO"`) en vez de un `enum` tipado.
    - `Emocion` tiene indentación desalineada en su constructor (líneas 23–33).
11. **Infraestructura no thread-safe y validación faltante:**
    - `InMemoryBitacoraEmocionalRepository` usa `HashMap` en vez de `ConcurrentHashMap` (a diferencia de `InMemoryRecordatorioRepository` en BC5).
    - `buscarPorRangoFecha(estudianteId, desde, hasta)` no valida que `desde` no sea posterior a `hasta`, y el método del puerto no está expuesto en `BitacoraEmocionalAppService`.
    - Su test (`InMemoryBitacoraEmocionalRepositoryTest`) está ubicado en el paquete de dominio en vez de `infrastructure`.

---

### 3.2. Plan de Refactoring Paso a Paso

> **Restricciones inviolables durante todo el refactoring:**
> - **NO modificar** ningún archivo en `labs/lab06-pruebas-funcionales/` ni `docs/lab06*`.
> - Ejecutar `mvn test` tras cada fase para garantizar **0 regresiones** y mantener la suite en verde en todo momento.

#### Fase 1 — Unificación de `DatosAuditoria` (Bloque 1)
1. En `BitacoraEmocional`:
   - Importar `pe.edu.unsa.menteencasa.comun.DatosAuditoria`.
   - Cambiar `private final DatosAuditoria auditoria;` a `private DatosAuditoria auditoria;`.
   - En `agregarRegistro(Emocion)`: reemplazar `auditoria.marcarModificacion();` por `this.auditoria = this.auditoria.actualizar();`.
2. Eliminar `src/main/java/domain/BC2_SeguimientoEmocional/DatosAuditoria.java`.
3. Actualizar `BitacoraEmocionalTest` (`getFechaCreacion()` → `getCreadoEn()`, `getFechaActualizacion()` → `getActualizadoEn()`).
4. **Verificación:** `mvn test` en verde (203/203).

#### Fase 2 — Migración a Package by Feature (`pe.edu.unsa.menteencasa.seguimiento`) (Bloque 1)
1. Crear los paquetes destino y mover las clases conservando su comportamiento:
   - `pe.edu.unsa.menteencasa.seguimiento.domain` ← 7 clases de `domain/BC2_SeguimientoEmocional/`.
   - `pe.edu.unsa.menteencasa.seguimiento.application` ← 3 clases de `application/BC2_SeguimientoEmocional/`.
   - `pe.edu.unsa.menteencasa.seguimiento.infrastructure` ← `InMemoryBitacoraEmocionalRepository`.
2. Actualizar los 4 imports de BC2 en `src/main/java/presentation/BC3_SupportChat/MenteEnCasaModulesController.java` hacia `pe.edu.unsa.menteencasa.seguimiento.domain.*` (siguiendo exactamente el patrón aplicado a BC5 en el commit `9a673ee`).
3. Migrar y ordenar los tests en espejo bajo `src/test/java/pe/edu/unsa/menteencasa/seguimiento/`:
   - `domain/` (`BitacoraEmocionalTest`, `AnalisisEmocionalServiceTest`, `EmocionTest`, `EscalaEmocionalTest`, `ResumenSemanalTest`, `BitacoraEmocionalFactoryTest`).
   - `application/` (`BitacoraEmocionalAppServiceImplTest`).
   - `infrastructure/` (`InMemoryBitacoraEmocionalRepositoryTest`).
4. Eliminar las carpetas legacy vacías `BC2_SeguimientoEmocional` en `src/main/java/{domain,application,infrastructure}` y `src/test/java/`.
5. **Verificación:** `mvn test` en verde (203/203) y comprobar con `git status` que `labs/lab06*` y `docs/lab06*` no presentan cambios.

#### Fase 3 — Refactoring de Smells de Dominio e Infraestructura
1. **Eliminar Temporary Fields en `BitacoraEmocional`:** reemplazar los 4 campos `...EnCalculo` por variables locales / funciones puras al calcular `ResumenSemanal` (manteniendo los métodos públicos existentes y su semántica).
2. **Eliminar lógica duplicada y cómputo muerto en `AnalisisEmocionalService`:**
   - Hacer que `generarResumen(BitacoraEmocional, LocalDate)` retorne `ResumenSemanal` y `detectarPatronesDeEstres(BitacoraEmocional)` retorne `List<String>` (manteniendo los logs genéricos sin datos emocionales).
   - Centralizar el cálculo de inicio de semana y filtrado semanal para que `BitacoraEmocional` y `AnalisisEmocionalService` compartan una única fuente de verdad (sin duplicar reglas).
3. **Corregir Value Objects y validaciones:**
   - Revisar `ResumenSemanal.equals`/`hashCode` para incluir `promedioEstres`, `diasDePaz` y `semanaInicio` (actualizando `ResumenSemanalTest`).
   - Normalizar `Emocion.tipo` (`tipo.trim().toLowerCase(Locale.ROOT)`) y corregir la indentación del constructor.
   - Evaluar migrar `EscalaEmocional.categoria` a un `enum CategoriaEmocional { BAJO, MEDIO, ALTO }` conservando compatibilidad de salida si los tests esperan el nombre de categoría.
4. **Endurecer infraestructura:**
   - Cambiar `HashMap` por `ConcurrentHashMap` en `InMemoryBitacoraEmocionalRepository` (alineado con BC5) y validar `if (desde.isAfter(hasta))` en `buscarPorRangoFecha`.
5. **Integrar análisis en aplicación:**
   - Inyectar `AnalisisEmocionalService` en `BitacoraEmocionalAppServiceImpl` y exponer casos de uso para detección de patrones de estrés y consulta por rango de fechas, agregando DTOs de comando (`RegistrarEmocionRequest`) si se desea desacoplar la frontera de aplicación.
6. **Verificación:** `mvn test` en verde + cobertura JaCoCo ≥ 90% en `pe.edu.unsa.menteencasa.seguimiento.*`.

#### Fase 4 — Creación de la Capa `api` (alineada con BC5 `notificaciones`)
1. Crear en `pe.edu.unsa.menteencasa.seguimiento.api`:
   - `SeguimientoConfiguration` (`@Configuration` con beans `BitacoraEmocionalRepository`, `AnalisisEmocionalService` y `BitacoraEmocionalAppService`).
   - DTOs HTTP: `RegistrarEmocionHttpRequest`, `EmocionResponse`, `ResumenSemanalResponse`.
   - `BitacoraEmocionalController` (`@RestController`, `@RequestMapping("/api/seguimiento/bitacoras")`) exponiendo registro de emociones, consulta de historial, resumen semanal y detección de patrones.
2. Agregar pruebas unitarias de la capa `api` (`BitacoraEmocionalControllerTest`) en `src/test/java/pe/edu/unsa/menteencasa/seguimiento/api/`.
3. Si se requiere exponer los endpoints al arrancar Spring Boot, coordinar la ampliación de `scanBasePackages` en `MenteEnCasaSupportChatApplication` (incluyendo `"pe.edu.unsa.menteencasa"`).
4. **Verificación final:** `mvn clean test` en verde, revisión de `target/site/jacoco/index.html` y `git diff --stat` confirmando que `labs/lab06-pruebas-funcionales/` y `docs/lab06*` permanecen intactos.
