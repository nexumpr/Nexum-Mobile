---
project: Nexum-Mobile
unit: 130-Registro-Usuario
kind: functional-spec
version: 2.2.0
status: ready
implementation: only_on_explicit_request
---

# SPEC — Registro de Usuario (Sign Up)

## Propósito
Alta de cuenta con configuración financiera inicial bajo el contrato **NEXUM-E001** (`POST /api/v1/auth/register`, catálogo V6.0.2), con validación local de entrada y consentimiento versionado, sobre fuente simulada mientras no exista backend real.

## Lugar en el plan SDD
- **Constitución:** `.specify/memory/constitution.md` (vigente).
- **Tecnología:** Kotlin / Jetpack Compose / MVI.
- **Contrato:** NEXUM-E001 y ejemplo 4.1 del catálogo de endpoints (fixture de referencia).
- **Dependencias previas:** `030-di-navegacion-ui` y `040-cliente-http-contratos`, implementadas y probadas; evidencia en `memoria.md` §§37 y 38. El contrato vigente es NEXUM-E001 V6.0.2, con correcciones de `specs/440-Fix-Registro-y-Terminos`.
- **Naturaleza:** especificación funcional de autenticación; los campos financieros son **datos de alta**, no funcionalidad financiera.

## Alcance permitido
UI de registro, validación local, DTOs del contrato E001, repositorio con fuente mock y retardo de red simulado, estados MVI de la pantalla y pruebas de esta unidad. Únicamente eso.

## Exclusiones explícitas
No calcular disponibles ni ejecutar lógica financiera con `income`/`recurringExpenses`; no usar backend real; no implementar pantalla de inicio de sesión (unidad `140`) ni inventar tokens en E001; el auto-login posterior es una decisión humana registrada en `memoria.md` §72 y reutiliza E002; no consumir datos reales; no publicar ni desplegar.

## Requisitos y criterios verificables
| ID | Requisito obligatorio | Aceptación mínima |
| --- | --- | --- |
| **M130-R01** | Pantalla con nombre (`name`), email, contraseña y confirmación con botón de visibilidad, y checkbox de Términos. Validación local: email `^[A-Za-z0-9+_.-]+@(.+)$`, contraseña de mínimo 8 caracteres alfanuméricos, coincidencia estricta contraseña/confirmación, envío bloqueado sin checkbox marcado. | Pruebas unitarias de validación y revisión objetiva de los estados de error mostrados en la UI. |
| **M130-R02** | Enviar exactamente el payload E001 V6.0.2: `name`, `email`, `password`, `income {amount, frequency}`, `recurringExpenses[]`, `privacy {accepted, noticeVersion}` y `client {locale, timeZone}`. `amount` es cadena con dos decimales; categorías del catálogo exacto; `type` es `fixed`. Tras `200`/`201`, ejecutar y esperar E002 con las mismas credenciales antes de navegar a la app; si E002 falla, mostrar snackbar seguro y navegar a login. Conflicto de correo → mensaje "El correo ya está registrado". | Prueba de DTOs contra el contrato V6.0.2, prueba del mapeo de conflicto y prueba de que el token queda en memoria antes de `NavigateToApp`. |
| **M130-R03** | El alta exige `income` con monto válido. `recurringExpenses` es opcional y puede enviarse como `[]`; si hay gastos, requiere concepto, monto y categoría válida. `frequency` usa `monthly` y `type` usa `fixed` según V6.0.2. | Pruebas de validación de los campos financieros del alta, con y sin gastos recurrentes. |
| **M130-R04** | Consentimiento versionado: `privacy.accepted = true` y `privacy.noticeVersion` obtenido del aviso vigente E015. No se envían `privacyNoticeVersion` ni `consentAcceptedAt` legacy. | Prueba de que el payload usa los campos anidados y la versión dinámica del aviso. |
| **M130-R05** | Sin backend real: repositorio con fuente simulada y retardo de red; errores 400/422 se traducen a mensaje breve y saneado por campo sin `traceId`, tokens, correos ni detalles internos; conflicto y fallo de red conservan mensajes seguros. | Prueba del ViewModel con repositorio falso cubriendo éxito, error saneado y fallback. |

## Escenarios de prueba y evidencia
- **Caso favorable:** alta válida → `200` o `201` → auto-login E002 → `tokenStorage.current()` disponible en memoria → efecto de navegación hacia la app; gastos recurrentes opcionales pueden enviarse como `[]`.
- **Auto-login fallido:** registro `200`/`201` pero E002 falla → snackbar seguro sin detalle interno y `NavigateToLogin`; no se navega a la app sin token.
- **Caso de fallo:** correo duplicado → alerta de conflicto; checkbox sin marcar → botón deshabilitado; categoría `Hogar` → bloqueo local; 400/422 con detalle del servidor → mensaje saneado por campo; sin detalle útil → fallback seguro; fallo de red → Snackbar con reintento.
- **Regresión:** el proyecto preexistente sigue compilando y no se añaden pantallas ni cálculos financieros.
- **Comandos/medios de comprobación esperados:** `./gradlew assembleDebug`; `./gradlew testDebugUnitTest`; `./gradlew lintDebug`.
- **Evidencia exigida:** salida real de comandos, tests añadidos, diff revisado y limitaciones; nunca marcar como aprobado por intuición.

## Riesgos / bloqueos
- Backend inexistente: el contrato vive en la fuente mock; su sustitución futura debe respetar E001. El auto-login es una decisión de producto aprobada humanamente y no modifica el contrato E001: E001 sigue sin emitir tokens y E002 se invoca por separado.
- Contrato V6.0.2 vigente: `frequency = monthly`, `type = fixed` y categorías exactas; la forma real del cuerpo de error 400/422 se maneja de forma tolerante sin inventar un contrato nuevo.
- Compilación previa exitosa no sustituye una nueva verificación posterior a cambios.

## Criterio de salida de la unidad
Todas las tareas de `task.md` tienen resultado o quedan explícitamente pendientes; pruebas ejecutadas cuando el entorno lo permite; sin cambios fuera del alcance; revisión humana del resultado antes de iniciar la siguiente unidad.
