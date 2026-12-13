# Issues de Smells Críticos — BC3 Soporte Chat

Documentación de los code smells arquitectónicos detectados en el módulo **BC3 Soporte Chat** (`pe.edu.unsa.menteencasa.soportechat`), para su registro y seguimiento como issues en GitHub / tablero Kanban.

---

## Issue 1: `[BC3][Arch Smell] Desacoplar MenteEnCasaModulesController de otros Bounded Contexts`

- **Tipo:** Deuda técnica / Architecture Smell
- **Severidad:** Crítica
- **Etiquetas sugeridas:** `tech-debt`, `architecture`, `bc3-soportechat`, `smell`
- **Archivo afectado:** `src/main/java/pe/edu/unsa/menteencasa/soportechat/presentation/MenteEnCasaModulesController.java`

### Descripción del smell
`MenteEnCasaModulesController` reside dentro del módulo **BC3 Soporte Chat**, pero importa e instancia directamente clases de dominio de los demás Bounded Contexts:
- `BC1_Autenticacion` (`CredencialesInstitucionales`, `DatosAuditoria`, `Sesion`, `SesionFactory`)
- `BC2_SeguimientoEmocional` (`BitacoraEmocional`, `Emocion`, `EscalaEmocional`, `ResumenSemanal`)
- `BC4_Recomendaciones` (`Recomendacion`)
- `BC5_Notificaciones` (`Recordatorio`)
- `BC6_PrivacidadSeguridad` (`Consentimiento`, `PoliticaPrivacidad`)

Esto rompe el aislamiento entre Bounded Contexts (DDD), viola el principio de Responsabilidad Única (SRP) en BC3 y genera acoplamiento directo hacia los modelos internos de BC1, BC2, BC4, BC5 y BC6 en lugar de comunicarse mediante APIs propias de cada BC o identificadores `UUID`.

### Impacto
- Cambios internos en dominios ajenos (por ejemplo, migración de paquetes o cambio de constructores en BC1, BC2, BC4, BC5 o BC6) rompen la compilación de BC3.
- Impide desplegar o evolucionar BC3 como módulo independiente.

### Criterios de aceptación propuestos
1. Cada Bounded Context debe exponer sus propios endpoints/controladores de demostración o aplicación en su respectivo paquete (`BC1`, `BC2`, `BC4`, `BC5`, `BC6`).
2. Eliminar las importaciones directas a dominios ajenos desde `pe.edu.unsa.menteencasa.soportechat`.
3. Actualizar las vistas/consumidores de `/api/modules/*` y las pruebas asociadas para apuntar a los endpoints desacoplados de cada BC.

---

## Issue 2: `[BC3][Code Smell] Extraer HTML/CSS/JS incrustado fuera de SupportChatHomeController`

- **Tipo:** Deuda técnica / Code Smell (Presentation Layer)
- **Severidad:** Crítica
- **Etiquetas sugeridas:** `tech-debt`, `clean-code`, `bc3-soportechat`, `smell`
- **Archivo afectado:** `src/main/java/pe/edu/unsa/menteencasa/soportechat/presentation/SupportChatHomeController.java`

### Descripción del smell
`SupportChatHomeController` contiene más de 550 líneas de HTML, CSS y JavaScript incrustados como un *text block* (`String`) dentro del método `home()` en un `@RestController`, además de acoplar llamadas a los endpoints de todos los módulos (`/api/modules/*`) en la interfaz embebida.

### Impacto
- Baja mantenibilidad y legibilidad en la capa de presentación Java.
- Mezcla lógica de entrega de vista estática/frontend con controladores REST.
- Dificulta el análisis estático, pruebas de UI y evolución independiente del frontend.

### Criterios de aceptación propuestos
1. Extraer el HTML, CSS y JS a recursos estáticos o plantillas (`src/main/resources/static/index.html` o motor de plantillas como Thymeleaf).
2. Dejar `SupportChatHomeController` únicamente como redirección/vista mínima o eliminarlo si Spring Boot sirve `static/index.html` directamente en `/`.
3. Verificar que el arranque web en `/` y las pruebas de presentación sigan pasando en verde.
