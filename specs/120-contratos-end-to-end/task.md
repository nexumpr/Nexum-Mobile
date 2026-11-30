---
project: Nexum-Mobile
unit: 120-contratos-end-to-end
kind: implementation-tasks
version: 1.0.0
status: implementada_y_verificada_localmente
implementation: executed_on_explicit_request
---

# TASK — Integración técnica contractual con Go

**Estado:** tareas ejecutadas y verificadas localmente el 2026-11-17 bajo mandato explícito de `120-contratos-end-to-end`. La aprobación de Backend Go y los cambios productivos de reintentos, timeouts, cabeceras globales o DTOs siguen pendientes; no se acredita integración real.

**Dependencias:** `040-cliente-http-contratos`, `050-sesion-credenciales`, `060-cache-offline`. **Regla:** no implementar funcionalidades financieras ni cambios externos sin aprobación adicional.

## Actividades verificables
- [x] **N120-T01 — Producir especificación técnica compartida aprobada.**
  - **Requisito:** `M120-R01` · **Plan:** `N120-P01`.
  - **Aceptación:** documento técnico y catálogo de fixtures verificables; aprobación de Backend Go **pendiente**, por lo que no se afirma consenso externo.
  - **Pruebas:** `.\gradlew.bat testDebugUnitTest --rerun-tasks` → `BUILD SUCCESSFUL`; 18 suites, 131 tests, 0 fallos, 0 errores.
  - **Evidencia:** `specs/120-contratos-end-to-end/rest-contract.md`, `fixture-catalog.md` y `memoria.md` §45 (2026-11-17).
- [x] **N120-T02 — Implementar pruebas de contrato sin rutas de negocio.**
  - **Requisito:** `M120-R02` · **Plan:** `N120-P02`.
  - **Aceptación:** 16 pruebas JVM nuevas con simulador HTTP en memoria; sin MockWebServer, sin dependencias nuevas y sin rutas financieras.
  - **Pruebas:** `.\gradlew.bat testDebugUnitTest --rerun-tasks` → `BUILD SUCCESSFUL`.
  - **Evidencia:** `app/src/test/java/mx/nexum/app/core/contract/`, `app/src/test/resources/contract/` y `memoria.md` §45 (2026-11-17).
- [x] **N120-T03 — Ejecutar tests disponibles y registrar diferencias para Backend.**
  - **Requisito:** `M120-R03` · **Plan:** `N120-P03`.
  - **Aceptación:** diferencias documentadas en `rest-contract.md` y `retry-and-fallback-matrix.md`; sin cambios productivos de red ni reintentos.
  - **Pruebas:** `.\gradlew.bat testDebugUnitTest --rerun-tasks` y lectura de XML → `ARCHIVOS=18 TESTS=131 FAILURES=0 ERRORS=0`.
  - **Evidencia:** `git diff --check` sin errores de whitespace y `memoria.md` §45 (2026-11-17).

## Remediación contrato V6.0.2 — Lote 1 (2026-11-28)
- [x] **N120-T04 — Alinear DTOs y firmas Retrofit del contrato V6.0.2.**
  - **Requisito:** `M120-R01` · **Plan:** `N120-P01/P02`.
  - **Aceptación:** `IncomeDto`/`UpdateIncomeRequest` usan importes `String`; `GoalPatch` limita `status` a `active|achieved|archived`; `QuietHours` valida `HH:mm`; `AcceptedDto` exige `status=accepted`; `UserExportResponse` incluye `notifications`, `reminders` y `pushDevices`; mutaciones exigen `@Header("If-Match") String`.
  - **Pruebas:** `V602ContractShapeTest` (7 pruebas) y 412 agregado a `RestContractTest`/`RetryAndFallbackContractTest`.
  - **Evidencia:** `.\gradlew.bat testDebugUnitTest` → `BUILD SUCCESSFUL`; 344 tests, 0 fallos, 0 errores.
