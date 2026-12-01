---
project: Nexum-Mobile
unit: 442-Ui-Voz-y-Historial
kind: implementation-tasks
version: 1.0.0
status: implementada_y_probada
implementation: mandato_explicito
verification: complete
deployment: none
---

# TASK — Ajustes UI/UX de Voz e Historial

**Estado:** ejecutada y verificada.
**Dependencias:** 030, 080, 390, 400, 438, 439 y 441; evidencia previa en `memoria.md` §§37, 41, 65, 69, 70 y 78.
**Decisión adicional del mandato:** el `DropdownMenu` de categorías también dispara `TypeChanged` para que el tipo no quede fijo en `expense`.

## Actividades verificables
- [x] **M-AR-442-T01 — Tríada y alta.**
  - **Requisito:** M-AR-442-04 · **Plan:** M-AR-442-P01.
  - **Archivos:** `specs/442-Ui-Voz-y-Historial/{spec.md,plan.md,task.md}`, `specs/README.md`.
  - **Evidencia:** tríada creada y registrada; dependencias y decisiones documentadas.
- [x] **M-AR-442-T02 — Diálogo de voz.**
  - **Requisito:** M-AR-442-01/02 · **Plan:** M-AR-442-P02.
  - **Archivos:** `VoiceAssistantDialog.kt`.
  - **Evidencia:** eliminada la fila de tres botones; `movementTypeForCategory` deriva `income`/`saving`/`expense` desde `category.type`, nombre o id; `DropdownMenuItem` envía `CategoryChanged` y `TypeChanged`; `Confirmar y guardar` y `canConfirmMovement` intactos.
- [x] **M-AR-442-T03 — Historial.**
  - **Requisito:** M-AR-442-03 · **Plan:** M-AR-442-P03.
  - **Archivos:** `MovementsScreen.kt`.
  - **Evidencia:** `MovementAmountStyle` con `income`→`tertiary`/`+`, `expense`→`error`/`-`, `saving`→`secondary`/sin signo y `else`→`onSurfaceVariant`/sin signo; mismo acento para borde y monto.
- [x] **M-AR-442-T04 — Contrato.**
  - **Requisito:** M-AR-442-04 · **Plan:** M-AR-442-P04.
  - **Archivos:** `U442VoiceMovementUiContractTest.kt`.
  - **Evidencia:** 5 pruebas en verde, incluye derivación de categorías, ausencia de la fila, `TypeChanged` en el menú y coincidencia del token `secondary` con Home.
- [x] **M-AR-442-T05 — Validación y evidencia.**
  - **Requisito:** M-AR-442-04 · **Plan:** M-AR-442-P05.
  - **Evidencia:** `testDebugUnitTest` y `lintDebug` ejecutados con resultados reales en `memoria.md` §79; `git diff --check` sin errores.

## Entorno y comandos ejecutados
- Windows 11 · PowerShell 5.1 · Gradle wrapper 9.5.0 con configuration cache · Kotlin 2.2.10 · Compose Material 3 · JUnit 4 · datos sintéticos.
- `.\gradlew.bat testDebugUnitTest --console=plain` → **BUILD SUCCESSFUL in 2m 27s**; 73 suites, 526 tests, 0 fallos, 0 errores, 0 omitidos.
- `.\gradlew.bat lintDebug --console=plain` → **BUILD SUCCESSFUL in 14m 23s**.
- `git diff --check` → `exit=0`; único aviso `LF will be replaced by CRLF`.
- **NO EJECUTADO:** Compose instrumentado y verificación visual en dispositivo.

## Cierre real
- Sin commit, push, merge, ramas, tags, firma ni despliegue.
- Se detiene la ejecución al finalizar `442`; cualquier nueva unidad requiere mandato humano explícito.
