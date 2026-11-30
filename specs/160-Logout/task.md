---
project: Nexum-Mobile
unit: 160-Logout
kind: implementation-tasks
version: 1.0.0
status: ready
implementation: only_on_explicit_request
---

# TASK — Cierre de Sesión (Logout)

**Estado:** Lote 5 ejecutado y verificado el 2026-11-28. No se avanzó al Lote 6 ni se hicieron commit/push.

**Dependencias:** [`140-Login`](../140-Login/spec.md), [`150-Refresh-Token`](../150-Refresh-Token/spec.md), [`030-di-navegacion-ui`](../030-di-navegacion-ui/spec.md), [`050-sesion-credenciales`](../050-sesion-credenciales/spec.md). **Regla:** no implementar código hasta recibir mandato explícito «implementa specs/160-Logout».

## Actividades verificables
- [ ] **N160-T01 — Ajustar contratos en `AuthApi` y `AuthRepository` (sin body, sin recursión).**
  - **Requisito:** `M160-R02`, `M160-R03` · **Plan:** `N160-P01`.
  - **Aceptación:** Métodos `suspend fun logout(accessToken: String)` en `AuthApi` y `suspend fun logout(): AuthResult<Unit>` en `AuthRepository`; exclusión de logout en `TokenAuthenticator`.
  - **Pruebas:** `./gradlew testDebugUnitTest`; `./gradlew assembleDebug`.
  - **Evidencia a registrar:** diff de interfaces, salida real de compilación y limitaciones.

- [ ] **N160-T02 — Implementar `logout` en `AuthApiService` y `RetrofitAuthRepositoryApi` con `Response<Unit>` (204).**
  - **Requisito:** `M160-R02` · **Plan:** `N160-P02`.
  - **Aceptación:** Endpoint Retrofit `POST auth/logout` con header `Authorization: Bearer <accessToken>` sin body, retornando `Response<Unit>` sin intentar deserializar JSON en `204`.
  - **Pruebas:** `./gradlew testDebugUnitTest`; `./gradlew assembleDebug`.
  - **Evidencia a registrar:** diff de Retrofit service y repositorio, salida real de compilación y limitaciones.

- [ ] **N160-T03 — Implementar la simulación de logout en `MockAuthApi`.**
  - **Requisito:** `M160-R02`, `M160-R05` · **Plan:** `N160-P03`.
  - **Aceptación:** Simulación con retardo de 300–800 ms, revocación durable de tokens de acceso y refresh en servidor simulado (401 en llamadas posteriores), respuesta `204 No Content` o `401` si ya estaba revocado, y fallo controlado ante centinela `net_error_logout`.
  - **Pruebas:** Pruebas unitarias en `MockAuthApiTest`.
  - **Evidencia a registrar:** casos de prueba ejecutados, salida real, fecha y limitaciones.

- [ ] **N160-T04 — Implementar `AuthRepositoryImpl.logout()` con purga local incondicional (fail-secure).**
  - **Requisito:** `M160-R03` · **Plan:** `N160-P04`.
  - **Aceptación:** Invocación a `api.logout(token)` si existe sesión activa; ejecución obligatoria de `tokenStorage.clear()` y emisión de `AuthEffect.NavigateToLogin` en bloque `finally`; retorno de `AuthResult.Success(Unit)` aun si la red falla o devuelve 401.
  - **Pruebas:** Pruebas unitarias en `AuthRepositoryLogoutTest` cubriendo salida limpia, salida con fallo de red y salida sin sesión previa.
  - **Evidencia a registrar:** pruebas de repositorio ejecutadas, salida real, fecha y limitaciones.

- [ ] **N160-T05 — Implementar componente de diálogo de confirmación, ViewModel y navegación en `AuthFlow`.**
  - **Requisito:** `M160-R01`, `M160-R04` · **Plan:** `N160-P05`.
  - **Aceptación:** Composable `LogoutConfirmDialog` en Jetpack Compose Material 3 (`AlertDialog`); `LogoutViewModel` con estados `LogoutUiState` e intenciones `LogoutIntent`; botón en la UI autenticada y emisión de `AuthEffect.NavigateToLogin`.
  - **Pruebas:** Pruebas unitarias de ViewModel y revisión de componentes Compose; `./gradlew assembleDebug`.
  - **Evidencia a registrar:** código de UI, salida real y limitaciones.

- [ ] **N160-T06 — Añadir suite completa de pruebas unitarias de logout.**
  - **Requisito:** `M160-R01`…`M160-R05` · **Plan:** `N160-P06`.
  - **Aceptación:** Cobertura de diálogo de confirmación, revocación en mock, purga local incondicional ante éxito, 401 y error de red, y emisión de efecto de navegación.
  - **Pruebas:** `./gradlew testDebugUnitTest`; `./gradlew lintDebug`.
  - **Evidencia a registrar:** reporte de pruebas unitarias, conteo total de tests, salida real, fecha y limitaciones.

## Cierre y evidencia
- **Fase A (documental):** especificación, plan técnico y tareas creadas. **Ninguna tarea implementada ni ejecutada en esta fase.**
- **Fase B (pendiente de mandato explícito):** requerirá orden humana expresa para modificar archivos `.kt`, ejecutar pruebas Gradle y registrar evidencia en `memoria.md`.
- No alterar código de producción, no realizar push ni despliegues en esta fase.

