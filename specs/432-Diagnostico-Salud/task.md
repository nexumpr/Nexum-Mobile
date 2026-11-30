---
project: Nexum-Mobile
unit: 432-Diagnostico-Salud
kind: implementation-tasks
version: 1.0.0
status: implementada_y_probada
implementation: only_on_explicit_request
---

# TASK — Diagnóstico de Salud (E072/E073)

## Actividades verificables
- [x] **N432-T01 — Crear errores sintéticos de live/ready.**
  - **Requisito:** M432-R03 · **Plan:** N432-P01.
  - **Aceptación:** `health_live_503.json` y `health_ready_503.json` usan envelope V6.0.2 sin secretos.
  - **Pruebas:** `NoSensitiveDataContractTest`.

- [x] **N432-T02 — Probar contrato público y fallo no destructivo.**
  - **Requisito:** M432-R01, M432-R02, M432-R03 · **Plan:** N432-P02.
  - **Aceptación:** sin `Authorization`; `503` retryable con token intacto.
  - **Pruebas:** `HealthDiagnosticsContractTest`.

- [x] **N432-T03 — Probar ausencia de UI de salud.**
  - **Requisito:** M432-R04 · **Plan:** N432-P03.
  - **Aceptación:** ningún archivo de `financial/ui` referencia `getHealthLive` o `getHealthReady`.
  - **Pruebas:** verificación por código fuente.

- [x] **N432-T04 — Evidencia y cierre de unidad.**
  - **Requisito:** M432-R01…M432-R04 · **Plan:** N432-P04.
  - **Aceptación:** comandos reales y registro en `memoria.md`.
  - **Pruebas:** `testDebugUnitTest`, `assembleDebug`, `lintDebug`.

## Cierre y evidencia
- Windows PowerShell 5.1, Gradle wrapper del repo.
- `./gradlew.bat testDebugUnitTest --tests "mx.nexum.app.financial.data.HealthDiagnosticsContractTest" --tests "mx.nexum.app.core.contract.NoSensitiveDataContractTest"` → BUILD SUCCESSFUL (7 tests).
- Validación global: 420 tests/0 fallos; `assembleDebug` y `lintDebug` BUILD SUCCESSFUL.
- Sin commit ni despliegue.
