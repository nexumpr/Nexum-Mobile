---
project: Nexum-Mobile
unit: 437-Remediacion-OWASP-A05-M8-y-Hardening
kind: implementation-tasks
version: 1.0.0
status: implementada_y_probada
implementation: mandato_explicito
verification: complete
deployment: none
---

# TASK — Remediación OWASP A05/M8 y hardening final

**Estado:** implementación y verificación completas.  
**Dependencias:** 010, 040, 080, 090, 100, 110, 120, 434, 435 y 436.

## Actividades verificables
- [x] **N437-T01 — Tríada y dependencias.**
  - **Requisito:** N437-R01..R09 · **Plan:** N437-P01.
  - **Evidencia:** `spec.md`, `plan.md`, `task.md`; dependencias con evidencia en `memoria.md` §§64-67 y `specs/README.md`.
- [x] **N437-T02 — Gate CD y JDK.**
  - **Requisito:** N437-R01/R02 · **Plan:** N437-P02.
  - **Archivo:** `.github/workflows/android-deploy.yml`.
  - **Evidencia:** sin `push`, con `workflow_dispatch`, `environment: production`, fail-closed, `timeout-minutes: 25` y Temurin 21; verificado por `DevSecOpsHardeningTest`.
- [x] **N437-T03 — SBOM y hash del artefacto.**
  - **Requisito:** N437-R03 · **Plan:** N437-P03.
  - **Archivos:** `app/build.gradle.kts`, `.github/workflows/android-deploy.yml`.
  - **Evidencia:** `generateReleaseSbom verifyReleaseSbom` BUILD SUCCESSFUL en 24s; CycloneDX 1.5 con 120 componentes; workflow añade `sha256sum` y upload de AAB+SBOM+hash.
- [x] **N437-T04 — Timeouts y `FLAG_SECURE`.**
  - **Requisito:** N437-R04/R05 · **Plan:** N437-P04.
  - **Archivos:** `NetworkModule.kt`, `MainActivity.kt`, `V604HttpLoggingTest.kt`.
  - **Evidencia:** timeouts 10/15/15/30s centralizados y bandera solo en no-debug; suites dedicadas en verde.
- [x] **N437-T05 — Moderación de voz.**
  - **Requisito:** N437-R06 · **Plan:** N437-P05.
  - **Archivos:** `VoiceTextModerator.kt`, `VoiceAssistantDialog.kt`, `VoiceTextModeratorTest.kt`, `V607VoiceMovementFlowTest.kt`.
  - **Evidencia:** 4 tests de moderación y verificación de integración antes de `onParseVoice`; entradas sintéticas neutrales pasan y ofensas/amenazas se rechazan.
- [x] **N437-T06 — Matriz y checklist.**
  - **Requisito:** N437-R07/R08 · **Plan:** N437-P06.
  - **Evidencia:** matriz con 75 filas; E029/E030/E034 con refs exactas y estado `IMPLEMENTADO LOCAL · SIN UI`; checklist distingue environment humano y publicación bloqueada; `DevSecOpsHardeningTest` verifica 75 filas y ausencia de `DOCUMENTADO · SIN CÓDIGO`.
- [x] **N437-T07 — Pruebas y validaciones.**
  - **Requisito:** N437-R09 · **Plan:** N437-P07.
  - **Evidencia:** `testDebugUnitTest` BUILD SUCCESSFUL en 2m 15s con 61 suites, 446 tests, 0 fallos/errores/omitidos; `lintDebug` BUILD SUCCESSFUL con 0 errors y 39 warnings; SBOM verificado; `git diff --check` sin errores.
- [x] **N437-T08 — Trazabilidad final.**
  - **Requisito:** N437-R09 · **Plan:** N437-P07.
  - **Evidencia:** `specs/README.md` y `memoria.md` §68 actualizados; tríada en `implementada_y_probada` con `verification: complete`.

## Entorno y comandos
- `.\gradlew.bat generateReleaseSbom verifyReleaseSbom`
- `.\gradlew.bat testDebugUnitTest --tests "mx.nexum.app.core.security.DevSecOpsHardeningTest" --tests "mx.nexum.app.financial.ui.VoiceTextModeratorTest" --tests "mx.nexum.app.financial.ui.V607VoiceMovementFlowTest"`
- `.\gradlew.bat testDebugUnitTest`
- `.\gradlew.bat lintDebug`
- `git diff --check`
- CodeQL, dependency review, environment de GitHub, firma, Google Play y AAB firmado: `NO EJECUTADO LOCALMENTE`.

## Cierre
- Sin commit, push, merge ni despliegue.