## Ciclo seguro de logout V6.0.2 — Lote 5 (2026-11-28)
- [x] **N160-T07 — Persistir el identificador de dispositivo push devuelto por E059.**
  - **Requisito:** `M160-R03`, `M160-R04` · **Plan:** `N160-P04`.
  - **Aceptación:** `NotificationsViewModel.registerPushToken` guarda `PushDeviceResponse.id` mediante `TokenStorage.saveDeviceRegistrationId`, sin usar token FCM ni IDs de hardware y sin registrarlos en logs. `TokenStorage` expone lectura/escritura del identificador con defaults seguros; la implementación cifrada usa `SecureSessionPreferences.DEVICE_REGISTRATION_ID` con `commit()` y `clear()` elimina el valor.
  - **Pruebas:** `V605LogoutLifecycleTest.notificacionesPersistenIdDelDispositivoRegistrado` y `fuentesDelCicloDeLogoutNoRegistranTokensNiIdentificadoresEnLogs`.
  - **Evidencia:** `.\gradlew.bat testDebugUnitTest` → BUILD SUCCESSFUL; 371 tests, 0 fallos, 0 errores.
- [x] **N160-T08 — Revocar E060 antes de E004 y purgar el estado local en `finally`.**
  - **Requisito:** `M160-R02`, `M160-R03` · **Plan:** `N160-P04`.
  - **Aceptación:** `AuthRepositoryImpl.logout()` lee el `deviceRegistrationId`, y si existe y hay conectividad invoca el revocador antes de `api.logout(accessToken)`. El revocador de `MainAppShell.kt` usa `FinancialRepository.deletePushToken` y considera `204`/`404` como revocación, sin afirmar revocación ante fallo de red. `clearLocalState()` limpia dispositivo, sesión, caché privada y renovación activa, y emite `AuthEffect.NavigateToLogin` en `finally`, retornando siempre `AuthResult.Success(Unit)`.
  - **Pruebas:** `V605LogoutLifecycleTest.logoutRevocaDispositivoAntesDeCerrarSesionYPurgaTodo`, `logoutConRevocacionFallidaContinuaYPurgaDispositivo`, `logoutSinConectividadNoIntentaRevocacionYPurgaDispositivo` y `logoutSinSesionActivaPurgaDispositivoYNoLlamaApi`.
  - **Evidencia:** `.\gradlew.bat assembleDebug` → BUILD SUCCESSFUL en 20s; APK debug generado.
- [x] **N160-T09 — Cablear confirmación real de logout y cancelación de exportación.**
  - **Requisito:** `M160-R01`, `M160-R04` · **Plan:** `N160-P05`.
  - **Aceptación:** `SettingsScreen` usa `SettingsIntent.RequestLogout`, `DismissLogoutDialog` y `ConfirmLogout` con `AlertDialog` deshabilitada durante `isLoading`; `SettingsViewModel` invoca `AuthRepository.logout()` real, emite `SettingsEffect.NavigateToLogin` y conserva el mensaje "Sesión cerrada localmente." para no prometer revocación remota. `MainAppShell.kt` pasa `authRepository` a `SettingsViewModel` y `tokenStorage` a `NotificationsViewModel`, y conecta `ExportDataDialog.onCancel` con `ProfileIntent.CancelExport`.
  - **Pruebas:** `V605LogoutLifecycleTest.ajustesConfirmaLogoutRealYMuestraDialogo`, `settingsScreenUsaDialogoDeConfirmacionDeLogout` y `mainAppShellCableaRevocacionConectividadLimpiezaYCancelacionDeExportacion`.
  - **Evidencia:** `.\gradlew.bat lintDebug` → BUILD SUCCESSFUL en 2m 47s; reportes HTML y SARIF generados, 0 entradas `"level": "error"`.
- [x] **N160-T10 — Registrar evidencia y riesgos del ciclo E059→E060→E004.**
  - **Requisito:** `M160-R01`…`M160-R05` · **Plan:** `N160-P06`.
  - **Aceptación:** evidencia real registrada en `task.md` y `memoria.md` §60; se conservan los gates de las unidades previas y no se modifica `app/lint.xml`.
  - **Pruebas:** `.\gradlew.bat testDebugUnitTest`, `.\gradlew.bat assembleDebug`, `.\gradlew.bat lintDebug`, `git diff --check`.
  - **Evidencia:** `git diff --check` sin errores de whitespace; solo avisos CRLF. Sin commit, push ni Lote 6.

## Cierre del Lote 5
- Comandos ejecutados: `.\gradlew.bat testDebugUnitTest`, `.\gradlew.bat assembleDebug`, `.\gradlew.bat lintDebug`, `git diff --check`.
- Fallas corregidas durante la ejecución: `NoSuchFileException` en las pruebas de código fuente por usar rutas relativas al directorio `app` (se centralizó `projectRoot` con `settings.gradle.kts`); `assertEquals(1, logoutCalls)` devolvió `0` por dispatcher diferido (se añadió `advanceUntilIdle()`); `lintDebug` detectó `MissingPermission` en `ConnectivityManager.getActiveNetwork` (se acotó con `@SuppressLint("MissingPermission")` y fallback seguro, sin modificar el manifiesto).
- `testDebugUnitTest`: BUILD SUCCESSFUL, 371 tests, 0 fallos, 0 errores.
- `assembleDebug`: BUILD SUCCESSFUL en 20s; APK debug generado.
- `lintDebug`: BUILD SUCCESSFUL en 2m 47s; SARIF sin `"level": "error"`.
- No se probó registro FCM real ni revocación HTTP contra servidor; la cobertura es unitaria y estructural. `ACCESS_NETWORK_STATE` no se añadió por estar fuera del alcance autorizado; `hasActiveNetwork` degrada a `true` ante `SecurityException` y el fallo de `E060` continúa con logout local sin afirmar revocación.
- No se avanzó al Lote 6 (`specs/350-Metas-Ahorro`); no se realizó commit, push, merge ni despliegue.
