---
project: Nexum-Mobile
unit: 090-devsecops-android
kind: implementation-tasks
version: 1.0.0
status: verified
implementation: only_on_explicit_request
---

# TASK — Seguridad estática y calidad Android

**Estado:** completada y verificada el 2026-11-17. Todas las tareas verificadas con evidencia real.

**Dependencias:** `010-base-android`. **Regla:** no implementar funcionalidades financieras ni cambios externos sin aprobación adicional.

## Actividades verificables
- [x] **N090-T01 — Configurar controles locales aprobados sin aumentar privilegios.**
  - **Requisito:** `M090-R01` · **Plan:** `N090-P01`.
  - **Aceptación:** Definición formal de gates progresivos (Local/Pre-commit, PR/CI, Release) y configuración de gobernanza estricta en `app/lint.xml` forzando reglas de seguridad críticas como `fatal`.
  - **Pruebas:** `./gradlew lintDebug`; `./gradlew testDebugUnitTest`.
  - **Evidencia registrada:** Creación de `app/lint.xml` con reglas `BadHostnameVerifier`, `NetworkSecurityConfig`, `HardcodedDebugMode`, `InsecureBaseConfiguration`, `TrustAllX509TrustManager`, etc. como `fatal`.
- [x] **N090-T02 — Ejecutar los controles realmente disponibles.**
  - **Requisito:** `M090-R02` · **Plan:** `N090-P02`.
  - **Aceptación:** Implementación y ejecución de la suite automatizada `DevSecOpsVerificationTest.kt` validando ausencia de secretos (regex), ausencia de permisos invasivos en `AndroidManifest.xml` (solo `INTERNET`), y ausencia de tráfico en texto claro en `network_security_config.xml`.
  - **Pruebas:** `./gradlew testDebugUnitTest` (109 tests totales, 8 nuevos de DevSecOps, 0 fallos); `./gradlew lintDebug` (0 errores, reportes HTML y SARIF generados); `gitleaks` auditado en entorno (no disponible en PATH local, suplido de forma reproducible por la suite de pruebas).
  - **Evidencia registrada:** `DevSecOpsVerificationTest.kt` con 8 pruebas (incluyendo pruebas negativas para detección de claves AWS, claves privadas PEM, permisos invasivos y cleartext simulado).
- [x] **N090-T03 — Registrar hallazgos, false positives y resultados en memoria.**
  - **Requisito:** `M090-R03` · **Plan:** `N090-P03`.
  - **Aceptación:** Registro de la matriz de severidades (Crítica, Alta, Media, Baja), SLAs de remediación y gobernanza de excepciones en `memoria.md` (decisión M-D16 y Sección 42 de evidencia).
  - **Pruebas:** Verificación de compilación limpia y pruebas de regresión en verde (`./gradlew testDebugUnitTest`, `./gradlew lintDebug`, `./gradlew assembleDebug`).
  - **Evidencia registrada:** Sección 42 y decisión M-D16 incorporadas en `memoria.md`.

## Cierre y evidencia
- Pruebas ejecutadas (**resultado real**):
  - `.\gradlew.bat testDebugUnitTest` → **BUILD SUCCESSFUL** (109 tests ejecutados, 8 nuevos de `DevSecOpsVerificationTest`, 0 fallos).
  - `.\gradlew.bat lintDebug` → **BUILD SUCCESSFUL** (0 errores, reportes SARIF y HTML generados).
  - `.\gradlew.bat assembleDebug` → **BUILD SUCCESSFUL** (APK de depuración generado).
  - `gitleaks` → `NO DISPONIBLE EN PATH LOCAL` (confirmado con `Get-Command gitleaks`, código 1; suplido de forma nativa por `DevSecOpsVerificationTest.kt` sin dependencias externas ni Docker).
- Tareas completadas `[x]` con evidencia comprobada.
- Registro consolidado en `memoria.md` y `specs/README.md`.
- `git push`, merge y despliegues permanecen sin ejecutar conforme a las reglas del repositorio.

## Remediación logging HTTP V6.0.2 — Lote 4 (2026-11-28)
- [x] **N090-T04 — Habilitar `buildConfig` y logging condicionado.**
  - **Requisito:** `M090-R02` · **Plan:** `N090-P01`.
  - **Aceptación:** `app/build.gradle.kts` declara `buildConfig = true`; `NetworkModule.kt` evalúa `BuildConfig.DEBUG` y solo adjunta `HttpLoggingInterceptor` con `Level.BASIC` en debug. Release no adjunta interceptor; no aparecen `Level.BODY` ni `Level.HEADERS`.
  - **Pruebas:** `V604HttpLoggingTest.buildConfigIsEnabled` y `loggingIsBasicOnlyInDebugAndNeverHeadersOrBody`.
  - **Evidencia:** `.\gradlew.bat testDebugUnitTest` → `BUILD SUCCESSFUL`; 362 tests, 0 fallos, 0 errores.
- [x] **N090-T05 — Aplicar logging a clientes principal y de renovación E003.**
  - **Requisito:** `M090-R02` · **Plan:** `N090-P02`.
  - **Aceptación:** `newSecureClientBuilder()` se usa para `authOkHttpClient` (cliente separado de autenticación/refresh) y para `createAuthenticatedOkHttpClient` (cliente protegido). No se cambian timeouts ni se introducen `sslSocketFactory`, `hostnameVerifier` o `CertificatePinner`. Se eliminó el import muerto `java.util.concurrent.TimeUnit`.
  - **Pruebas:** verificación estructural del builder compartido y prueba de interceptor `BASIC` en ambos clientes.
  - **Evidencia:** `.\gradlew.bat assembleDebug` → `BUILD SUCCESSFUL`; APK debug generado.
- [x] **N090-T06 — Registrar resultados y riesgos del logging.**
  - **Requisito:** `M090-R03` · **Plan:** `N090-P03`.
  - **Aceptación:** evidencia real registrada en `task.md` y `memoria.md` §59; se conservan gates y matriz previos sin modificar `app/lint.xml` ni `DevSecOpsVerificationTest.kt`.
  - **Pruebas:** `.\gradlew.bat lintDebug` → `BUILD SUCCESSFUL`; SARIF sin `"level": "error"`.
  - **Evidencia:** `git diff --check` sin errores; solo avisos CRLF. Sin commit, push ni Lote 5.

## Cierre del Lote 4
- Comandos ejecutados: `.\gradlew.bat testDebugUnitTest`, `.\gradlew.bat assembleDebug`, `.\gradlew.bat lintDebug`, `git diff --check`.
- Primera ejecución de tests: **FALLIDA** por `fun interceptors(): List<Interceptor>` deprecated en `V604HttpLoggingTest.kt:65` y `:74`; se cambió a la propiedad `interceptors` y la segunda ejecución fue exitosa.
- `testDebugUnitTest`: BUILD SUCCESSFUL, 362 tests, 0 fallos, 0 errores.
- `assembleDebug`: BUILD SUCCESSFUL en 20s.
- `lintDebug`: BUILD SUCCESSFUL en 3m 48s; reportes HTML y SARIF generados, 0 entradas `"level": "error"`.
- No se ejecutó Gitleaks ni prueba en dispositivo; no se probó el build `release` con `BuildConfig.DEBUG=false`, pero el código solo adjunta el interceptor bajo condición debug.
- No se avanzó al Lote 5 (`specs/160-Logout`); no se realizó commit, push, merge ni despliegue.
