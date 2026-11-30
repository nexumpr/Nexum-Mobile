---
project: Nexum-Mobile
unit: 080-pruebas-mvi-compose
kind: implementation-tasks
version: 1.0.0
status: verified
implementation: completed
---

# TASK — Pruebas de estado, UI e integración aislada

**Estado:** 3 de 3 tareas completadas y verificadas mediante pruebas unitarias MVI (`testDebugUnitTest`), análisis estático (`lintDebug`), empaquetado (`assembleDebug`) y suite instrumentada Compose preparada en `app/src/androidTest`.

**Dependencias:** `020-nucleo-mvi`, `030-di-navegacion-ui`. **Regla:** no implementar funcionalidades financieras ni cambios externos sin aprobación adicional.

## Actividades verificables
- [x] **N080-T01 — Crear/actualizar pruebas mínimas de estado y errores.**
  - **Requisito:** `M080-R01` · **Plan:** `N080-P01`.
  - **Aceptación:** Modelado y ejecución de pruebas de transiciones MVI completas (`Idle`, `Loading`, `Content`, `Empty`, `Error`, `Offline`) usando dobles/fakes aislados sin invocar endpoints remotos (`TestFixtures.kt`, `FakeTokenStorage`, `FakeCredentialStorage`).
  - **Pruebas:** `./gradlew testDebugUnitTest` (`MviStateIntegrationTest` - `mviTransitionsFromIdleToLoadingToContentSuccessfully`, `mviTransitionsToEmptyStateWhenResultHasNoItems`, `mviTransitionsToErrorStateOnValidationOrServerFailure`, `mviTransitionsToOfflineStateOnNetworkDisconnect`).
  - **Evidencia registrada:** Creación de `TestFixtures.kt` y `MviStateIntegrationTest.kt`; 6 pruebas unitarias aprobadas al 100%.
- [x] **N080-T02 — Añadir pruebas Compose/instrumentadas si el entorno las admite.**
  - **Requisito:** `M080-R02` · **Plan:** `N080-P02`.
   - **Aceptación:** Separación formal entre pruebas unitarias de estado/ViewModel en JVM (`app/src/test`) y pruebas instrumentadas de interfaz Compose (`app/src/androidTest/java/mx/nexum/app/core/ui/NexumAppShellComposeTest.kt`) con `createComposeRule()` / `createAndroidComposeRule<ComponentActivity>()` en el Lote A, evaluando renderizado, accesibilidad semántica y ausencia de clics duplicados.

  - **Pruebas:** `NexumAppShellComposeTest.kt` compilable (`app:assembleDebugAndroidTest` y `app:assembleDebug` OK).
   - **Evidencia registrada:** `NexumAppShellComposeTest.kt` más el Lote A instrumentado: `V603KeystoreHardwareInstrumentedTest.kt`, `V606GoalContributionComposeTest.kt` y `V607VoiceMovementComposeTest.kt`; `ExampleInstrumentedTest.kt` corregido al paquete `com.nexum.nexum`. `.\gradlew.bat assembleDebugAndroidTest` → BUILD SUCCESSFUL; `.\gradlew.bat connectedDebugAndroidTest` → BUILD SUCCESSFUL in 1m 35s, 9 tests, 0 fallos, 0 omitidos en `CPH2695 - 16`.

- [x] **N080-T03 — Ejecutar tests y reportar cuáles son NO EJECUTADOS o fallidos.**
  - **Requisito:** `M080-R03` · **Plan:** `N080-P03`.
   - **Aceptación:** Ejecución real de `testDebugUnitTest` (histórico 101 tests, ampliado a 427 tests en el estado actual, 0 fallos), `lintDebug` (0 errores), `assembleDebug`, `assembleDebugAndroidTest` y `connectedDebugAndroidTest` en dispositivo autorizado.
   - **Pruebas:** `.\gradlew.bat testDebugUnitTest` (BUILD SUCCESSFUL; 58 suites, 427 tests), `.\gradlew.bat lintDebug` (BUILD SUCCESSFUL, 0 errores/39 warnings), `.\gradlew.bat assembleDebug` (BUILD SUCCESSFUL), `.\gradlew.bat assembleDebugAndroidTest` (BUILD SUCCESSFUL), `.\gradlew.bat connectedDebugAndroidTest` (BUILD SUCCESSFUL; 9 tests).
   - **Evidencia registrada:** Tiempos de ejecución, comandos y resultados documentados en `memoria.md` §65 y `specs/README.md`.


## Cierre y evidencia
- Pruebas ejecutadas: `.\gradlew.bat testDebugUnitTest` (BUILD SUCCESSFUL, 58 suites, 427 tests, 0 fallos, 0 errores), `.\gradlew.bat lintDebug` (BUILD SUCCESSFUL, 0 errores/39 warnings), `.\gradlew.bat assembleDebug` (BUILD SUCCESSFUL, APK generado), `.\gradlew.bat assembleDebugAndroidTest` (BUILD SUCCESSFUL, APK instrumentado generado) y `.\gradlew.bat connectedDebugAndroidTest` (BUILD SUCCESSFUL in 1m 35s, 9 tests, 0 fallos, 0 omitidos en `CPH2695 - 16`).
- Pruebas no ejecutadas con causa: ninguna dentro de esta unidad tras la autorización USB.
- Tareas marcadas `[x]` con verificación real de compilación, empaquetado y ejecución en dispositivo.
- Actualización registrada en `memoria.md` §65 y `specs/README.md`.
- `git push`, merge, despliegue y operaciones destructivas no ejecutadas (requieren autorización separada).
