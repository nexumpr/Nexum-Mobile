---
project: Nexum-Mobile
unit: 433-Demo-OptIn-Sandbox
kind: implementation-tasks
version: 2.0.0
status: implementada_y_probada
implementation: mandato_explicito
verification: complete
deployment: none
---

# TASK — Demo opt-in: invitado y sandbox completo (E074)

## Actividades verificables
- [x] **N433-T01 — Gate fail-closed y repositorio compuesto.**
  - **Requisito:** M433-R06, M433-R08 · **Plan:** N433-P01.
  - **Evidencia:** `GuestDemoFinancialRepository` devuelve datos sintéticos con gate activo, bloquea mutaciones con mensaje no reintentable y delega con gate inactivo; `DemoModeGateContractTest` y `GuestDemoFinancialRepositoryContractTest` en verde.

- [x] **N433-T02 — Dataset sintético.**
  - **Requisito:** M433-R06 · **Plan:** N433-P01.
  - **Evidencia:** `GuestDemoData.kt` centraliza bootstrap, resumen, movimientos, recurrentes, metas, presupuestos, dashboards, insights, perfil, FAQ, notificaciones y recordatorios con IDs `synthetic_demo_*`, correos `*.invalid` y versión de privacidad `synthetic-demo-v3`.

- [x] **N433-T03 — Sesión Demo compartida.**
  - **Requisito:** M433-R03, M433-R07 · **Plan:** N433-P02.
  - **Evidencia:** `DemoSessionController` distingue invitado/Ajustes, enlaza `DemoModeGate`, devuelve destino de salida y `DefaultAppContainer.demoSession` es singleton; `DemoSessionControllerTest` y `AppContainerTest` en verde.

- [x] **N433-T04 — Acceso invitado desde Login.**
  - **Requisito:** M433-R04, M433-R09 · **Plan:** N433-P03.
  - **Evidencia:** “Ver Demo” emite `StartGuestDemo`; `LoginViewModel` emite `NavigateToGuestDemo` sin `login()`; `AuthFlow` marca `guestDemo=true` y no contiene `getDemoBootstrap` ni `DemoModeGate`; `LoginDemoAccessContractTest` y `LoginViewModelTest` en verde.

- [x] **N433-T05 — Shell completo y banner.**
  - **Requisito:** M433-R01, M433-R03, M433-R05, M433-R06 · **Plan:** N433-P04.
  - **Evidencia:** `MainAppShell` usa `GuestDemoFinancialRepository(GatedFinancialRepository(...))`, retira la rama overlay `"demo"`, envía `guestDemo` al Home y mantiene `DEMO • SANDBOX`; `FinancialSummaryScreen` muestra `DATOS DEMOSTRATIVOS`, `Crear cuenta` y `Salir de Demo`; contratos UI en verde.

- [x] **N433-T06 — Salida limpia.**
  - **Requisito:** M433-R07 · **Plan:** N433-P05.
  - **Evidencia:** `exitDemo()` desactiva gate, envía `SetDemoActive(false)` y solo navega si el modo era invitado; ni esa ruta ni el shell ejecutan `logout`, `purgeLocalState` ni `tokenStorage.clear`; `V605LogoutLifecycleTest` en verde.

- [x] **N433-T07 — Regresión de contratos.**
  - **Requisito:** M433-R09, M433-R10 · **Plan:** N433-P06.
  - **Evidencia:** `GatedFinancialRepositoryContractTest` verifica el gate solo en shell; `U438UiRedesignContractTest` y `PrivacyVersionV3ForwardCompatibilityTest` en verde tras ajustar el greeting y la versión sintética.

- [x] **N433-T08 — Validación real.**
  - **Requisito:** M433-R10 · **Plan:** N433-P06.
  - **Evidencia:** `testDebugUnitTest` 491 tests/0 fallos/0 errores/0 omitidos en 67 suites; `assembleDebug` BUILD SUCCESSFUL; `git diff --check` sin errores de whitespace.

## Entorno y comandos
- Windows 11 · PowerShell 5.1 · Gradle wrapper 9.5.0 con configuration cache · Android Studio JBR · Kotlin 2.2.10 · AGP 9.3.3 · Compose Material 3 · JUnit 4 · Coroutines Test · datos sintéticos.
- `.\gradlew.bat testDebugUnitTest --console=plain` → BUILD SUCCESSFUL.
- `.\gradlew.bat assembleDebug --console=plain` → BUILD SUCCESSFUL.
- `git diff --check` → sin errores; solo avisos LF→CRLF.
- **NO EJECUTADO:** `lintDebug`, instrumentación Compose y verificación visual; sin dispositivo/emulador autorizado para esta enmienda.

## Cierre
Sin commit, push, merge, ramas, tags ni despliegue. Evidencia consolidada en `memoria.md §74`.
