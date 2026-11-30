---
project: Nexum-Mobile
unit: 434-Push-FCM-Recordatorios
kind: implementation-tasks
version: 1.0.0
status: implemented
implementation: completed
verification: complete
---

# TASK — Push FCM y acceso a recordatorios

**Estado:** implementación y verificación completas. T01–T04 ejecutados con evidencia real: unitarias, compilación, lint, empaquetado instrumentado y 9 pruebas conectadas en `CPH2695 - 16`.

**Dependencias:** `030-di-navegacion-ui`, `040-cliente-http-contratos`, `070-permisos-privacidad-accesibilidad`, `080-pruebas-mvi-compose`, `140-Login`, `160-Logout`.

## Actividades verificables
- [x] **N434-T01 — Declarar dependencias y configuración condicional.**
  - **Requisito:** `M434-R01`, `M434-R03` · **Plan:** `N434-P01`.
  - **Archivos previstos:** `gradle/libs.versions.toml`, `build.gradle.kts`, `app/build.gradle.kts`, `app/src/main/AndroidManifest.xml`.
  - **Aceptación verificada:** Firebase BoM `35.2.0` y `firebase-messaging` presentes; plugin `com.google.gms.google-services` `4.6.0` aplicado solo si existe `app/google-services.json`; permiso `POST_NOTIFICATIONS` y servicio `.NexumFirebaseMessagingService` declarados en el manifiesto.
  - **Evidencia:** `.\gradlew.bat assembleDebug` → BUILD SUCCESSFUL in 5m 26s; `.\gradlew.bat lintDebug` → BUILD SUCCESSFUL in 37s, `0 errors, 39 warnings`.
- [x] **N434-T02 — Implementar registro y recepción push.**
  - **Requisito:** `M434-R02`, `M434-R03` · **Plan:** `N434-P02`.
  - **Archivos previstos:** `NexumFirebaseMessagingService.kt`, `PushTokenRegistrar.kt`, `MainAppShell.kt`.
  - **Aceptación verificada:** token con `runCatching`; registro vía `NotificationsIntent.RegisterPushToken`; `onNewToken` usa E059 solo con sesión activa; `onMessageReceived` crea notificación con canal `nexum_push_general`; permiso Android 13+ solicitado de forma no bloqueante; sin logs de tokens, credenciales ni datos financieros.
  - **Evidencia:** `.\gradlew.bat assembleDebugAndroidTest` → BUILD SUCCESSFUL in 37s; `V605LogoutLifecycleTest` incluido en la suite unitaria verde.
- [x] **N434-T03 — Exponer recordatorios y preservar logout.**
  - **Requisito:** `M434-R04`, `M434-R05` · **Plan:** `N434-P03`.
  - **Archivos previstos:** `SettingsViewModel.kt`, `SettingsScreen.kt`, `MainAppShell.kt`.
  - **Aceptación verificada:** `SettingsIntent.OpenReminders` / `SettingsEffect.NavigateToReminders`, botón accesible “⏰ Recordatorios” y apertura del overlay `"reminders"`; E060 continúa antes de E004.
  - **Evidencia:** `.\gradlew.bat testDebugUnitTest` → BUILD SUCCESSFUL; 58 suites, 427 tests, 0 fallos, 0 errores (XML Gradle).
- [x] **N434-T04 — Ejecutar validación y evidencia.**
  - **Requisito:** `M434-R06` · **Plan:** `N434-P04`.
  - **Comandos:** ver `runbook.md`.
  - **Evidencia registrada:** `testDebugUnitTest` BUILD SUCCESSFUL (58 suites, 427/427), `assembleDebug` BUILD SUCCESSFUL, `lintDebug` BUILD SUCCESSFUL (0 errores, 39 warnings), `assembleDebugAndroidTest` BUILD SUCCESSFUL y `connectedDebugAndroidTest` BUILD SUCCESSFUL in 1m 35s con **9 tests, 0 fallos, 0 omitidos** en `CPH2695 - 16`.
  - **Incidencia resuelta:** primer intento conectado falló por 3 pruebas Compose (`V606` sin jerarquía y `V607` con selector ambiguo de dos botones “Interpretar (E075)”); se ajustaron las rules a `createAndroidComposeRule<ComponentActivity>()`, `waitForIdle()` y selección del primer nodo, y el rerun quedó verde.

## Cierre y evidencia
- Evidencia consolidada en `memoria.md` §65 y `specs/README.md`.
- No se han realizado commit, push, merge, firma real ni despliegue.
