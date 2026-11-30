---
project: Nexum-Mobile
unit: 431-Ayuda-Educacion
kind: implementation-tasks
version: 1.0.0
status: implementada_y_probada
implementation: only_on_explicit_request
---

# TASK — Ayuda y Educación (E070/E071)

## Actividades verificables
- [x] **N431-T01 — Quitar sondas de salud de ayuda y educación.**
  - **Requisito:** M431-R03 · **Plan:** N431-P01.
  - **Aceptación:** `HelpEducationUiState` no expone `HealthDto`; `HelpEducationViewModel` no llama health; `HelpEducationScreen` no muestra la tarjeta E072/E073.
  - **Pruebas:** compilación y verificación por código fuente.

- [x] **N431-T02 — Renderizar FAQ y tips desde `items`, sin fabricar contenido.**
  - **Requisito:** M431-R01, M431-R02, M431-R03 · **Plan:** N431-P01.
  - **Aceptación:** listas vacías permanecen vacías; texto se muestra con `Text`; sin HTML.
  - **Pruebas:** `HelpContentHttpContractTest` y test de ViewModel.

- [x] **N431-T03 — Estados de error recuperables y reintento manual.**
  - **Requisito:** M431-R04 · **Plan:** N431-P02.
  - **Aceptación:** `500/503` marca error retryable y permite `RetryHelpData`; `400` no reintentable; sesión intacta.
  - **Pruebas:** `./gradlew testDebugUnitTest`.

- [x] **N431-T04 — Evidencia y cierre de unidad.**
  - **Requisito:** M431-R01…M431-R04 · **Plan:** N431-P04.
  - **Aceptación:** fixtures sintéticas, comandos reales y registro en `memoria.md`.
  - **Pruebas:** `testDebugUnitTest`, `assembleDebug`, `lintDebug`.

## Cierre y evidencia
- Windows PowerShell 5.1, Gradle wrapper del repo.
- `./gradlew.bat testDebugUnitTest --tests "mx.nexum.app.financial.data.HelpContentHttpContractTest"` → BUILD SUCCESSFUL (5 tests).
- Validación global: 420 tests/0 fallos; `assembleDebug` y `lintDebug` BUILD SUCCESSFUL.
- Sin commit ni despliegue.
