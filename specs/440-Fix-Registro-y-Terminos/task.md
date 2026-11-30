---
project: Nexum-Mobile
unit: 440-Fix-Registro-y-Terminos
kind: implementation-tasks
version: 1.1.0
status: implementada_y_probada
implementation: mandato_explicito
verification: complete
deployment: none
---

# TASK — Fix Registro y Términos

**Estado:** ejecutada y verificada.  
**Dependencias:** 040, 080, 120, 130, 270 y 439; evidencia previa vigente en `memoria.md` §§8, 38, 41, 45, 67 y 70 y en `specs/README.md`.

## Actividades verificables
- [x] **N440-T01 — Tríada y alineación documental.**
  - **Requisito:** N440-R01/R03/R06 · **Plan:** N440-P01.
  - **Archivos:** `specs/440-Fix-Registro-y-Terminos/{spec.md,plan.md,task.md}`, `specs/130-Registro-Usuario/spec.md`.
  - **Evidencia:** tríada creada; spec 130 pasó a versión 2.1.0 con `privacy{accepted,noticeVersion}`, gastos opcionales, categorías exactas y errores saneados; `U440RegisterFixContractTest.spec130QuedaAlineadaAlContratoV602` en verde.
- [x] **N440-T02 — Parser y formateo saneado.**
  - **Requisito:** N440-R03 · **Plan:** N440-P02.
  - **Archivo:** `SafeApiCall.kt`.
  - **Evidencia:** `parseApiErrorDetail` normaliza `error.details`, `detail`, `message` y `errors`; `formatUserFacingApiError` elimina correos, tokens y trazas; 3 pruebas nuevas de variantes/saneado en verde sin cambiar `formatApiErrorDetail`.
- [x] **N440-T03 — ViewModel de registro.**
  - **Requisito:** N440-R01/R03 · **Plan:** N440-P03.
  - **Archivo:** `RegisterViewModel.kt`.
  - **Evidencia:** validación de categoría; importes formateados como cadenas de dos decimales; `privacy{accepted,noticeVersion}` desde E015; éxito `200`/`201`; auto-login E002 esperado antes de navegar; 400/422 saneados con `retry = false`; `RegisterViewModelTest` 18/18.
- [x] **N440-T04 — Selector de categoría.**
  - **Requisito:** N440-R02 · **Plan:** N440-P04.
  - **Archivos:** `AuthUiState.kt`, `RegisterScreen.kt`.
  - **Evidencia:** defecto `Vivienda`; `ExposedDropdownMenuBox` con `ExposedDropdownMenuAnchorType.PrimaryNotEditable`; cinco categorías exactas; sin `Hogar` ni campo libre; prueba estructural en verde.
- [x] **N440-T05 — Términos y espaciado.**
  - **Requisito:** N440-R04/R05 · **Plan:** N440-P05.
  - **Archivo:** `RegisterScreen.kt`.
  - **Evidencia:** texto exacto `Ver Términos y Condiciones en la web`, `weight(1f)`, `softWrap = true`, `defaultMinSize(minHeight = 32.dp)`, sin `maxLines = 1`, sin `TextOverflow.Ellipsis`, `Spacer(height = 24.dp)` tras `Registrarse`; prueba estructural en verde.
- [x] **N440-T06 — Pruebas.**
  - **Requisito:** N440-R01..R05 · **Plan:** N440-P06.
  - **Archivos:** `RegisterViewModelTest.kt`, `HttpClientAdapterTest.kt`, `U440RegisterFixContractTest.kt`.
  - **Evidencia:** 477 tests, 0 fallos/0 errores/0 omitidos; `U440RegisterFixContractTest` 6/6; `HttpClientAdapterTest` 17/17; `RegisterViewModelTest` 18/18; `SessionManagerTest` 4/4; `PrivacyVersionV3ForwardCompatibilityTest` 4/4.
- [x] **N440-T07 — Validaciones.**
  - **Requisito:** N440-R07 · **Plan:** N440-P07.
  - **Evidencia:** `assembleDebug` BUILD SUCCESSFUL; `testDebugUnitTest` BUILD SUCCESSFUL; `git diff --check` sin errores de whitespace. `lintDebug` quedó **NO EJECUTADO** tras el hotfix de sesión; el resultado previo de la base 440 se conserva en el entorno y comandos ejecutados.
- [x] **N440-T08 — Trazabilidad final.**
  - **Requisito:** N440-R07 · **Plan:** N440-P08.
  - **Archivos:** `specs/README.md`, `memoria.md`.
  - **Evidencia:** tríada en `implementada_y_probada`; `specs/README.md` y `memoria.md` §§71–72 actualizados; sin commit, push, merge ni despliegue.