- [x] **N120-T05 — Corregir política ETag/412 y paginación de exportación en el repositorio.**
  - **Requisito:** `M120-R01/M120-R02` · **Plan:** `N120-P01/P03`.
  - **Aceptación:** 412 mapeado a `HttpErrorType.PreconditionFailed` y `AuthErrorKind.CONFLICT`; ETag de cabecera o `version`; sin fallback `"v1"` en presupuestos; `getUserExportAll` consume `nextCursor`.
  - **Pruebas:** `.\gradlew.bat testDebugUnitTest` y compilación productiva.
  - **Evidencia:** `.\gradlew.bat assembleDebug` → `BUILD SUCCESSFUL`.
- [x] **N120-T06 — Registrar evidencia del Lote 1 sin expandir alcance.**
  - **Requisito:** `M120-R03` · **Plan:** `N120-P03`.
  - **Aceptación:** sin Lote 2, sin commit/push, sin datos reales; evidencia en `memoria.md` §Lote 1 V6.0.2.
  - **Pruebas:** relectura de `git status --short` y XML de resultados.
  - **Evidencia:** `344 tests completed, 0 failures, 0 errors`; `BUILD SUCCESSFUL` en `assembleDebug`.

## Remediación contrato V6.0.2 — Lote 2 (2026-11-28)
- [x] **N120-T07 — Propagar ETag/versión y manejar `412` en la capa de presentación.**
  - **Requisito:** `M120-R01/M120-R02` · **Plan:** `N120-P01/P03`.
  - **Aceptación:** `BudgetsViewModel` consulta `E048` con `period` explícito, descarga `nextCursor`, envía el conjunto completo a `E049` y elimina `"v1"`; `ProfileViewModel`, `RecurringPaymentsViewModel` y `RemindersViewModel` derivan `If-Match` del `GET` y recargan ante `412` con mensaje de confirmación.
  - **Pruebas:** `V602UiPropagationTest` cubre paginación, ausencia de fallback, etags de versión y recarga por conflicto.
  - **Evidencia:** `.\gradlew.bat testDebugUnitTest` → `BUILD SUCCESSFUL`; 351 tests, 0 fallos, 0 errores.
- [x] **N120-T08 — Preservar preferencias E058 y acotar polling de E063.**
  - **Requisito:** `M120-R01/M120-R03` · **Plan:** `N120-P02/P03`.
  - **Aceptación:** `NotificationsViewModel` parte del último `E057`, envía los 9 campos, valida `HH:mm` distinto y zona IANA; tras `E063` muestra `isSyncing` y sondea `E061` 2–3 veces sin bloquear la UI.
  - **Pruebas:** preservación de campos, rechazo de horario inválido y polling hasta `unreadCount == 0`.
  - **Evidencia:** `.\gradlew.bat lintDebug` → `BUILD SUCCESSFUL`.
- [x] **N120-T09 — Exportación paginada y cancelable en E020.**
  - **Requisito:** `M120-R02/M120-R03` · **Plan:** `N120-P03`.
  - **Aceptación:** `ProfileViewModel` usa `getUserExportAll` (cursor hasta `null`), cancela trabajo previo y expone `CancelExport`; `ExportDataDialog` ofrece «Cancelar» sin logs de tokens/PII.
  - **Pruebas:** flujo paginado del repositorio en Lote 1 y prueba de cancelación del ViewModel.
  - **Evidencia:** `.\gradlew.bat assembleDebug` → `BUILD SUCCESSFUL`; APK debug generado.

## Cierre y evidencia
- Reportar pruebas ejecutadas (**resultado real**) y no ejecutadas con causa. Para esta unidad: `./gradlew testDebugUnitTest`; pruebas con mock server sin datos reales.
- Marcar `[x]` solo cuando se verifique la tarea correspondiente; conservar pendientes si no existe evidencia.
- Actualizar `memoria.md` con comandos, archivos, decisiones y riesgos; no avanzar a otra spec automáticamente.
- `git push`, merge, despliegue y operaciones destructivas siguen requiriendo autorización separada.
