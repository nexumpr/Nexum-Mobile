---
project: Nexum-Mobile
unit: 436-Matriz-Evidencia-V602
kind: implementation-tasks
version: 1.0.0
status: implementada_y_probada
implementation: mandato_explicito
verification: complete
deployment: none
---

# TASK — Matriz de evidencia V602

**Estado:** implementación y verificación completas.  
**Dependencias:** 040, 080, 090, 100, 120, 260, 430, 431, 432, 433, 434, 435.

## Actividades verificables
- [x] **N436-T01 — Versión E015 dinámica.**
  - **Requisito:** M436-R01 · **Plan:** N436-P01.
  - **Archivos:** `AuthApiService.kt`, `AuthUiState.kt`, `RegisterDtos.kt`, `RegisterViewModel.kt`.
  - **Evidencia:** E015 expuesto sin Bearer; `privacyNoticeVersionProvider` carga la versión; `submit()` falla cerrado si está vacía y el registro envía el valor recibido.
- [x] **N436-T02 — Test de compatibilidad v3.**
  - **Requisito:** M436-R02 · **Plan:** N436-P02.
  - **Evidencia:** `PrivacyVersionV3ForwardCompatibilityTest.kt` con 4 tests y `RegisterViewModelTest.kt` actualizado; focused run BUILD SUCCESSFUL en 35s, 15 tests entre las tres suites, 0 fallos.
- [x] **N436-T03 — Matriz E001-E075.**
  - **Requisito:** M436-R03 · **Plan:** N436-P03.
  - **Evidencia:** `matriz_evidencia_E001_E075.md` con 75 filas verificadas por `Select-String`; sin secretos/PII; E029, E030 y E034 marcados `DOCUMENTADO · SIN CÓDIGO`.
- [x] **N436-T04 — Checklist y validación final.**
  - **Requisito:** M436-R04 · **Plan:** N436-P04.
  - **Evidencia:** `checklist_release_produccion.md`; `testDebugUnitTest` BUILD SUCCESSFUL en 52s (436 tests, 0 fallos/errores/omitidos), `lintDebug` BUILD SUCCESSFUL en 7m 32s (0 errors, 39 warnings, SARIF sin errores) y `git diff --check` sin errores de whitespace.

## Entorno y comandos
- `.\gradlew.bat testDebugUnitTest`
- `.\gradlew.bat lintDebug`
- `git diff --check`

## Paso 4B
- Matriz actualizada a v3.0 con niveles de validación reales; ver `memoria.md`.

## Paso 5
- Rediseño V6, hardcodeos eliminados, E034 y pruebas HTTP adicionales; matriz v4.0. Ver `memoria.md`.

## Cierre
- Sin commit, push, merge ni despliegue.


- Paso 6: evidencia parcial desde Android registrada en `evidencia_paso6_android.md`; operaciones PENDIENTE sin marcar como cumplidas.

- Paso 6 cierre: evidencia final en evidencia_paso6_android.md (E005-E007, E014, E059-E063, E072/E073, E075 verificados; pendientes: E016-E019, E021, E054/E055).
