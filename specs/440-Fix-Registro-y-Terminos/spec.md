---
project: Nexum-Mobile
unit: 440-Fix-Registro-y-Terminos
kind: technical-architecture-spec
version: 1.1.0
status: implementada_y_probada
implementation: mandato_explicito
verification: complete
deployment: none
---

# SPEC — Fix Registro y Términos

## Propósito
Corregir el registro E001 y la presentación del enlace de Términos para cumplir el contrato V6.0.2 vigente: categorías exactas, montos como cadenas de dos decimales, consentimiento anidado desde E015, gastos recurrentes opcionales, errores 400/422 legibles y saneados, y una fila de Términos que no recorte su texto en pantallas estrechas.

## Lugar en el plan SDD
- Depende de `040-cliente-http-contratos`, `080-pruebas-mvi-compose`, `120-contratos-end-to-end`, `130-Registro-Usuario`, `270-Aviso-Privacidad-Vigente` y `439-Refinamiento-UI-UX-Fase-2`.
- La evidencia precedente está en `memoria.md` §§8, 38, 41, 45, 67 y 70, y en `specs/README.md`.
- La unidad se agrega al índice con un mandato humano explícito; no autoriza ninguna otra unidad.

## Decisiones humanas vigentes
- **Autoridad de contrato:** prevalece V6.0.2 (`specs/Nexum_Guia_Integracion_Android_E001_E011.md:94-106`). `recurringExpenses` puede enviarse como `[]`; `privacy` usa `accepted` y `noticeVersion`; `amount` permanece como `String` con patrón `^[0-9]+\.[0-9]{2}$`.
- `specs/130-Registro-Usuario/spec.md` se alinea a ese contrato para eliminar los campos legacy `privacyNoticeVersion`/`consentAcceptedAt` y la exigencia de al menos un gasto recurrente.
- Categorías exactas: `Vivienda`, `Servicios`, `Transporte`, `Comida`, `Otros`. La UI sustituye el campo libre por `ExposedDropdownMenuBox`; `Vivienda` es el valor por defecto en lugar de `Hogar`.
- Errores 400/422: se parsea el cuerpo del servidor, incluidas las variantes `error.details`, `detail`, `message` y `errors`; se muestra un texto breve, amigable y saneado por campo, sin `traceId`, tokens, correos ni detalles internos sensibles. Si no hay detalle útil, se conserva el mensaje genérico anterior.
- El enlace usa exactamente `Ver Términos y Condiciones en la web`, con `Modifier.weight(1f)`, `softWrap = true`, sin `maxLines = 1` ni `TextOverflow.Ellipsis`, y la fila conserva una altura mínima sin recorte.
- Se añade `Spacer(Modifier.height(24.dp))` después del botón `Registrarse`.
- El éxito de `POST /auth/register` acepta `200` y `201`; E001 sigue sin introducir campos de tokens. Decisión humana adicional vigente: tras `200`/`201` se invoca y espera E002 con las mismas credenciales antes de navegar a la app; `AuthRepositoryImpl.login` guarda la sesión de forma síncrona en `TokenStorage`, y `SessionManager` impide que la carga asíncrona inicial sobrescriba una sesión establecida explícitamente. Si E002 falla, se muestra un snackbar seguro y se navega a Login.

## Alcance permitido
- Crear `specs/440-Fix-Registro-y-Terminos/{spec.md,plan.md,task.md}` y alinear `specs/130-Registro-Usuario/spec.md`.
- Modificar `AuthUiState.kt`, `RegisterScreen.kt`, `RegisterViewModel.kt`, `AuthFlow.kt`, `SessionManager.kt` y `SafeApiCall.kt` únicamente en los puntos anteriores.
- Añadir/actualizar pruebas JVM de ViewModel, parser de errores e invariantes estructurales de Compose.
- Actualizar `specs/README.md` y `memoria.md` §71 con evidencia real.
- Ejecutar `assembleDebug`, `testDebugUnitTest`, `lintDebug` y `git diff --check`.

## Exclusiones explícitas
- No crear endpoints, DTOs nuevos, pantallas nuevas ni funcionalidad financiera.
- No modificar repositorios, contratos E001–E075 distintos de E001, manifiesto, Gradle ni dependencias.
- No usar backend real, credenciales, datos personales reales ni datos sensibles en pruebas.
- No ejecutar Compose instrumentado ni verificación visual sin dispositivo autorizado.
- No hacer commit, push, merge, ramas, tags, firma ni despliegue.

