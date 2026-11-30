---
project: Nexum-Mobile
unit: 430-Modo-Sandbox-Demo
kind: implementation-tasks
version: 1.0.0
status: implementada_y_probada
implementation: only_on_explicit_request
---

# TASK — Modo Sandbox/Demo (E074)

## Actividades verificables
- [x] **N430-T01 — Gate central fail-closed y single-flight.**
  - **Requisito:** M430-R01, M430-R02, M430-R04 · **Plan:** N430-P01.
  - **Aceptación:** una sola consulta de bootstrap por token; error, timeout o token vacío bloquean; token rotado consulta de nuevo.
  - **Pruebas:** `DemoModeGateContractTest`.

- [x] **N430-T02 — Decorar repositorio financiero y exportación.**
  - **Requisito:** M430-R03 · **Plan:** N430-P02.
  - **Aceptación:** operaciones financieras, exportación y `deleteAccount` devuelven Failure de demo; operaciones excluidas delegan.
  - **Pruebas:** `GatedFinancialRepositoryContractTest`.

- [x] **N430-T03 — Integrar sin cambios en UI/VM.**
  - **Requisito:** M430-R05 · **Plan:** N430-P03.
  - **Aceptación:** `MainAppShell` construye el gate; no hay diffs en ViewModels ni screens por E074.
  - **Pruebas:** compilación y verificación por código fuente.

- [x] **N430-T04 — Evidencia y cierre de unidad.**
  - **Requisito:** M430-R01…M430-R05 · **Plan:** N430-P04.
  - **Aceptación:** comandos reales y registro en `memoria.md`.
  - **Pruebas:** `testDebugUnitTest`, `assembleDebug`, `lintDebug`.

## Cierre y evidencia
- Windows PowerShell 5.1, Gradle wrapper del repo.
- `./gradlew.bat testDebugUnitTest --tests "mx.nexum.app.financial.data.DemoModeGateContractTest" --tests "mx.nexum.app.financial.data.GatedFinancialRepositoryContractTest"` → BUILD SUCCESSFUL (8 tests).
- Validación global: 420 tests/0 fallos; `assembleDebug` y `lintDebug` BUILD SUCCESSFUL.
- Sin commit ni despliegue.
