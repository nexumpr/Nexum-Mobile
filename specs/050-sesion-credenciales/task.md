---
project: Nexum-Mobile
unit: 050-sesion-credenciales
kind: implementation-tasks
version: 1.0.0
status: ready
implementation: only_on_explicit_request
---

# TASK — Sesión y custodia de credenciales

**Estado:** Lote 3 ejecutado y verificado el 2026-11-28. No se avanzó al Lote 4 ni se hicieron commit/push.

**Dependencias:** `040-cliente-http-contratos`. **Regla:** no implementar funcionalidades financieras ni cambios externos sin aprobación adicional.

## Actividades verificables
- [x] **N050-T01 — Documentar política de sesión y bloqueo de proveedor identidad.**
  - **Requisito:** `M050-R01` · **Plan:** `N050-P01`.
  - **Aceptación:** se mantiene bloqueada la elección de proveedor de identidad / flujo funcional de login; no se introdujo proveedor, registro ni login. La decisión vigente del lote es custodia local cifrada con Android Keystore, sin contraseñas ni tokens FCM en `TokenStorage`, con respaldo/transferencia excluidos.
  - **Pruebas:** `V603KeystoreCredentialStorageTest` verifica dependencia, esquemas, exclusión de backups y ausencia de campos prohibidos en la fuente.
  - **Evidencia:** `.\gradlew.bat testDebugUnitTest` → `BUILD SUCCESSFUL`; 358 tests, 0 fallos, 0 errores. Registro completo en `memoria.md` §58.
- [x] **N050-T02 — Implementar abstracciones seguras con datos ficticios cuando haya decisión.**
  - **Requisito:** `M050-R02` · **Plan:** `N050-P02`.
  - **Aceptación:** `EncryptedTokenStorage` y `EncryptedCredentialStorage` usan `EncryptedSharedPreferences` con `MasterKey AES256_GCM`, claves `AES256_SIV` y valores `AES256_GCM`; guardan `accessToken`, `refreshToken`, `sessionId` y metadatos de sesión con `commit()` atómico y limpian todas las claves con `clear().commit()`. `AppContainer` cablea la implementación cifrada en producción/QA y conserva dobles en memoria para JVM.
  - **Pruebas:** verificación estructural del cifrado y prueba de dobles sin Keystore.
  - **Evidencia:** `.\gradlew.bat assembleDebug` → `BUILD SUCCESSFUL`; APK debug generado.
- [x] **N050-T03 — Probar borrado de sesión, token vencido, 401 y usuario diferente.**
  - **Requisito:** `M050-R03` · **Plan:** `N050-P03`.
  - **Aceptación:** el borrado sigue ejecutándose en `finally` aunque falle la red; las pruebas preexistentes de logout/refresh/cambio de usuario y el doble en memoria confirman limpieza total y ausencia de sesión previa. No se modificó `SessionManager.kt` ni la lógica HTTP.
  - **Pruebas:** `V603KeystoreCredentialStorageTest` + suite regresiva de autenticación.
  - **Evidencia:** `.\gradlew.bat testDebugUnitTest` → 358 tests, 0 fallos; `.\gradlew.bat lintDebug` → `BUILD SUCCESSFUL`, SARIF sin `"level": "error"`.

## Cierre y evidencia
- Comandos ejecutados: `.\gradlew.bat testDebugUnitTest`, `.\gradlew.bat assembleDebug`, `.\gradlew.bat lintDebug`, `git diff --check`.
- `testDebugUnitTest`: BUILD SUCCESSFUL, 358 tests, 0 fallos, 0 errores.
- `assembleDebug`: BUILD SUCCESSFUL; dos intentos previos vía `cmd /c` terminaron con `Unknown: ChildProcess.kill` del tool, sin fallo Gradle; la invocación directa funcionó.
- `lintDebug`: BUILD SUCCESSFUL; reportes `app/build/reports/lint-results-debug.html` y `.sarif`; 0 entradas con `"level": "error"`. Advertencias de deprecación de `security-crypto` 1.1.0 registradas como riesgo.
- `git diff --check`: sin errores de whitespace; solo avisos `LF will be replaced by CRLF` en archivos edited.
- No se probó en dispositivo/emulador ni contra backend real; la caja negra de Android Keystore no se ejecuta en tests JVM.
- No se realizó commit, push, merge, despliegue ni llamada a servicios externos. Lote 4 (`090-devsecops-android`) no se tocó.