## Requisitos y criterios verificables
| ID | Requisito obligatorio | Aceptación mínima |
| --- | --- | --- |
| **N440-R01** | Payload E001 V6.0.2 y sesión lista antes de navegar. | `income.amount` y cada `recurringExpenses[].amount` son cadenas con dos decimales; categorías del catálogo exacto; `type = fixed`; `privacy.accepted = true` y `privacy.noticeVersion` desde E015; `recurringExpenses = []` válido; E001 no contiene tokens; `200`/`201` ejecutan y esperan E002, guardan sesión y solo entonces emiten navegación a la app. |
| **N440-R02** | Selector de categoría. | `ExpenseCard` usa `ExposedDropdownMenuBox` con cinco valores exactos; no hay campo de texto libre ni `Hogar`; defecto `Vivienda`. |
| **N440-R03** | Errores 400/422 saneados. | Se extraen `error.details`, `detail`, `message` y `errors`; el mensaje muestra campo y motivo breves y legibles, sin trazas/tokens/correos; si no hay detalle útil usa el fallback anterior; `retry = false`. |
| **N440-R04** | Texto de Términos. | Link exacto `Ver Términos y Condiciones en la web`, `Modifier.weight(1f)`, `softWrap = true`, sin `maxLines = 1` ni `TextOverflow.Ellipsis`; contenedor sin altura fija de 32.dp que recorte. |
| **N440-R05** | Espacio inferior. | Existe `Spacer(Modifier.height(24.dp))` inmediatamente después del botón `Registrarse`. |
| **N440-R06** | Alineación documental. | `specs/130-Registro-Usuario/spec.md` ya no exige gasto recurrente ni usa campos de consentimiento legacy; refleja `privacy{accepted,noticeVersion}`, categorías V6.0.2 y errores saneados. |
| **N440-R07** | Verificación y trazabilidad. | Compilación, tests, lint y `git diff --check` ejecutados con resultados reales; tríada, `specs/README.md` y `memoria.md` §71 actualizados; sin commit/push. |
| **N440-R08** | Auto-login post-registro y sesión estable. | `RegisterViewModel` recibe `AuthRepository`, usa el mismo email/password en E002 y no navega a la app sin sesión guardada; `AuthFlow` inyecta el repositorio existente; `SessionManager` conserva la sesión explícita frente a su carga asíncrona inicial; fallo E002 produce snackbar seguro y `NavigateToLogin`. |

## Escenarios de prueba y evidencia
- `RegisterViewModelTest`: éxito 201 y 200 con/sin gastos; categoría inválida `Hogar` bloquea envío; importes `15000.00`/`650.00`; `privacy.noticeVersion = 2026-12-v3`; token en memoria tras registrar y fallback seguro si falla E002.
- `SessionManagerTest`: una sesión establecida con `setSession` no es sobrescrita por la carga asíncrona inicial del almacenamiento.
- `RegisterViewModelTest`: 400/422 con sobre canónico y con `detail`/`message`/`errors`; mensaje saneado y fallback; sin traza, token ni correo en el mensaje.
- `HttpClientAdapterTest` o suite equivalente: parseo de variantes sin alterar el formateador financiero existente.
- Prueba estructural de `RegisterScreen.kt`: texto exacto, `weight(1f)`, `softWrap`, ausencia de recorte, `Spacer(24.dp)`, selector con cinco categorías y sin `Hogar`.
- Compilación, pruebas, lint y diff reales; instrumentación y verificación visual quedan `NO EJECUTADO` si no hay dispositivo autorizado.

## Riesgos / bloqueos
- La forma exacta del error 400/422 del Backend no está totalmente cerrada en `rest-contract.md`; el soporte de variantes es tolerante y no inventa un contrato nuevo.
- La sanitización puede acortar el texto literal del servidor; es la opción aprobada para preservar privacidad.
- Sin dispositivo autorizado no se afirma el resultado visual en 360dp/412dp.

## Criterio de salida
- Tareas `N440-T01..T09` verificadas o explícitamente pendientes con evidencia en `memoria.md` §71 y §72.
- Sin commit, push, merge, ramas, tags ni despliegue.
