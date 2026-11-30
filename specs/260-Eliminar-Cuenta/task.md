---
project: Nexum-Mobile
unit: 260-Eliminar-Cuenta
kind: implementation-tasks
version: 2.0.0
status: implementada_y_probada
implementation: lote_75_75
deployment: none
---

# TASK — Eliminación Definitiva de Cuenta (E014)

**Estado:** implementada y probada bajo mandato «Ejecuta el plan secuencial autorizado». La forma anterior del contrato quedó reemplazada por V6.0.2 por decisión humana.

## Actividades verificables
- [x] **N260-T01 — Contrato V6.0.2.**
  - **Requisito:** M260-R02 · **Plan:** N260-P01.
  - **Evidencia:** `DeleteAccountRequest(confirmation, currentPassword)`, `status == "scheduled"`, fixture `delete_account_202_scheduled.json`, sin `Idempotency-Key` ni `deletionRequestId`.

- [x] **N260-T02 — Purga controlada.**
  - **Requisito:** M260-R03 · **Plan:** N260-P02.
  - **Evidencia:** `AuthRepository.purgeLocalState()`; callback en `MainAppShell`; purga en éxito/timeout, no en `400/401/422/503`.

- [x] **N260-T03 — Ajustes y secretos.**
  - **Requisito:** M260-R01, M260-R04, M260-R05 · **Plan:** N260-P03.
  - **Evidencia:** diálogo con `DELETE_MY_ACCOUNT`, URL informativa, limpieza de campos en éxito/error/cancelación y propagación de `error.details`.

- [x] **N260-T04 — Pruebas focales.**
  - **Requisito:** M260-R01…M260-R06 · **Plan:** N260-P04.
  - **Evidencia:** `E014AccountDeletionContractTest`, `E014DeleteAccountViewModelTest`, `V602ContractShapeTest`, `NoSensitiveDataContractTest` en verde.

- [x] **N260-T05 — Validación global del lote.**
  - **Requisito:** M260-R01…M260-R06 · **Plan:** N260-P04.
  - **Evidencia:** `testDebugUnitTest` 420 tests/0 fallos, `assembleDebug` BUILD SUCCESSFUL, `lintDebug` BUILD SUCCESSFUL.

## Entorno y comandos
- Windows PowerShell 5.1, Gradle wrapper del repo, Java/SDK configurados en el equipo.
- Comandos focales ejecutados: `./gradlew.bat testDebugUnitTest --tests "...E014AccountDeletionContractTest" --tests "...E014DeleteAccountViewModelTest" --tests "...V602ContractShapeTest" --tests "...NoSensitiveDataContractTest"`.
- Validación final: `./gradlew.bat testDebugUnitTest`, `./gradlew.bat assembleDebug`, `./gradlew.bat lintDebug --no-daemon`.

## Cierre
Sin commit, push, merge ni despliegue. Evidencia consolidada en `memoria.md`.