- [x] **N440-T09 — Auto-login y sesión sincronizada.**
  - **Requisito:** N440-R01/R08 · **Plan:** N440-P03, N440-P06, N440-P09.
  - **Archivos:** `RegisterViewModel.kt`, `AuthFlow.kt`, `SessionManager.kt`, `RegisterViewModelTest.kt`, `PrivacyVersionV3ForwardCompatibilityTest.kt`, `SessionManagerTest.kt`, `U440RegisterFixContractTest.kt`, `specs/130-Registro-Usuario/spec.md`.
  - **Evidencia:** `RegisterViewModel` recibe `AuthRepository`; tras `200`/`201` llama y espera `repository.login(...)` antes de `NavigateToApp`; fallo E002 emite snackbar seguro y `NavigateToLogin`; `SessionManager` conserva la sesión explícita frente a la carga asíncrona inicial; 3 tests nuevos en verde y 477 unitarios totales.

## Entorno y comandos ejecutados
- Windows 11 · PowerShell 5.1 · Gradle wrapper 9.5.0 con configuration cache · Android Studio JBR · Kotlin 2.2.10 · AGP 9.3.3 · Compose Material 3 1.4.0 · JUnit 4 · datos sintéticos.
- `cmd /c "gradlew.bat assembleDebug --console=plain"` → primer intento **FAILED** por `ExposedDropdownMenu`/`menuAnchor` no importables como top-level en Material 3 1.4 y por `ifBlank` sobre `String?`; corregidos con extensiones del scope, `ExposedDropdownMenuAnchorType.PrimaryNotEditable` y `takeIf`; intento final **BUILD SUCCESSFUL in 54s**, 38 tareas accionables, 4 ejecutadas y 34 up-to-date.
- `cmd /c "gradlew.bat testDebugUnitTest --console=plain"` → primer intento: 474 tests, 2 fallos (asunción de `amount` directo en la prueba estructural y texto saneado esperado sin el literal `correo`); segundo: 474 tests, 1 fallo por aserción amplia de `privacyNoticeVersion =`; correcciones aplicadas solo en pruebas; intento final **BUILD SUCCESSFUL in 43s**.
- Agregación XML final: **64 suites, 474 tests, 0 fallos, 0 errores, 0 omitidos**; `U440RegisterFixContractTest` 6/6, `RegisterViewModelTest` 16/16, `HttpClientAdapterTest` 17/17.
- `cmd /c "gradlew.bat lintDebug --console=plain"` → **BUILD SUCCESSFUL in 10m 14s**; 29 tareas accionables, 8 ejecutadas y 21 up-to-date; reporte `Lint Report: 42 warnings and 1 hint`, 0 errores; único aviso en `RegisterScreen.kt:297` por `Uri.parse` preexistente.
- `git diff --check` → sin errores de whitespace; solo avisos `LF will be replaced by CRLF` en archivos del árbol de trabajo.
- Hotfix de sesión: `.\gradlew.bat assembleDebug --console=plain` → primer intento **BUILD FAILED** por `LoginRequest` importado desde `data` en vez de `data.dto`; corregido; intento final **BUILD SUCCESSFUL in 1m 26s**, 38 tareas accionables, 5 ejecutadas y 33 up-to-date.
- Hotfix de sesión: `.\gradlew.bat testDebugUnitTest --console=plain` → primer intento **FAILED** por `RegisterRequest`/`User` importados desde `data` en vez de `data.dto`; segundo intento **BUILD SUCCESSFUL in 2m 16s** con aviso de `ExperimentalCoroutinesApi`; se anotó `SessionManagerTest` y tercer intento **BUILD SUCCESSFUL in 1m 5s** sin avisos.
- Agregación XML final del hotfix: **64 suites, 477 tests, 0 fallos, 0 errores, 0 omitidos**; `RegisterViewModelTest` 18/18, `SessionManagerTest` 4/4, `PrivacyVersionV3ForwardCompatibilityTest` 4/4 y `U440RegisterFixContractTest` 6/6.
- `lintDebug`: **NO EJECUTADO** después del hotfix de sesión; no se fabrica un resultado nuevo. La pasada previa de la base 440 quedó registrada arriba.
- `git diff --check` del hotfix → sin errores de whitespace; solo avisos `LF will be replaced by CRLF`.
- Compose instrumentado y verificación visual en dispositivo: **NO EJECUTADO**; sin dispositivo/emulador autorizado para esta unidad.

## Cierre real
- Sin commit, push, merge, ramas, tags, firma ni despliegue.
- Se detiene la ejecución al finalizar la unidad `440`; cualquier nueva unidad requiere mandato humano explícito.
