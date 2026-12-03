# Memoria inicial — Nexum-Mobile

**Fecha:** 2026-10-29 | **Estado:** documentación SDD vigente; implementación funcional todavía por especificar.

## 1. Estado verificado
- Proyecto Android Studio creado localmente en `Nexum-Mobile` con paquete `mx.nexum.app`, Kotlin, Jetpack Compose y Gradle Kotlin DSL.
- API mínima seleccionada provisionalmente: 26. Se ejecutó `./gradlew assembleDebug` con **BUILD SUCCESSFUL**, sin prueba de funcionalidades ni publicación Google Play.
- La documentación SDD operativa se limita a **arquitectura base**. No consta ejecución de tareas de esas unidades ni pantallas financieras.

## 2. Decisiones acordadas
| ID | Decisión | Referencia |
| --- | --- | --- |
| M-D01 | Android + Kotlin + Jetpack Compose | Descripción móvil y proyecto creado. |
| M-D02 | Material 3 | Descripción móvil vigente. |
| M-D03 | Arquitectura MVI, flujo unidireccional, estado inmutable | Arquitectura y descripción móvil. |
| M-D04 | Backend independiente Go; REST/HTTPS/JSON y autorización en servidor | Arquitectura consolidada. |
| M-D05 | Inyección de dependencias y pruebas automatizadas | Arquitectura conceptual, herramientas aún por definir. |
| M-D06 | Fuente constitucional `.specify/memory/constitution.md` | Metodología docente elegida. |
| M-D07 | Contratos de autenticación NEXUM-E001 (registro) y NEXUM-E002 (login) del catálogo V6.0.2; ejemplo 4.1 como fixture | Specs `130-Registro-Usuario` y `140-Login` (2026-11-02). |
| M-D08 | Registro exige `income` y al menos un gasto recurrente; `frequency` limitada a `monthly` y `type` a `fixed` hasta catálogo confirmado con Backend | Spec `130-Registro-Usuario` (2026-11-02). |
| M-D09 | `androidx.lifecycle:lifecycle-viewmodel-compose` (producción) y `kotlinx-coroutines-test` (solo pruebas) aprobados para autenticación; sin Retrofit, Hilt ni kotlinx-serialization | Fase A de autenticación (2026-11-02). |
| M-D10 | Matriz de versiones Android ratificada: Java 21 (JBR), Gradle 9.5.0, AGP 9.3.3, Kotlin 2.2.10, Compose BOM 2026.02.01, minSdk 26, targetSdk 36, compileSdk 36 | Spec `010-base-android` (2026-11-15). |
| M-D11 | Inyección de dependencias mediante `AppContainer` manual y navegación desacoplada mediante `AppNavigator` / `NexumAppShell` | Spec `030-di-navegacion-ui` (2026-11-15). |
| M-D12 | Adaptador HTTP seguro (`safeApiCall`), serialización Gson, contrato canónico de errores (`ApiResult`/`HttpErrorType`) y forzado de TLS/HTTPS vía `network_security_config.xml` | Spec `040-cliente-http-contratos` (2026-11-15). |
| M-D13 | Caché técnica en memoria con aislamiento por usuario (`userId`), TTL/expiración (`CONFIRMED`, `PENDING`, `STALE`), invalidación explícita y cola de operaciones offline con clave de idempotencia (`IdempotentOperation`) sin dependencias fuera de catálogo | Spec `060-cache-offline` (2026-11-17). |
| M-D14 | Permisos mínimos en manifiesto (solo `INTERNET`, sin `RECORD_AUDIO` ni push prematuro), componentes accesibles Material 3 (48dp mínimo, TalkBack), degradación elegante `PermissionFallbackHandler` y protección TLS de dominio de privacidad `https://nexumpr.github.io/nexum-privacidad/` | Spec `070-permisos-privacidad-accesibilidad` (2026-11-17). |
| M-D15 | Suite de pruebas de flujo MVI, fixtures sintéticas (`TestFixtures`, `FakeTokenStorage`, `FakeCredentialStorage`), no repetición de efectos efímeros (`replay = 0`), y separación de tests unitarios JVM frente a instrumentados Compose (`NexumAppShellComposeTest`) | Spec `080-pruebas-mvi-compose` (2026-11-17). |
| M-D16 | Arquitectura DevSecOps: gobernanza de Android Lint (`app/lint.xml`), gates progresivos (Local/CI/Release), suite automatizada de seguridad estática (`DevSecOpsVerificationTest`), matriz de severidad (P0..P3) y SLAs de remediación sin dependencias externas | Spec `090-devsecops-android` (2026-11-17). |
| M-D17 | Pipeline CI reproducible (`.github/workflows/android-ci.yml`) con permisos mínimos (`contents: read`), sin secretos de firma (`keystore`) ni publicación a tiendas, esquema de versionado determinista (`versionCode` incremental en CI y base local) y recolección de artefactos internos (SARIF, HTML, APK debug) | Spec `100-ci-versiones-android` (2026-11-17). |
| M-D18 | Renovación y rotación de tokens (NEXUM-E003): Single-Flight real vía `CompletableDeferred` + `Mutex`, sustitución atómica de tokens en `TokenStorage`, revocación de familia ante replay (`409`) con invalidación fail-secure a Login (`401`), errores de transporte/`503` temporales no destructivos de sesión, cliente OkHttp dedicado para auth pública y `TokenAuthenticator` con límite de 1 reintento para peticiones protegidas | Spec `150-Refresh-Token` (2026-11-19). |

## 3. Requerimientos docentes para la solución final
- Fidelidad a la maqueta sin quitar funciones; Google Play como forma inicial de evaluación; pruebas, DevSecOps y CI/CD.
- Caché cliente, logout, sesión persistente mientras la identidad siga autorizada, permisos, aviso de privacidad en app/landing, eliminar cuenta y notificaciones push.
- Al menos una función ML y una IA generativa; tratamiento del contenido subido cuando aplique. La rúbrica también menciona analítica en landing page; deberá revisarse junto con aviso de privacidad y consentimiento antes de usar identificadores o seguimiento.
- SQLite/sincronización **condicional** si el proyecto requiere operación local; seguridad y trazabilidad obligatorias.
- Fecha de evaluación: 2026-12-02. **Estas exigencias no habilitan desarrollar funcionalidades hoy**.

## 4. Decisiones pendientes
| ID | Decisión | Responsable sugerido |
| --- | --- | --- |
| M-P01 | (Resuelta en M-D10) SDK target y compatibilidad versiones Kotlin/AGP/Compose; API min 26 ratificada | Equipo Mobile (cerrada en 010-base-android). |
| M-P02 | (Resuelta en M-D11 y M-D12) DI, navegación, cliente HTTP y JSON ratificados | Equipo Mobile (cerrada en 040-cliente-http-contratos). |
| M-P03 | (Parcialmente resuelta en M-D13 para arquitectura de caché técnica y sincronización; persistencia en disco SQLite/Room condicional a decisión futura) Caché cliente y cola offline con idempotencia | Equipo Mobile (cerrada base técnica en 060-cache-offline). |
| M-P04 | JWT, renovación, expiración/revocación, logout y errores | Equipo Mobile + Backend. |
| M-P05 | (Parcialmente resuelta en M-D14 para permisos mínimos, accesibilidad y transporte de privacidad; voz/micrófono/push condicional a especificación autorizada futura) Push, ML/IA generativa, voz, permisos y privacidad de terceros | Equipo Mobile (cerrada base técnica en 070-permisos-privacidad-accesibilidad). |
| M-P06 | Firmado de app, matriz de versiones, Play Console y CI | Responsable de release. |
| M-P07 | Reglas de moderación, aviso/landing y eliminación de cuenta | Equipo + privacidad. |
| M-P08 | Alcance de documentos SDD en GitHub | Equipo; por ahora local. |

## 5. Fuente y límites
- «Requerimientos para el desarrollo del proyecto Móvil v2», pp. 1–4.
- Arquitectura corregida Nexum (0.2), descripción natural móvil, ejemplos docentes **solo metodológicos**.
- No copiar MVVM del ejemplo `MovilSDD` ni utilizar las tecnologías de su proyecto como decisiones Nexum.
- No asumir que Cloud Run/GKE, Redis, Firebase, APIs móviles, CI o publicar en Google Play están implementados.

## 6. Próximo paso
Consultar `specs/README.md`, escoger una unidad de arquitectura base y autorizarla individualmente; verificar pruebas y registrar evidencia. El equipo móvil conserva el control de su propia implementación y contratos compartidos.

## 7. Evidencia — Fase A de autenticación (documental)
- **Fecha:** 2026-11-02 · **Alcance:** solo documentación; **sin cambios en código `.kt` ni Gradle**.
- **Archivos modificados (7):** `specs/130-Registro-Usuario/{spec,plan,task}.md` (v2.0.0, requisitos `M130-R01…R05`, planes `N130-P01…P06`, tareas `N130-T01…T06`), `specs/140-Login/{spec,plan,task}.md` (v2.0.0, `M140-R01…R05`, `N140-P01…P06`, `N140-T01…T06`), `memoria.md` (M-D07, M-D08, M-D09 y esta sección).
- **Contenido:** contratos NEXUM-E001/E002 con fixture del ejemplo 4.1, modelos DTO, interfaz `AuthRepository`/`AuthResult`/`AuthEffect` compartida, `TokenStorage`, estados MVI (`RegisterUiState`, `LoginUiState`) e intenciones.
- **Verificación:** revisión de trazabilidad requisito → plan → tarea y de enlaces de `specs/README.md` (sin cambios de ruta).
- **Pruebas Gradle:** `NO EJECUTADAS` — fase documental sin ejecución de código.
- **Pendiente:** mandato humano para la Fase B (implementación de `130` y `140`); catálogos `frequency`/`type`, campos de `user` y forma de verificación en el `201` por confirmar con Backend.

## 8. Evidencia — Fase B de autenticación (implementación 130 y 140)
- **Fecha:** 2026-11-04 · **Mandato:** implementación explícita de `130-Registro-Usuario` y `140-Login`; sin push ni otras unidades.
- **Entorno:** Windows · JAVA_HOME = Android Studio JBR (OpenJDK 21.0.10) · Gradle 9.5.0 (wrapper) · AGP 9.3.3 · Kotlin 2.2.10 · Compose BOM 2026.02.01.
- **Comandos y resultados reales:**
  - `gradlew assembleDebug` → **BUILD SUCCESSFUL**.
  - `gradlew testDebugUnitTest` → **BUILD SUCCESSFUL** · 50 tests · 0 fallos (`AuthValidatorTest` 19, `AuthViewModelTest` 10, `LoginViewModelTest` 9, `MockAuthApiTest` 11, `ExampleUnitTest` 1).
  - `gradlew lintDebug` → **BUILD SUCCESSFUL** · 0 errores · 21 avisos (versiones y recursos preexistentes; ninguno atribuible al código nuevo).
- **Archivos creados (13 fuentes + 4 pruebas):** `app/src/main/java/mx/nexum/app/auth/` → `data/dto/AuthDtos.kt`, `data/AuthApi.kt`, `data/MockAuthApi.kt`, `data/TokenStorage.kt`, `data/AuthRepository.kt`, `domain/AuthValidator.kt`, `ui/AuthUiState.kt`, `ui/AuthIntent.kt`, `ui/AuthViewModel.kt`, `ui/LoginViewModel.kt`, `ui/LoginScreen.kt`, `ui/RegisterScreen.kt`, `ui/AuthFlow.kt`; `app/src/test/java/mx/nexum/app/auth/` → `AuthValidatorTest.kt`, `AuthViewModelTest.kt`, `LoginViewModelTest.kt`, `MockAuthApiTest.kt`.
- **Archivos modificados:** `gradle/libs.versions.toml` (+`lifecycle` 2.9.1, +`coroutines` 1.10.1), `app/build.gradle.kts` (+`lifecycle-viewmodel-compose`, +`kotlinx-coroutines-test`), `MainActivity.kt` (monta `AuthFlow`), `specs/130-Registro-Usuario/task.md` y `specs/140-Login/task.md` (12 tareas `[x]` con evidencia), `specs/README.md` (progreso).
- **Incidencias corregidas:** `RegisterScreen.kt` lambda composable en el elvis de `supportingText`; import `AuthIntent` inexistente en `AuthViewModelTest` → `RegisterIntent`; carrera efectos/colector en pruebas → `UnconfinedTestDispatcher`.
- **NO EJECUTADO:** pruebas de instrumentación/emulador (sin dispositivo); verificación visual manual; `git push` (requiere autorización aparte).
- **Riesgos abiertos:** fuente mock sin Backend real (sustitución en `040`/`120`); token en memoria hasta `050`; M-P02 (DI/red/JSON) sigue pendiente — se usó composición manual; catálogos `frequency`/`type`, campos de `user` y verificación del `201` por confirmar.

## 9. Evidencia — Fase A de `151-github-actions` (documental)
- **Fecha:** 2026-11-05 · **Mandato:** aprobación humana para crear la especificación y actualizar la memoria; **sin Fase B, sin push**.
- **Alcance:** solo documentación; **cero cambios en código `.kt`, Gradle o workflows reales**.
- **Archivos creados (1):** `specs/151-github-actions.md` (archivo único por decisión humana — desvío controlado de la convención de carpetas; frontmatter `format: single_file`, requisitos `M151-R01…R05`, planes `N151-P01…P05`, tareas `N151-T01…T05`).
- **Archivos modificados (1):** `memoria.md` (esta sección).
- **Contenido:** YAML exacto de `.github/workflows/google-play-release.yml` (trigger `push: main` + `workflow_dispatch`, `permissions: contents: read`, `concurrency`, setup-java Temurin 17 con cache Gradle, validación previa de los 5 secretos, decodificación de `KEYSTORE_BASE64`, `./gradlew bundleRelease` y `r0adkll/upload-google-play@v1` con `tracks: internal`); snippet Gradle de `signingConfigs` condicional por `KEYSTORE_FILE`; checklist manual de GitHub Secrets (`KEYSTORE_BASE64`, `KEY_ALIAS`, `KEY_PASSWORD`, `STORE_PASSWORD`, `SERVICE_ACCOUNT_JSON`) con comando PowerShell de base64 y pasos de Play Console; plan de Fase B pendiente.
- **Verificación:** inputs de la action contrastados con `action.yml`/README de `r0adkll/upload-google-play` (`tracks` en vez del deprecado `track`, `serviceAccountJsonPlainText`); trazabilidad requisito → plan → tarea revisada; sin secretos reales en el documento (MO-PR10).
- **Pruebas Gradle:** `NO EJECUTADAS` — fase documental sin ejecución de código.
- **Push/despliegue:** `NO EJECUTADO` — requiere autorización separada (MO-PR16).
- **Pendiente:** mandato humano para la Fase B (crear el `.yml`, parchear `app/build.gradle.kts`, `.gitignore`, `bundleRelease` y configurar secretos manualmente); decisión de track tras `internal`; estrategia de `versionCode` (hoy fijo en 1) dentro de M-P06.

## 10. Evidencia — Fase A de `150-Refresh-Token` (documental)
- **Fecha:** 2026-11-10 · **Mandato:** solicitud humana para crear la especificación 150 con `spec.md`, `plan.md` y `task.md` a partir del endpoint NEXUM-E003 (`POST /api/v1/auth/refresh` [S], catálogo V6.0.2); **Fase A documental, sin cambios de código .kt ni push**.
- **Alcance:** solo documentación; **cero cambios en código `.kt`, dependencias Gradle o mocks de ejecución**.
- **Archivos creados (3):** `specs/150-Refresh-Token/spec.md` (v1.0.0, requisitos `M150-R01…R05`), `specs/150-Refresh-Token/plan.md` (v1.0.0, planes `N150-P01…P06`), `specs/150-Refresh-Token/task.md` (v1.0.0, tareas `N150-T01…T06` todas `- [ ]`).
- **Archivos modificados (2):** `specs/README.md` (enlace al mapa y actualización de progreso), `memoria.md` (esta sección).
- **Contenido:** Contrato NEXUM-E003 con payload rotativo `RefreshRequest(refreshToken)`, respuesta `200` con `RefreshResponse(accessToken, refreshToken, expiresIn)`, rotación obligatoria de refresh token, detección de reutilización ilegítima / token revocado con purga obligatoria de `TokenStorage` y navegación a Login (`AuthEffect.NavigateToLogin`), aislamiento de fallos de red (preservación de sesión local ante errores 5xx o desconexión), y patrón de concurrencia single-flight con `Mutex` en `AuthRepository`.
- **Verificación:** Trazabilidad formal requisito → plan → tarea; consistencia con la constitución canónica (`.specify/memory/constitution.md` MO-PR04, MO-PR06, MO-PR10, MO-PR15); sin secretos ni tokens reales.
- **Pruebas Gradle:** `NO EJECUTADAS` — fase puramente documental sin ejecución de código.
- **Pendiente:** mandato humano para la Fase B (implementación de DTOs, métodos en `AuthApi`/`AuthRepository`, rotación en `MockAuthApi`, control con `Mutex`, observador en UI y pruebas unitarias con `kotlinx-coroutines-test`).

## 11. Evidencia — Fase A de `160-Logout` (documental)
- **Fecha:** 2026-11-10 · **Mandato:** solicitud humana para crear la especificación de cierre de sesión a partir del endpoint NEXUM-E004 (`POST /api/v1/auth/logout` [M], catálogo V6.0.2); **Fase A documental, sin cambios de código .kt ni push**.
- **Alcance:** solo documentación; **cero cambios en código `.kt`, Gradle o mocks de ejecución**.
- **Archivos creados (3):** `specs/160-Logout/spec.md` (v1.0.0, requisitos `M160-R01…R05`), `specs/160-Logout/plan.md` (v1.0.0, planes `N160-P01…P06`), `specs/160-Logout/task.md` (v1.0.0, tareas `N160-T01…T06` todas `- [ ]`).
- **Archivos modificados (2):** `specs/README.md` (enlace al mapa y actualización de progreso), `memoria.md` (esta sección).
- **Contenido:** Contrato NEXUM-E004 (`POST /api/v1/auth/logout`, `204 No Content`), payload `LogoutRequest(refreshToken)` y cabecera `Authorization: Bearer <accessToken>`, regla fail-secure de purga incondicional de credenciales locales en `TokenStorage` (incluso ante caída de red o 401), diálogo composable de confirmación de salida ("Perfil > Salir"), navegación con reseteo de historial (`AuthEffect.NavigateToLogin`), y simulación en `MockAuthApi`.
- **Verificación:** Trazabilidad formal requisito → plan → tarea; consistencia con la constitución canónica (`.specify/memory/constitution.md` MO-PR04, MO-PR06, MO-PR10, MO-PR15); sin secretos ni tokens reales.
- **Pruebas Gradle:** `NO EJECUTADAS` — fase puramente documental sin ejecución de código.
- **Pendiente:** mandato humano para la Fase B (implementación de DTOs, método en `AuthApi`/`AuthRepository`, simulación en `MockAuthApi`, diálogo Compose y pruebas unitarias con `kotlinx-coroutines-test`).

## 12. Evidencia — Fase A de `170-Recuperar-Contrasena` (documental)
- **Fecha:** 2026-11-10 · **Mandato:** solicitud humana para crear la especificación de solicitud de recuperación de contraseña a partir del endpoint NEXUM-E005 (`POST /api/v1/auth/password/forgot` [E], catálogo V6.0.2); **Fase A documental, sin cambios de código .kt ni push**.
- **Alcance:** solo documentación; **cero cambios en código `.kt`, Gradle o mocks de ejecución**.
- **Archivos creados (3):** `specs/170-Recuperar-Contrasena/spec.md` (v1.0.0, requisitos `M170-R01…R05`), `specs/170-Recuperar-Contrasena/plan.md` (v1.0.0, planes `N170-P01…P06`), `specs/170-Recuperar-Contrasena/task.md` (v1.0.0, tareas `N170-T01…T06` todas `- [ ]`).
- **Archivos modificados (2):** `specs/README.md` (enlace al mapa y actualización de progreso), `memoria.md` (esta sección).
- **Contenido:** Contrato NEXUM-E005 (`POST /api/v1/auth/password/forgot`, `202 Accepted`), payload `ForgotPasswordRequest(email)` con respuesta neutra idéntica `ForgotPasswordResponse(message)` para prevenir la enumeración de usuarios (MO-PR06), validación local previa de email, control antispam / cooldown en UI, manejo de `429 Too Many Requests`, y simulación en `MockAuthApi`.
- **Verificación:** Trazabilidad formal requisito → plan → tarea; consistencia con la constitución canónica (`.specify/memory/constitution.md` MO-PR04, MO-PR06, MO-PR10); sin secretos ni tokens reales.
- **Pruebas Gradle:** `NO EJECUTADAS` — fase puramente documental sin ejecución de código.
- **Pendiente:** mandato humano para la Fase B (implementación de DTOs, métodos en `AuthApi`/`AuthRepository`, simulación en `MockAuthApi`, `ForgotPasswordScreen` en Compose y pruebas unitarias con `kotlinx-coroutines-test`).

## 13. Evidencia — Fase A de `180-Restablecer-Contrasena` (documental)
- **Fecha:** 2026-11-10 · **Mandato:** solicitud humana para crear la especificación de restablecimiento de contraseña a partir del endpoint NEXUM-E006 (`POST /api/v1/auth/password/reset` [E], catálogo V6.0.2); **Fase A documental, sin cambios de código .kt ni push**.
- **Alcance:** solo documentación; **cero cambios en código `.kt`, Gradle o mocks de ejecución**.
- **Archivos creados (3):** `specs/180-Restablecer-Contrasena/spec.md` (v1.0.0, requisitos `M180-R01…R05`), `specs/180-Restablecer-Contrasena/plan.md` (v1.0.0, planes `N180-P01…P06`), `specs/180-Restablecer-Contrasena/task.md` (v1.0.0, tareas `N180-T01…T06` todas `- [ ]`).
- **Archivos modificados (2):** `specs/README.md` (enlace al mapa y actualización de progreso), `memoria.md` (esta sección).
- **Contenido:** Contrato NEXUM-E006 (`POST /api/v1/auth/password/reset`, `204 No Content`), payload `ResetPasswordRequest(resetToken, newPassword)`, validación local de contraseña (mínimo 8 caracteres alfanuméricos) y coincidencia estricta con confirmación, regla de seguridad que prohíbe el auto-login tras reseteo forzando inicio de sesión explícito (`AuthEffect.NavigateToLogin`), tratamiento de tokens expirados/consumidos de un solo uso con opción de re-solicitud, y simulación en `MockAuthApi`.
- **Verificación:** Trazabilidad formal requisito → plan → tarea; consistencia con la constitución canónica (`.specify/memory/constitution.md` MO-PR04, MO-PR06, MO-PR10, MO-PR15); sin secretos ni tokens reales.
- **Pruebas Gradle:** `NO EJECUTADAS` — fase puramente documental sin ejecución de código.
- **Pendiente:** mandato humano para la Fase B (implementación de DTOs, métodos en `AuthApi`/`AuthRepository`, simulación en `MockAuthApi`, `ResetPasswordScreen` en Compose y pruebas unitarias con `kotlinx-coroutines-test`).

## 14. Evidencia — Fase A de `190-Cambiar-Contrasena` (documental)
- **Fecha:** 2026-11-10 · **Mandato:** solicitud humana para crear la especificación de cambio autenticado de contraseña a partir del endpoint NEXUM-E007 (`POST /api/v1/auth/password/change` [S], catálogo V6.0.2); **Fase A documental, sin cambios de código .kt ni push**.
- **Alcance:** solo documentación; **cero cambios en código `.kt`, Gradle o mocks de ejecución**.
- **Archivos creados (3):** `specs/190-Cambiar-Contrasena/spec.md` (v1.0.0, requisitos `M190-R01…R05`), `specs/190-Cambiar-Contrasena/plan.md` (v1.0.0, planes `N190-P01…P06`), `specs/190-Cambiar-Contrasena/task.md` (v1.0.0, tareas `N190-T01…T06` todas `- [ ]`).
- **Archivos modificados (2):** `specs/README.md` (enlace al mapa y actualización de progreso), `memoria.md` (esta sección).
- **Contenido:** Contrato NEXUM-E007 (`POST /api/v1/auth/password/change`, `204 No Content`), payload `ChangePasswordRequest(currentPassword, newPassword)` con cabecera `Authorization: Bearer <accessToken>`, reautenticación obligatoria con contraseña actual, validación de contraseña nueva (≥8 caracteres alfanuméricos, distinta a la actual, coincidente con confirmación), purga inmediata de contraseñas de la memoria de la UI tras el éxito (MO-PR06, MO-PR10), revocación selectiva de sesiones remotas, y simulación en `MockAuthApi`.
- **Verificación:** Trazabilidad formal requisito → plan → tarea; consistencia con la constitución canónica (`.specify/memory/constitution.md` MO-PR04, MO-PR06, MO-PR10, MO-PR15); sin secretos ni tokens reales.
- **Pruebas Gradle:** `NO EJECUTADAS` — fase puramente documental sin ejecución de código.
- **Pendiente:** mandato humano para la Fase B (implementación de DTOs, métodos en `AuthApi`/`AuthRepository`, simulación en `MockAuthApi`, `ChangePasswordScreen` en Compose y pruebas unitarias con `kotlinx-coroutines-test`).

## 15. Evidencia — Fase A de `200-Sesiones-Activas` (documental)
- **Fecha:** 2026-11-10 · **Mandato:** solicitud humana para crear la especificación de consulta de sesiones activas a partir del endpoint NEXUM-E008 (`GET /api/v1/auth/sessions` [S], catálogo V6.0.2); **Fase A documental, sin cambios de código .kt ni push**.
- **Alcance:** solo documentación; **cero cambios en código `.kt`, Gradle o mocks de ejecución**.
- **Archivos creados (3):** `specs/200-Sesiones-Activas/spec.md` (v1.0.0, requisitos `M200-R01…R05`), `specs/200-Sesiones-Activas/plan.md` (v1.0.0, planes `N200-P01…P06`), `specs/200-Sesiones-Activas/task.md` (v1.0.0, tareas `N200-T01…T06` todas `- [ ]`).
- **Archivos modificados (2):** `specs/README.md` (enlace al mapa y actualización de progreso), `memoria.md` (esta sección).
- **Contenido:** Contrato NEXUM-E008 (`GET /api/v1/auth/sessions`, `200 OK`), payload `List<SessionItemResponse>` con `id`, `device`, `lastSeenAt`, `current`, regla estricta de cero fuga de secretos (prohibición de refresh tokens o hashes en la respuesta, MO-PR06, MO-PR10), estados MVI explícitos (`Loading`, `Content`, `Empty`, `Error`, `Offline`, MO-PR08), soporte de pull-to-refresh y badge de "Este dispositivo" para la sesión actual, y simulación en `MockAuthApi`.
- **Verificación:** Trazabilidad formal requisito → plan → tarea; consistencia con la constitución canónica (`.specify/memory/constitution.md` MO-PR04, MO-PR06, MO-PR08, MO-PR10, MO-PR15); sin secretos ni tokens reales.
- **Pruebas Gradle:** `NO EJECUTADAS` — fase puramente documental sin ejecución de código.
- **Pendiente:** mandato humano para la Fase B (implementación de DTOs, métodos en `AuthApi`/`AuthRepository`, simulación en `MockAuthApi`, `ActiveSessionsScreen` en Compose y pruebas unitarias con `kotlinx-coroutines-test`).

## 16. Evidencia — Fase A de `210-Revocar-Sesion` (documental)
- **Fecha:** 2026-11-10 · **Mandato:** solicitud humana para crear la especificación de revocación de sesión remota a partir del endpoint NEXUM-E009 (`DELETE /api/v1/auth/sessions/{sessionId}` [S], catálogo V6.0.2); **Fase A documental, sin cambios de código .kt ni push**.
- **Alcance:** solo documentación; **cero cambios en código `.kt`, Gradle o mocks de ejecución**.
- **Archivos creados (3):** `specs/210-Revocar-Sesion/spec.md` (v1.0.0, requisitos `M210-R01…R05`), `specs/210-Revocar-Sesion/plan.md` (v1.0.0, planes `N210-P01…P06`), `specs/210-Revocar-Sesion/task.md` (v1.0.0, tareas `N210-T01…T06` todas `- [ ]`).
- **Archivos modificados (2):** `specs/README.md` (enlace al mapa y actualización de progreso), `memoria.md` (esta sección).
- **Contenido:** Contrato NEXUM-E009 (`DELETE /api/v1/auth/sessions/{sessionId}`, `204 No Content`), cabecera `Authorization: Bearer <accessToken>` y parámetro de ruta `sessionId`, autorización estricta por titular (anti-IDOR), diálogo de confirmación accesible antes de revocar, actualización reactiva/optimista del listado de sesiones en `ActiveSessionsScreen`, branching seguro para purgar sesión local si se revoca el dispositivo actual (`TokenStorage.clear()`, MO-PR15), y simulación en `MockAuthApi`.
- **Verificación:** Trazabilidad formal requisito → plan → tarea; consistencia con la constitución canónica (`.specify/memory/constitution.md` MO-PR04, MO-PR06, MO-PR10, MO-PR15); sin secretos ni tokens reales.
- **Pruebas Gradle:** `NO EJECUTADAS` — fase puramente documental sin ejecución de código.
- **Pendiente:** mandato humano para la Fase B (implementación de métodos en `AuthApi`/`AuthRepository`, simulación en `MockAuthApi`, diálogo Compose y pruebas unitarias con `kotlinx-coroutines-test`).

## 17. Evidencia — Fase A de `220-Solicitud-Verificacion-Email` (documental)
- **Fecha:** 2026-11-11 · **Mandato:** solicitud humana para crear la especificación de solicitud de verificación de correo a partir del endpoint NEXUM-E010 (`POST /api/v1/auth/email-verification/request` [S], catálogo V6.0.2); **Fase A documental, sin cambios de código .kt ni push**.
- **Alcance:** solo documentación; **cero cambios en código `.kt`, Gradle o mocks de ejecución**.
- **Archivos creados (3):** `specs/220-Solicitud-Verificacion-Email/spec.md` (v1.0.0, requisitos `M220-R01…R05`), `specs/220-Solicitud-Verificacion-Email/plan.md` (v1.0.0, planes `N220-P01…P06`), `specs/220-Solicitud-Verificacion-Email/task.md` (v1.0.0, tareas `N220-T01…T06` todas `- [ ]`).
- **Archivos modificados (2):** `specs/README.md` (enlace al mapa y actualización de progreso), `memoria.md` (esta sección).
- **Contenido:** Contrato NEXUM-E010 (`POST /api/v1/auth/email-verification/request`, `202 Accepted`), soporte dual (con `Authorization: Bearer <accessToken>` o con payload `EmailVerificationRequest(email)`), regla de no enumeración de cuentas (respuesta neutra idéntica `EmailVerificationResponse(message)`, MO-PR06), temporizador de reintento en UI (*cooldown* de 60 s), manejo de `429 Too Many Requests`, y simulación en `MockAuthApi`.
- **Verificación:** Trazabilidad formal requisito → plan → tarea; consistencia con la constitución canónica (`.specify/memory/constitution.md` MO-PR04, MO-PR06, MO-PR10); sin secretos ni tokens reales.
- **Pruebas Gradle:** `NO EJECUTADAS` — fase puramente documental sin ejecución de código.
- **Pendiente:** mandato humano para la Fase B (implementación de DTOs, métodos en `AuthApi`/`AuthRepository`, simulación en `MockAuthApi`, `EmailVerificationRequestScreen` en Compose y pruebas unitarias con `kotlinx-coroutines-test`).

## 18. Evidencia — Fase A de `230-Confirmar-Verificacion-Email` (documental)
- **Fecha:** 2026-11-11 · **Mandato:** solicitud humana para crear la especificación de confirmación de verificación de correo a partir del endpoint NEXUM-E011 (`POST /api/v1/auth/email-verification/confirm` [S], catálogo V6.0.2); **Fase A documental, sin cambios de código .kt ni push**.
- **Alcance:** solo documentación; **cero cambios en código `.kt`, Gradle o mocks de ejecución**.
- **Archivos creados (3):** `specs/230-Confirmar-Verificacion-Email/spec.md` (v1.0.0, requisitos `M230-R01…R05`), `specs/230-Confirmar-Verificacion-Email/plan.md` (v1.0.0, planes `N230-P01…P06`), `specs/230-Confirmar-Verificacion-Email/task.md` (v1.0.0, tareas `N230-T01…T06` todas `- [ ]`).
- **Archivos modificados (2):** `specs/README.md` (enlace al mapa y actualización de progreso), `memoria.md` (esta sección).
- **Contenido:** Contrato NEXUM-E011 (`POST /api/v1/auth/email-verification/confirm`, `204 No Content`), payload `ConfirmEmailVerificationRequest(verificationToken)`, consumo e invalidación de token de un solo uso en servidor (anti-replay), soporte de deep link (`https://app.nexum.mx/verify-email?token=...`) o entrada manual, branching de navegación contextual (`AuthEffect.NavigateToApp` si hay sesión activa, o `AuthEffect.NavigateToLogin` si no hay sesión), tratamiento de token expirado con enlace hacia reenvío (`220-Solicitud-Verificacion-Email`), y simulación en `MockAuthApi`.
- **Verificación:** Trazabilidad formal requisito → plan → tarea; consistencia con la constitución canónica (`.specify/memory/constitution.md` MO-PR04, MO-PR06, MO-PR10, MO-PR15); sin secretos ni tokens reales.
- **Pruebas Gradle:** `NO EJECUTADAS` — fase puramente documental sin ejecución de código.
- **Pendiente:** mandato humano para la Fase B (implementación de DTOs, métodos en `AuthApi`/`AuthRepository`, simulación en `MockAuthApi`, `ConfirmEmailVerificationScreen` en Compose y pruebas unitarias con `kotlinx-coroutines-test`).

## 19. Evidencia — Fase A de `240-Perfil-Usuario` (documental)
- **Fecha:** 2026-11-11 · **Mandato:** solicitud humana para crear la especificación de consulta de perfil de usuario a partir del endpoint NEXUM-E012 (`GET /api/v1/users/me` [M], catálogo V6.0.2); **Fase A documental, sin cambios de código .kt ni push**.
- **Alcance:** solo documentación; **cero cambios en código `.kt`, Gradle o mocks de ejecución**.
- **Archivos creados (3):** `specs/240-Perfil-Usuario/spec.md` (v1.0.0, requisitos `M240-R01…R05`), `specs/240-Perfil-Usuario/plan.md` (v1.0.0, planes `N240-P01…P06`), `specs/240-Perfil-Usuario/task.md` (v1.0.0, tareas `N240-T01…T06` todas `- [ ]`).
- **Archivos modificados (2):** `specs/README.md` (enlace al mapa y actualización de progreso), `memoria.md` (esta sección).
- **Contenido:** Contrato NEXUM-E012 (`GET /api/v1/users/me`, `200 OK`), payload `UserProfileResponse(id, name, email, emailVerified, createdAt)`, derivación estricta de identidad mediante el JWT Bearer (prohibición de enviar `userId` por parámetro, anti-IDOR, MO-PR06), estados MVI de perfil con pull-to-refresh y preservación de datos ante caída de red (MO-PR08), badge visual según el estado de `emailVerified` con enlace hacia reenvío de verificación (`220-Solicitud-Verificacion-Email`), y simulación en `MockAuthApi`.
- **Verificación:** Trazabilidad formal requisito → plan → tarea; consistencia con la constitución canónica (`.specify/memory/constitution.md` MO-PR04, MO-PR06, MO-PR07, MO-PR08); sin secretos ni tokens reales.
- **Pruebas Gradle:** `NO EJECUTADAS` — fase puramente documental sin ejecución de código.
- **Pendiente:** mandato humano para la Fase B (implementación de DTOs, métodos en `AuthApi`/`AuthRepository`, simulación en `MockAuthApi`, `ProfileScreen` en Compose y pruebas unitarias con `kotlinx-coroutines-test`).

## 20. Evidencia — Fase A de `250-Editar-Perfil` (documental)
- **Fecha:** 2026-11-11 · **Mandato:** solicitud humana para crear la especificación de edición de perfil de usuario a partir del endpoint NEXUM-E013 (`PATCH /api/v1/users/me` [S], catálogo V6.0.2); **Fase A documental, sin cambios de código .kt ni push**.
- **Alcance:** solo documentación; **cero cambios en código `.kt`, Gradle o mocks de ejecución**.
- **Archivos creados (3):** `specs/250-Editar-Perfil/spec.md` (v1.0.0, requisitos `M250-R01…R05`), `specs/250-Editar-Perfil/plan.md` (v1.0.0, planes `N250-P01…P06`), `specs/250-Editar-Perfil/task.md` (v1.0.0, tareas `N250-T01…T06` todas `- [ ]`).
- **Archivos modificados (2):** `specs/README.md` (enlace al mapa y actualización de progreso), `memoria.md` (esta sección).
- **Contenido:** Contrato NEXUM-E013 (`PATCH /api/v1/users/me`, `200 OK`), payload `UpdateProfileRequest(name)` con cabecera `Authorization: Bearer <accessToken>`, validación local de nombre (2..50 caracteres), control de habilitación de botón mediante detección de cambios frente al valor actual, sincronización atómica del nuevo nombre en `Session.user` de `TokenStorage` (MO-PR04, MO-PR15), componente `EditProfileDialog` en Compose, y simulación en `MockAuthApi`.
- **Verificación:** Trazabilidad formal requisito → plan → tarea; consistencia con la constitución canónica (`.specify/memory/constitution.md` MO-PR04, MO-PR06, MO-PR07, MO-PR08); sin secretos ni tokens reales.
- **Pruebas Gradle:** `NO EJECUTADAS` — fase puramente documental sin ejecución de código.
- **Pendiente:** mandato humano para la Fase B (implementación de DTOs, métodos en `AuthApi`/`AuthRepository`, simulación en `MockAuthApi`, `EditProfileDialog` en Compose y pruebas unitarias con `kotlinx-coroutines-test`).

## 21. Evidencia — Fase A de `260-Eliminar-Cuenta` (documental)
- **Fecha:** 2026-11-11 · **Mandato:** solicitud humana para crear la especificación de eliminación definitiva de cuenta a partir del endpoint NEXUM-E014 (`DELETE /api/v1/users/me` [M], catálogo V6.0.2); **Fase A documental, sin cambios de código .kt ni push**.
- **Alcance:** solo documentación; **cero cambios en código `.kt`, Gradle o mocks de ejecución**.
- **Archivos creados (3):** `specs/260-Eliminar-Cuenta/spec.md` (v1.0.0, requisitos `M260-R01…R06`), `specs/260-Eliminar-Cuenta/plan.md` (v1.0.0, planes `N260-P01…P06`), `specs/260-Eliminar-Cuenta/task.md` (v1.0.0, tareas `N260-T01…T06` todas `- [ ]`).
- **Archivos modificados (2):** `specs/README.md` (enlace al mapa y actualización de progreso), `memoria.md` (esta sección).
- **Contenido:** Contrato NEXUM-E014 (`DELETE /api/v1/users/me`, respuesta síncrona `204 No Content` o asíncrona `202 Accepted` con `deletionRequestId`), cabecera `Authorization: Bearer <accessToken>` y cabecera opcional `Idempotency-Key`, payload `DeleteAccountRequest(password, confirmation = "ELIMINAR")`, doble confirmación estricta en UI mediante diálogo modal destructivo con advertencias de irreversibilidad, control reactivo de habilitación del botón ("Eliminar definitivamente"), purga incondicional de credenciales en `TokenStorage` (fail-secure, MO-PR06, MO-PR15) tras éxito o conflicto 409, navegación destructiva a Login (`AuthEffect.NavigateToLogin`), tratamiento local aislado para modo demo/invitado (sin peticiones HTTP ni contraseñas de red), manejo resiliente de error de credenciales (`401 Unauthorized`) sin cerrar sesión, y simulación en `MockAuthApi`.
- **Verificación:** Trazabilidad formal requisito → plan → tarea; consistencia con la constitución canónica (`.specify/memory/constitution.md` MO-PR04, MO-PR06, MO-PR07, MO-PR10, MO-PR15, MO-PR17); sin secretos ni tokens reales.
- **Pruebas Gradle:** `NO EJECUTADAS` — fase puramente documental sin ejecución de código.
- **Pendiente:** mandato humano para la Fase B (implementación de DTOs, métodos en `AuthApi`/`AuthRepository`, simulación en `MockAuthApi`, `DeleteAccountDialog` en Compose y pruebas unitarias con `kotlinx-coroutines-test`).

## 22. Evidencia — Fase A de `270-Aviso-Privacidad-Vigente` (documental)
- **Fecha:** 2026-11-11 · **Mandato:** solicitud humana para crear la especificación de consulta del aviso de privacidad legalmente vigente a partir del endpoint NEXUM-E015 (`GET /api/v1/privacy/notices/current` [M], catálogo V6.0.2); **Fase A documental, sin cambios de código .kt ni push**.
- **Alcance:** solo documentación; **cero cambios en código `.kt`, Gradle o mocks de ejecución**.
- **Archivos creados (3):** `specs/270-Aviso-Privacidad-Vigente/spec.md` (v1.0.0, requisitos `M270-R01…R06`), `specs/270-Aviso-Privacidad-Vigente/plan.md` (v1.0.0, planes `N270-P01…P06`), `specs/270-Aviso-Privacidad-Vigente/task.md` (v1.0.0, tareas `N270-T01…T06` todas `- [ ]`).
- **Archivos modificados (2):** `specs/README.md` (enlace al mapa y actualización de progreso), `memoria.md` (esta sección).
- **Contenido:** Contrato NEXUM-E015 (`GET /api/v1/privacy/notices/current`, `200 OK`), parámetro de consulta opcional `locale` (`es-MX`), payload `PrivacyNoticeResponse(version, title, body, publishedAt)`, endpoint público no autenticado consultable tanto antes de iniciar sesión (`RegisterScreen > Ver aviso`) como en perfil autenticado (`ProfileScreen > Privacidad`), veracidad del tratamiento de datos en backend eliminando la afirmación simulada de la demo local (MO-PR04, MO-PR06), suministro y propagación del campo `version` para su incorporación en el alta (`POST /api/v1/auth/register`), resiliencia y fallback con copia local de respaldo ante modo fuera de línea (MO-PR08), accesibilidad tipográfica y de lectura en pantalla (MO-PR07), y simulación en `MockAuthApi`.
- **Verificación:** Trazabilidad formal requisito → plan → tarea; consistencia con la constitución canónica (`.specify/memory/constitution.md` MO-PR04, MO-PR06, MO-PR07, MO-PR08, MO-PR17); sin secretos ni tokens reales.
- **Pruebas Gradle:** `NO EJECUTADAS` — fase puramente documental sin ejecución de código.
- **Pendiente:** mandato humano para la Fase B (implementación de DTOs, métodos en `AuthApi`/`AuthRepository`, simulación en `MockAuthApi`, `PrivacyNoticeScreen` en Compose y pruebas unitarias con `kotlinx-coroutines-test`).

## 23. Evidencia — Fase A de `280-Historial-Consentimientos` (documental)
- **Fecha:** 2026-11-11 · **Mandato:** solicitud humana para crear la especificación de consulta del historial de consentimientos del usuario a partir del endpoint NEXUM-E016 (`GET /api/v1/users/me/consents` [S], catálogo V6.0.2); **Fase A documental, sin cambios de código .kt ni push**.
- **Alcance:** solo documentación; **cero cambios en código `.kt`, Gradle o mocks de ejecución**.
- **Archivos creados (3):** `specs/280-Historial-Consentimientos/spec.md` (v1.0.0, requisitos `M280-R01…R06`), `specs/280-Historial-Consentimientos/plan.md` (v1.0.0, planes `N280-P01…P06`), `specs/280-Historial-Consentimientos/task.md` (v1.0.0, tareas `N280-T01…T06` todas `- [ ]`).
- **Archivos modificados (2):** `specs/README.md` (enlace al mapa y actualización de progreso), `memoria.md` (esta sección).
- **Contenido:** Contrato NEXUM-E016 (`GET /api/v1/users/me/consents`, `200 OK`), cabecera `Authorization: Bearer <accessToken>`, payload `List<ConsentItemResponse>` con `noticeVersion`, `acceptedAt`, `source`, inmutabilidad estricta y carácter de solo lectura de la bitácora auditable de consentimientos (prohibición de alteración retroactiva, MO-PR04, MO-PR06), derivación estricta de identidad mediante el token JWT sin aceptar `userId` ajeno (anti-IDOR), formateo temporal de timestamps UTC a la zona horaria local del dispositivo (MO-PR07), estados MVI con soporte de pull-to-refresh y conservación de memoria ante fallo de red (MO-PR08), y simulación en `MockAuthApi`.
- **Verificación:** Trazabilidad formal requisito → plan → tarea; consistencia con la constitución canónica (`.specify/memory/constitution.md` MO-PR04, MO-PR06, MO-PR07, MO-PR08); sin secretos ni tokens reales.
- **Pruebas Gradle:** `NO EJECUTADAS` — fase puramente documental sin ejecución de código.
- **Pendiente:** mandato humano para la Fase B (implementación de DTOs, métodos en `AuthApi`/`AuthRepository`, simulación en `MockAuthApi`, `ConsentHistoryScreen` en Compose y pruebas unitarias con `kotlinx-coroutines-test`).

## 24. Evidencia — Fase A de `290-Registrar-Consentimiento` (documental)
- **Fecha:** 2026-11-11 · **Mandato:** solicitud humana para crear la especificación de registro de aceptación de nueva versión del aviso a partir del endpoint NEXUM-E017 (`POST /api/v1/users/me/consents` [S], catálogo V6.0.2); **Fase A documental, sin cambios de código .kt ni push**.
- **Alcance:** solo documentación; **cero cambios en código `.kt`, Gradle o mocks de ejecución**.
- **Archivos creados (3):** `specs/290-Registrar-Consentimiento/spec.md` (v1.0.0, requisitos `M290-R01…R06`), `specs/290-Registrar-Consentimiento/plan.md` (v1.0.0, planes `N290-P01…P06`), `specs/290-Registrar-Consentimiento/task.md` (v1.0.0, tareas `N290-T01…T06` todas `- [ ]`).
- **Archivos modificados (2):** `specs/README.md` (enlace al mapa y actualización de progreso), `memoria.md` (esta sección).
- **Contenido:** Contrato NEXUM-E017 (`POST /api/v1/users/me/consents`, `201 Created`), cabecera `Authorization: Bearer <accessToken>` y cabecera opcional `Idempotency-Key`, payload `RecordConsentRequest(noticeVersion, accepted = true)`, respuesta `RecordConsentResponse(consentId, recordedAt)`, prevención estricta de envíos duplicados mediante validación contra historial local (`280`) y absorción resiliente de `409 Conflict` como éxito idempotente (MO-PR04, MO-PR06), diálogo modal de aceptación `UpdateConsentDialog` con Material 3 y control reactivo de habilitación, propagación inmediata del nuevo consentimiento al historial en memoria, y simulación en `MockAuthApi`.
- **Verificación:** Trazabilidad formal requisito → plan → tarea; consistencia con la constitución canónica (`.specify/memory/constitution.md` MO-PR04, MO-PR06, MO-PR07, MO-PR08); sin secretos ni tokens reales.
- **Pruebas Gradle:** `NO EJECUTADAS` — fase puramente documental sin ejecución de código.
- **Pendiente:** mandato humano para la Fase B (implementación de DTOs, métodos en `AuthApi`/`AuthRepository`, simulación en `MockAuthApi`, `UpdateConsentDialog` en Compose y pruebas unitarias con `kotlinx-coroutines-test`).

## 25. Evidencia — Fase A de `300-Estado-Onboarding` (documental)
- **Fecha:** 2026-11-11 · **Mandato:** solicitud humana para crear la especificación de consulta de estado y progreso de onboarding a partir del endpoint NEXUM-E018 (`GET /api/v1/users/me/onboarding` [S], catálogo V6.0.2); **Fase A documental, sin cambios de código .kt ni push**.
- **Alcance:** solo documentación; **cero cambios en código `.kt`, Gradle o mocks de ejecución**.
- **Archivos creados (3):** `specs/300-Estado-Onboarding/spec.md` (v1.0.0, requisitos `M300-R01…R06`), `specs/300-Estado-Onboarding/plan.md` (v1.0.0, planes `N300-P01…P06`), `specs/300-Estado-Onboarding/task.md` (v1.0.0, tareas `N300-T01…T06` todas `- [ ]`).
- **Archivos modificados (2):** `specs/README.md` (enlace al mapa y actualización de progreso), `memoria.md` (esta sección).
- **Contenido:** Contrato NEXUM-E018 (`GET /api/v1/users/me/onboarding`, `200 OK`), cabecera `Authorization: Bearer <accessToken>`, payload `OnboardingStatusResponse(stepsCompleted, finishedAt)`, desacoplamiento explícito entre el estado remoto de onboarding y la gobernanza nativa de permisos en Android (el permiso de micrófono y notificaciones se comprueba en el sistema operativo, MO-PR09), enrutamiento determinista de arranque a `HomeScreen` si `finishedAt != null` o a `OnboardingScreen` si está pendiente, resiliencia offline con uso de caché local persistida para evitar bloqueos en zonas sin cobertura (MO-PR08), y simulación en `MockAuthApi`.
- **Verificación:** Trazabilidad formal requisito → plan → tarea; consistencia con la constitución canónica (`.specify/memory/constitution.md` MO-PR04, MO-PR06, MO-PR07, MO-PR08, MO-PR09); sin secretos ni tokens reales.
- **Pruebas Gradle:** `NO EJECUTADAS` — fase puramente documental sin ejecución de código.
- **Pendiente:** mandato humano para la Fase B (implementación de DTOs, métodos en `AuthApi`/`AuthRepository`, simulación en `MockAuthApi`, integración de enrutamiento en Compose y pruebas unitarias con `kotlinx-coroutines-test`).

## 26. Evidencia — Fase A de `310-Completar-Onboarding` (documental)
- **Fecha:** 2026-11-11 · **Mandato:** solicitud humana para crear la especificación de finalización de onboarding a partir del endpoint NEXUM-E019 (`PATCH /api/v1/users/me/onboarding` [S], catálogo V6.0.2); **Fase A documental, sin cambios de código .kt ni push**.
- **Alcance:** solo documentación; **cero cambios en código `.kt`, Gradle o mocks de ejecución**.
- **Archivos creados (3):** `specs/310-Completar-Onboarding/spec.md` (v1.0.0, requisitos `M310-R01…R06`), `specs/310-Completar-Onboarding/plan.md` (v1.0.0, planes `N310-P01…P06`), `specs/310-Completar-Onboarding/task.md` (v1.0.0, tareas `N310-T01…T06` todas `- [ ]`).
- **Archivos modificados (2):** `specs/README.md` (enlace al mapa y actualización de progreso), `memoria.md` (esta sección).
- **Contenido:** Contrato NEXUM-E019 (`PATCH /api/v1/users/me/onboarding`, `200 OK`), cabecera `Authorization: Bearer <accessToken>` y cabecera opcional `Idempotency-Key`, payload `UpdateOnboardingRequest(completed = true, limitedMode = false/true)`, disparadores en UI con botones accesibles "Continuar a Nexum" y "Continuar con funciones limitadas" (MO-PR07), no suplantación de permisos de Android (los flags remotos no conceden permisos de micrófono o notificaciones en el SO, MO-PR09), avance no bloqueante con fail-open local ante fallo de red (MO-PR08), navegación definitiva con desapilado de Compose Navigation (`NavigateToHome`), y simulación en `MockAuthApi`.
- **Verificación:** Trazabilidad formal requisito → plan → tarea; consistencia con la constitución canónica (`.specify/memory/constitution.md` MO-PR04, MO-PR06, MO-PR07, MO-PR08, MO-PR09); sin secretos ni tokens reales.
- **Pruebas Gradle:** `NO EJECUTADAS` — fase puramente documental sin ejecución de código.
- **Pendiente:** mandato humano para la Fase B (implementación de DTOs, métodos en `AuthApi`/`AuthRepository`, simulación en `MockAuthApi`, integración en `OnboardingScreen` y pruebas unitarias con `kotlinx-coroutines-test`).

## 27. Evidencia — Corrección de compilación de `130-Registro-Usuario` (2026-11-11)
- **Fecha:** 2026-11-11 · **Mandato:** solicitud humana para corregir el error de compilación del registro y dejar la app compilable; alcance limitado a `130-Registro-Usuario`.
- **Causa:** migración incompleta del commit `6c7e2f3`; `RegisterUiState.incomeFrequency` y `ExpenseDraft.type` cambiaron a `String`, pero el `AuthViewModel` heredado aún los pasaba a `Income.frequency` (`Frequency`) y `RecurringExpense.type` (`ExpenseType`).
- **Archivos eliminados (2):** `app/src/main/java/mx/nexum/app/auth/ui/AuthViewModel.kt` (código muerto; `AuthFlow` ya usa `RegisterViewModel`) y `app/src/test/java/mx/nexum/app/auth/AuthViewModelTest.kt` (pruebas del flujo mock anterior, reemplazadas por `RegisterViewModelTest`).
- **Archivos modificados (2):** `app/src/main/java/mx/nexum/app/auth/ui/AuthUiState.kt` (imports sin uso) y `app/src/test/java/mx/nexum/app/auth/RegisterViewModelTest.kt` (tipado explícito de `Response.error<RegisterResponseDto>` y eliminación de un `let` redundante en la prueba 429).
- **Comandos y resultados reales:** `JAVA_HOME=C:\Users\demon\AppData\Local\Programs\Android Studio\jbr`; `.\gradlew.bat assembleDebug testDebugUnitTest` → **BUILD SUCCESSFUL** · 51 tests · 0 fallos (`AuthValidatorTest` 19, `LoginViewModelTest` 9, `MockAuthApiTest` 11, `RegisterViewModelTest` 11, `ExampleUnitTest` 1).
- **Limitaciones:** sin push, sin emulador ni pruebas de instrumentación; la verificación visual manual de la pantalla queda pendiente.

## 28. Evidencia — Fase A de `320-Exportar-Datos-Usuario` (documental)
- **Fecha:** 2026-11-12 · **Mandato:** solicitud humana para crear la especificación de exportación de datos del titular a partir del endpoint NEXUM-E020 (`GET /api/v1/users/me/export` [S], catálogo V6.0.2); **Fase A documental, sin cambios de código .kt ni push**.
- **Alcance:** solo documentación; **cero cambios en código `.kt`, Gradle o mocks de ejecución**.
- **Archivos creados (3):** `specs/320-Exportar-Datos-Usuario/spec.md` (v1.0.0, requisitos `M320-R01…R06`), `specs/320-Exportar-Datos-Usuario/plan.md` (v1.0.0, planes `N320-P01…P06`), `specs/320-Exportar-Datos-Usuario/task.md` (v1.0.0, tareas `N320-T01…T06` todas `- [ ]`).
- **Archivos modificados (2):** `specs/README.md` (enlace al mapa y actualización de progreso), `memoria.md` (esta sección).
- **Contenido:** Contrato NEXUM-E020 (`GET /api/v1/users/me/export`, `200 OK` con archivo o `202 Accepted` con `exportJobId`), parámetro `format=json|csv`, cabecera `Authorization: Bearer <accessToken>`, modelos `ExportFormat`/`ExportReadyResponse`/`ExportPendingResponse`/`ExportOutcome`, autorización y limitación de alcance por titular sin enviar `userId` (MO-PR04, MO-PR06), tratamiento del sobre de errores `{"error":{"code","message","details","traceId"}}` con estados MVI de carga, archivo listo, trabajo diferido, error y sin conexión (MO-PR08), descarte del contenido exportado sin persistencia ni logs (MO-PR10), y simulación en `MockAuthApi` con JSON/CSV sintéticos, montos como cadena decimal, moneda `MXN`, fechas RFC 3339 UTC, escenario `202` y centinela `net@error.test`.
- **Verificación:** Trazabilidad formal requisito → plan → tarea; consistencia con la constitución canónica (`.specify/memory/constitution.md` MO-PR04, MO-PR06, MO-PR07, MO-PR08, MO-PR10, MO-PR18); enlaces relativos a carpetas existentes; sin secretos ni tokens reales.
- **Pruebas Gradle:** `NO EJECUTADAS` — fase puramente documental sin ejecución de código.
- **Pendiente:** mandato humano para la Fase B (implementación de DTOs, métodos en `AuthApi`/`AuthRepository`, simulación en `MockAuthApi`, `ExportDataViewModel`, sección de exportación en `ProfileScreen` y pruebas unitarias con `kotlinx-coroutines-test`); endpoint de consulta del trabajo diferido, URL temporal y detalle de campos exportados **por confirmar con Backend**.

## 29. Evidencia — Fase A de `330-Bootstrap-Inicial` (documental)
- **Fecha:** 2026-11-12 · **Mandato:** solicitud humana para crear la especificación de carga inicial agregada a partir del endpoint NEXUM-E021 (`GET /api/v1/bootstrap` [S], catálogo V6.0.2); **Fase A documental, sin cambios de código .kt ni push**.
- **Alcance:** solo documentación; **cero cambios en código `.kt`, Gradle o mocks de ejecución**.
- **Archivos creados (3):** `specs/330-Bootstrap-Inicial/spec.md` (v1.0.0, requisitos `M330-R01…R06`), `specs/330-Bootstrap-Inicial/plan.md` (v1.0.0, planes `N330-P01…P06`), `specs/330-Bootstrap-Inicial/task.md` (v1.0.0, tareas `N330-T01…T06` todas `- [ ]`).
- **Archivos modificados (2):** `specs/README.md` (enlace al mapa y actualización de progreso), `memoria.md` (esta sección).
- **Contenido:** Contrato NEXUM-E021 (`GET /api/v1/bootstrap`, `200 OK` con `profile`, `summary`, `streak`, `config` y `counts`), parámetro opcional `include=summary,profile,preferences`, cabecera `Authorization: Bearer <accessToken>`, modelos `BootstrapResponse`/`BootstrapSummaryResponse`/`BootstrapSnapshot`, regla de agregador de solo lectura que no sustituye endpoints especializados de escritura (MO-PR04), identidad por JWT sin `userId` (MO-PR06), degradación parcial con secciones nulas sin inventar datos y caché de lectura etiquetada (MO-PR08), estados MVI de carga, contenido, parcial, error y sin conexión, y simulación en `MockAuthApi` con instantánea determinista, filtro `include`, montos como cadena decimal, moneda `MXN`, fechas RFC 3339 UTC y centinela `net@error.test`.
- **Verificación:** Trazabilidad formal requisito → plan → tarea; consistencia con la constitución canónica (`.specify/memory/constitution.md` MO-PR04, MO-PR05, MO-PR06, MO-PR07, MO-PR08, MO-PR12); enlaces relativos a carpetas existentes; sin secretos ni tokens reales.
- **Pruebas Gradle:** `NO EJECUTADAS` — fase puramente documental sin ejecución de código.
- **Pendiente:** mandato humano para la Fase B (implementación de DTOs, métodos en `AuthApi`/`AuthRepository`, simulación en `MockAuthApi`, `HomeViewModel`, `HomeScreen` y pruebas unitarias con `kotlinx-coroutines-test`); estructura interna de `streak`, `config`, `counts`, contenido detallado de `summary` y semántica de `include` **por confirmar con Backend**.

## 30. Evidencia — Fase A de `340-Catalogo-Categorias` (documental)
- **Fecha:** 2026-11-12 · **Mandato:** solicitud humana para crear la especificación del catálogo de categorías a partir del endpoint NEXUM-E022 (`GET /api/v1/catalogs/categories` [M], catálogo V6.0.2); **Fase A documental, sin cambios de código .kt ni push**.
- **Alcance:** solo documentación; **cero cambios en código `.kt`, Gradle o mocks de ejecución**.
- **Archivos creados (3):** `specs/340-Catalogo-Categorias/spec.md` (v1.0.0, requisitos `M340-R01…R06`), `specs/340-Catalogo-Categorias/plan.md` (v1.0.0, planes `N340-P01…P06`), `specs/340-Catalogo-Categorias/task.md` (v1.0.0, tareas `N340-T01…T06` todas `- [ ]`).
- **Archivos modificados (2):** `specs/README.md` (enlace al mapa y actualización de progreso), `memoria.md` (esta sección).
- **Contenido:** Contrato NEXUM-E022 (`GET /api/v1/catalogs/categories`, `200 OK` con `[{id,name,icon,active}]`), parámetro opcional `locale`, modelos `CategoryResponse`/`Category`/`CategoryCatalog`, regla de identificador estable donde el cliente envía solo `categoryId` y nunca el nombre visible (MO-PR04, MO-PR06), catálogo documentado de nueve categorías, exclusión de categorías inactivas, respaldo local con datos maestros empaquetados y origen `REMOTE`/`CACHE`/`BUNDLED` (MO-PR08), estados MVI de carga, contenido, vacío, error y sin conexión, componente `CategorySelector` accesible (MO-PR07) y simulación en `MockAuthApi` con retardo, caso inactivo y centinela `net@error.test`.
- **Verificación:** Trazabilidad formal requisito → plan → tarea; consistencia con la constitución canónica (`.specify/memory/constitution.md` MO-PR04, MO-PR06, MO-PR07, MO-PR08, MO-PR12); enlaces relativos a carpetas existentes; sin secretos ni tokens reales.
- **Pruebas Gradle:** `NO EJECUTADAS` — fase puramente documental sin ejecución de código.
- **Pendiente:** mandato humano para la Fase B (implementación de DTOs, métodos en `AuthApi`/`AuthRepository`, simulación en `MockAuthApi`, `CategoryCatalogViewModel`, `CategorySelector` y pruebas unitarias con `kotlinx-coroutines-test`); identificadores definitivos distintos de `antojos`, formato de `icon`, exigencia de autenticación y TTL de caché **por confirmar con Backend**.

## 31. Evidencia — Fase A de `350-Catalogo-Frecuencias` (documental)
- **Fecha:** 2026-11-12 · **Mandato:** solicitud humana para crear la especificación del catálogo de frecuencias a partir del endpoint NEXUM-E023 (`GET /api/v1/catalogs/frequencies` [S], catálogo V6.0.2); **Fase A documental, sin cambios de código .kt ni push**.
- **Alcance:** solo documentación; **cero cambios en código `.kt`, Gradle o mocks de ejecución**.
- **Archivos creados (3):** `specs/350-Catalogo-Frecuencias/spec.md` (v1.0.0, requisitos `M350-R01…R06`), `specs/350-Catalogo-Frecuencias/plan.md` (v1.0.0, planes `N350-P01…P06`), `specs/350-Catalogo-Frecuencias/task.md` (v1.0.0, tareas `N350-T01…T06` todas `- [ ]`).
- **Archivos modificados (2):** `specs/README.md` (enlace al mapa y actualización de progreso), `memoria.md` (esta sección).
- **Contenido:** Contrato NEXUM-E023 (`GET /api/v1/catalogs/frequencies`, `200 OK` con `[{code,label,validFor}]`), parámetro `context=income|recurring|movement`, nueve códigos documentados (`once`, `daily`, `weekly`, `fortnightly`, `monthly`, `bimonthly`, `quarterly`, `semiannual`, `annual`), modelos `FrequencyContext`/`FrequencyResponse`/`FrequencyOption`/`FrequencyCatalog`, separación estricta entre equivalencia mensual estimada (`daily=365/12`, `weekly=52/12`, `fortnightly=2`, `monthly=1`, `bimonthly=1/2`, `quarterly=1/3`, `semiannual=1/6`, `annual=1/12`) y reglas de calendario (MO-PR05), vigencia de M-D08 con `monthly` como única frecuencia habilitada en el alta hasta confirmación con Backend, respaldo local de datos maestros (MO-PR08), estados MVI de carga, contenido, vacío, error y sin conexión, y simulación en `MockAuthApi` con los nueve códigos y centinela `net@error.test`.
- **Verificación:** Trazabilidad formal requisito → plan → tarea; consistencia con la constitución canónica (`.specify/memory/constitution.md` MO-PR04, MO-PR05, MO-PR06, MO-PR07, MO-PR08, MO-PR18); enlaces relativos a carpetas existentes; sin secretos ni tokens reales.
- **Pruebas Gradle:** `NO EJECUTADAS` — fase puramente documental sin ejecución de código.
- **Pendiente:** mandato humano para la Fase B (implementación de DTOs, métodos en `AuthApi`/`AuthRepository`, simulación en `MockAuthApi`, `FrequencyCatalogViewModel`, `FrequencySelector` y pruebas unitarias con `kotlinx-coroutines-test`); forma de `validFor`, etiquetas localizadas, reglas de calendario y exigencia de autenticación **por confirmar con Backend**; M-D08 permanece vigente.

## 32. Evidencia — Fase A de `360-Consultar-Ingreso` (documental)
- **Fecha:** 2026-11-12 · **Mandato:** solicitud humana para crear la especificación de consulta del ingreso habitual a partir del endpoint NEXUM-E024 (`GET /api/v1/income` [M], catálogo V6.0.2); **Fase A documental, sin cambios de código .kt ni push**.
- **Alcance:** solo documentación; **cero cambios en código `.kt`, Gradle o mocks de ejecución**.
- **Archivos creados (3):** `specs/360-Consultar-Ingreso/spec.md` (v1.0.0, requisitos `M360-R01…R06`), `specs/360-Consultar-Ingreso/plan.md` (v1.0.0, planes `N360-P01…P06`), `specs/360-Consultar-Ingreso/task.md` (v1.0.0, tareas `N360-T01…T06` todas `- [ ]`).
- **Archivos modificados (2):** `specs/README.md` (enlace al mapa y actualización de progreso), `memoria.md` (esta sección).
- **Contenido:** Contrato NEXUM-E024 (`GET /api/v1/income`, `200 OK` con `amount`, `frequency`, `monthlyEquivalent` y `currency`), cabecera `Authorization: Bearer <accessToken>`, modelos `IncomeResponse`/`Income` con importes como cadena decimal y moneda `MXN`, regla de dato privado de un solo titular con identidad derivada del JWT sin `userId` (MO-PR06), modelo singular de un ingreso habitual activo, presentación de `monthlyEquivalent` como estimación y no como depósito ni saldo (MO-PR05), estados MVI de carga, contenido, vacío, error y sin conexión con caché anterior etiquetada (MO-PR08), apertura del editor hacia `370-Actualizar-Ingreso`, y simulación en `MockAuthApi` con ingreso presente, ausente y centinela `net@error.test`.
- **Verificación:** Trazabilidad formal requisito → plan → tarea; consistencia con la constitución canónica (`.specify/memory/constitution.md` MO-PR04, MO-PR05, MO-PR06, MO-PR07, MO-PR08); enlaces relativos a carpetas existentes; sin secretos ni tokens reales.
- **Pruebas Gradle:** `NO EJECUTADAS` — fase puramente documental sin ejecución de código.
- **Pendiente:** mandato humano para la Fase B (implementación de DTOs, métodos en `AuthApi`/`AuthRepository`, simulación en `MockAuthApi`, `IncomeViewModel`, tarjeta en `ProfileScreen` y pruebas unitarias con `kotlinx-coroutines-test`); semántica de ausencia (`404` o cuerpo vacío), regla de redondeo, periodo del equivalente y zona horaria **por confirmar con Backend**.

## 33. Evidencia — Fase A de `370-Actualizar-Ingreso` (documental)
- **Fecha:** 2026-11-12 · **Mandato:** solicitud humana para crear la especificación de actualización del ingreso habitual a partir del endpoint NEXUM-E025 (`PUT /api/v1/income` [M], catálogo V6.0.2); **Fase A documental, sin cambios de código .kt ni push**.
- **Alcance:** solo documentación; **cero cambios en código `.kt`, Gradle o mocks de ejecución**.
- **Archivos creados (3):** `specs/370-Actualizar-Ingreso/spec.md` (v1.0.0, requisitos `M370-R01…R06`), `specs/370-Actualizar-Ingreso/plan.md` (v1.0.0, planes `N370-P01…P06`), `specs/370-Actualizar-Ingreso/task.md` (v1.0.0, tareas `N370-T01…T06` todas `- [ ]`).
- **Archivos modificados (2):** `specs/README.md` (enlace al mapa y actualización de progreso), `memoria.md` (esta sección).
- **Contenido:** Contrato NEXUM-E025 (`PUT /api/v1/income`, `200 OK` con ingreso actualizado y `monthlyEquivalent`), payload `{"amount":"12500.00","frequency":"monthly"}`, cabecera `Authorization: Bearer <accessToken>`, modelos `UpdateIncomeRequest`/`IncomeResponse`, validación con `BigDecimal` de `amount > 0` y dos decimales sin `Float`/`Double`, regla de reemplazo del ingreso habitual sin inventar depósitos ni movimientos (MO-PR04, MO-PR05), recálculo de equivalencia con los factores documentados, invalidación de la caché de resumen sin implementar `380`, vigencia de M-D08 con `monthly`, estados MVI de edición, guardando, guardado, error y sin conexión con conservación del formulario (MO-PR08), y simulación en `MockAuthApi` con validación, `422` y centinelas `net@error.test`/`rule_error_income`.
- **Verificación:** Trazabilidad formal requisito → plan → tarea; consistencia con la constitución canónica (`.specify/memory/constitution.md` MO-PR04, MO-PR05, MO-PR06, MO-PR07, MO-PR08); enlaces relativos a carpetas existentes; sin secretos ni tokens reales.
- **Pruebas Gradle:** `NO EJECUTADAS` — fase puramente documental sin ejecución de código.
- **Pendiente:** mandato humano para la Fase B (implementación de DTOs, métodos en `AuthApi`/`AuthRepository`, simulación en `MockAuthApi`, `UpdateIncomeViewModel`, editor en Compose y pruebas unitarias con `kotlinx-coroutines-test`); regla exacta de redondeo, conflicto concurrente (`409`/versión), forma exacta de la respuesta y consistencia del resumen **por confirmar con Backend**.

## 34. Evidencia — Fase A de `380-Resumen-Financiero` (documental)
- **Fecha:** 2026-11-12 · **Mandato:** solicitud humana para crear la especificación del resumen financiero mensual a partir del endpoint NEXUM-E026 (`GET /api/v1/financial-summary` [M], catálogo V6.0.2); **Fase A documental, sin cambios de código .kt ni push**.
- **Alcance:** solo documentación; **cero cambios en código `.kt`, Gradle o mocks de ejecución**.
- **Archivos creados (3):** `specs/380-Resumen-Financiero/spec.md` (v1.0.0, requisitos `M380-R01…R06`), `specs/380-Resumen-Financiero/plan.md` (v1.0.0, planes `N380-P01…P06`), `specs/380-Resumen-Financiero/task.md` (v1.0.0, tareas `N380-T01…T06` todas `- [ ]`).
- **Archivos modificados (2):** `specs/README.md` (enlace al mapa y actualización de progreso), `memoria.md` (esta sección).
- **Contenido:** Contrato NEXUM-E026 (`GET /api/v1/financial-summary`, `200 OK` con `incomeEquivalent`, `recurringFixedEstimate`, `oneTimeFixed`, `antExpenses`, `goalReservations`, `availableEstimate` y `currency`), parámetros `month=YYYY-MM` y `timezone` (si aplica), cabecera `Authorization: Bearer <accessToken>`, modelos `FinancialSummaryResponse`/`FinancialSummary`/`FinancialSummaryResult`, fórmula documentada `availableEstimate = incomeEquivalent - recurringFixedEstimate - oneTimeFixed - antExpenses - goalReservations` verificada de forma no destructiva con `BigDecimal` (MO-PR04, MO-PR05), regla de no duplicar un pago recurrente fijo al marcarlo pagado, etiqueta visible de estimación, estados MVI de carga, contenido, vacío, error y sin conexión con cancelación de la petición anterior al cambiar de mes (MO-PR08), y simulación en `MockAuthApi` con el ejemplo `2026-11` (`"12000.00"`, `"6500.00"`, `"0.00"`, `"350.00"`, `"200.00"`, `"4950.00"`, `"MXN"`), otros meses sintéticos y centinela `net@error.test`.
- **Verificación:** Trazabilidad formal requisito → plan → tarea; consistencia con la constitución canónica (`.specify/memory/constitution.md` MO-PR04, MO-PR05, MO-PR06, MO-PR07, MO-PR08, MO-PR12); enlaces relativos a carpetas existentes; sin secretos ni tokens reales.
- **Pruebas Gradle:** `NO EJECUTADAS` — fase puramente documental sin ejecución de código.
- **Pendiente:** mandato humano para la Fase B (implementación de DTOs, métodos en `AuthApi`/`AuthRepository`, simulación en `MockAuthApi`, `FinancialSummaryViewModel`, tarjeta de resumen en `HomeScreen` y pruebas unitarias con `kotlinx-coroutines-test`); formato de `timezone`, mes por defecto y rango consultable, composición exacta de cada importe y tolerancia de redondeo **por confirmar con Backend**.

## 35. Evidencia — Fase A de `390-Listar-Movimientos` (documental)
- **Fecha:** 2026-11-12 · **Mandato:** solicitud humana para crear la especificación del listado paginado de movimientos a partir del endpoint NEXUM-E027 (`GET /api/v1/movements` [M], catálogo V6.0.2); **Fase A documental, sin cambios de código .kt ni push**.
- **Alcance:** solo documentación; **cero cambios en código `.kt`, Gradle o mocks de ejecución**.
- **Archivos creados (3):** `specs/390-Listar-Movimientos/spec.md` (v1.0.0, requisitos `M390-R01…R06`), `specs/390-Listar-Movimientos/plan.md` (v1.0.0, planes `N390-P01…P06`), `specs/390-Listar-Movimientos/task.md` (v1.0.0, tareas `N390-T01…T06` todas `- [ ]`).
- **Archivos modificados (2):** `specs/README.md` (enlace al mapa y actualización de progreso), `memoria.md` (esta sección).
- **Contenido:** Contrato NEXUM-E027 (`GET /api/v1/movements`, `200 OK` con `items[]`, `pagination` y `totals`), parámetros `type=all|ant|fixed|saving`, `from`, `to`, `page`, `limit` y `sort`, cabecera `Authorization: Bearer <accessToken>`, modelos `MovementFilter`/`MovementItemResponse`/`MovementsPageResponse`/`MovementItem`/`MovementsPage`, aislamiento por JWT sin `userId` (MO-PR06), conservación de la fecha real del evento `occurredAt` y del origen (MO-PR05), paginación explícita con `page`/`limit` y contenedores provisionales para `pagination` y `totals` (estructura interna **por confirmar con Backend**), estados MVI de carga inicial, carga adicional, vacío, error y sin conexión con cancelación al cambiar filtro (MO-PR08), pestañas Todos/Hormiga/Obligatorios/Ahorro con filtro de rango, y simulación en `MockAuthApi` con historial determinista, paginación, filtros y centinela `net@error.test`.
- **Verificación:** Trazabilidad formal requisito → plan → tarea; consistencia con la constitución canónica (`.specify/memory/constitution.md` MO-PR04, MO-PR05, MO-PR06, MO-PR07, MO-PR08, MO-PR12); enlaces relativos a carpetas existentes; sin secretos ni tokens reales.
- **Pruebas Gradle:** `NO EJECUTADAS` — fase puramente documental sin ejecución de código.
- **Pendiente:** mandato humano para la Fase B (implementación de DTOs, métodos en `AuthApi`/`AuthRepository`, simulación en `MockAuthApi`, `MovementsListViewModel`, `MovementsScreen` y pruebas unitarias con `kotlinx-coroutines-test`); estructura de `pagination`/`totals`, valores de `sort`, formato de `from`/`to`, límite máximo de `limit` y significado de `saving` **por confirmar con Backend**.

## 36. Evidencia — Fase A de `400-Registrar-Movimiento` (documental)
- **Fecha:** 2026-11-12 · **Mandato:** solicitud humana para crear la especificación del alta de un gasto realizado a partir del endpoint NEXUM-E028 (`POST /api/v1/movements` [M], catálogo V6.0.2); **Fase A documental, sin cambios de código .kt ni push**.
- **Alcance:** solo documentación; **cero cambios en código `.kt`, Gradle o mocks de ejecución**.
- **Archivos creados (3):** `specs/400-Registrar-Movimiento/spec.md` (v1.0.0, requisitos `M400-R01…R06`), `specs/400-Registrar-Movimiento/plan.md` (v1.0.0, planes `N400-P01…P06`), `specs/400-Registrar-Movimiento/task.md` (v1.0.0, tareas `N400-T01…T06` todas `- [ ]`).
- **Archivos modificados (2):** `specs/README.md` (enlace al mapa y actualización de progreso), `memoria.md` (esta sección).
- **Contenido:** Contrato NEXUM-E028 (`POST /api/v1/movements`, `201 Created` con `movementId`, `record` y `updatedSummary`), payload `{"concept":"Gomitas","amount":"10.00","categoryId":"antojos","type":"ant","occurredAt":"2026-11-02T17:33:00Z"}` con `recurringPaymentId` opcional, cabecera `Authorization: Bearer <accessToken>`, cabecera `Idempotency-Key` para evitar duplicados por doble toque o reintento, modelos `CreateMovementRequest`/`CreateMovementResponse`/`MovementDraft`/`RegisteredMovement`, regla de gasto efectivamente realizado y no programación futura (MO-PR05), `amount > 0` con dos decimales validado con `BigDecimal` sin `Float`/`Double`, tipo limitado a `ant`/`fixed` y categoría validada por el servidor mediante `categoryId` (MO-PR04), captura manual y confirmación por voz con frecuencia única, estados MVI de edición, guardando, guardado, error y sin conexión con conservación del borrador (MO-PR08), y simulación en `MockAuthApi` con deduplicación por llave y centinelas `net@error.test`/`rule_error_movement`.
- **Verificación:** Trazabilidad formal requisito → plan → tarea; consistencia con la constitución canónica (`.specify/memory/constitution.md` MO-PR04, MO-PR05, MO-PR06, MO-PR07, MO-PR08, MO-PR12); enlaces relativos a carpetas existentes; sin secretos ni tokens reales.
- **Pruebas Gradle:** `NO EJECUTADAS` — fase puramente documental sin ejecución de código.
- **Pendiente:** mandato humano para la Fase B (implementación de DTOs, métodos en `AuthApi`/`AuthRepository`, simulación en `MockAuthApi`, `RegisterMovementViewModel`, formulario y confirmación por voz en Compose, y pruebas unitarias con `kotlinx-coroutines-test`); forma exacta de `record` y `updatedSummary`, vigencia de `Idempotency-Key`, origen de `occurredAt`, zona horaria y código de categoría inactiva **por confirmar con Backend**.

## 37. Evidencia — Fase A de `410-Detalle-Movimiento` (documental)
- **Fecha:** 2026-11-12 · **Mandato:** solicitud humana para crear la especificación del detalle de un movimiento a partir del endpoint NEXUM-E029 (`GET /api/v1/movements/{movementId}` [S], catálogo V6.0.2); **Fase A documental, sin cambios de código .kt ni push**.
- **Alcance:** solo documentación; **cero cambios en código `.kt`, Gradle o mocks de ejecución**.
- **Archivos creados (3):** `specs/410-Detalle-Movimiento/spec.md` (v1.0.0, requisitos `M410-R01…R06`), `specs/410-Detalle-Movimiento/plan.md` (v1.0.0, planes `N410-P01…P06`), `specs/410-Detalle-Movimiento/task.md` (v1.0.0, tareas `N410-T01…T06` todas `- [ ]`).
- **Archivos modificados (2):** `specs/README.md` (enlace al mapa y actualización de progreso), `memoria.md` (esta sección).
- **Contenido:** Contrato NEXUM-E029 (`GET /api/v1/movements/{movementId}`, `200 OK` con `movement`), cabecera `Authorization: Bearer <accessToken>`, modelos `MovementDetailResponse`/`MovementDetail` con importe como cadena decimal y vínculos opcionales a pago recurrente y meta, consulta puntual sin depender de la lista en memoria (MO-PR04), regla `404` si el movimiento no existe o no pertenece al titular sin revelar datos de terceros (MO-PR06), conservación de `occurredAt` y `origin` (MO-PR05), estados MVI de carga, contenido, no encontrado, error y sin conexión (MO-PR08), navegación al editor de `420-Editar-Movimiento`, y simulación en `MockAuthApi` con detalles sintéticos, `404` y centinela `net@error.test`.
- **Verificación:** Trazabilidad formal requisito → plan → tarea; consistencia con la constitución canónica (`.specify/memory/constitution.md` MO-PR04, MO-PR05, MO-PR06, MO-PR07, MO-PR08, MO-PR12); enlaces relativos a carpetas existentes; sin secretos ni tokens reales.
- **Pruebas Gradle:** `NO EJECUTADAS` — fase puramente documental sin ejecución de código.
- **Pendiente:** mandato humano para la Fase B (implementación de DTOs, métodos en `AuthApi`/`AuthRepository`, simulación en `MockAuthApi`, `MovementDetailViewModel`, `MovementDetailScreen` y pruebas unitarias con `kotlinx-coroutines-test`); forma exacta de `movement`, código de identificador inválido, datos incluidos en los vínculos y política de caché **por confirmar con Backend**.

## 38. Evidencia — Fase A de `420-Editar-Movimiento` (documental)
- **Fecha:** 2026-11-12 · **Mandato:** solicitud humana para crear la especificación de la edición de un movimiento a partir del endpoint NEXUM-E030 (`PATCH /api/v1/movements/{movementId}` [M], catálogo V6.0.2); **Fase A documental, sin cambios de código .kt ni push**.
- **Alcance:** solo documentación; **cero cambios en código `.kt`, Gradle o mocks de ejecución**.
- **Archivos creados (3):** `specs/420-Editar-Movimiento/spec.md` (v1.0.0, requisitos `M420-R01…R06`), `specs/420-Editar-Movimiento/plan.md` (v1.0.0, planes `N420-P01…P06`), `specs/420-Editar-Movimiento/task.md` (v1.0.0, tareas `N420-T01…T06` todas `- [ ]`).
- **Archivos modificados (2):** `specs/README.md` (enlace al mapa y actualización de progreso), `memoria.md` (esta sección).
- **Contenido:** Contrato NEXUM-E030 (`PATCH /api/v1/movements/{movementId}`, `200 OK` con `movement` actualizado y `summaryVersion`), cuerpo parcial `concept?`, `amount?`, `categoryId?`, `type?`, cabecera `Authorization: Bearer <accessToken>`, modelos `UpdateMovementRequest`/`UpdateMovementResponse`/`MovementEditDraft`/`MovementEditResult`, regla de no convertir a `saving` mediante la edición genérica y de gestionar las aportaciones con reglas propias (MO-PR04), validación de `amount > 0` con dos decimales mediante `BigDecimal` sin `Float`/`Double` (MO-PR05), categoría validada por el servidor a partir de `categoryId`, invalidación de la caché del resumen afectado sin recálculo local, estados MVI de carga, edición, guardando, guardado, error y sin conexión con conservación del formulario (MO-PR08), `404` neutro sin revelar pertenencia ajena (MO-PR06), y simulación en `MockAuthApi` con cambio en memoria, `summaryVersion` incrementado y centinelas `net@error.test`/`rule_error_movement`.
- **Verificación:** Trazabilidad formal requisito → plan → tarea; consistencia con la constitución canónica (`.specify/memory/constitution.md` MO-PR04, MO-PR05, MO-PR06, MO-PR07, MO-PR08, MO-PR12); enlaces relativos a carpetas existentes; sin secretos ni tokens reales.
- **Pruebas Gradle:** `NO EJECUTADAS` — fase puramente documental sin ejecución de código.
- **Pendiente:** mandato humano para la Fase B (implementación de DTOs, métodos en `AuthApi`/`AuthRepository`, simulación en `MockAuthApi`, `EditMovementViewModel`, formulario en Compose y pruebas unitarias con `kotlinx-coroutines-test`); tipo exacto de `summaryVersion`, forma de `movement`, semántica de campos ausentes en `PATCH`, mecanismo de conflicto (`409`) y contratos de recálculo de presupuestos y estadísticas **por confirmar con Backend**.
## 28. Evidencia — Inclusión de Previews de Compose y soporte para emulador (2026-11-12)
- **Fecha:** 2026-11-12 · **Mandato:** solicitud humana para agregar previsualizaciones (`@Preview`) a todas las pantallas de la carpeta UI (`app/src/main/java/mx/nexum/app/auth/ui`) e instruir la ejecución en emulador.
- **Alcance:** incorporación de composables de previsualización con `NexumTheme` y visibilidad de previsualización en `LoginScreen.kt`, `RegisterScreen.kt` y `AuthFlow.kt`.
- **Archivos modificados (3):** `app/src/main/java/mx/nexum/app/auth/ui/LoginScreen.kt` (`@Preview LoginScreenPreview`), `app/src/main/java/mx/nexum/app/auth/ui/RegisterScreen.kt` (`@Preview RegisterScreenPreview`), y `app/src/main/java/mx/nexum/app/auth/ui/AuthFlow.kt` (`@Preview AuthFlowPreview` y `@Preview AppPlaceholderPreview`).
- **Comandos y resultados reales:** `./gradlew assembleDebug testDebugUnitTest` → **BUILD SUCCESSFUL** · 51 tests · 0 fallos (`AuthValidatorTest` 19, `LoginViewModelTest` 9, `MockAuthApiTest` 11, `RegisterViewModelTest` 11, `ExampleUnitTest` 1).
- **Limitaciones:** `git push` no ejecutado (requiere autorización explícita independiente).

## 29. Evidencia — Migración de Login Mock a Endpoint Real E002 (2026-11-12)
- **Fecha:** 2026-11-12 · **Mandato:** sustitución del inicio de sesión simulado (`MockAuthApi`) por el consumo real del endpoint NEXUM-E002 (`POST https://d2lpmqy5w6x9es.cloudfront.net/api/v1/auth/login`) con DTOs adaptados, metadatos Android (`deviceId`, `deviceName`, `platform`) y manejo de errores HTTP (`400`, `401`, `429`, `500`, `503`).
- **Archivos creados (1):** `app/src/main/java/mx/nexum/app/auth/data/RetrofitAuthApi.kt`.
- **Archivos modificados (6):** `app/src/main/java/mx/nexum/app/auth/data/dto/AuthDtos.kt`, `app/src/main/java/mx/nexum/app/auth/data/network/AuthApiService.kt`, `app/src/main/java/mx/nexum/app/auth/ui/AuthFlow.kt`, `app/src/main/java/mx/nexum/app/auth/ui/LoginViewModel.kt`, `app/src/test/java/mx/nexum/app/auth/RegisterViewModelTest.kt`, `memoria.md`.
- **Comandos y resultados reales:** `./gradlew assembleDebug testDebugUnitTest` → **BUILD SUCCESSFUL** · 51 tests · 0 fallos; `./gradlew lintDebug` → **BUILD SUCCESSFUL**.
- **Limitaciones:** sin push, sin emulador ni pruebas de instrumentación; `git push` requiere autorización independiente.

## 30. Evidencia — Corrección de `versionCode` para Google Play Release (2026-11-12)
- **Fecha:** 2026-11-12 · **Mandato:** resolución del error `Error: Version code 1 has already been used` al subir el AAB a Google Play Console mediante GitHub Actions.
- **Causa:** Google Play exige que cada AAB subido tenga un `versionCode` estrictamente superior al previo. Estaba fijo en `1`.
- **Solución:** Modificación de `app/build.gradle.kts` para calcular dinámicamente el `versionCode` basándose en `GITHUB_RUN_NUMBER` (`100 + GITHUB_RUN_NUMBER` en CI, o `2` en desarrollo local), garantizando que cada compilación automatizada tenga un código de versión único y creciente.
- **Archivos modificados (1):** `app/build.gradle.kts`.
- **Comandos y resultados reales:** `./gradlew assembleDebug testDebugUnitTest` → **BUILD SUCCESSFUL**.
- **Limitaciones:** sin push automático (requiere autorización explícita para git push).

## 31. Evidencia — Fase A de `320-Eliminar-Movimiento` (documental)
- **Fecha:** 2026-11-13 · **Mandato:** solicitud humana para crear la especificación de eliminación y reversión atómica de movimiento financiero a partir del contrato NEXUM-E031 (`DELETE /api/v1/movements/{movementId}` [M], catálogo V6.0.2); **Fase A documental, sin cambios de código .kt ni push**.
- **Alcance:** solo documentación; **cero cambios en código `.kt`, Gradle o mocks de ejecución**.
- **Archivos creados (3):** `specs/320-Eliminar-Movimiento/spec.md`, `plan.md`, `task.md`.
- **Archivos modificados (2):** `specs/README.md`, `memoria.md`.
- **Contenido:** Contrato NEXUM-E031 (`DELETE /api/v1/movements/{movementId}`, `204 No Content`), transacción atómica que reverta `goal.saved = goal.saved - amount` si `goal_id != null`, manejo de errores (404, 409, 412) y resiliencia offline.
- **Verificación:** Trazabilidad formal requisito → plan → tarea; sin secretos ni tokens reales.
- **Pruebas Gradle:** `NO EJECUTADAS` — fase puramente documental sin ejecución de código.
- **Pendiente:** mandato humano para la Fase B (implementación técnica).

## 32. Evidencia — Fase A de `330-Pagos-Recurrentes` (documental)
- **Fecha:** 2026-11-13 · **Mandato:** solicitud humana para crear la especificación de gestión CRUD de pagos recurrentes a partir de los contratos NEXUM-E032 a E036 (`/api/v1/recurring-payments`), catálogo V6.0.2; **Fase A documental, sin cambios de código .kt ni push**.
- **Alcance:** solo documentación; **cero cambios en código `.kt`, Gradle o mocks de ejecución**.
- **Archivos creados (3):** `specs/330-Pagos-Recurrentes/spec.md`, `plan.md`, `task.md`.
- **Archivos modificados (2):** `specs/README.md`, `memoria.md`.
- **Contenido:** Contratos NEXUM-E032 (`GET` listado con `fixedMonthlyEquivalent`), E033 (`POST` crear), E034 (`GET /{id}` detalle), E035 (`PATCH /{id}` editar), E036 (`DELETE /{id}` soft-delete inactivo), distinción de pagos fijos y variables.
- **Verificación:** Trazabilidad formal requisito → plan → tarea.
- **Pruebas Gradle:** `NO EJECUTADAS` — fase puramente documental.
- **Pendiente:** mandato humano para la Fase B.

## 33. Evidencia — Fase A de `340-Registrar-Pago-Recurrente` (documental)
- **Fecha:** 2026-11-13 · **Mandato:** solicitud humana para crear la especificación de registro de pago recurrente realizado (✓) a partir del contrato NEXUM-E037 (`POST /api/v1/recurring-payments/{recurringPaymentId}/payments` [M], catálogo V6.0.2); **Fase A documental, sin cambios de código .kt ni push**.
- **Alcance:** solo documentación; **cero cambios en código `.kt`, Gradle o mocks de ejecución**.
- **Archivos creados (3):** `specs/340-Registrar-Pago-Recurrente/spec.md`, `plan.md`, `task.md`.
- **Archivos modificados (2):** `specs/README.md`, `memoria.md`.
- **Contenido:** Contrato NEXUM-E037 (`201 Created`, `movementId`, `recurringPaymentId`, `updatedSummary`), deduplicación por ocurrencia mediante `Idempotency-Key`, creación de movimiento vinculado sin duplicar el monto fijo en el disponible mensual.
- **Verificación:** Trazabilidad formal requisito → plan → tarea.
- **Pruebas Gradle:** `NO EJECUTADAS` — fase puramente documental.
- **Pendiente:** mandato humano para la Fase B.

## 34. Evidencia — Fase A de `350-Metas-Ahorro` (documental)
- **Fecha:** 2026-11-13 · **Mandato:** solicitud humana para crear la especificación de gestión de metas de ahorro a partir de los contratos NEXUM-E038 a E040 (`/api/v1/goals`), catálogo V6.0.2; **Fase A documental, sin cambios de código .kt ni push**.
- **Alcance:** solo documentación; **cero cambios en código `.kt`, Gradle o mocks de ejecución**.
- **Archivos creados (3):** `specs/350-Metas-Ahorro/spec.md`, `plan.md`, `task.md`.
- **Archivos modificados (2):** `specs/README.md`, `memoria.md`.
- **Contenido:** Contratos NEXUM-E038 (`GET` listado de metas activas/completadas, `totalSaved`, porcentaje visual máximo 100%), E039 (`POST` crear con emoji, `targetAmount`, `initialSaved`, fecha límite), E040 (`GET /{goalId}` detalle).
- **Verificación:** Trazabilidad formal requisito → plan → tarea.
- **Pruebas Gradle:** `NO EJECUTADAS` — fase puramente documental.
- **Pendiente:** mandato humano para la Fase B.

## 35. Evidencia — Implementación y verificación de `010-base-android` (2026-11-15)
- **Fecha:** 2026-11-15 · **Mandato:** autorización explícita para implementar y verificar `010-base-android` como primera unidad atómica de arquitectura base.
- **Alcance:** ratificación de la matriz de versiones y herramientas (`M010-R01`), comprobación de custodia y reglas de ignorado de secretos/archivos locales en `.gitignore` (`M010-R02`), y ejecución reproducible de compilación, análisis estático y pruebas unitarias (`M010-R03`).
- **Entorno:** Windows 11 · JAVA_HOME = `C:\Users\demon\AppData\Local\Programs\Android Studio\jbr` (OpenJDK 21.0.10) · Gradle Wrapper 9.5.0 · AGP 9.3.3 · Kotlin 2.2.10 · Compose BOM 2026.02.01 · compileSdk 36 (minor 1) · minSdk 26 · targetSdk 36 · Java 11 source/target compatibility.
- **Comandos y resultados reales:**
  - `git check-ignore -v local.properties release.jks release.keystore .gradle/ build/ app/build/` → comprobado que `local.properties`, llaves `.jks`/`.keystore`, directorios `.gradle` y carpetas `build/` están debidamente ignorados por `.gitignore` y `app/.gitignore`. `git status -s` limpio.
  - `.\gradlew.bat testDebugUnitTest` → **BUILD SUCCESSFUL** in 3m 15s · 51 tests unitarios ejecutados · 0 fallos · 100% éxito (`AuthValidatorTest` 19, `LoginViewModelTest` 9, `MockAuthApiTest` 11, `RegisterViewModelTest` 11, `ExampleUnitTest` 1).
  - `.\gradlew.bat assembleDebug` → **BUILD SUCCESSFUL** in 1m 20s · 36 tareas accionables (4 ejecutadas, 32 up-to-date) · APK debug generado correctamente.
  - `.\gradlew.bat lintDebug` → **BUILD SUCCESSFUL** in 2m 58s · 0 errores · Reportes generados en `app/build/reports/lint-results-debug.html`.
- **Archivos verificados:** `gradle/wrapper/gradle-wrapper.properties`, `gradle/libs.versions.toml`, `build.gradle.kts`, `app/build.gradle.kts`, `.gitignore`, `app/.gitignore`.
- **Archivos modificados:** `specs/010-base-android/task.md` (3 tareas marcadas `[x]` con evidencia), `specs/README.md` (progreso actualizado para `010-base-android`), `memoria.md` (decisión M-D10, cierre de M-P01 y esta sección).
- **Decisiones ratificadas:** M-D10 (matriz técnica base ratificada formalmente).
- **Limitaciones y pendientes:**
  - Pruebas instrumentadas / emulador: no ejecutadas (sin dispositivo físico ni emulador conectado en sesión headless).
  - `git push`: no ejecutado (requiere autorización explícita independiente).
  - Siguiente paso según dependencias: [`020-nucleo-mvi`](specs/020-nucleo-mvi/spec.md) (depende de `010-base-android`).

## 36. Evidencia — Implementación y verificación de `020-nucleo-mvi` (2026-11-15)
- **Fecha:** 2026-11-15 · **Mandato:** autorización explícita para implementar y verificar `020-nucleo-mvi`.
- **Alcance:** abstracción mínima de estado inmutable (`UiState`), intenciones explícitas (`UiIntent`), efectos efímeros (`UiEffect`) y reductor funcional puro (`Reducer<S, I>`) (`M020-R01`); clase base `MviViewModel` con flujo unidireccional desacoplada de pantallas y de finanzas (`M020-R02`); separación estricta entre estado durable observable (`StateFlow`) y eventos efímeros de disparo único sin repetición (`SharedFlow`, `replay = 0`) (`M020-R03`).
- **Entorno:** Windows 11 · JAVA_HOME = `C:\Users\demon\AppData\Local\Programs\Android Studio\jbr` (OpenJDK 21.0.10) · Gradle Wrapper 9.5.0 · AGP 9.3.3 · Kotlin 2.2.10 · Compose BOM 2026.02.01.
- **Comandos y resultados reales:**
  - `.\gradlew.bat testDebugUnitTest` → **BUILD SUCCESSFUL** in 1m 11s · 57 tests unitarios ejecutados (6 nuevos de `MviCoreTest`) · 0 fallos · 100% éxito (`MviCoreTest` 6, `AuthValidatorTest` 19, `LoginViewModelTest` 9, `MockAuthApiTest` 11, `RegisterViewModelTest` 11, `ExampleUnitTest` 1).
  - `.\gradlew.bat assembleDebug` → **BUILD SUCCESSFUL** in 2m 36s · 46 tareas accionables (12 ejecutadas, 34 up-to-date) · APK debug generado.
  - `.\gradlew.bat lintDebug` → **BUILD SUCCESSFUL** · 0 errores.
- **Archivos creados (3):**
  - `app/src/main/java/mx/nexum/app/core/mvi/MviContracts.kt` (interfaces `UiState`, `UiIntent`, `UiEffect`, `Reducer`).
  - `app/src/main/java/mx/nexum/app/core/mvi/MviViewModel.kt` (ViewModel MVI base con `StateFlow` y `SharedFlow`).
  - `app/src/test/java/mx/nexum/app/core/mvi/MviCoreTest.kt` (6 pruebas sintéticas de inmutabilidad, UDF, acumuladores y efectos one-shot).
- **Archivos modificados (2):** `specs/020-nucleo-mvi/task.md` (3 tareas marcadas `[x]`), `specs/README.md` (progreso actualizado para `020-nucleo-mvi`).
- **Limitaciones y pendientes:**
  - Sin pruebas instrumentadas/emulador.
  - `git push`: no ejecutado (requiere autorización explícita independiente).
  - Siguiente paso según dependencias: [`030-di-navegacion-ui`](specs/030-di-navegacion-ui/spec.md) y [`040-cliente-http-contratos`](specs/040-cliente-http-contratos/spec.md) (dependen de `020-nucleo-mvi`).

## 37. Evidencia — Implementación y verificación de `030-di-navegacion-ui` (2026-11-15)
- **Fecha:** 2026-11-15 · **Mandato:** autorización explícita para implementar y verificar `030-di-navegacion-ui`.
- **Alcance:** diseño e implementación del contenedor de inyección de dependencias `AppContainer` y `DefaultAppContainer` para sustitución limpia de dobles en pruebas (`M030-R01`); abstracción de navegación desacoplada `AppDestination`, `TechnicalDestination` y coordinador `SimpleNavigator` (`M030-R02`); shell UI composable Material 3 `NexumAppShell` con accesibilidad (`contentDescription`), Scaffold y aislamiento de red en la interfaz gráfica (`M030-R03`).
- **Entorno:** Windows 11 · JAVA_HOME = `C:\Users\demon\AppData\Local\Programs\Android Studio\jbr` (OpenJDK 21.0.10) · Gradle Wrapper 9.5.0 · AGP 9.3.3 · Kotlin 2.2.10 · Compose BOM 2026.02.01.
- **Comandos y resultados reales:**
  - `.\gradlew.bat testDebugUnitTest` → **BUILD SUCCESSFUL** in 1m 12s · 64 tests unitarios ejecutados (7 nuevos entre `AppContainerTest` y `AppNavigatorTest`) · 0 fallos · 100% éxito (`AppContainerTest` 2, `AppNavigatorTest` 5, `MviCoreTest` 6, `AuthValidatorTest` 19, `LoginViewModelTest` 9, `MockAuthApiTest` 11, `RegisterViewModelTest` 11, `ExampleUnitTest` 1).
  - `.\gradlew.bat assembleDebug` → **BUILD SUCCESSFUL** in 2m 35s · 46 tareas accionables (12 ejecutadas, 34 up-to-date) · APK debug generado.
  - `.\gradlew.bat lintDebug` → **BUILD SUCCESSFUL** · 0 errores.
- **Archivos creados (5):**
  - `app/src/main/java/mx/nexum/app/core/di/AppContainer.kt` (interfaz `AppContainer` e implementación `DefaultAppContainer`).
  - `app/src/main/java/mx/nexum/app/core/navigation/NavigationContracts.kt` (contratos `AppDestination`, `TechnicalDestination`, `AppNavigator`, `SimpleNavigator`).
  - `app/src/main/java/mx/nexum/app/core/ui/NexumAppShell.kt` (`NexumAppShell` en Compose con Material 3 y accesibilidad).
  - `app/src/test/java/mx/nexum/app/core/di/AppContainerTest.kt` (2 pruebas de inyección y sustitución de dobles).
  - `app/src/test/java/mx/nexum/app/core/navigation/AppNavigatorTest.kt` (5 pruebas de pila de navegación y enrutamiento UDF).
- **Archivos modificados (2):** `specs/030-di-navegacion-ui/task.md` (3 tareas marcadas `[x]`), `specs/README.md` (progreso actualizado para `030-di-navegacion-ui`).
- **Decisiones ratificadas:** M-D11 (DI manual y navegación desacoplada).
- **Limitaciones y pendientes:**
  - Sin pruebas instrumentadas/emulador.
  - `git push`: no ejecutado (requiere autorización explícita independiente).
  - Siguiente paso según dependencias: [`040-cliente-http-contratos`](specs/040-cliente-http-contratos/spec.md) (depende de `020-nucleo-mvi`).

## 38. Evidencia — Implementación y verificación de `040-cliente-http-contratos` (2026-11-15)
- **Fecha:** 2026-11-15 · **Mandato:** autorización explícita para implementar y verificar `040-cliente-http-contratos`.
- **Alcance:** modelado canónico de errores HTTP e infraestructura (`ApiErrorDetail`, `ApiErrorResponse`, `HttpErrorType`, `NetworkErrorType`, `ApiResult<T>`) asegurando que fallos nunca generen éxito simulado (`M040-R01`); forzado de TLS/HTTPS mediante `network_security_config.xml` enlazado en `AndroidManifest.xml` y adaptador simulable `SimulatedHttpAdapter` (`M040-R02`); adaptador seguro `safeApiCall` que procesa deserialización Gson, códigos 400/401/403/404/409/422/429 (extrayendo cabecera `Retry-After`) y 5xx, así como captura de `SocketTimeoutException`, `UnknownHostException` y `JsonSyntaxException` (`M040-R03`).
- **Entorno:** Windows 11 · JAVA_HOME = `C:\Users\demon\AppData\Local\Programs\Android Studio\jbr` (OpenJDK 21.0.10) · Gradle Wrapper 9.5.0 · AGP 9.3.3 · Kotlin 2.2.10 · Compose BOM 2026.02.01.
- **Comandos y resultados reales:**
  - `.\gradlew.bat testDebugUnitTest` → **BUILD SUCCESSFUL** in 1m 42s · 75 tests unitarios ejecutados (11 nuevos de `HttpClientAdapterTest`) · 0 fallos · 100% éxito (`HttpClientAdapterTest` 11, `AppContainerTest` 2, `AppNavigatorTest` 5, `MviCoreTest` 6, `AuthValidatorTest` 19, `LoginViewModelTest` 9, `MockAuthApiTest` 11, `RegisterViewModelTest` 11, `ExampleUnitTest` 1).
  - `.\gradlew.bat assembleDebug` → **BUILD SUCCESSFUL** in 2m 48s · 46 tareas accionables (12 ejecutadas, 34 up-to-date) · APK debug generado.
  - `.\gradlew.bat lintDebug` → **BUILD SUCCESSFUL** · 0 errores.
- **Archivos creados (5):**
  - `app/src/main/res/xml/network_security_config.xml` (configuración de seguridad de red con TLS/HTTPS forzado).
  - `app/src/main/java/mx/nexum/app/core/network/HttpContracts.kt` (modelos de error y envoltorio `ApiResult`).
  - `app/src/main/java/mx/nexum/app/core/network/SafeApiCall.kt` (ejecutor seguro de llamadas de red con captura de excepciones).
  - `app/src/main/java/mx/nexum/app/core/network/SimulatedHttpAdapter.kt` (adaptador simulable para pruebas).
  - `app/src/test/java/mx/nexum/app/core/network/HttpClientAdapterTest.kt` (11 pruebas unitarias de HTTP, timeout, parsing y errores).
- **Archivos modificados (3):** `app/src/main/AndroidManifest.xml` (+`android:networkSecurityConfig`), `specs/040-cliente-http-contratos/task.md` (3 tareas marcadas `[x]`), `specs/README.md` (progreso actualizado para `040-cliente-http-contratos`).
- **Decisiones ratificadas:** M-D12 (adaptadores HTTP, contrato de errores y TLS), cierre de M-P02.
- **Limitaciones y pendientes:**
  - Sin pruebas instrumentadas/emulador.
  - `git push`: no ejecutado (requiere autorización explícita independiente).
  - Siguiente paso según dependencias: [`050-sesion-credenciales`](specs/050-sesion-credenciales/spec.md) (depende de `040-cliente-http-contratos`).

## 39. Evidencia — Implementación y verificación de `060-cache-offline` (2026-11-17)
- **Fecha:** 2026-11-17 · **Mandato:** autorización explícita para implementar y verificar `060-cache-offline`.
- **Alcance:** modelado y contratos técnicos de caché local y sincronización offline (`SyncStatus`, `CacheEntry<T>`, `CacheResult<T>`, `IdempotentOperation<T>`, `CacheStorage<T>`) asegurando aislamiento estricto por usuario y respeto riguroso de TTL e invalidación (`M060-R01`); distinción explícita e inequívoca entre estados de sincronización (`CONFIRMED`, `PENDING`, `STALE`), evitando presentar operaciones pendientes como definitivas (`M060-R02`); cola de operaciones pendientes con clave de idempotencia (`idempotencyKey`), deduplicación garantizada, registro de reintentos y actualización de estado (`M060-R03`); integración desacoplada en `AppContainer` y `DefaultAppContainer` sin agregar librerías externas fuera de `libs.versions.toml`.
- **Entorno:** Windows 11 · JAVA_HOME = `C:\Users\demon\AppData\Local\Programs\Android Studio\jbr` (OpenJDK 21.0.10) · Gradle Wrapper 9.5.0 · AGP 9.3.3 · Kotlin 2.2.10 · Compose BOM 2026.02.01.
- **Comandos y resultados reales:**
  - `.\gradlew.bat testDebugUnitTest` → **BUILD SUCCESSFUL** in 1m 39s · 88 tests unitarios ejecutados (10 nuevos de `OfflineCacheTest`, 2 actualizados en `AppContainerTest`) · 0 fallos · 100% éxito (`OfflineCacheTest` 10, `HttpClientAdapterTest` 11, `AppContainerTest` 2, `AppNavigatorTest` 5, `MviCoreTest` 6, `SessionManagerTest` 3, `AuthValidatorTest` 19, `LoginViewModelTest` 9, `MockAuthApiTest` 11, `RegisterViewModelTest` 11, `ExampleUnitTest` 1).
  - `.\gradlew.bat assembleDebug` → **BUILD SUCCESSFUL** in 49s · 36 tareas accionables (4 ejecutadas, 32 up-to-date) · APK debug generado.
- **Archivos creados (4):**
  - `app/src/main/java/mx/nexum/app/core/cache/CacheContracts.kt` (contratos `SyncStatus`, `CacheEntry`, `CacheResult`, `IdempotentOperation`, `CacheStorage`).
  - `app/src/main/java/mx/nexum/app/core/cache/InMemoryCacheStorage.kt` (almacenamiento en memoria con particionado concurrente por `userId`).
  - `app/src/main/java/mx/nexum/app/core/cache/OfflineCacheManager.kt` (gestor de caché, validación TTL, encolado idempotente y deduplicación).
  - `app/src/test/java/mx/nexum/app/core/cache/OfflineCacheTest.kt` (10 pruebas unitarias de aislamiento, expiración, estados y reintentos idempotentes).
- **Archivos modificados (4):**
  - `app/src/main/java/mx/nexum/app/core/di/AppContainer.kt` (incorporación de `cacheManager: OfflineCacheManager` en `AppContainer` y `DefaultAppContainer`).
  - `app/src/test/java/mx/nexum/app/core/di/AppContainerTest.kt` (pruebas de inyección y singleton de `cacheManager`).
  - `specs/060-cache-offline/task.md` (3 tareas marcadas `[x]` con evidencia y cierre).
  - `specs/README.md` (progreso actualizado para `060-cache-offline` y conteo de tests a 88 en verde).
- **Decisiones ratificadas:** M-D13 (arquitectura de caché técnica y sincronización offline sin dependencias no aprobadas).
- **Limitaciones y pendientes:**
  - Sin pruebas instrumentadas/emulador.
  - Persistencia física en SQLite/Room condicional a decisión futura cuando se requiera base de datos local en disco.
  - `git push`: no ejecutado (requiere autorización explícita independiente).
  - Siguiente paso según dependencias: [`070-permisos-privacidad-accesibilidad`](specs/070-permisos-privacidad-accesibilidad/spec.md) (depende de `030-di-navegacion-ui`).

## 40. Evidencia — Implementación y verificación de `070-permisos-privacidad-accesibilidad` (2026-11-17)
- **Fecha:** 2026-11-17 · **Mandato:** autorización explícita para implementar y verificar `070-permisos-privacidad-accesibilidad`.
- **Alcance:** auditoría y configuración de permisos mínimos en `AndroidManifest.xml` (únicamente `INTERNET`, sin solicitud de `RECORD_AUDIO` ni `POST_NOTIFICATIONS` prematuras) y transporte seguro en `network_security_config.xml` (texto claro deshabilitado por defecto y protección del dominio de la política de privacidad `nexumpr.github.io`) (`M070-R01`, `M070-R03`); diseño de componentes y utilidades accesibles en Material 3 (`AccessibilityConstants.MinTouchTargetSize = 48.dp`, `AccessibleButton`, `AccessibleIconButton`, `PermissionRationaleCard`, `PrivacyPolicyBanner`) con semántica y roles accesibles para lectores de pantalla (`M070-R02`); contratos y políticas de privacidad en `PrivacyContracts.kt` (`PermissionStatus`, `AlternativeInputMode`, `PermissionFallbackHandler`, `PrivacyPolicyConfig` con URL oficial `https://nexumpr.github.io/nexum-privacidad/` y sanitización de credenciales/tokens en registros) (`M070-R01`, `M070-R03`).
- **Entorno:** Windows 11 · JAVA_HOME = `C:\Users\demon\AppData\Local\Programs\Android Studio\jbr` (OpenJDK 21.0.10) · Gradle Wrapper 9.5.0 · AGP 9.3.3 · Kotlin 2.2.10 · Compose BOM 2026.02.01.
- **Comandos y resultados reales:**
  - `.\gradlew.bat lintDebug` → **BUILD SUCCESSFUL** in 2m 59s · 0 errores.
  - `.\gradlew.bat testDebugUnitTest` → **BUILD SUCCESSFUL** in 1m 24s · 95 tests unitarios ejecutados (7 nuevos de `PrivacyAndPermissionsTest`) · 0 fallos · 100% éxito (`PrivacyAndPermissionsTest` 7, `OfflineCacheTest` 10, `HttpClientAdapterTest` 11, `AppContainerTest` 2, `AppNavigatorTest` 5, `MviCoreTest` 6, `SessionManagerTest` 3, `AuthValidatorTest` 19, `LoginViewModelTest` 9, `MockAuthApiTest` 11, `RegisterViewModelTest` 11, `ExampleUnitTest` 1).
  - `.\gradlew.bat assembleDebug` → **BUILD SUCCESSFUL** in 24s · 36 tareas accionables (4 ejecutadas, 32 up-to-date) · APK debug generado.
- **Archivos creados (3):**
  - `app/src/main/java/mx/nexum/app/core/privacy/PrivacyContracts.kt` (contratos `PermissionStatus`, `AlternativeInputMode`, `PermissionFallbackHandler`, `PrivacyPolicyConfig`).
  - `app/src/main/java/mx/nexum/app/core/ui/AccessibleComponents.kt` (componentes accesibles Material 3: `AccessibleButton`, `AccessibleIconButton`, `PermissionRationaleCard`, `PrivacyPolicyBanner`).
  - `app/src/test/java/mx/nexum/app/core/privacy/PrivacyAndPermissionsTest.kt` (7 pruebas unitarias de fallback de permisos, accesibilidad 48dp, sanitización y auditoría de manifiesto / seguridad de red).
- **Archivos modificados (4):**
  - `app/src/main/res/xml/network_security_config.xml` (inclusión de dominio `nexumpr.github.io` con cleartext deshabilitado).
  - `specs/070-permisos-privacidad-accesibilidad/task.md` (3 tareas marcadas `[x]` con evidencia y cierre).
  - `specs/README.md` (progreso actualizado para `070-permisos-privacidad-accesibilidad` y conteo de tests a 95 en verde).
  - `memoria.md` (decisión M-D14, actualización M-P05 y esta sección).
- **Decisiones ratificadas:** M-D14 (permisos mínimos en manifiesto, accesibilidad 48dp y privacidad protegida).
- **Limitaciones y pendientes:**
  - Pruebas instrumentadas / emulador: no ejecutadas (sin dispositivo físico ni emulador conectado en sesión headless).
  - Funcionalidad de voz/grabación de audio y notificaciones push pospuestas hasta autorización explícita de sus specs funcionales.
  - `git push`: no ejecutado (requiere autorización explícita independiente).
  - Siguiente paso según dependencias: [`080-pruebas-mvi-compose`](specs/080-pruebas-mvi-compose/spec.md) (depende de `020-nucleo-mvi` y `030-di-navegacion-ui`).

## 41. Evidencia — Implementación y verificación de `080-pruebas-mvi-compose` (2026-11-17)
- **Fecha:** 2026-11-17 · **Mandato:** autorización explícita para implementar y verificar `080-pruebas-mvi-compose`.
- **Alcance:** diseño e implementación de fixtures con datos estrictamente sintéticos sin tocar APIs remotas ni datos financieros (`TestFixtures.kt`, `FakeTokenStorage`, `FakeCredentialStorage`) (`M080-R01`, `M080-R02`); pruebas de integración de transiciones MVI (`Idle`, `Loading`, `Content`, `Empty`, `Error`, `Offline`) y efectos efímeros (`MviStateIntegrationTest.kt`) garantizando que eventos efímeros `replay = 0` no se dupliquen tras recomposición (`M080-R01`, `M080-R03`); suite de pruebas de UI instrumentadas en Compose (`NexumAppShellComposeTest.kt`) con `createComposeRule()` validando jerarquía de componentes accesibles y unívocos clics en Material 3 (`M080-R02`, `M080-R03`).
- **Entorno:** Windows 11 · JAVA_HOME = `C:\Users\demon\AppData\Local\Programs\Android Studio\jbr` (OpenJDK 21.0.10) · Gradle Wrapper 9.5.0 · AGP 9.3.3 · Kotlin 2.2.10 · Compose BOM 2026.02.01 · compileSdk 36 · targetSdk 36 · minSdk 26.
- **Comandos y resultados reales:**
  - `.\gradlew.bat testDebugUnitTest` → **BUILD SUCCESSFUL** in 37s · 101 tests unitarios ejecutados (6 nuevos de `MviStateIntegrationTest`) · 0 fallos · 100% éxito (`MviStateIntegrationTest` 6, `PrivacyAndPermissionsTest` 7, `OfflineCacheTest` 10, `HttpClientAdapterTest` 11, `AppContainerTest` 2, `AppNavigatorTest` 5, `MviCoreTest` 6, `SessionManagerTest` 3, `AuthValidatorTest` 19, `LoginViewModelTest` 9, `MockAuthApiTest` 11, `RegisterViewModelTest` 11, `ExampleUnitTest` 1).
  - `.\gradlew.bat lintDebug` → **BUILD SUCCESSFUL** in 37s · 0 errores.
  - `.\gradlew.bat assembleDebug` → **BUILD SUCCESSFUL** in 6s · 36 tareas accionables (36 up-to-date) · APK debug generado.
  - `connectedDebugAndroidTest` → `NO EJECUTADO` (documentado con causa: runner headless sin dispositivo físico ni emulador Android conectado según `adb devices`).
- **Archivos creados (3):**
  - `app/src/test/java/mx/nexum/app/core/testing/TestFixtures.kt` (fixtures sintéticos: `syntheticUser`, `syntheticSession`, `syntheticValidationErrorResponse`, `FakeTokenStorage`, `FakeCredentialStorage`).
  - `app/src/test/java/mx/nexum/app/core/testing/MviStateIntegrationTest.kt` (6 pruebas unitarias de estados MVI: carga, contenido, vacío, error, offline y no repetición de efectos efímeros).
  - `app/src/androidTest/java/mx/nexum/app/core/ui/NexumAppShellComposeTest.kt` (pruebas instrumentadas de Compose con `createComposeRule()` para accesibilidad y no duplicación en `NexumAppShell`).
- **Archivos modificados (3):**
  - `specs/080-pruebas-mvi-compose/task.md` (3 tareas marcadas `[x]` con evidencia real y cierre).
  - `specs/README.md` (progreso actualizado para `080-pruebas-mvi-compose` y conteo de tests a 101 en verde).
  - `memoria.md` (decisión M-D15 y esta sección).
- **Decisiones ratificadas:** M-D15 (suite de pruebas MVI desacoplada, fixtures sintéticos y separación de suites de prueba).
- **Limitaciones y pendientes:**
  - Pruebas instrumentadas / emulador: `connectedDebugAndroidTest` queda en `NO EJECUTADO` por falta de dispositivo físico/emulador conectado.
  - Sin medición de cobertura de código (no inventar porcentajes sin herramienta de cobertura aprobada en el proyecto).
  - `git push`: no ejecutado (requiere autorización explícita independiente).
  - Siguiente paso según dependencias: [`090-devsecops-android`](specs/090-devsecops-android/spec.md) (depende de `010-base-android`) y [`100-ci-versiones-android`](specs/100-ci-versiones-android/spec.md).

## 42. Evidencia — Implementación y verificación de `090-devsecops-android` (2026-11-17)
- **Fecha:** 2026-11-17 · **Mandato:** autorización explícita para implementar y verificar `090-devsecops-android`.
- **Alcance:** diseño e implementación de la estrategia de quality & security gates progresivos en 3 niveles (Local/Pre-commit, PR/CI, Release) (`M090-R01`, `N090-P01`); gobernanza de severidades de Android Lint vía `app/lint.xml` forzando reglas de seguridad críticas como `fatal` (`BadHostnameVerifier`, `NetworkSecurityConfig`, `HardcodedDebugMode`, `InsecureBaseConfiguration`, `TrustAllX509TrustManager`, etc.) (`M090-R02`, `N090-P02`); suite automatizada de seguridad estática `DevSecOpsVerificationTest.kt` evaluando cero secretos en código (regex AWS, claves privadas PEM, tokens), verificación de `network_security_config.xml` (tráfico en texto claro deshabilitado) y verificación de `AndroidManifest.xml` (únicamente `INTERNET`, sin permisos invasivos) con pruebas negativas explícitas (`M090-R01`, `M090-R02`); matriz de clasificación de hallazgos (P0..P3), SLAs de remediación y gobernanza de excepciones temporales (`M090-R03`, `N090-P03`).
- **Entorno:** Windows 11 · JAVA_HOME = `C:\Users\demon\AppData\Local\Programs\Android Studio\jbr` (OpenJDK 21.0.10) · Gradle Wrapper 9.5.0 · AGP 9.3.3 · Kotlin 2.2.10 · Compose BOM 2026.02.01 · compileSdk 36 · targetSdk 36 · minSdk 26.
- **Comandos y resultados reales:**
  - `.\gradlew.bat testDebugUnitTest` → **BUILD SUCCESSFUL** in 59s · 109 tests unitarios ejecutados (8 nuevos de `DevSecOpsVerificationTest`) · 0 fallos · 100% éxito (`DevSecOpsVerificationTest` 8, `MviStateIntegrationTest` 6, `PrivacyAndPermissionsTest` 7, `OfflineCacheTest` 10, `HttpClientAdapterTest` 11, `AppContainerTest` 2, `AppNavigatorTest` 5, `MviCoreTest` 6, `SessionManagerTest` 3, `AuthValidatorTest` 19, `LoginViewModelTest` 9, `MockAuthApiTest` 11, `RegisterViewModelTest` 11, `ExampleUnitTest` 1).
  - `.\gradlew.bat lintDebug` → **BUILD SUCCESSFUL** in 1m 36s · 0 errores (reportes SARIF y HTML generados en `app/build/reports/`).
  - `.\gradlew.bat assembleDebug` → **BUILD SUCCESSFUL** in 5s · 36 tareas accionables (36 up-to-date) · APK debug generado.
  - `gitleaks` → `NO DISPONIBLE EN PATH LOCAL` (confirmado mediante `Get-Command gitleaks`, código 1; suplido de forma reproducible por la suite `DevSecOpsVerificationTest.kt` sin dependencias externas ni Docker).
- **Archivos creados (2):**
  - `app/lint.xml` (gobernanza de Android Lint forzando reglas críticas de seguridad como `fatal`).
  - `app/src/test/java/mx/nexum/app/core/security/DevSecOpsVerificationTest.kt` (8 pruebas unitarias de auditoría estática de secretos, manifiesto, seguridad de red y escenarios negativos).
- **Archivos modificados (3):**
  - `specs/090-devsecops-android/task.md` (3 tareas marcadas `[x]` con evidencia real y cierre).
  - `specs/README.md` (progreso actualizado para `090-devsecops-android` y conteo de tests a 109 en verde).
  - `memoria.md` (decisión M-D16 y esta sección).
- **Decisiones ratificadas:** M-D16 (arquitectura DevSecOps Android, gates progresivos, matriz de severidades y gobernanza de excepciones sin dependencias externas).
- **Limitaciones y pendientes:**
  - Herramientas externas (Detekt, CycloneDX) evaluadas y dejadas como propuestas formales sin modificar `libs.versions.toml`.
  - `git push`: no ejecutado (requiere autorización explícita independiente).
  - Siguiente paso según dependencias: [`100-ci-versiones-android`](specs/100-ci-versiones-android/spec.md) (depende de `080-pruebas-mvi-compose` y `090-devsecops-android`).

## 43. Evidencia — Implementación y verificación de `100-ci-versiones-android` (2026-11-17)
- **Fecha:** 2026-11-17 · **Mandato:** autorización explícita para implementar y verificar `100-ci-versiones-android`.
- **Alcance:** diseño e implementación del pipeline de CI reproducible en GitHub Actions (`.github/workflows/android-ci.yml`) con permisos mínimos de solo lectura (`permissions: contents: read`) (`M100-R01`, `N100-P02`); exclusión absoluta de secretos de firma de release (`keystore`, contraseñas) y de tareas de despliegue a Google Play o canales externos (`M100-R02`, `M100-R03`); formalización y verificación del esquema de versionado determinista (`versionCode = 2` local, `100 + GITHUB_RUN_NUMBER` en CI) y matriz SDK ratificada (`minSdk = 26`, `targetSdk = 36`, `compileSdk = 36`, JDK 21) (`M100-R01`, `N100-P01`); suite automatizada de pruebas `CiVersioningVerificationTest.kt` validando determinismo de versión, permisos mínimos del pipeline y escenarios negativos contra inyección de secretos o permisos excesivos (`M100-R01`, `M100-R02`); recolección y aislamiento de reportes de Lint (SARIF/HTML), tests JUnit y APK de depuración sin firma (`M100-R03`, `N100-P03`).
- **Entorno:** Windows 11 · JAVA_HOME = `C:\Users\demon\AppData\Local\Programs\Android Studio\jbr` (OpenJDK 21.0.10) · Gradle Wrapper 9.5.0 · AGP 9.3.3 · Kotlin 2.2.10 · Compose BOM 2026.02.01 · compileSdk 36 · targetSdk 36 · minSdk 26.
- **Comandos y resultados reales:**
  - `.\gradlew.bat testDebugUnitTest` → **BUILD SUCCESSFUL** in 40s · 115 tests unitarios ejecutados (6 nuevos de `CiVersioningVerificationTest`) · 0 fallos · 100% éxito (`CiVersioningVerificationTest` 6, `DevSecOpsVerificationTest` 8, `MviStateIntegrationTest` 6, `PrivacyAndPermissionsTest` 7, `OfflineCacheTest` 10, `HttpClientAdapterTest` 11, `AppContainerTest` 2, `AppNavigatorTest` 5, `MviCoreTest` 6, `SessionManagerTest` 3, `AuthValidatorTest` 19, `LoginViewModelTest` 9, `MockAuthApiTest` 11, `RegisterViewModelTest` 11, `ExampleUnitTest` 1).
  - `.\gradlew.bat lintDebug` → **BUILD SUCCESSFUL** in 1m 02s · 0 errores (reportes SARIF y HTML actualizados en `app/build/reports/`).
  - `.\gradlew.bat assembleDebug` → **BUILD SUCCESSFUL** in 7s · 36 tareas accionables (36 up-to-date) · APK debug generado limpiamente.
- **Archivos creados (2):**
  - `.github/workflows/android-ci.yml` (workflow de CI de solo lectura con JDK 21, `setup-gradle@v4`, ejecución de gates de Lint/Tests y generación de APK debug sin firma).
  - `app/src/test/java/mx/nexum/app/core/ci/CiVersioningVerificationTest.kt` (6 pruebas unitarias de cálculo de versionado determinista, matriz SDK, auditoría de permisos de CI y escenarios negativos).
- **Archivos modificados (3):**
  - `specs/100-ci-versiones-android/task.md` (3 tareas marcadas `[x]` con evidencia real y cierre).
  - `specs/README.md` (progreso actualizado para `100-ci-versiones-android` y conteo de tests a 115 en verde).
  - `memoria.md` (decisión M-D17 y esta sección).
- **Decisiones ratificadas:** M-D17 (pipeline CI de solo lectura, versionado determinista, sin secretos de firma embebidos).
- **Limitaciones y pendientes:**
  - Sin publicación externa a Google Play (pospuesta para `110-distribucion-google-play` / `151-github-actions` bajo autorización explícita independiente).
  - `git push`: no ejecutado (requiere autorización explícita independiente).
  - Siguiente paso según dependencias: [`110-distribucion-google-play`](specs/110-distribucion-google-play/spec.md) (depende de `100-ci-versiones-android`).

## 44. Evidencia — Documentación y verificación de `110-distribucion-google-play` (2026-11-17)
- **Fecha:** 2026-11-17 · **Mandato:** solicitud explícita de ejecutar `110-distribucion-google-play` con prohibición de publicar, firmar con llaves reales, pagar trámites, usar Docker, tocar otros repositorios o hacer push.
- **Alcance ejecutado:** documentación de gobierno de cuenta/firma (`M110-R01`, `N110-P01`, `N110-T01`), checklist de privacidad y calidad (`M110-R02`, `N110-P02`, `N110-T02`) y diseño de release/rollback (`M110-R03`, `N110-P03`, `N110-T03`). No se modificaron Gradle, workflows, manifiesto ni dependencias.
- **Entorno:** Windows/PowerShell 5.1 · Gradle Wrapper con caché de configuración reutilizada · sin compilación release · sin credenciales ni acceso a Play Console.
- **Archivos creados (3):**
  - `specs/110-distribucion-google-play/release-governance.md` (matriz de roles, registro administrativo/costos, política de firma y cinco decisiones pendientes `P110-D01…D05`).
  - `specs/110-distribucion-google-play/play-prepublication-checklist.md` (controles `CHK-P01…P08`, `CHK-A01…A09` y `CHK-H01…H04` con estado real).
  - `specs/110-distribucion-google-play/release-rollback-plan.md` (pipeline manual propuesto, compuertas, detención, promoción/retirada y reversibilidad).
- **Archivos modificados (3):**
  - `specs/110-distribucion-google-play/task.md` (tareas marcadas `[x]` solo por documentación y validación documental ejecutadas; ratificación humana sigue pendiente).
  - `specs/README.md` (progreso de esta unidad).
  - `memoria.md` (esta sección).
- **Comandos y resultados reales:**
  - `git status --short` → 3 archivos nuevos sin seguimiento; sin modificaciones previas en archivos versionados.
  - `git diff --check` → sin salida, sin errores de whitespace en el diff versionado.
  - `git grep -n -E 'r0adkll/upload-google-play|serviceAccountJsonPlainText|PLAY_SERVICE_ACCOUNT_JSON|ANDROID_KEYSTORE_BASE64' -- .github/workflows` → 7 coincidencias, todas en `.github/workflows/android-deploy.yml:42,48,49,53,100,102`; confirma riesgo preexistente. Archivo **no modificado ni ejecutado**.
  - `git grep -n -I -E 'BEGIN [A-Z ]*PRIVATE KEY|AKIA[0-9A-Z]{16}|gh[pousr]_[A-Za-z0-9_]{36,255}' -- .` → 2 coincidencias sintéticas en `DevSecOpsVerificationTest.kt:124,131`; sin secretos reales detectados.
  - `git check-ignore -v app/upload-key.jks app/release.pepk` → solo `.gitignore:16` ignora `*.jks`; `*.pepk` no aparece ignorado. `Test-Path app/proguard-rules.pro` → `False`.
  - `git grep -n -E 'applicationId|optimization|enable = false|proguard|mapping' -- app/build.gradle.kts` → `applicationId = "com.nexum.nexum"` (`:24`) y `optimization { enable = false }` (`:64-65`); sin reglas ni `mapping.txt`.
  - `git grep -n 'OFFICIAL_PRIVACY_URL' -- app/src/main` → `PrivacyContracts.kt:55` con `https://nexumpr.github.io/nexum-privacidad/`.
  - `.\gradlew.bat testDebugUnitTest; .\gradlew.bat lintDebug; .\gradlew.bat assembleDebug` → tres `BUILD SUCCESSFUL`; primera pasada de tests `UP-TO-DATE`.
  - `.\gradlew.bat testDebugUnitTest --rerun-tasks` → `BUILD SUCCESSFUL in 1m 57s`, 24 tareas ejecutadas; lectura de XML: 15 suites, 115 tests, 0 failures, 0 errors.
- **No ejecutado:** `bundleRelease` con firma real, generación de llaves, *.pepk, service accounts, subida de AAB/APK, pistas internas/cerradas, revisión humana de firma/consentimiento, trámites/costos, push, merge ni despliegue.
- **Pendientes materiales:** `P110-D01` workflow de deploy preexistente; `P110-D02` `applicationId` canónico; `P110-D03` responsables y aprobadores; `P110-D04` trámites/costos; `P110-D05` ignore de `*.pepk`. CHK-A03/A04 permanecen BLOQUEADOS hasta decidir R8/reglas de desofuscación.
- **Reversibilidad:** eliminar los 3 documentos creados y revertir mediante diff inverso los bloques propios de `task.md`, `specs/README.md` y esta sección; sin reset, push ni rewrite de historial.

## 45. Evidencia — Contratos end-to-end locales de `120-contratos-end-to-end` (2026-11-17)
- **Fecha:** 2026-11-17 · **Mandato:** solicitud explícita de ejecutar `120-contratos-end-to-end`; confirmación de la opción mínima (simulador HTTP en memoria sin nueva dependencia). No se autorizó Backend real, dependencias de mock ni cambios productivos de red.
- **Entorno:** Windows/PowerShell 5.1 · Gradle Wrapper con configuración cacheada · JDK 21 · datos 100% sintéticos · dominio reservado `contract.invalid` · sin red externa, credenciales ni secretos reales.
- **Alcance ejecutado:** `M120-R01/R02/R03`, planes `N120-P01/P02/P03` y tareas `N120-T01/T02/T03`. Se documentó el contrato y se construyeron pruebas JVM deterministas; **no** se cablearon reintentos, timeouts, refresh automático ni DTOs nuevos en producción.
- **Archivos creados (20):**
  - `specs/120-contratos-end-to-end/rest-contract.md` (rutas versionadas, cabeceras, sobre canónico, matriz de responsabilidades y pendientes Backend).
  - `specs/120-contratos-end-to-end/retry-and-fallback-matrix.md` (matriz propuesta de reintentos, `401`, fallback `STALE` e idempotencia).
  - `specs/120-contratos-end-to-end/fixture-catalog.md` (15 fixtures sintéticas y reglas de datos).
  - `app/src/test/java/mx/nexum/app/core/contract/FixtureHttpSimulator.kt` (interceptor OkHttp en memoria; registra método, ruta, cabeceras y `contentType` del cuerpo).
  - `app/src/test/java/mx/nexum/app/core/contract/RestContractTest.kt` (6 pruebas).
  - `app/src/test/java/mx/nexum/app/core/contract/RetryAndFallbackContractTest.kt` (6 pruebas).
  - `app/src/test/java/mx/nexum/app/core/contract/NoSensitiveDataContractTest.kt` (4 pruebas).
  - `app/src/test/resources/contract/` con `health_success.json`, `session_refresh_success.json`, `metadata_success.json`, `unknown_fields_success.json`, `register_success.json`, `error_400.json`, `error_401.json`, `error_403.json`, `error_404.json`, `error_409.json`, `error_422.json`, `error_429.json`, `error_500.json`, `error_503.json` y `malformed.json`.
- **Archivos modificados (3):** `specs/120-contratos-end-to-end/task.md`, `specs/README.md` y esta sección de `memoria.md`. Sin tocar `app/src/main`, Gradle, workflows ni specs de otras unidades.
- **Comandos y resultados reales:**
  - `.\gradlew.bat testDebugUnitTest --rerun-tasks` (primera pasada) → `BUILD FAILED`: 131 tests, 4 fallos por fixtures incorrectas y por `Content-Type` ausente en la capa de interceptor de aplicación.
  - Correcciones aplicadas: `unknown_fields_success.json` pasó a incluir `version`/`generatedAt`; `malformed.json` pasó a tener tipos incompatibles para disparar `JsonSyntaxException`; `RecordedRequest` incorporó `contentType = request.body?.contentType()?.toString()`; se eliminó el warning de `javaClass.classLoader` usando `FixtureHttpSimulator::class.java.classLoader?`.
  - `.\gradlew.bat testDebugUnitTest --rerun-tasks` (final) → `BUILD SUCCESSFUL in 1m 15s`, 24 tareas ejecutadas, sin warnings de compilación.
  - Lectura de XML con PowerShell → `ARCHIVOS=18 TESTS=131 FAILURES=0 ERRORS=0`.
  - `git diff --check` → sin errores de whitespace; único aviso: `specs/110-distribucion-google-play/task.md` convertirá LF a CRLF en el próximo `git add` (heredado de la unidad 110).
  - `git status --short` → cambios pendientes de `110` más los 7 archivos nuevos de `120` (3 documentos, 4 fuentes de test) y `app/src/test/resources/contract/`.
- **Decisiones registradas:** interceptor en memoria en lugar de `MockWebServer`; sin nueva dependencia; `Retry-After` se respeta cuando existe; `401` decide refresh, no reintento directo; sin conectividad decide fallback a caché `STALE`; `400/403/404/409/422`, TLS y JSON inválido se abortan; la cola de idempotencia reutiliza clave y conserva `retryCount`.
- **Riesgos y pendientes materiales:** Backend Go debe ratificar forma de `details` (mapa vs lista), `traceId`/`X-Request-ID`, catálogo de `code`, campos obligatorios, semántica de `409`, `Retry-After`, timeouts y `BASE_URL` por entorno. Existe divergencia real entre `HttpContracts.kt` y `AuthDtos.kt`. No existe `RetryPolicy` productiva: la matriz es solo una tabla de decisión probada. `050` sigue con `task.md` pendiente en el repo aunque se asumió como dependencia previa.
- **No ejecutado:** `MockWebServer`, llamadas a Backend Go, cambios en repositorio Go, `bundleRelease`, firma, publicación, Docker, push, merge ni despliegue.
- **Reversibilidad:** eliminar los 7 archivos nuevos de código/documentos y el directorio de fixtures, y revertir los bloques propios de `task.md`, `specs/README.md` y esta sección; sin reset, push ni rewrite de historial.

## 46. Evidencia — Implementación y verificación de `150-Refresh-Token` (2026-11-19)
- **Fecha:** 2026-11-19 · **Mandato:** autorización explícita para implementar y verificar `150-Refresh-Token` integrando las especificaciones de la guía `specs/Nexum_Guia_Integracion_Android_E001_E011.md` (§5. E003).
- **Alcance ejecutado:**
  - **DTOs y contratos E003 (`M150-R01`, `N150-P01`, `N150-T01`):** Modelos `RefreshRequest` (`refreshToken` obligatorio, `deviceId` opcional), `RefreshResponse` (`accessToken`, `refreshToken`, `tokenType`, `expiresIn`, `sessionId`, `session: SessionIdDto`), DTOs de red (`RefreshRequestDto`, `RefreshResponseDto`), propiedad de conveniencia `resolvedSessionId` soportando payload dual plano y anidado, y `RefreshOutcome(session: Session)`.
  - **Ampliación de interfaces y red (`M150-R01`, `M150-R02`, `M150-R05`, `N150-P02`, `N150-T02`):** `AuthApi.refresh(request: RefreshRequest): RefreshResponse`, `AuthRepository.refreshSession(): AuthResult<RefreshOutcome>`, `AuthApiService.refresh(@Body request: RefreshRequestDto): Response<RefreshResponseDto>`, `RetrofitAuthRepositoryApi.refresh`. Cliente OkHttp dedicado `NetworkModule.authOkHttpClient` para auth pública (sin recursión de autenticación), y `TokenAuthenticator` para peticiones protegidas limitando reintentos a máximo 1 vez y reutilizando tokens ya renovados concurrentemente.
  - **Simulación en `MockAuthApi` (`M150-R02`, `M150-R03`, `M150-R04`, `N150-P03`, `N150-T03`):** Gestión de familias de tokens (`TokenFamily`) y tokens consumidos. Rotación estricta de versión por refresh (`mock-access-vX`, `mock-refresh-vX`), detección de reuso/replay retornando `409 Conflict` e invalidando la familia entera, rechazo con `401 Unauthorized` ante token expirado (`expired_token`) o familia revocada, `503 Service Unavailable` (`service_unavailable_token`) como error temporal reintentable y error de red (`net_error_token`). Validación de `deviceId` consistente.
  - **Lógica de repositorio con Single-Flight Real (`M150-R02`, `M150-R04`, `M150-R05`, `N150-P04`, `N150-T04`):** `AuthRepositoryImpl.refreshSession()` gestionado mediante `CompletableDeferred<AuthResult<RefreshOutcome>>` protegido por `Mutex`. Múltiples corrutinas concurrentes comparten la misma llamada de red en vuelo, evitando replays accidentales por rotación en servidor. Reemplazo atómico de sesión en `TokenStorage` ante `200 OK`. Purga inmediata de `TokenStorage` ante `401` o `409` mapeados a `AuthErrorKind.INVALID_CREDENTIALS` (no reintentable). Errores temporales (`503`, red) preservan la sesión en `TokenStorage` con `retryable = true`.
  - **Navegación de seguridad (`M150-R03`, `N150-P05`, `N150-T05`):** Emisión de `AuthEffect.NavigateToLogin` mediante `AuthRepository.sessionEffects` ante expiración o revocación definitiva de sesión (401/409). Suscripción reactiva en `AuthFlow.kt` para redirigir a `AuthScreen.Login`.
  - **Suite de pruebas unitarias (`M150-R01…R05`, `N150-P06`, `N150-T06`):** 20 nuevas pruebas automatizadas cubriendo contrato DTO, rotación, replay 409, revocación de familia 401, error 503 sin purga, concurrencia real single-flight (5 corrutinas simultáneas = 1 llamada HTTP) y `TokenAuthenticator` OkHttp.
- **Entorno:** Windows 11 · JAVA_HOME = `C:\Users\demon\AppData\Local\Programs\Android Studio\jbr` (OpenJDK 21.0.10) · Gradle Wrapper 9.5.0 · AGP 9.3.3 · Kotlin 2.2.10 · Compose BOM 2026.02.01 · compileSdk 36 · targetSdk 36 · minSdk 26.
- **Comandos y resultados reales:**
  - `.\gradlew.bat testDebugUnitTest` → **BUILD SUCCESSFUL** in 1m 36s · 20 suites · **151 tests unitarios ejecutados (20 nuevos atribuibles a esta unidad)** · 0 fallos · 0 errores · 100% éxito (`AuthRepositoryRefreshTest` 8, `TokenAuthenticatorTest` 5, `MockAuthApiTest` 18 [7 nuevos], `LoginViewModelTest` 9, `RegisterViewModelTest` 11, `AuthValidatorTest` 19, `HttpClientAdapterTest` 11, `OfflineCacheTest` 10, `RestContractTest` 6, `RetryAndFallbackContractTest` 6, `NoSensitiveDataContractTest` 4, `DevSecOpsVerificationTest` 8, `CiVersioningVerificationTest` 6, `MviStateIntegrationTest` 6, `PrivacyAndPermissionsTest` 7, `AppNavigatorTest` 5, `MviCoreTest` 6, `SessionManagerTest` 3, `AppContainerTest` 2, `ExampleUnitTest` 1).
  - `.\gradlew.bat lintDebug` → **BUILD SUCCESSFUL** in 3m 09s · 0 errores (reportes SARIF y HTML actualizados en `app/build/reports/`).
  - `.\gradlew.bat assembleDebug` → **BUILD SUCCESSFUL** in 50s · 36 tareas accionables (32 up-to-date, 4 executed) · APK de depuración generado limpiamente.
- **Archivos creados (3):**
  - `app/src/main/java/mx/nexum/app/auth/data/network/TokenAuthenticator.kt` (`Authenticator` OkHttp para peticiones protegidas con límite de 1 reintento y reutilización de token ya rotado).
  - `app/src/test/java/mx/nexum/app/auth/AuthRepositoryRefreshTest.kt` (8 pruebas unitarias de repositorio: actualización atómica, fail-secure 401/409, 503/red no destructivos, concurrencia single-flight real y serialización dual de `sessionId`).
  - `app/src/test/java/mx/nexum/app/auth/TokenAuthenticatorTest.kt` (5 pruebas unitarias de autenticador OkHttp).
- **Archivos modificados (12):**
  - `app/src/main/java/mx/nexum/app/auth/data/dto/AuthDtos.kt` (DTOs `RefreshRequest`, `RefreshResponse`, `RefreshRequestDto`, `RefreshResponseDto`, propiedad `resolvedSessionId`).
  - `app/src/main/java/mx/nexum/app/auth/data/AuthApi.kt` (método `refresh`, código de estado en `AuthApiException`).
  - `app/src/main/java/mx/nexum/app/auth/data/AuthRepository.kt` (`SERVER_UNAVAILABLE`, `sessionId` en `Session`, `RefreshOutcome`, `sessionEffects`, `refreshSession`, Single-Flight con `CompletableDeferred` + `Mutex`).
  - `app/src/main/java/mx/nexum/app/auth/data/MockAuthApi.kt` (rotación, familias de tokens, detección de replay 409, revocación de familia 401, centinelas 503 y red).
  - `app/src/main/java/mx/nexum/app/auth/data/network/AuthApiService.kt` (endpoint `POST auth/refresh`).
  - `app/src/main/java/mx/nexum/app/auth/data/RetrofitAuthRepositoryApi.kt` (implementación de `refresh` mapeando DTOs y códigos HTTP).
  - `app/src/main/java/mx/nexum/app/auth/data/network/NetworkModule.kt` (cliente `authOkHttpClient` aislado y constructor `createAuthenticatedOkHttpClient`).
  - `app/src/main/java/mx/nexum/app/auth/ui/AuthFlow.kt` (observador de `sessionEffects` para navegación a Login).
  - `app/src/test/java/mx/nexum/app/auth/MockAuthApiTest.kt` (7 nuevos tests de rotación y errores HTTP).
  - `app/src/test/java/mx/nexum/app/auth/LoginViewModelTest.kt`, `RegisterViewModelTest.kt`, `AppContainerTest.kt` (compatibilidad con nuevos miembros de interfaz).
  - `specs/150-Refresh-Token/spec.md`, `plan.md`, `task.md` (especificación alineada a E003, tareas marcadas `[x]` con evidencia y cierre de unidad).
  - `specs/README.md` (progreso actualizado para `150-Refresh-Token` y conteo de tests a 151 en verde).
- **Decisiones ratificadas:** M-D18 (Single-Flight real, rotación estricta, fail-secure ante replay/revocación, 503 no destructivo y aislamiento OkHttp).
- **No ejecutado:** `git push`, `git merge`, llamadas a backend real en la nube, alteración de flujos de otras unidades ni servicios con costo.
- **Reversibilidad:** eliminar los 3 archivos nuevos y revertir mediante diff inverso los 12 archivos modificados; sin reset, push ni rewrite de historial.

## 47. Evidencia — Implementación y verificación de `170-Recuperar-Contrasena` (2026-11-19)
- **Fecha:** 2026-11-19 · **Mandato:** autorización explícita para implementar la unidad `170-Recuperar-Contrasena` alineada estrictamente al contrato de producción NEXUM-E005 (`specs/Nexum_Guia_Integracion_Android_E001_E011.md`, §7).
- **Alcance ejecutado:**
  - **DTOs y modelos de datos (`M170-R02`, `N170-P01`, `N170-T01`):** `ForgotPasswordRequest(email)`, `ForgotPasswordResponse(status, requestId, message)`, DTOs de red `@SerializedName` (`ForgotPasswordRequestDto`, `ForgotPasswordResponseDto`) y `ForgotPasswordOutcome(requestId, message)` garantizando el mensaje neutral exacto: `"Si la dirección puede recibir correos, revisa tu bandeja de entrada"`.
  - **Contratos `AuthApi` y `AuthRepository` (`M170-R02`, `M170-R03`, `N170-P02`, `N170-T02`):** `AuthApi.forgotPassword`, `AuthRepository.requestPasswordReset`, normalización de correo (`trim().lowercase()`) en `AuthRepositoryImpl`, mapeo de `429 Too Many Requests` extrayendo el encabezado `Retry-After` hacia `AuthApiException` y `AuthError` (`retryAfterSeconds`), y mapeo de `IOException` a `AuthErrorKind.NETWORK`.
  - **Simulación en `MockAuthApi` (`M170-R03`, `M170-R05`, `N170-P03`, `N170-T03`):** Simulación de latencia 800–1200 ms, respuesta `202 Accepted` (`status = "accepted"`, `requestId = "mock-req-${UUID.randomUUID()}"`) idéntica e indistinguible entre correos registrados y no registrados (anti-enumeración), centinela `rate_limited@error.test` devolviendo 429 con `retryAfterSeconds = 60` y centinela `net@error.test` como error de red.
  - **MVI ViewModel y Control Antispam (`M170-R01`, `M170-R03`, `M170-R04`, `N170-P04`, `N170-T04`):** `ForgotPasswordUiState`, `ForgotPasswordIntent` (`EmailChanged`, `Submit`, `NavigateToLogin`, `NavigateToResetPassword`), validación previa de correo con `AuthValidator.emailError` (bloqueo local sin llamadas HTTP si es inválido o blanco), cuenta regresiva reactiva de `cooldownSeconds` deshabilitando envíos concurrentes y emisión de efectos `NavigateToLogin`, `NavigateToResetPassword` y `ShowSnackbar`.
  - **UI Compose y Navegación (`M170-R01`, `M170-R04`, `N170-P05`, `N170-T05`):** `ForgotPasswordScreen` en Material 3 con campo de correo, botón con contador de cooldown o spinner de carga, tarjeta de confirmación con mensaje neutral y advertencia de 30 minutos de vigencia del código, botón para continuar a `E006` y retorno a Login. Conexión de `AuthScreen.ForgotPassword` en `AuthFlow` y desde `"Olvidé mi contraseña"` en `LoginScreen`.
  - **Suite de pruebas unitarias (`M170-R01…R05`, `N170-P06`, `N170-T06`):** 18 nuevas pruebas automatizadas (`ForgotPasswordViewModelTest` 9, `AuthRepositoryForgotPasswordTest` 5, `MockAuthApiTest` 4) cubriendo anti-enumeración, validación local, rate limiting 429 con cooldown, errores de red y efectos de navegación.
- **Entorno:** Windows 11 · Kotlin 2.2.10 · Jetpack Compose Material 3 · Coroutines Test.
- **Archivos creados (4):**
  - `app/src/main/java/mx/nexum/app/auth/ui/ForgotPasswordUiState.kt`
  - `app/src/main/java/mx/nexum/app/auth/ui/ForgotPasswordViewModel.kt`
  - `app/src/main/java/mx/nexum/app/auth/ui/ForgotPasswordScreen.kt`
  - `app/src/test/java/mx/nexum/app/auth/AuthRepositoryForgotPasswordTest.kt`
  - `app/src/test/java/mx/nexum/app/auth/ForgotPasswordViewModelTest.kt`
- **Archivos modificados (9):**
  - `app/src/main/java/mx/nexum/app/auth/data/dto/AuthDtos.kt`
  - `app/src/main/java/mx/nexum/app/auth/data/AuthApi.kt`
  - `app/src/main/java/mx/nexum/app/auth/data/AuthRepository.kt`
  - `app/src/main/java/mx/nexum/app/auth/data/network/AuthApiService.kt`
  - `app/src/main/java/mx/nexum/app/auth/data/RetrofitAuthRepositoryApi.kt`
  - `app/src/main/java/mx/nexum/app/auth/data/MockAuthApi.kt`
  - `app/src/main/java/mx/nexum/app/auth/ui/AuthIntent.kt`
  - `app/src/main/java/mx/nexum/app/auth/ui/LoginViewModel.kt`
  - `app/src/main/java/mx/nexum/app/auth/ui/AuthFlow.kt`
  - `app/src/test/java/mx/nexum/app/auth/MockAuthApiTest.kt`
  - `app/src/test/java/mx/nexum/app/auth/LoginViewModelTest.kt`
  - `app/src/test/java/mx/nexum/app/auth/RegisterViewModelTest.kt`
  - `specs/170-Recuperar-Contrasena/task.md`
- **No ejecutado:** `git push`, `git merge`, llamadas externas a backend real. Todos los cambios se mantienen en el entorno local.

## 48. Evidencia — Implementación y verificación de `180-Restablecer-Contrasena` (2026-11-19)
- **Fecha:** 2026-11-19 · **Mandato:** autorización explícita para implementar la unidad `180-Restablecer-Contrasena` alineada estrictamente al contrato de producción NEXUM-E006 (`specs/Nexum_Guia_Integracion_Android_E001_E011.md`, §8).
- **Alcance ejecutado:**
  - **DTOs y modelos de datos (`M180-R02`, `N180-P01`, `N180-T01`):** `ResetPasswordRequest(token, newPassword)`, `ResetPasswordResponse(status, requestId)`, DTOs de red `@SerializedName` (`ResetPasswordRequestDto`, `ResetPasswordResponseDto`) y `ResetPasswordOutcome(requestId)` compatibles con el endpoint `POST /api/v1/auth/password/reset` (pública, sin `Authorization`, `200 OK`).
  - **Contratos y repositorio (`M180-R02`, `M180-R03`, `N180-P02`, `N180-T02`):** `AuthApi.resetPassword`, endpoint `POST auth/password/reset` en `AuthApiService`, mapeo de respuestas HTTP (400, 409, 422, red) en `RetrofitAuthRepositoryApi`, y `AuthRepository.resetPassword(token, newPassword)` en `AuthRepositoryImpl` que normaliza el token con `trim()`, ejecuta la petición y purga incondicionalmente el almacenamiento de credenciales locales (`tokenStorage.clear()`) en éxito debido al cambio de época de sesión en backend.
  - **Simulación en `MockAuthApi` (`M180-R04`, `M180-R05`, `N180-P03`, `N180-T03`):** Validación de longitud mínima de token (>= 10 caracteres, lanza 400), token centinela `expired_reset_token` (lanza 400), registro de token de un solo uso en `usedResetTokens` (rechazo con 409 CONFLICT ante reuso), validación de contraseña de 12 a 128 caracteres (422), revocación de familias de sesión en memoria al restablecer exitosamente, y retorno de respuesta 200 con `requestId`.
  - **MVI ViewModel (`M180-R01`, `M180-R03`, `M180-R04`, `N180-P04`, `N180-T04`):** `ResetPasswordUiState`, `ResetPasswordIntent` (`TokenChanged`, `PasswordChanged`, `ConfirmPasswordChanged`, `TogglePasswordVisibility`, `Submit`, `NavigateToLogin`, `NavigateToForgotPassword`), validación local previa (token >= 10, contraseña 12..128, confirmación coincidente), manejo de errores de backend (400 -> `isTokenExpiredOrInvalid = true`, 409 -> `isTokenExpiredOrInvalid = true` con mensaje de reuso, 422 -> `passwordError`, red -> snackbar con reintento), y emisión de efectos `ShowSnackbar` y `NavigateToLogin` tras éxito.
  - **UI Compose y Navegación (`M180-R01`, `M180-R03`, `N180-P05`, `N180-T05`):** `ResetPasswordScreen` en Material 3 con campo de código (con aviso de vigencia de 30 minutos), banner de código expirado/utilizado con botón de solicitud de nuevo código, campos de contraseña con toggle de visibilidad, botón de restablecimiento con indicador de carga, enlaces a ForgotPassword y Login. Integración en `AuthFlow` (`AuthScreen.ResetPassword`) con soporte para precarga del correo proveniente de `ForgotPasswordScreen`.
  - **Suite de pruebas unitarias (`M180-R01…R05`, `N180-P06`, `N180-T06`):** 27 pruebas unitarias nuevas distribuidas entre `ResetPasswordViewModelTest` (15), `AuthRepositoryResetPasswordTest` (6) y `MockAuthApiTest` (6).
- **Entorno:** Windows 11 · Kotlin 2.2.10 · Jetpack Compose Material 3 · Coroutines Test.
- **Archivos creados (5):**
  - `app/src/main/java/mx/nexum/app/auth/ui/ResetPasswordUiState.kt`
  - `app/src/main/java/mx/nexum/app/auth/ui/ResetPasswordViewModel.kt`
  - `app/src/main/java/mx/nexum/app/auth/ui/ResetPasswordScreen.kt`
  - `app/src/test/java/mx/nexum/app/auth/AuthRepositoryResetPasswordTest.kt`
  - `app/src/test/java/mx/nexum/app/auth/ResetPasswordViewModelTest.kt`
- **Archivos modificados (9):**
  - `app/src/main/java/mx/nexum/app/auth/data/dto/AuthDtos.kt`
  - `app/src/main/java/mx/nexum/app/auth/data/AuthApi.kt`
  - `app/src/main/java/mx/nexum/app/auth/data/AuthRepository.kt`
  - `app/src/main/java/mx/nexum/app/auth/data/network/AuthApiService.kt`
  - `app/src/main/java/mx/nexum/app/auth/data/RetrofitAuthRepositoryApi.kt`
  - `app/src/main/java/mx/nexum/app/auth/data/MockAuthApi.kt`
  - `app/src/main/java/mx/nexum/app/auth/ui/AuthFlow.kt`
  - `app/src/test/java/mx/nexum/app/auth/MockAuthApiTest.kt`
  - `app/src/test/java/mx/nexum/app/auth/RegisterViewModelTest.kt`
  - `specs/180-Restablecer-Contrasena/task.md`
- **No ejecutado:** `git push`, `git merge`, llamadas externas a backend real. Todos los cambios se mantienen en el entorno local.

## 49. Evidencia — Implementación y verificación de `190-Cambiar-Contrasena` (2026-11-19)
- **Fecha:** 2026-11-19 · **Mandato:** autorización explícita para implementar la unidad `190-Cambiar-Contrasena` alineada estrictamente al contrato de producción NEXUM-E007 (`specs/Nexum_Guia_Integracion_Android_E001_E011.md`, §9 y `plan.md` v1.1.0).
- **Alcance ejecutado:**
  - **DTOs y modelos de datos (`M190-R03`, `N190-P01`, `N190-T01`):** Modelos `ChangePasswordRequest(currentPassword, newPassword)`, `ChangePasswordResponse(status, requestId)` con `200 OK`, y DTOs de red `@SerializedName` (`ChangePasswordRequestDto`, `ChangePasswordResponseDto`).
  - **Contratos y repositorio (`M190-R03`, `M190-R04`, `N190-P02`, `N190-T02`):** `AuthApi.changePassword`, endpoint `POST /api/v1/auth/password/change` con header `Authorization: Bearer <accessToken>` en `AuthApiService`, mapeo de respuestas HTTP (400/401, 409, 422, red) en `RetrofitAuthRepositoryApi`, y `AuthRepository.changePassword(currentPassword, newPassword)` en `AuthRepositoryImpl` que extrae el `accessToken` actual de `TokenStorage` (o 401 si no hay sesión), envía la solicitud y purga incondicionalmente el almacenamiento de credenciales locales (`tokenStorage.clear()`) en éxito debido al cambio de época de sesión en backend.
  - **Simulación en `MockAuthApi` (`M190-R04`, `M190-R05`, `N190-P03`, `N190-T03`):** Validación de contraseña actual simulada contra credenciales activas del usuario (401 si no coincide), validación de nueva contraseña de al menos 12 caracteres (422), rechazo si la nueva es idéntica a la actual (409), invalidación del `accessToken` previo agregándolo a `revokedAccessTokens` y marcando la familia de tokens revocada (`isRevoked = true`), asegurando que llamadas subsecuentes con ese token devuelvan `401`.
  - **MVI ViewModel y Seguridad de Memoria (`M190-R01`, `M190-R02`, `M190-R04`, `N190-P04`, `N190-T04`):** `ChangePasswordUiState`, `ChangePasswordIntent` (`CurrentPasswordChanged`, `NewPasswordChanged`, `ConfirmNewPasswordChanged`, alternadores de visibilidad independientes, `Submit` y `NavigateBack`). Validaciones locales previas al envío: `currentPassword` no vacía, `newPassword` con mínimo 12 caracteres y fortaleza (`AuthValidator.isStrongPassword`), `newPassword != currentPassword` y `newPassword == confirmNewPassword`. En éxito: purga inmediata de contraseñas de la memoria del ViewModel (`currentPassword = ""`, `newPassword = ""`, `confirmNewPassword = ""`), emisión de `AuthEffect.ShowSnackbar` y redirección obligatoria a `AuthEffect.NavigateToLogin`. Manejo de errores 401, 409, 422 y red con reintento.
  - **UI Compose y Navegación (`M190-R01`, `M190-R04`, `N190-P05`, `N190-T05`):** `ChangePasswordScreen` en Material 3 con 3 campos de contraseña con alternadores independientes de visibilidad, indicador de progreso en botón durante carga, mensajes de error contextuales y botón para cancelar y volver. Integración en `AuthFlow` (`AuthScreen.ChangePassword`) accesible desde `AppPlaceholder` y con redirección limpia al stack de Login tras éxito.
  - **Suite de pruebas unitarias (`M190-R01…R05`, `N190-P06`, `N190-T06`):** 27 pruebas unitarias nuevas distribuidas entre `ChangePasswordViewModelTest` (15), `AuthRepositoryChangePasswordTest` (6) y `MockAuthApiTest` (6).
- **Entorno:** Windows 11 · Kotlin 2.2.10 · Jetpack Compose Material 3 · Coroutines Test.
- **Archivos creados (5):**
  - `app/src/main/java/mx/nexum/app/auth/ui/ChangePasswordUiState.kt`
  - `app/src/main/java/mx/nexum/app/auth/ui/ChangePasswordViewModel.kt`
  - `app/src/main/java/mx/nexum/app/auth/ui/ChangePasswordScreen.kt`
  - `app/src/test/java/mx/nexum/app/auth/AuthRepositoryChangePasswordTest.kt`
  - `app/src/test/java/mx/nexum/app/auth/ChangePasswordViewModelTest.kt`
- **Archivos modificados (12):**
  - `app/src/main/java/mx/nexum/app/auth/data/dto/AuthDtos.kt`
  - `app/src/main/java/mx/nexum/app/auth/data/AuthApi.kt`
  - `app/src/main/java/mx/nexum/app/auth/data/AuthRepository.kt`
  - `app/src/main/java/mx/nexum/app/auth/data/network/AuthApiService.kt`
  - `app/src/main/java/mx/nexum/app/auth/data/RetrofitAuthRepositoryApi.kt`
  - `app/src/main/java/mx/nexum/app/auth/data/MockAuthApi.kt`
  - `app/src/main/java/mx/nexum/app/auth/domain/AuthValidator.kt`
  - `app/src/main/java/mx/nexum/app/auth/ui/AuthFlow.kt`
  - `app/src/main/java/mx/nexum/app/auth/ui/AuthIntent.kt`
  - `app/src/test/java/mx/nexum/app/auth/MockAuthApiTest.kt`
  - `app/src/test/java/mx/nexum/app/auth/RegisterViewModelTest.kt`
  - `specs/190-Cambiar-Contrasena/task.md`
- **No ejecutado:** Acciones Git/GitHub (`git add`, `git commit`, `git push`, PRs, ramas), llamadas a backend real en la nube ni servicios con costo. Todos los cambios se mantienen estrictamente en el entorno local.

## 50. Evidencia — Implementación y verificación de `200-Sesiones-Activas` (2026-11-20)
- **Fecha:** 2026-11-20 · **Mandato:** autorización explícita para implementar la unidad `200-Sesiones-Activas` alineada estrictamente al contrato de producción NEXUM-E008 (`specs/Nexum_Guia_Integracion_Android_E001_E011.md`, §10 y `plan.md` v1.1.0).
- **Alcance ejecutado:**
  - **DTOs y modelos de datos (`M200-R02`, `M200-R03`, `N200-P01`, `N200-T01`):** DTOs de contrato estricto de 5 campos `SessionItemResponse(id, createdAt, lastSeenAt, current, revoked)` y wrapper `SessionsPageResponse(items, nextCursor)` (sin campos de hardware, IP, ubicación ni tokens criptográficos); DTOs de red con anotaciones Gson `@SerializedName` (`SessionItemResponseDto`, `SessionsPageResponseDto`); modelos de dominio UI desacoplados `UserSession(id, shortId, formattedCreatedAt, formattedLastSeenAt, isCurrent, isRevoked)` y `SessionsPage(items, nextCursor)`.
  - **Contratos y repositorio (`M200-R02`, `N200-P02`, `N200-T02`):** Declaración de `AuthApi.getSessions(accessToken, limit, cursor)` con valores por defecto; endpoint `GET auth/sessions` en `AuthApiService`; implementación en `RetrofitAuthRepositoryApi` con mapeo de errores HTTP (400, 401, 5xx); y método `getSessions(limit, cursor)` en `AuthRepository` / `AuthRepositoryImpl` que ordena prioritariamente la sesión actual (`isCurrent == true`) al inicio de la lista en la primera página (`cursor == null`), formatea timestamps UTC a hora local legible y purga incondicionalmente el almacenamiento de credenciales locales (`tokenStorage.clear()`) con emisión de `AuthEffect.NavigateToLogin` ante error 401.
  - **Simulación en `MockAuthApi` (`M200-R03`, `M200-R05`, `N200-P03`, `N200-T03`):** Retardo determinista de 400–800 ms, simulación de paginación de 2 páginas de sesiones sintéticas (página 1 con sesión actual y cursor opaco `PAGE_2_CURSOR`, página 2 con ítems adicionales y `nextCursor = null`); validación estricta de `limit in 1..100` (400), validación de longitud de cursor `8..2048` y centinela `"invalid-cursor"` (400), rechazo 401 si el token es revocado/expirado y fallo reintentable ante token de red.
  - **MVI ViewModel (`M200-R01`, `M200-R04`, `N200-P04`, `N200-T04`):** `SessionsUiState` (`sessions`, `nextCursor`, `isLoading`, `isRefreshing`, `isLoadingMore`, `errorMessage`), `SessionsIntent` (`LoadSessions`, `Refresh`, `LoadMore`, `DismissError`, `NavigateBack`), gestión de ciclo de vida con carga inicial automática, recarga con `isRefreshing`, paginación incremental concatenando ítems en `LoadMore`, descarte de errores y emisión del efecto `AuthEffect.NavigateToApp`.
  - **UI Compose y Navegación (`M200-R01`, `M200-R04`, `N200-P05`, `N200-T05`):** `ActiveSessionsScreen` en Jetpack Compose Material 3 con diseño Aero-Futuristic, TopAppBar accesible con acciones de regreso y refresco, tarjetas de sesión con `shortId`, badge "Sesión actual" (acento primario), badge "Revocada" (acento de error) o "Activa", fechas legibles, botón "Cargar más sesiones" cuando existe cursor siguiente, y estados vacíos/carga/error con reintento. Cableado con `AuthFlow` (`AuthScreen.ActiveSessions`), `MainAppShell` (`onNavigateToActiveSessions`) y botón de acceso "Dispositivos y Sesiones Activas" en `SettingsScreen`.
  - **Suite de pruebas unitarias (`M200-R01…R05`, `N200-P06`, `N200-T06`):** 18 nuevas pruebas automatizadas distribuidas entre `SessionsViewModelTest` (7), `AuthRepositorySessionsTest` (5) y `MockAuthApiTest` (6). Conteo total del proyecto elevado a 258 tests unitarios con 100% de éxito.
- **Entorno:** Windows 11 · Kotlin 2.2.10 · Jetpack Compose Material 3 · Coroutines Test.
- **Archivos creados (5):**
  - `app/src/main/java/mx/nexum/app/auth/ui/SessionsUiState.kt`
  - `app/src/main/java/mx/nexum/app/auth/ui/SessionsViewModel.kt`
  - `app/src/main/java/mx/nexum/app/auth/ui/ActiveSessionsScreen.kt`
  - `app/src/test/java/mx/nexum/app/auth/AuthRepositorySessionsTest.kt`
  - `app/src/test/java/mx/nexum/app/auth/SessionsViewModelTest.kt`
- **Archivos modificados (14):**
  - `app/src/main/java/mx/nexum/app/auth/data/dto/AuthDtos.kt`
  - `app/src/main/java/mx/nexum/app/auth/data/AuthApi.kt`
  - `app/src/main/java/mx/nexum/app/auth/data/AuthRepository.kt`
  - `app/src/main/java/mx/nexum/app/auth/data/network/AuthApiService.kt`
  - `app/src/main/java/mx/nexum/app/auth/data/RetrofitAuthRepositoryApi.kt`
  - `app/src/main/java/mx/nexum/app/auth/data/MockAuthApi.kt`
  - `app/src/main/java/mx/nexum/app/auth/ui/AuthFlow.kt`
  - `app/src/main/java/mx/nexum/app/auth/ui/AuthIntent.kt`
  - `app/src/main/java/mx/nexum/app/financial/ui/MainAppShell.kt`
  - `app/src/main/java/mx/nexum/app/financial/ui/SettingsScreen.kt`
  - `app/src/main/java/mx/nexum/app/financial/ui/SettingsViewModel.kt`
  - `app/src/test/java/mx/nexum/app/auth/MockAuthApiTest.kt`
  - `app/src/test/java/mx/nexum/app/auth/RegisterViewModelTest.kt`
  - `specs/200-Sesiones-Activas/task.md`
  - `specs/README.md`
- **Resultados de validación:**
  - `.\gradlew.bat testDebugUnitTest assembleDebug --no-daemon` → **BUILD SUCCESSFUL in 1m 52s** · 258/258 tests unitarios pasados (0 fallos, 0 errores, 100% éxito) · APK debug generado correctamente.
- **No ejecutado:** Acciones Git/GitHub remotas (`git push`, PRs), llamadas a backend real en la nube ni activación de servicios con costo. Todos los cambios se mantienen estrictamente en el entorno local.

## 51. Evidencia — Implementación y verificación de `210-Revocar-Sesion` (2026-11-20)
- **Fecha:** 2026-11-20 · **Mandato:** autorización explícita para implementar la unidad `210-Revocar-Sesion` alineada estrictamente al contrato de producción NEXUM-E009 (`specs/Nexum_Guia_Integracion_Android_E001_E011.md`, §11 y `plan.md` v1.1.0).
- **Alcance ejecutado:**
  - **Contratos de red y endpoint (`M210-R02`, `N210-P01`, `N210-T01`):** Declaración de `AuthApi.revokeSession(accessToken, sessionId)` y endpoint Retrofit `@DELETE("auth/sessions/{sessionId}")` con `@Header("Authorization")` y `@Path("sessionId")` sin body. Manejo de respuesta HTTP `204 No Content` mediante `Response<Unit>` en `RetrofitAuthRepositoryApi` garantizando no intentar deserializar JSON vacío (`EOFException`). Mapeo estricto de códigos: 204 éxito, 404 a `AuthErrorKind.NOT_FOUND`, 409 a `AuthErrorKind.CONFLICT` (reintentable), 401 a `INVALID_CREDENTIALS` y 5xx a `SERVER_UNAVAILABLE`.
  - **Lógica de repositorio y validación UUID (`M210-R03`, `M210-R04`, `N210-P03`, `N210-T03`):** `AuthRepository.revokeSession(sessionId, isCurrent)` implementado en `AuthRepositoryImpl` con validación previa de formato UUID para `sessionId` (rechazando con 400 VALIDATION si no cumple). Branching estricto: si `isCurrent == true` purga incondicionalmente las credenciales locales (`tokenStorage.clear()`) y emite `AuthEffect.NavigateToLogin`; si `isCurrent == false` mantiene la sesión local activa.
  - **Simulación en `MockAuthApi` (`M210-R03`, `M210-R05`, `N210-P02`, `N210-T02`):** Retardo determinista de 400–800 ms, remoción inmediata de la sesión con `id == sessionId` de la lista interna `mockSessionsList` para que la subsiguiente llamada a `getSessions()` (E008) ya no la devuelva; idempotencia garantizada devolviendo 204 sin excepción ante re-revocaciones; centinelas de prueba `not_found_session` (404), `conflict_session` (409) y `net_error_session` (error de red reintentable).
  - **MVI ViewModel (`M210-R01`, `M210-R04`, `N210-P04`, `N210-T04`):** `SessionsUiState` ampliado con `sessionToRevoke: ActiveSession?` y `revokingSessionId: String?`; `SessionsIntent` ampliado con `RequestRevoke(session)`, `ConfirmRevoke` y `DismissRevokeDialog`. Flujo reactivo tras confirmación: si `session.isCurrent == true` navega a Login de inmediato sin llamar a E008; si `session.isCurrent == false` emite Snackbar de éxito y recarga automáticamente E008 (`getSessions()`); si responde 404 recarga E008 e informa al usuario; si responde 409 expone mensaje de conflicto concurrente permitiendo reintentar.
  - **UI Compose Material 3 (`M210-R01`, `M210-R05`, `N210-P05`, `N210-T05`):** Botón "Cerrar sesión" en cada tarjeta de sesión activa dentro de `ActiveSessionsScreen`, deshabilitado y con `CircularProgressIndicator` durante la petición; diálogo de confirmación Material 3 (`AlertDialog`) advirtiendo expresamente si se cerrará la sesión actual en el dispositivo en uso o si se revocará el acceso en un dispositivo remoto.
  - **Suite de pruebas unitarias (`M210-R01…R05`, `N210-P06`, `N210-T06`):** 17 pruebas unitarias nuevas distribuidas entre `AuthRepositoryRevokeTest` (6), `SessionsViewModelRevokeTest` (6) y `MockAuthApiTest` (5). Conteo total del proyecto elevado a 275 tests unitarios con 100% de éxito.
- **Entorno:** Windows 11 · Kotlin 2.2.10 · Jetpack Compose Material 3 · Coroutines Test.
- **Archivos creados (2):**
  - `app/src/test/java/mx/nexum/app/auth/AuthRepositoryRevokeTest.kt`
  - `app/src/test/java/mx/nexum/app/auth/SessionsViewModelRevokeTest.kt`
- **Archivos modificados (10):**
  - `app/src/main/java/mx/nexum/app/auth/data/AuthApi.kt`
  - `app/src/main/java/mx/nexum/app/auth/data/AuthRepository.kt`
  - `app/src/main/java/mx/nexum/app/auth/data/network/AuthApiService.kt`
  - `app/src/main/java/mx/nexum/app/auth/data/RetrofitAuthRepositoryApi.kt`
  - `app/src/main/java/mx/nexum/app/auth/data/MockAuthApi.kt`
  - `app/src/main/java/mx/nexum/app/auth/ui/SessionsUiState.kt`
  - `app/src/main/java/mx/nexum/app/auth/ui/SessionsViewModel.kt`
  - `app/src/main/java/mx/nexum/app/auth/ui/ActiveSessionsScreen.kt`
  - `app/src/test/java/mx/nexum/app/auth/MockAuthApiTest.kt`
  - `app/src/test/java/mx/nexum/app/auth/RegisterViewModelTest.kt`
  - `specs/210-Revocar-Sesion/spec.md`
  - `specs/210-Revocar-Sesion/task.md`
  - `specs/README.md`
- **Resultados de validación:**
  - `.\gradlew.bat testDebugUnitTest assembleDebug --no-daemon` → **BUILD SUCCESSFUL in 6m 36s** · 275/275 tests unitarios pasados (0 fallos, 0 errores, 100% éxito) · APK debug generado correctamente.
- **No ejecutado:** Acciones Git/GitHub remotas (`git push`, PRs), llamadas a backend real en la nube ni activación de servicios con costo. Todos los cambios se mantienen estrictamente en el entorno local.

## 52. Evidencia — Implementación y verificación de `220-Solicitud-Verificacion-Email` (2026-11-20)
- **Fecha:** 2026-11-20 · **Mandato:** «Implementa el plan técnico de la unidad 220-Solicitud-Verificacion-Email (contrato NEXUM-E010)» con confirmación explícita para salir de plan mode.
- **Decisiones aplicadas:** endpoint anotado de forma relativa (`auth/email-verification/request`, la URL final es `/api/v1/auth/email-verification/request` porque `baseUrl` ya incluye `/api/v1/`); nuevo valor `AuthErrorKind.SERVICE_UNAVAILABLE` para el `503 DEPENDENCY_UNAVAILABLE` conservando `SERVER_UNAVAILABLE` para los flujos previos; verificación del body vacío mediante extensión de `FixtureHttpSimulator` (sin nueva dependencia Gradle); `TokenStorage` de `AuthFlow` compartido con `MainAppShell` para que Ajustes use la sesión activa.
- **Alcance ejecutado:**
  - **Documentación (`N220-T01…T06`):** `spec.md` y `task.md` actualizados a `v1.1.0`, eliminando el soporte dual con payload `email` y la respuesta neutra antigua; `plan.md` permaneció en `v1.1.0`; tareas marcadas `[x]` solo tras verificación.
  - **Contrato y dominio (`M220-R02`, `M220-R03`, `M220-R04`):** DTO `EmailVerificationResponse(status, requestId)` y modelo `EmailVerificationOutcome`; `AuthApiService.requestEmailVerification` con `@Header("Authorization")` y sin `@Body`; `AuthApi`/`AuthRepository`/`AuthRepositoryImpl` ampliados con defaults que preservan los fakes previos; mapeo estricto `202`→Success, `409`→`CONFLICT` (no reintentable), `429`→`RATE_LIMITED` (con `Retry-After`), `503`→`SERVICE_UNAVAILABLE` (mensaje real con `DEPENDENCY_UNAVAILABLE`, nunca éxito), `401`→limpieza de sesión y `NavigateToLogin`, sin sesión→fallo local sin red.
  - **Simulación (`M220-R05`):** `MockAuthApi` con latencia por defecto 600–1000 ms, `202` con UUID, cuota de 3 solicitudes por token (4.º → `RATE_LIMITED`) y centinelas `already_verified_token`, `ses_sandbox_503_token` y `net_error_token`.
  - **MVI y UI (`M220-R01`, `M220-R04`):** `EmailVerificationViewModel` con banner de "Verificar mi correo", `cooldown` de 60 s solo tras `202`, `isEmailVerified` tras `409`, aviso de cuota en `429`, error real y reintento permitido en `503`; `EmailVerificationRequestScreen` Material 3 integrada en la pestaña Ajustes.
  - **Pruebas:** 30 pruebas nuevas (7 en `AuthRepositoryEmailVerificationTest`, 8 en `EmailVerificationViewModelTest`, 9 en `EmailVerificationHttpContractTest` y 6 en `MockAuthApiTest`), incluyendo `contentLength == 0`, ausencia de JSON con `email`, parsing de `202`, cuenta regresiva y los tres branches de error.
- **Entorno:** Windows 11 · PowerShell · Kotlin 2.2.10 · AGP 9.3.3 · Compose Material 3 · `kotlinx-coroutines-test` 1.10.1 · Retrofit 2.11.0 · OkHttp 4.12.0.
- **Archivos creados (6):**
  - `app/src/main/java/mx/nexum/app/auth/ui/EmailVerificationViewModel.kt`
  - `app/src/main/java/mx/nexum/app/auth/ui/EmailVerificationRequestScreen.kt`
  - `app/src/test/java/mx/nexum/app/auth/AuthRepositoryEmailVerificationTest.kt`
  - `app/src/test/java/mx/nexum/app/auth/EmailVerificationViewModelTest.kt`
  - `app/src/test/java/mx/nexum/app/auth/EmailVerificationHttpContractTest.kt`
  - `app/src/test/resources/contract/email_verification_202.json`
- **Archivos modificados (16):**
  - `specs/220-Solicitud-Verificacion-Email/spec.md`
  - `specs/220-Solicitud-Verificacion-Email/task.md`
  - `app/src/main/java/mx/nexum/app/auth/data/AuthApi.kt`
  - `app/src/main/java/mx/nexum/app/auth/data/AuthRepository.kt`
  - `app/src/main/java/mx/nexum/app/auth/data/dto/AuthDtos.kt`
  - `app/src/main/java/mx/nexum/app/auth/data/network/AuthApiService.kt`
  - `app/src/main/java/mx/nexum/app/auth/data/RetrofitAuthRepositoryApi.kt`
  - `app/src/main/java/mx/nexum/app/auth/data/MockAuthApi.kt`
  - `app/src/main/java/mx/nexum/app/auth/ui/AuthFlow.kt`
  - `app/src/main/java/mx/nexum/app/financial/ui/MainAppShell.kt`
  - `app/src/main/java/mx/nexum/app/financial/ui/SettingsScreen.kt`
  - `app/src/test/java/mx/nexum/app/auth/MockAuthApiTest.kt`
  - `app/src/test/java/mx/nexum/app/auth/RegisterViewModelTest.kt`
  - `app/src/test/java/mx/nexum/app/core/contract/FixtureHttpSimulator.kt`
  - `app/src/test/java/mx/nexum/app/core/contract/NoSensitiveDataContractTest.kt`
  - `memoria.md` (esta evidencia)
- **Resultados de validación reales:**
  - `.\gradlew.bat testDebugUnitTest assembleDebug --no-daemon` → **BUILD SUCCESSFUL in 1m 37s** · 305/305 tests unitarios (0 fallos, 0 errores, 0 omitidos) · APK debug generado.
  - `.\gradlew.bat lintDebug --no-daemon` → **BUILD SUCCESSFUL in 4m 36s** · reporte `app/build/reports/lint-results-debug.html`.
  - Dos ejecuciones intermedias fallaron y fueron corregidas: import accidental de `ChangePasswordResponseDto` y fakes de test sin los nuevos métodos; ningún resultado se registró como exitoso antes de la ejecución final.
- **Riesgos y pendientes:** la entrega real del correo depende del backend/AWS SES y no se probó contra producción; la simulación usa tokens centinela y datos sintéticos; `230-Confirmar-Verificacion-Email` quedó implementada y probada en §53; no se realizaron push, merge, despliegue ni llamadas a servicios externos.

## 53. Evidencia — Implementación y verificación de `230-Confirmar-Verificacion-Email` (2026-11-20)
- **Fecha:** 2026-11-20 · **Mandato:** implementación explícita de la unidad `230-Confirmar-Verificacion-Email` con el plan técnico NEXUM-E011; el humano confirmó alinear `spec.md`/`task.md` a `v1.1.0`, añadir `INVALID_TOKEN`, trabajar sobre el árbol sucio preexistente (E010/E220) y excluir deep link.
- **Decisiones aplicadas:** endpoint relativo `auth/email-verification/confirm` (URL final `/api/v1/auth/email-verification/confirm`, porque `baseUrl` ya incluye `/api/v1/`); petición pública sin `Authorization`; campo estricto `token` con mínimo 10 caracteres y conservación literal de espacios/mayúsculas (sin `trim()`/`lowercase()`); `200 OK` con `status`/`requestId` reutilizando la fixture sintética `email_verification_202.json` (no se añadió un 17.º JSON, preservando el catálogo de 16 fixtures); `400` → `INVALID_TOKEN`, `409` → `CONFLICT`, red/5xx reintentables; actualización visual de `emailVerified` solo si existe sesión, sin inventar `GET /me` y dejando la consolidación definitiva para E002.
- **Alcance ejecutado:**
  - **Documentación (`N230-T01…T06`):** `spec.md` y `task.md` alineados a `v1.1.0` y al §13 de `specs/Nexum_Guia_Integracion_Android_E001_E011.md`; `plan.md` permaneció en `v1.1.0`; tareas marcadas `[x]` únicamente después de la ejecución real; `specs/README.md` actualizado con la nueva dependencia y el progreso.
  - **Contrato y dominio (`M230-R02`, `M230-R03`, `M230-R04`):** DTOs `ConfirmEmailVerificationRequest`/`ConfirmEmailVerificationResponse` y `ConfirmEmailVerificationOutcome`; `AuthApiService.confirmEmailVerification` con `@POST`, `@Body` y sin cabecera Bearer; `AuthApi` y `AuthRepository` ampliados con defaults que preservan fakes previos; `RetrofitAuthRepositoryApi` parsea `200`, mapea `400`/`409`/5xx y nunca incluye el token en mensajes; `AuthRepositoryImpl` valida longitud antes de red y actualiza la sesión local solo tras éxito.
  - **Simulación (`M230-R05`):** `MockAuthApi` con `usedVerificationTokens`, latencia 600–1000 ms, `status = "accepted"` y UUID, reuso → `409`, centinelas `expired_verification_token`, `invalid_verification_token` → `400` y `net_error_token` → `NETWORK`; se comprobó que `NETWORK_ERROR_TOKEN == "net_error_token"`.
  - **MVI y UI (`M230-R01`, `M230-R04`):** `ConfirmEmailVerificationViewModel` con los siete campos de estado, intents literal/no transformadores, branching `NavigateToApp`/`NavigateToLogin`, estados diferenciados para expirado e ya usado, y Snackbar reintentable; `ConfirmEmailVerificationScreen` Material 3 con botón desde E010 ("Ya tengo un código de verificación"), `AuthScreen.ConfirmEmailVerification`, `AuthEffect.NavigateToRequestVerification` y `EmailVerificationIntent.RefreshStatus` en `MainAppShell`. Sin deep link.
  - **Pruebas:** 24 pruebas nuevas (5 en `ConfirmEmailVerificationHttpContractTest`, 6 en `AuthRepositoryConfirmEmailTest`, 8 en `ConfirmEmailVerificationViewModelTest` y 5 en `MockAuthApiTest`) más el ajuste del fake `RegisterViewModelTest.FakeAuthApiService` requerido por la nueva función del servicio Retrofit. El total del proyecto pasó de 305 a 329 tests unitarios.
- **Entorno:** Windows 11 · PowerShell · Kotlin 2.2.10 · AGP 9.3.3 · Compose Material 3 · `kotlinx-coroutines-test` 1.10.1 · Retrofit 2.11.0 · OkHttp 4.12.0.
- **Archivos creados (5):**
  - `app/src/main/java/mx/nexum/app/auth/ui/ConfirmEmailVerificationViewModel.kt`
  - `app/src/main/java/mx/nexum/app/auth/ui/ConfirmEmailVerificationScreen.kt`
  - `app/src/test/java/mx/nexum/app/auth/ConfirmEmailVerificationHttpContractTest.kt`
  - `app/src/test/java/mx/nexum/app/auth/AuthRepositoryConfirmEmailTest.kt`
  - `app/src/test/java/mx/nexum/app/auth/ConfirmEmailVerificationViewModelTest.kt`
- **Archivos modificados (17):**
  - `specs/230-Confirmar-Verificacion-Email/spec.md`
  - `specs/230-Confirmar-Verificacion-Email/task.md`
  - `specs/README.md`
  - `app/src/main/java/mx/nexum/app/auth/data/AuthApi.kt`
  - `app/src/main/java/mx/nexum/app/auth/data/AuthRepository.kt`
  - `app/src/main/java/mx/nexum/app/auth/data/dto/AuthDtos.kt`
  - `app/src/main/java/mx/nexum/app/auth/data/network/AuthApiService.kt`
  - `app/src/main/java/mx/nexum/app/auth/data/RetrofitAuthRepositoryApi.kt`
  - `app/src/main/java/mx/nexum/app/auth/data/MockAuthApi.kt`
  - `app/src/main/java/mx/nexum/app/auth/ui/AuthIntent.kt`
  - `app/src/main/java/mx/nexum/app/auth/ui/AuthFlow.kt`
  - `app/src/main/java/mx/nexum/app/auth/ui/EmailVerificationViewModel.kt`
  - `app/src/main/java/mx/nexum/app/auth/ui/EmailVerificationRequestScreen.kt`
  - `app/src/main/java/mx/nexum/app/financial/ui/MainAppShell.kt`
  - `app/src/test/java/mx/nexum/app/auth/MockAuthApiTest.kt`
  - `app/src/test/java/mx/nexum/app/auth/RegisterViewModelTest.kt`
  - `memoria.md` (esta evidencia)
- **Resultados de validación reales:**
  - `.\gradlew.bat testDebugUnitTest --no-daemon` → **BUILD SUCCESSFUL in 1m 20s** · 329/329 tests unitarios (0 fallos, 0 errores, 0 omitidos).
  - `.\gradlew.bat testDebugUnitTest assembleDebug --no-daemon` → **BUILD SUCCESSFUL in 29s** · 42 tareas UP-TO-DATE · APK debug disponible.
  - `.\gradlew.bat lintDebug --no-daemon` → **BUILD SUCCESSFUL in 4m 5s** · reportes `app/build/reports/lint-results-debug.html` y `.sarif`.
  - Dos ejecuciones intermedias fallaron y fueron corregidas antes de registrar éxito: (1) compilación con `Unresolved reference 'launch'` y fake `AuthApiService` sin `confirmEmailVerification`; (2) 4 pruebas con `UncompletedCoroutinesError` porque el colector de `effects` se lanzó en `TestScope` en lugar de `backgroundScope`. Ningún resultado fallido se documentó como válido.
- **Riesgos y pendientes:** la invalidación atómica y la persistencia del cambio de correo verificado dependen del backend Go y se consolidan en el siguiente login E002; no se probó contra producción; los tokens y sesiones usados son sintéticos; no se realizaron push, merge, despliegue, llamadas a backend real ni activación de servicios con costo.

## 54. Evidencia — Hotfix de carga segura del Panel Financiero y ruta `financial-summary` (2026-11-28)
- **Fecha:** 2026-11-28 · **Mandato:** humano autorizó corregir directamente el crash posterior a «Error de red al procesar integración Oleada 1.» al abrir el Panel Financiero, preservando MVI UDF, sin extrapolar a otras unidades.
- **Diagnóstico (análisis estático, sin logcat real):**
  - El mensaje rojo provenía de `FinancialRepositoryImpl.getFinancialSummary()` al mapear una excepción de red; no era un error de la Bottom Bar.
  - `FinancialApiService.getFinancialSummary()` usaba `@GET("summary")`, pero el contrato de integración documentado para E026 es `/api/v1/financial-summary`.
  - El crash letal ocurría en `ProfileViewModel.loadProfile()`: `PreferencesDto.language` se declaró no-null pero E068 envía `locale`; Gson dejaba `language = null` y `copy(...)` lanzaba `NullPointerException`, cerrando la app.
  - `MainAppShell` tiene 6 pestañas y 6 ramas de contenido; no hay índices de `NavHost` desincronizados. Se verificó que el fallo no estaba en la navegación inferior.
- **Decisiones aplicadas:**
  - `MviViewModel` expone `launchSafely(onError, block)`: propaga `CancellationException` y convierte cualquier otra excepción en estado de error, evitando que una corrutina hija derribe la app.
  - Las siete cargas iniciales lanzadas por `MainAppShell` usan `launchSafely` con mensajes genéricos en español; no se registran tokens, correos ni datos financieros.
  - `PreferencesDto` acepta `locale` y `language` legado con defaults nulos y expone `resolvedLanguage(default)` / `resolvedTimezone(default)`; `UpdatePreferencesRequest` envía `locale` según E068.
  - `FinancialSummaryResponse` acepta nombres E026 (`incomeEquivalent`, `recurringFixedEstimate`, `antExpenses`, `goalReservations`, `availableEstimate`) con defaults `0.0` y `currency` opcional; `oneTimeFixed` queda pendiente de definición de mapeo, no se inventa agregación.
  - `UserProfileDto` tolera campos ausentes y `displayName`/`name`; `ProfileViewModel` conserva el valor previo cuando el DTO trae nulos.
- **Alcance ejecutado:**
  - `app/src/main/java/mx/nexum/app/core/mvi/MviViewModel.kt`
  - `app/src/main/java/mx/nexum/app/financial/data/FinancialRepository.kt`
  - `app/src/main/java/mx/nexum/app/financial/data/dto/FinancialDtos.kt`
  - `app/src/main/java/mx/nexum/app/financial/data/network/FinancialApiService.kt`
  - `app/src/main/java/mx/nexum/app/financial/ui/FinancialSummaryViewModel.kt`
  - `app/src/main/java/mx/nexum/app/financial/ui/MovementsListViewModel.kt`
  - `app/src/main/java/mx/nexum/app/financial/ui/RecurringPaymentsViewModel.kt`
  - `app/src/main/java/mx/nexum/app/financial/ui/GoalsViewModel.kt`
  - `app/src/main/java/mx/nexum/app/financial/ui/ProfileViewModel.kt`
  - `app/src/main/java/mx/nexum/app/financial/ui/PrivacyNoticeViewModel.kt`
  - `app/src/main/java/mx/nexum/app/financial/ui/HelpEducationViewModel.kt`
  - `app/src/test/java/mx/nexum/app/core/mvi/MviCoreTest.kt` (modificado)
  - `app/src/test/java/mx/nexum/app/financial/data/PreferencesAndSummaryRegressionTest.kt` (creado)
  - `app/src/test/java/mx/nexum/app/financial/ui/ProfileViewModelRegressionTest.kt` (creado)
  - El árbol ya estaba sucio con `MainAppShell.kt` (iconos Tabler), `app/build.gradle.kts`, `gradle/libs.versions.toml` y `drawable/nexum_icon.jpeg`; esos cambios preexistentes no se sobrescribieron.
- **Entorno:** Windows 11 · PowerShell · Android Studio JBR (`JAVA_HOME=C:\Users\demon\AppData\Local\Programs\Android Studio\jbr`) · Kotlin 2.2.10 · Compose Material 3 · Coroutines Test 1.10.1 · Retrofit 2.11.0 · Gson.
- **Resultados de validación reales:**
  - `.\gradlew.bat assembleDebug testDebugUnitTest lintDebug` → primera ejecución **FALLIDA** por `PreferencesAndSummaryRegressionTest.financialSummaryAcceptsDocumentedE026FieldNames`: Gson sobrescribía `fixedExpenses` al procesar dos `alternate` (`recurringFixedEstimate` y `oneTimeFixed`). La falla se corrigió antes de registrar éxito, dejando un solo `alternate` por campo.
  - `.\gradlew.bat testDebugUnitTest` → **BUILD SUCCESSFUL in 1m** · 337/337 tests unitarios (0 fallos, 0 errores) en 40 clases, incluidas las nuevas pruebas de `locale`, DTO y captura segura de excepciones.
  - `.\gradlew.bat assembleDebug lintDebug` → **BUILD SUCCESSFUL in 3m 24s** · APK debug generado · SARIF con 0 problemas de nivel `error`.
  - No se ejecutó la app contra backend real ni se capturó logcat; la validación es compilación + suite unitaria + lint.
- **Riesgos y pendientes:** la revisión local de `specs/380-Resumen-Financiero/spec.md` confirma que `oneTimeFixed` es un importe independiente («obligatorios únicos») y que la fórmula documentada es `availableEstimate = incomeEquivalent - recurringFixedEstimate - oneTimeFixed - antExpenses - goalReservations`; la composición exacta sigue marcada como «por confirmar con Backend». El hotfix no implementó la unidad 380 ni su mapeo completo porque no hubo mandato explícito «implementa specs/380-Resumen-Financiero». El endpoint se alineó al contrato documentado pero no se probó contra el servidor real; no se realizaron push, merge, despliegue ni llamadas a servicios externos.

## 55. Evidencia — Resolución de merge de `origin/main` (Oleada 2 / Play Store) (2026-11-28)
- **Fecha:** 2026-11-28 · **Mandato:** humano pidió «Resuelve los conflictos conservando toda la funcionalidad de origin/main» y confirmó ejecutar `git add .` tal cual, sin push.
- **Directiva funcional:** conservar las 8 pestañas de Play Store (`Resumen`, `Movimientos`, `Pagos`, `Metas`, `Presupuestos`, `Analítica`, `Perfil`, `Ajustes`), `AnimatedContent`, campana FCM (E057–E063), asistente de voz (E075), alerta roja de Presupuestos, Analítica IA (E052–E056), Recordatorios (E064–E067), Exportación (E020) y Sandbox (E074); usar iconos Tabler sin etiquetas (`label = null`, `alwaysShowLabel = false`); mantener FAB «+» por pantalla, no añadir uno al shell; blindar cargas iniciales con `launchSafely`.
- **Conflictos resueltos (6):**
  - `app/src/main/java/mx/nexum/app/financial/data/dto/FinancialDtos.kt`: DTOs Oleada 2 de `origin/main` + `UserProfileDto` tolerante a nulos y `displayName`/`name`; `PreferencesDto` con `locale`, `language` legado, `timezone`, `version`, `resolvedLanguage(default)` y `resolvedTimezone(default)`.
  - `app/src/main/java/mx/nexum/app/financial/ui/MainAppShell.kt`: 8 `MainTab` con `TablerIcons.Home`, `ArrowsLeftRight`, `CircleCheck`, `Target`, `BuildingBank`, `ChartBar`, `User`, `Settings`; `NavigationBarItem` con icono `Modifier.size(24.dp)` y sin texto; se conservaron overlays, FCM, voz y ramas de contenido de `origin/main`.
  - `app/src/main/java/mx/nexum/app/financial/ui/ProfileViewModel.kt`: lógica `origin/main` (perfil completo, exportación) + `isLoaded`, `fun loadProfile()` pública, `launchSafely` y preferencias resueltas con `locale ?: language ?: default`.
  - `app/src/main/java/mx/nexum/app/financial/ui/HelpEducationViewModel.kt`: lógica health/Faq/Tips de `origin/main` + `isLoaded` y `launchSafely`; se conservó `private fun loadData()`.
  - `app/src/main/java/mx/nexum/app/financial/ui/PrivacyNoticeViewModel.kt`: aviso y consentimientos de `origin/main` + `isLoaded`, `fun loadData()` pública y `launchSafely`.
  - `app/src/main/java/mx/nexum/app/financial/ui/RecurringPaymentsViewModel.kt`: pagos recurrentes Oleada 2 de `origin/main` + `fun loadPayments()` pública y `launchSafely`.
- **Correcciones durante la validación:**
  - `.\gradlew.bat assembleDebug testDebugUnitTest` falló primero en `:app:compileDebugUnitTestKotlin`: `ProfileViewModelRegressionTest.FakeFinancialRepository` no implementaba los 37 métodos nuevos de `FinancialRepository` (Oleada 2/3, Budgets, Analytics, Notificaciones, Recordatorios, Salud, Voz, Exportación). Se añadieron overrides con `NotImplementedError()` y `import mx.nexum.app.financial.data.dto.*`; no se tocaron implementaciones de producción.
  - La segunda ejecución falló con 2 pruebas de `ProfileViewModelRegressionTest`: `language` quedó `"es"` en vez de `"es-MX"` y `errorMessage` quedó `null`; causa: el merge había eliminado los bloques `init { onIntent(...) }` presentes en la rama hotfix. Se restauraron en `ProfileViewModel.kt`, `HelpEducationViewModel.kt` y `PrivacyNoticeViewModel.kt`; `RecurringPaymentsViewModel.kt` ya conservó su `init` de `origin/main`.
- **Entorno:** Windows 11 · PowerShell · Android Studio JBR (`JAVA_HOME=C:\Users\demon\AppData\Local\Programs\Android Studio\jbr`) · Kotlin 2.2.10 · Compose Material 3 · Gradle configuration cache reutilizada.
- **Resultados de validación reales:**
  - Búsqueda de marcadores `^(<<<<<<<|=======|>>>>>>>)` en `app/src/**/*.{kt,xml}` → **0 coincidencias**; los `=======` en `app/build/outputs/**` y `.opencode/node_modules/**` son falsos positivos generados/no fuente.
  - `git diff --check` → sin errores de whitespace; único aviso: `LF will be replaced by CRLF` en `ProfileViewModelRegressionTest.kt`.
  - `.\gradlew.bat assembleDebug testDebugUnitTest` → **BUILD SUCCESSFUL in 40s** · APK debug generado · 337/337 tests unitarios (0 fallos, 0 errores) en 41 clases de resultados.
- **Riesgos y pendientes:** no se ejecutó `lintDebug` en este merge porque la validación acordada fue `assembleDebug` + `testDebugUnitTest`; la lógica nueva de Budgets/Analytics/Notificaciones/Recordatorios se conservó de `origin/main` pero no se probó contra backend real; no se hizo push, despliegue ni activación de servicios con costo. El merge queda pendiente de `git add .` + `git commit --no-edit` tras esta evidencia.

## 56. Evidencia — Lote 1 de remediación del contrato V6.0.2 (2026-11-28)
- **Fecha:** 2026-11-28 · **Mandato:** humano autorizó únicamente el Lote 1 de `specs/120-contratos-end-to-end` con las definiciones de `E041 GoalPatch`, `QuietHours`, `deviceRegistrationId`, política ETag y `E063 Accepted`; quedó prohibido avanzar al Lote 2, hacer commit/push o usar datos reales.
- **Decisiones vigentes aplicadas:** importes financieros como `String`; `GoalPatch` con `status` restringido a `active|achieved|archived` y sin `savedAmount`/`version`; `QuietHours` en `HH:mm`; `AcceptedDto` con `status=accepted`; colecciones `notifications`, `reminders`, `pushDevices` en exportación; `ETag` o `"\"v$version\""` como `If-Match`; en presupuestos se exige GET con `period` y ETag `"\"bYYYY-MM-N\""`, rechazando `"v1"`; HTTP 412 se mapea a `HttpErrorType.PreconditionFailed` y `AuthErrorKind.CONFLICT`; `E063` devuelve `accepted/requestId` y su estado queda disponible para el sondeo del Lote 2.
- **Archivos productivos modificados (5):**
  - `app/src/main/java/mx/nexum/app/core/network/HttpContracts.kt`
  - `app/src/main/java/mx/nexum/app/core/network/SafeApiCall.kt`
  - `app/src/main/java/mx/nexum/app/financial/data/FinancialRepository.kt`
  - `app/src/main/java/mx/nexum/app/financial/data/dto/FinancialDtos.kt`
  - `app/src/main/java/mx/nexum/app/financial/data/network/FinancialApiService.kt`
- **Archivos de prueba modificados/creados (4 + 1 fixture):**
  - `app/src/test/java/mx/nexum/app/financial/data/V602ContractShapeTest.kt` (creado, 7 pruebas)
  - `app/src/test/java/mx/nexum/app/core/contract/RestContractTest.kt`
  - `app/src/test/java/mx/nexum/app/core/contract/RetryAndFallbackContractTest.kt`
  - `app/src/test/java/mx/nexum/app/core/contract/NoSensitiveDataContractTest.kt`
  - `app/src/test/resources/contract/error_412.json` (creado; catálogo 16 → 17 fixtures)
  - `specs/120-contratos-end-to-end/task.md` (N120-T04…T06 marcados tras verificación)
- **Entorno:** Windows 11 · PowerShell · Gradle wrapper con configuration cache reutilizada · Android Studio JBR · Kotlin 2.2.10 · AGP 9.3.3 · Compose Material 3 · Retrofit 2.11.0 · Gson.
- **Resultados de validación reales:**
  - `& ".\gradlew.bat" testDebugUnitTest` → fallo del tool `ChildProcess.kill`; se usó `cmd /c "gradlew.bat testDebugUnitTest"` sin cambiar la tarea Gradle.
  - Primera ejecución: **FALLIDA** por `FinancialRepository.kt:706` (`UserExportResponse` pasado a `responseResult`) y `:826` (`return` en function expression body). Corregido con acceso directo a `getUserExport` y `getBudgets` como block body.
  - Segunda ejecución: **FALLIDA** por `when` no exhaustivo en `RetryAndFallbackContractTest.kt:196` y errores en `V602ContractShapeTest.kt:39` (`List<Method>` no aplanado). Corregido agregando `PreconditionFailed` a `ABORT` y `.flatten()`.
  - Tercera ejecución: **FALLIDA** por 3 pruebas: catálogo seguía esperando 16 fixtures, reflexión Java veía firmas suspend con `Continuation`, y `getDeclaredMethod` no encontraba `logout(String)`. Corregido con catálogo 17, validación de firma en fuente y búsqueda por nombre.
  - Cuarta ejecución: **FALLIDA** por regex de firma (`[^)]*` cortaba en `@Header("Authorization")` y `AuthApiService` usa `Response` importado). Corregido con `[\s\S]*?` y `(?:retrofit2\.)?Response<`.
  - `cmd /c "gradlew.bat testDebugUnitTest"` → **BUILD SUCCESSFUL in 19s** · 344 tests, 0 fallos, 0 errores.
  - `cmd /c "gradlew.bat assembleDebug"` → **BUILD SUCCESSFUL in 1m 13s** · APK debug generado.
- **Riesgos y pendientes:** no se ejecutó `lintDebug` porque el mandato solo pidió tests y `assembleDebug`; no se probó contra backend Go ni se acredita aprobación externa; Lote 2 queda sin ejecutar (UI de `BudgetsViewModel` aún envía `"v1"`, Keystore, logging, logout E060, polling E061); no se realizó commit, push, merge, despliegue ni llamada a servicios externos.

## 57. Evidencia — Lote 2 de remediación del contrato V6.0.2 (2026-11-28)
- **Fecha:** 2026-11-28 · **Mandato:** humano autorizó únicamente el Lote 2 de `specs/120-contratos-end-to-end` (propagación UI/ETag), sin Lote 3, commit ni push.
- **Decisiones vigentes aplicadas:** ningún fallback `"v1"` ni `version` de `Intent` como `If-Match`; el ETag se deriva del `GET` vigente (`version` del DTO o cabecera del repositorio); ante `412` se recarga el recurso y se muestra un mensaje de confirmación, sin reintentar la escritura original; `E048` se consulta con `period` explícito y cursor completo antes de `E049`; `E058` reconstruye los 9 campos desde la última preferencia cargada; `E063` usa `202 Accepted` y sondea `E061` hasta 3 veces con backoff corto en corrutina; `E020` usa el flujo paginado completo y cancelación de trabajo.
- **Archivos productivos modificados (6):**
  - `app/src/main/java/mx/nexum/app/financial/ui/BudgetsViewModel.kt`
  - `app/src/main/java/mx/nexum/app/financial/ui/ProfileViewModel.kt`
  - `app/src/main/java/mx/nexum/app/financial/ui/NotificationsViewModel.kt`
  - `app/src/main/java/mx/nexum/app/financial/ui/RecurringPaymentsViewModel.kt`
  - `app/src/main/java/mx/nexum/app/financial/ui/RemindersViewModel.kt`
  - `app/src/main/java/mx/nexum/app/financial/ui/ExportDataDialog.kt`
- **Archivos de prueba y documentación modificados/creados (3):**
  - `app/src/test/java/mx/nexum/app/financial/ui/V602UiPropagationTest.kt` (creado, 7 pruebas)
  - `specs/120-contratos-end-to-end/task.md` (N120-T07…T09 marcados tras verificación)
  - `memoria.md` (esta evidencia)
- **Entorno:** Windows 11 · PowerShell · Gradle wrapper con configuration cache reutilizada · Android Studio JBR · Kotlin 2.2.10 · AGP 9.3.3 · Compose Material 3 · Coroutines Test · JUnit 4.
- **Resultados de validación reales:**
  - Primera ejecución: **FALLIDA** por 2 expectativas de prueba: recarga posterior al guardar duplicaba llamadas `GET`, y el perfil solo recargaba una vez tras el conflicto. Se ajustaron las aserciones a la secuencia real, sin cambiar el comportamiento productivo.
  - `cmd /c "gradlew.bat testDebugUnitTest"` → **BUILD SUCCESSFUL in 29s** · 351 tests, 0 fallos, 0 errores.
  - `cmd /c "gradlew.bat assembleDebug"` → **BUILD SUCCESSFUL in 24s** · APK debug generado.
  - `cmd /c "gradlew.bat lintDebug"` → **BUILD SUCCESSFUL in 4m 26s** · reportes `app/build/reports/lint-results-debug.html` y `.sarif`; SARIF sin `"level": "error"`.
  - `git diff --check` → sin errores de whitespace; solo avisos `LF will be replaced by CRLF` en archivos edited.
- **Riesgos y pendientes:** el cableado del botón «Cancelar» del diálogo al `ProfileIntent.CancelExport` requiere modificar `MainAppShell.kt`, que quedó fuera del alcance autorizado; el parámetro `onCancel` existe con default `onDismiss` y el ViewModel cancela trabajo previo, `onCleared()` y cancelación explícita. No se probó contra backend Go; no se acredita aprobación externa; Lote 3 (`050-sesion-credenciales`) no se tocó; no se realizó commit, push, merge, despliegue ni llamada a servicios externos.

## 58. Evidencia — Lote 3 de sesión y custodia de credenciales (2026-11-28)
- **Fecha:** 2026-11-28 · **Mandato:** humano autorizó únicamente el Lote 3 de `specs/050-sesion-credenciales` para migrar credenciales/tokens a almacenamiento cifrado con Android Keystore según contrato V6.0.2 §1.2; quedó prohibido avanzar al Lote 4, hacer commit/push y usar datos reales.
- **Decisión vigente:** se usa `androidx.security:security-crypto:1.1.0` con `EncryptedSharedPreferences` y `MasterKey`; clave maestra `AES256_GCM`, llaves de preferencias `AES256_SIV`, valores `AES256_GCM`. El proveedor de identidad y el login funcional siguen bloqueados; no se introdujeron proveedores, pantallas financieras, contraseñas ni tokens FCM en almacenamiento.
- **Archivos productivos y de configuración modificados (8):**
  - `gradle/libs.versions.toml`
  - `app/build.gradle.kts`
  - `app/src/main/java/mx/nexum/app/auth/data/TokenStorage.kt`
  - `app/src/main/java/mx/nexum/app/core/session/InMemoryCredentialStorage.kt`
  - `app/src/main/java/mx/nexum/app/core/di/AppContainer.kt`
  - `app/src/main/AndroidManifest.xml`
  - `app/src/main/res/xml/backup_rules.xml`
  - `app/src/main/res/xml/data_extraction_rules.xml`
- **Archivos de prueba y documentación modificados/creados (3):**
  - `app/src/test/java/mx/nexum/app/auth/V603KeystoreCredentialStorageTest.kt` (creado, 7 pruebas)
  - `specs/050-sesion-credenciales/task.md` (N050-T01…T03 marcados tras verificación)
  - `memoria.md` (esta evidencia)
- **Detalles de implementación:** `EncryptedTokenStorage.save` escribe `accessToken`, `refreshToken`, `sessionId`, `expiresIn` y `user` en una sola transacción `commit()`; `current()` reconstruye la sesión o devuelve `null` si faltan campos; `clear()` ejecuta `edit().clear().commit()`. `EncryptedCredentialStorage` hace lo propio para la sesión técnica con `expiresAt`. `SharedTokenStorage.instance` se conservó para no romper `AuthFlow.kt`, `MainAppShell.kt`, `SettingsViewModel.kt`, `NetworkModule.kt` y `TokenAuthenticator.kt`; el delegate se sustituye en `onCreate()` por la implementación cifrada. `DefaultAppContainer` pasó a ser `Application`, se registró con `android:name=".core.di.DefaultAppContainer"` y ofrece constructores para contexto Android y para inyección de dobles JVM.
- **Exclusión de datos:** `android:allowBackup="false"`; `backup_rules.xml` y `data_extraction_rules.xml` excluyen `nexum_secure_session.xml` del dominio `sharedpref`, tanto en `cloud-backup` como en `device-transfer`.
- **Entorno:** Windows 11 · PowerShell · Gradle wrapper con configuration cache · Android Studio JBR · Kotlin 2.2.10 · AGP 9.3.3 · AndroidX Security Crypto 1.1.0 · Gson · JUnit 4 · Coroutines Test.
- **Resultados de validación reales:**
  - Primera ejecución: **FALLIDA** por 7 errores `Unresolved reference 'instance'` en `AuthFlow.kt`, `MainAppShell.kt` y `SettingsViewModel.kt`; se restauró `SharedTokenStorage.instance` como fachada con delegate mutable.
  - `.\gradlew.bat testDebugUnitTest` → **BUILD SUCCESSFUL in 2m 28s** · 358 tests, 0 fallos, 0 errores.
  - `cmd /c "gradlew.bat assembleDebug"` → dos veces `Unknown: ChildProcess.kill` del tool de terminal, sin salida Gradle; `.\gradlew.bat assembleDebug` → **BUILD SUCCESSFUL in 8s**, 36 tareas up-to-date, APK debug generado.
  - `.\gradlew.bat lintDebug` → **BUILD SUCCESSFUL in 4m 39s** · reportes `app/build/reports/lint-results-debug.html`, `.sarif`, `.txt` y `.xml`; SARIF con 0 entradas `"level": "error"`.
  - Compilación mostró advertencias de deprecación de Java para `EncryptedSharedPreferences`, `MasterKey`, `KeyScheme` y los esquemas de cifrado; no son errores.
  - `git diff --check` → sin errores de whitespace; solo avisos `LF will be replaced by CRLF` en archivos edited.
- **Riesgos y pendientes:** `security-crypto` 1.1.0 está deprecado aguas arriba y no tendrá nuevas versiones, pero fue el mecanismo exigido por el mandato; conviene registrar una futura decisión de migración antes de cambiarlo. No se ejecutó prueba en dispositivo/emulador ni contra backend real, por lo que Keystore y las reglas de backup no están verificadas en caja negra. El proveedor de identidad, login funcional, E060 y E014 siguen sin implementarse fuera de esta custodia. No se avanzó al Lote 4 (`090-devsecops-android`); no se realizó commit, push, merge, despliegue ni llamada a servicios externos.

## 59. Evidencia — Lote 4 de logging HTTP seguro V6.0.2 (2026-11-28)
- **Fecha:** 2026-11-28 · **Mandato:** humano autorizó únicamente el Lote 4 de `specs/090-devsecops-android` para configurar logging HTTP seguro; quedó prohibido avanzar al Lote 5 (`160-Logout`), hacer commit/push y usar datos reales.
- **Decisión vigente:** `BuildConfig.DEBUG` controla el único interceptor de logging; en debug se usa `HttpLoggingInterceptor.Level.BASIC`, en release no se adjunta interceptor. Quedan prohibidos `Level.BODY` y `Level.HEADERS` sin redacción; no se añaden `Authorization`, tokens ni datos financieros al log.
- **Archivos productivos y de configuración modificados (2):**
  - `app/build.gradle.kts`
  - `app/src/main/java/mx/nexum/app/auth/data/network/NetworkModule.kt`
- **Archivos de prueba y documentación modificados/creados (3):**
  - `app/src/test/java/mx/nexum/app/auth/V604HttpLoggingTest.kt` (creado, 4 pruebas)
  - `specs/090-devsecops-android/task.md` (N090-T04…T06 marcados tras verificación)
  - `memoria.md` (esta evidencia)
- **Detalles de implementación:** `buildFeatures` incluye `buildConfig = true`; `newSecureClientBuilder()` centraliza `OkHttpClient.Builder`, adjunta logging solo si `BuildConfig.DEBUG` y es invocado por `authOkHttpClient` (cliente separado de autenticación/refresh E003) y por `createAuthenticatedOkHttpClient` (cliente protegido). Se eliminó el import muerto `java.util.concurrent.TimeUnit`. No se añadieron timeouts, `sslSocketFactory`, `hostnameVerifier` ni `CertificatePinner`; el interceptor de `Authorization` existente quedó intacto.
- **Entorno:** Windows 11 · PowerShell · Gradle wrapper con configuration cache · Android Studio JBR · Kotlin 2.2.10 · AGP 9.3.3 · OkHttp · Retrofit · JUnit 4.
- **Resultados de validación reales:**
  - Primera ejecución: **FALLIDA** en `V604HttpLoggingTest.kt:65` y `:74` por `fun interceptors(): List<Interceptor>` deprecated, elevado a error; se sustituyó por la propiedad `interceptors`.
  - `.\gradlew.bat testDebugUnitTest` → **BUILD SUCCESSFUL in 31s** · 362 tests, 0 fallos, 0 errores.
  - `.\gradlew.bat assembleDebug` → **BUILD SUCCESSFUL in 20s** · APK debug generado.
  - `.\gradlew.bat lintDebug` → **BUILD SUCCESSFUL in 3m 48s** · reportes `app/build/reports/lint-results-debug.html` y `.sarif`; SARIF con 0 entradas `"level": "error"`.
  - `git diff --check` → sin errores de whitespace; solo avisos `LF will be replaced by CRLF` en archivos edited.
- **Riesgos y pendientes:** no se ejecutó Gitleaks, prueba en dispositivo/emulador ni build `release` con `BuildConfig.DEBUG=false`; la cobertura de release es estructural (`if (BuildConfig.DEBUG)`) y no caja negra. No se modificaron `app/lint.xml`, `DevSecOpsVerificationTest.kt`, gates previos ni ninguna funcionalidad financiera. No se avanzó al Lote 5 (`160-Logout`); no se realizó commit, push, merge, despliegue ni llamada a servicios externos.

## 60. Evidencia — Lote 5 de logout seguro E059→E060→E004 (2026-11-28)
- **Fecha:** 2026-11-28 · **Mandato:** humano autorizó únicamente el Lote 5 de `specs/160-Logout` para implementar el ciclo seguro de cierre de sesión, registro/revocación del dispositivo push, logout real desde Ajustes y cableado de cancelación de exportación; quedó prohibido avanzar al Lote 6 (`specs/350-Metas-Ahorro`), hacer commit/push y usar datos reales.
- **Decisión vigente:** el identificador devuelto por `E059` (`PushDeviceResponse.id`) se guarda como `deviceRegistrationId` en `TokenStorage`; nunca se usa el token FCM ni identificadores de hardware, y ningún archivo del ciclo registra tokens o IDs en claro. `AuthRepositoryImpl.logout()` intenta `E060` antes de `E004` solo si hay identificador y conectividad; `204`/`404` cuentan como revocación, mientras que fallo de red continúa con logout local sin afirmar revocación remota. La purga en `finally` elimina credenciales, identificador de dispositivo, caché privada y renovación activa, y emite `AuthEffect.NavigateToLogin`.
- **Archivos productivos modificados (6):**
  - `app/src/main/java/mx/nexum/app/auth/data/TokenStorage.kt`
  - `app/src/main/java/mx/nexum/app/auth/data/AuthRepository.kt`
  - `app/src/main/java/mx/nexum/app/financial/ui/SettingsViewModel.kt`
  - `app/src/main/java/mx/nexum/app/financial/ui/SettingsScreen.kt`
  - `app/src/main/java/mx/nexum/app/financial/ui/NotificationsViewModel.kt`
  - `app/src/main/java/mx/nexum/app/financial/ui/MainAppShell.kt`
- **Archivos de prueba y documentación modificados/creados (3):**
  - `app/src/test/java/mx/nexum/app/auth/V605LogoutLifecycleTest.kt` (creado, 9 pruebas)
  - `specs/160-Logout/task.md` (N160-T07…T10 marcados tras verificación)
  - `memoria.md` (esta evidencia)
- **Detalles de implementación:** `TokenStorage` añadió defaults `saveDeviceRegistrationId`/`deviceRegistrationId`; `EncryptedTokenStorage` persiste el valor en `SecureSessionPreferences.DEVICE_REGISTRATION_ID` con `commit()`, y `InMemoryTokenStorage` lo elimina en `clear()`. `AuthRepositoryImpl` acepta `revokePushToken`, `hasNetwork` y `onLocalCleanup` inyectables; `MainAppShell.kt` construye el revocador con `FinancialRepository.deletePushToken`, mapea `404` como éxito, consulta conectividad con `ConnectivityManager` y limpia `DefaultAppContainer.cacheManager`. `SettingsScreen` usa `RequestLogout`/`DismissLogoutDialog`/`ConfirmLogout`; `SettingsViewModel` invoca al repositorio real y muestra "Sesión cerrada localmente." `ExportDataDialog.onCancel` llama a `ProfileIntent.CancelExport` y cierra el overlay. No se añadió `ACCESS_NETWORK_STATE` por estar fuera de alcance.
- **Entorno:** Windows 11 · PowerShell · Gradle wrapper con configuration cache · Android Studio JBR · Kotlin 2.2.10 · AGP 9.3.3 · Compose Material 3 · JUnit 4 · Coroutines Test.
- **Resultados de validación reales:**
  - Fallas corregidas: `NoSuchFileException` en pruebas de fuente por rutas relativas al módulo `app`; se centralizó `projectRoot` buscando `settings.gradle.kts`. `assertEquals(1, logoutCalls)` devolvió `0` por dispatcher diferido; se añadió `advanceUntilIdle()`. `lintDebug` marcó `MissingPermission` en `ConnectivityManager.getActiveNetwork`; se acotó con `@SuppressLint("MissingPermission")` y fallback seguro sin modificar el manifiesto.
  - `.\gradlew.bat testDebugUnitTest` → **BUILD SUCCESSFUL in 55s** · 371 tests, 0 fallos, 0 errores.
  - `.\gradlew.bat assembleDebug` → **BUILD SUCCESSFUL in 20s** · APK debug generado.
  - `.\gradlew.bat lintDebug` → **BUILD SUCCESSFUL in 2m 47s** · reportes HTML y SARIF generados, 0 entradas `"level": "error"`.
  - `git diff --check` → sin errores de whitespace; solo avisos `LF will be replaced by CRLF` en archivos edited.
- **Riesgos y pendientes:** no se probó registro FCM real, revocación HTTP contra backend ni comportamiento en dispositivo/emulador; la cobertura es unitaria y estructural. Sin `ACCESS_NETWORK_STATE`, `hasActiveNetwork` degrada a `true` ante `SecurityException` y el fallo de `E060` continúa con logout local, sin afirmar revocación. El mensaje de Ajustes dice explícitamente "Sesión cerrada localmente." para no prometer confirmación servidora. No se modificaron `app/lint.xml`, gates previos ni funcionalidad financiera. No se avanzó al Lote 6 (`specs/350-Metas-Ahorro`); no se realizó commit, push, merge, despliegue ni llamada a servicios externos.

## 61. Evidencia — Lote 6 de aportaciones a metas E043→E044 (2026-11-28)
- **Fecha:** 2026-11-28 · **Mandato:** humano autorizó únicamente el Lote 6 de `specs/350-Metas-Ahorro` para implementar previsualización obligatoria, confirmación humana explícita, idempotencia y refresco posterior; quedó prohibido avanzar al Lote 7 (`specs/400-Registrar-Movimiento`), hacer commit/push y usar datos reales.
- **Alcance real:** E043 y E044 no aparecían en la spec/plan originales de `350-Metas-Ahorro`, pero fueron incorporados por mandato humano explícito bajo contrato V6.0.2 §2/§4; no se modificaron DTOs, repositorio, API, mocks ni otros ViewModels.
- **Decisión vigente:** la validación local usa `BigDecimal.longValueExact()` sobre cadenas `^\d+\.\d{2}$`, currency fija `MXN`, 1–12 metas únicas y suma exacta en centavos; el backend conserva autoridad definitiva. El botón final de `GoalsScreen.kt` solo se habilita con `state.canConfirmContribution`, que exige `canCommit == true` del preview y ausencia de errores. Una clave UUID en memoria se genera en el primer preview, se reutiliza mientras el resultado sea incierto y se descarta tras éxito o nueva intención.
- **Archivos productivos modificados (2):**
  - `app/src/main/java/mx/nexum/app/financial/ui/GoalsViewModel.kt`
  - `app/src/main/java/mx/nexum/app/financial/ui/GoalsScreen.kt`
- **Archivos de prueba y documentación modificados/creados (3):**
  - `app/src/test/java/mx/nexum/app/financial/ui/V606GoalContributionFlowTest.kt` (creado, 6 pruebas)
  - `specs/350-Metas-Ahorro/task.md` (N350-T07…T10 marcados tras verificación)
  - `memoria.md` (esta evidencia)
- **Detalles de implementación:** `GoalsViewModelPorts` abstrae carga, creación de meta, preview E043, creación E044, detalle, resumen y reloj para pruebas; el constructor público sigue recibiendo `FinancialRepository` y no cambia `FinancialViewModelFactory`. `GoalsUiState` añade entradas de aportación, preview y banderas `isPreviewing`/`isCommitting`, sin exponer la clave de idempotencia. `GoalsIntent` incorpora apertura/cierre, actualización de montos, preview y confirmación. `GoalsEffect.ContributionCommitted` señala éxito. `occurredAt` usa `Instant.now().toString()` (RFC3339 UTC). Tras éxito se recargan `getGoalsOleada2()`, `getGoalDetail()` por meta única y `getFinancialSummary()`.
- **Entorno:** Windows 11 · PowerShell · Gradle wrapper con configuration cache · Android Studio JBR · Kotlin 2.2.10 · AGP 9.3.3 · Compose Material 3 · JUnit 4 · Coroutines Test.
- **Resultados de validación reales:**
  - `.\gradlew.bat testDebugUnitTest` → **BUILD SUCCESSFUL in 1m 32s** · 377 tests, 0 fallos, 0 errores.
  - `.\gradlew.bat assembleDebug` → **BUILD SUCCESSFUL in 1m 2s** · APK debug generado.
  - `.\gradlew.bat lintDebug` → **BUILD SUCCESSFUL in 3m 13s** · reportes HTML y SARIF generados, 0 entradas `"level": "error"`.
  - `git diff --check` → sin errores de whitespace; solo avisos `LF will be replaced by CRLF` en archivos editados.
- **Riesgos y pendientes:** no se probó backend real, HTTP 201 caja negra ni Compose instrumentado; el repositorio existente traduce la respuesta `201` de E044 a `AuthResult.Success`, pero el ViewModel solo observa ese resultado. La clave de idempotencia vive en memoria y no sobrevive a muerte de proceso. El refresco del resumen financiero se ejecuta en repositorio, pero la actualización visible de `FinancialSummaryViewModel` requiere cableado fuera de alcance. No se avanzó al Lote 7 (`specs/400-Registrar-Movimiento`); no se realizó commit, push, merge, despliegue ni llamada a servicios externos.

## 62. Evidencia — Lote 7 de voz E075 y alta confirmada E028 (2026-11-28)
- **Fecha:** 2026-11-28 · **Mandato:** humano autorizó únicamente `specs/400-Registrar-Movimiento` para alinear `E075` y `E028` con contrato V6.0.2 §2/§4; quedó prohibido avanzar a otra unidad y ejecutar commit/push.
- **Decisión vigente por mandato humano:** la spec/plan/task de Fase A excluían captura de voz y `saving`, y limitaban el tipo a `ant`/`fixed`. El mandato explícito prevalece para este lote: la revisión editable admite `expense`, `income` y `saving`, y consume voz ya transcrita. No se modificó la constitución ni se marcó como aprobada una enmienda formal; la discrepancia queda registrada aquí.
- **Alcance real:** no hicieron falta cambios en DTOs: `VoiceParseRequest`, `VoiceParseResponse` y `CreateMovementOleada2Request` ya tenían la forma requerida. Tampoco se añadió `RECORD_AUDIO` al manifiesto ni permisos nuevos.
- **Archivos productivos modificados (5):**
  - `app/src/main/java/mx/nexum/app/financial/ui/VoiceAssistantDialog.kt`
  - `app/src/main/java/mx/nexum/app/financial/ui/MainAppShell.kt`
  - `app/src/main/java/mx/nexum/app/financial/ui/MovementsListViewModel.kt`
  - `app/src/main/java/mx/nexum/app/financial/ui/RegisterMovementViewModel.kt`
  - `app/src/main/java/mx/nexum/app/financial/ui/RegisterMovementScreen.kt` (ajuste de compilación al nuevo estado/intenciones; no se introdujo funcionalidad nueva)
- **Archivos de prueba y documentación (3):**
  - `app/src/test/java/mx/nexum/app/financial/ui/V607VoiceMovementFlowTest.kt` (creado, 9 pruebas)
  - `specs/400-Registrar-Movimiento/task.md` (N400-T07…T11 marcados tras verificación)
  - `memoria.md` (esta evidencia)
- **Detalles de implementación:** `VoiceTextValidator` valida 1–500 caracteres `trimmed`; `MainAppShell` invoca `financialRepository.parseVoice(text, "es-MX")` y carga `getCategories()` de E022 antes de abrir el diálogo. `VoiceAssistantDialog` mantiene el campo manual habilitado aunque falte micrófono/permiso, usa `RecognizerIntent` del sistema sin subir audio y nunca dispara E028 desde la interpretación. `RegisterMovementViewModel` aplica la propuesta a un formulario editable con descripción 1–120, importe `String` exacto, moneda `MXN`, tipo de la lista autorizada, `categoryId` activo y `occurredAt` RFC3339 UTC; bloquea la confirmación si la intención es `unknown`, `requiresConfirmation` es falso, la moneda difiere o el monto es `0.00`. `Save` y `RetryCreateMovement` reutilizan una clave UUID por borrador; tras éxito se consume y se refrescan E027/E026/E051/E050. No se loggeriza transcripción, clave ni dato financiero.
- **Entorno:** Windows 11 · PowerShell · Gradle wrapper con configuration cache · Android Studio JBR · Kotlin 2.2.10 · AGP 9.3.3 · Compose Material 3 · Gson · JUnit 4 · Coroutines Test.
- **Resultados de validación reales:**
  - `.\gradlew.bat testDebugUnitTest` → **BUILD SUCCESSFUL in 27s** · 386 tests, 0 fallos, 0 errores.
  - `.\gradlew.bat assembleDebug` → **BUILD SUCCESSFUL in 37s** · APK debug generado.
  - `.\gradlew.bat lintDebug` → **BUILD SUCCESSFUL in 4m 53s** · HTML y SARIF generados, 0 entradas `"level": "error"`.
  - `git status` → rama `developer`, sincronizada con `origin/developer`, sin cambios staged; 40 archivos modificados y 8 sin seguimiento (incluye `V607VoiceMovementFlowTest.kt`).
  - `git diff --stat` → 40 files changed, 2609 insertions(+), 434 deletions(-) en archivos rastreados; el archivo nuevo de prueba no entra en ese conteo.
  - `git diff --check` → sin errores de whitespace; solo avisos `LF will be replaced by CRLF`.
- **Riesgos y pendientes:** no se probó backend real, HTTP 201 caja negra, Compose instrumentado ni reconocimiento de voz en dispositivo/emulador. El permiso `RECORD_AUDIO` sigue sin declararse; el reconocimiento depende de una.activity del sistema y, si no está disponible, solo queda la entrada manual. La clave de idempotencia es volátil en memoria y no sobrevive a muerte de proceso. No se ejecutó commit, push, merge ni despliegue; se requiere confirmación humana antes de subir a `developer`.

## 63. Evidencia — Lote secuencial E014/E070/E071/E072/E073/E074 (2026-11-29)
- **Fecha/entorno:** 2026-11-29 · Windows 11 · PowerShell 5.1 · Gradle wrapper con configuration cache · Android Studio JBR · Kotlin 2.2.10 · AGP 9.3.3 · Compose Material 3 · JUnit 4 · Coroutines Test.
- **Mandato:** humano autorizó «Ejecuta el plan secuencial autorizado» para completar 75/75 endpoints, una unidad activa por solicitud, sin commit/push/merge/despliegue.
- **Decisiones humanas vigentes:** E014 prevalece contrato V6.0.2 (`DELETE_MY_ACCOUNT` + `currentPassword`, `202 scheduled`, URL `https://nexumpr.github.io/nexum-privacidad/eliminar-cuenta/`) sobre la spec anterior; lote secuencial; E074 bloquea financieras + export + `deleteAccount`, excluye perfil/notificaciones/recordatorios/push tokens y falla cerrado; E070/E071 solo `items` sin `cursor/limit`.
- **E014 (`specs/260-Eliminar-Cuenta`):** `AuthRepository.purgeLocalState()`, callback en `MainAppShell`, `FinancialRepositoryImpl.deleteAccount()` con purga en éxito/timeout y no en errores HTTP, diálogo en Ajustes con campos limpios y `error.details`, navegación a Login. Se reescribió spec/plan/task a V6.0.2. Pruebas focales: `E014AccountDeletionContractTest`, `E014DeleteAccountViewModelTest`, `V602ContractShapeTest` y `NoSensitiveDataContractTest` → BUILD SUCCESSFUL tras corregir el test de error con detalles.
- **E070/E071 (`specs/431-Ayuda-Educacion`):** `HelpEducationViewModel` consume solo FAQ/tips; `HelpEducationScreen` elimina health y fallbacks inventados; estados vacío/error/reintento; `MviViewModel` incorpora `launchDispatcher()` inyectable para pruebas deterministas sin cambiar producción. `HelpContentHttpContractTest` → BUILD SUCCESSFUL (5 tests).
- **E074 (`specs/430-Modo-Sandbox-Demo`):** `DemoModeGate` con `Mutex`, caché por token, single-flight y fail-closed; `GatedFinancialRepository` bloquea operaciones financieras, exportación y `deleteAccount`, delega perfil/FAQ/health/notificaciones/recordatorios/push; `MainAppShell` integra el gate sin tocar ViewModels/screens. `DemoModeGateContractTest` + `GatedFinancialRepositoryContractTest` → BUILD SUCCESSFUL (8 tests).
- **E072/E073 (`specs/432-Diagnostico-Salud`):** solo pruebas y fixtures `health_live_503.json` / `health_ready_503.json`; `HealthDiagnosticsContractTest` verifica live/ready públicos, `503` retryable y token intacto, y ausencia de sondas en `financial/ui` → BUILD SUCCESSFUL (3 tests).
- **Fixtures:** catálogo sintético ampliado de 22 a 30 JSON: +2 E014, +2 FAQ/tips vacíos, +2 demo bootstrap, +2 health 503; `NoSensitiveDataContractTest` verifica 30 y ausencia de secretos.
- **Resultados de validación reales:**
  - `.\gradlew.bat testDebugUnitTest` → **BUILD SUCCESSFUL**, 56 suites, **420 tests, 0 fallos, 0 errores** (conteo de XML Gradle).
  - `.\gradlew.bat assembleDebug` → **BUILD SUCCESSFUL**, APK debug generado.
  - `.\gradlew.bat lintDebug --no-daemon` → **BUILD SUCCESSFUL** (tras reanudar análisis interrumpido por timeout de herramienta).
  - `git status --short` → 86 rutas; `git diff --stat` → 50 archivos rastreados, 3233 inserciones(+), 831 deletions(-); avisos LF→CRLF sin errores.
- **Riesgos y pendientes:** no se probó backend real ni Compose instrumentado; E014 asume que `202` significa eliminación programada y revocación de sesiones según contrato elegido; E074 mantiene caché en memoria y se rehidrata al reiniciar proceso; health sigue fuera de UI normal; no se ejecutó commit, push, merge ni despliegue.

## 64. Evidencia — `specs/433-Demo-OptIn-Sandbox` (2026-11-29)
- **Mandato y decisiones:** humano autorizó `implementa specs/433-Demo-OptIn-Sandbox`. Prevalecen: arranque siempre normal tras login; bootstrap E074 en segundo plano sin activar gate; botón “Demo” solo en Ajustes y solo si `enabled=true`; vista sandbox como overlay con datos sintéticos; salida por botón, back o dismiss sin logout ni purge; `enabled=false` o fallo mantiene gate inactivo.
- **Relación SDD:** esta unidad supera la activación automática y la regla “sin cambios UI/VM” de `specs/430-Modo-Sandbox-Demo`, sin alterar el contrato HTTP ni el alcance del decorador. Se crearon `spec.md`, `plan.md` y `task.md`; `task.md` quedó completamente verificado.
- **Cambios productivos:** `DemoModeGate.kt` pasa a interruptor explícito sin HTTP/caché; `SettingsViewModel.kt` añade `demoBootstrapEnabled`, `OpenDemo` y `NavigateToDemo`; `FinancialViewModelFactory` recibe `bootstrapRepository` para usar el repositorio base; `SettingsScreen.kt` muestra el botón condicional; `MainAppShell.kt` activa el gate al entrar al overlay `"demo"`, define `exitDemo()` y usa el mismo camino en back/dismiss; `DemoBootstrapScreen.kt` es nueva y muestra datos sintéticos más “Salir de la demo”. `GatedFinancialRepository.kt` no requirió cambios.
- **Pruebas:** `DemoModeGateContractTest` reescrito; `GatedFinancialRepositoryContractTest` adaptado a activación manual; `SettingsViewModelDemoBootstrapTest`, `DemoBootstrapUiContractTest` nuevos; `LoginViewModelTest` y `V605LogoutLifecycleTest` ampliados con invariantes de arranque y salida.
- **Entorno:** Windows 11 · PowerShell 5.1 · Gradle wrapper con configuration cache · Android Studio JBR · Kotlin 2.2.10 · AGP 9.3.3 · Compose Material 3 · JUnit 4 · Coroutines Test.
- **Resultados de validación reales:**
  - `.\gradlew.bat testDebugUnitTest` → **BUILD SUCCESSFUL in 3m 17s**; 58 suites, **427 tests, 0 fallos, 0 errores** (XML Gradle).
  - `.\gradlew.bat assembleDebug` → **BUILD SUCCESSFUL in 16s**; APK debug generado.
  - `.\gradlew.bat lintDebug --no-daemon` → **BUILD SUCCESSFUL in 13m 25s**; HTML y SARIF generados, sin `"level": "error"`.
  - `git diff --check` → sin errores de whitespace; avisos LF→CRLF.
- **Riesgos y pendientes:** el estado de demo es volátil y vuelve a normal tras muerte de proceso; no se reconsulta E074 mientras la demo está activa; no se probó backend real ni Compose instrumentado; no se ejecutó commit, push, merge ni despliegue.

## 65. Evidencia — Lote A instrumentado y `specs/434-Push-FCM-Recordatorios` (2026-11-29)
- **Mandato:** humano autorizó «implementa specs/080-pruebas-mvi-compose» y «implementa specs/434-Push-FCM-Recordatorios». Una unidad activa por solicitud, sin commit/push/merge/despliegue, sin credenciales reales y sin datos financieros personales.
- **Entorno:** Windows 11 · PowerShell 5.1 · Gradle wrapper con configuration cache · Android Studio JBR · Kotlin 2.2.10 · AGP 9.3.3 · Compose Material 3 · JUnit 4 · Coroutines Test · Firebase BoM `35.2.0` · plugin `com.google.gms.google-services` `4.6.0`. Comandos ejecutados desde la raíz del repositorio.
- **Decisión técnica vigente:** `google-services` se aplica solo si existe `app/google-services.json`; no se creó JSON ni proyecto Firebase. El token FCM se usa únicamente con sesión activa y permiso concedido en Android 13+; permiso denegado no bloquea la app. `onNewToken` reutiliza E059 y E060 sigue antes de E004. Ajustes abre el overlay `"reminders"` existente mediante `SettingsIntent.OpenReminders` / `SettingsEffect.NavigateToReminders`.
- **Documentación creada/actualizada:** `specs/434-Push-FCM-Recordatorios/{spec.md,plan.md,task.md,runbook.md}`; `specs/080-pruebas-mvi-compose/task.md`; `specs/README.md`; esta sección. `N434-T04` quedó marcado tras ejecutar y verificar la suite conectada.
- **Cambios productivos:** `gradle/libs.versions.toml`, `build.gradle.kts`, `app/build.gradle.kts`, `app/src/main/AndroidManifest.xml`, `NexumFirebaseMessagingService.kt`, `PushTokenRegistrar.kt`, `MainAppShell.kt`, `SettingsViewModel.kt`, `SettingsScreen.kt`. No se introdujeron endpoints, DTOs ni pantallas financieras nuevas.
- **Pruebas instrumentadas Lote A:** `ExampleInstrumentedTest.kt` corregido al paquete `com.nexum.nexum`; nuevos `V603KeystoreHardwareInstrumentedTest.kt`, `V606GoalContributionComposeTest.kt` y `V607VoiceMovementComposeTest.kt`, con datos sintéticos y sin secretos. Tras el primer fallo en dispositivo, `V606` y `V607` usan `createAndroidComposeRule<ComponentActivity>()`, `waitForIdle()` y, en `V607`, selección del primer nodo “Interpretar (E075)” para evitar el selector ambiguo.
- **Ajustes de regresión necesarios:** `PrivacyAndPermissionsTest.kt` y `DevSecOpsVerificationTest.kt` actualizados porque `POST_NOTIFICATIONS` dejó de ser permiso no autorizado y quedó cubierto por `434`; `RECORD_AUDIO` y los demás permisos sensibles siguen prohibidos.
- **Incidencias corregidas:** primer `assembleDebugAndroidTest` falló por `Unresolved reference: rememberLauncherForActivityResult` y `Not enough information to infer type variable T` en `MainAppShell.kt`; se corrigió el import a `androidx.activity.compose`. El intento de usar `onNewToken(String, Bundle)` falló porque la versión de Firebase solo expone `onNewToken(String)`; se conservó esa firma con `@Suppress("DEPRECATION")`. `testDebugUnitTest` falló inicialmente en 2 tests de manifiesto; tras ajustar las guardas quedó verde. El primer `connectedDebugAndroidTest` con dispositivo autorizado falló en 3 pruebas Compose; se corrigieron las rules/selectores y el rerun quedó verde.
- **Resultados de validación reales:**
  - `.\gradlew.bat testDebugUnitTest` → **BUILD SUCCESSFUL in 8s** en la ejecución final; 58 suites, **427 tests, 0 fallos, 0 errores** (XML Gradle). Ejecución intermedia fallida documentada arriba.
  - `.\gradlew.bat assembleDebug` → **BUILD SUCCESSFUL in 5m 26s**; APK debug generado.
  - `.\gradlew.bat lintDebug` → **BUILD SUCCESSFUL in 37s** en la primera pasada y **BUILD SUCCESSFUL in 2m 14s** tras reanalizar los cambios de `androidTest`; `app/build/reports/lint-results-debug.txt`: **0 errors, 39 warnings**; ningún `"level": "error"` en SARIF.
  - `.\gradlew.bat assembleDebugAndroidTest` → **BUILD SUCCESSFUL in 37s**; 54 tareas up-to-date, APK instrumentado generado. Compilación completa anterior: **BUILD SUCCESSFUL in 7m 17s** tras corregir imports.
  - `git diff --check` → sin errores de whitespace; avisos LF→CRLF.
  - `adb devices` → `adb` no estaba en PATH; se ejecutó `C:\Users\demon\AppData\Local\Android\Sdk\platform-tools\adb.exe devices`. Primero listó `AM6T6XJJL7UW85HM device`; una verificación intermedia mostró `AM6T6XJJL7UW85HM unauthorized`; tras la autorización USB humana del dispositivo volvió a `device`.
  - `.\gradlew.bat connectedDebugAndroidTest` → primer intento **FAILED in 2m 8s**: `Skipping device 'AM6T6XJJL7UW85HM' ... Device is UNAUTHORIZED` y `com.android.builder.testing.api.DeviceException: No online devices found`; segundo intento **FAILED in 45s** por 3 pruebas Compose; rerun final **BUILD SUCCESSFUL in 1m 35s**: `Starting 9 tests on CPH2695 - 16`, `Finished 9 tests`, **0 fallos, 0 omitidos**.
- **Riesgos y pendientes:** no se verificó entrega real de push sin proyecto Firebase ni `google-services.json`; rotación JWT no fue acoplada al token FCM; Firebase depends de Google Play services; hay warnings de deprecación en `onNewToken(String)` y APIs antiguas de seguridad; la entrega real de push sigue sin verificarse; no se ejecutó commit, push, merge, firma real ni despliegue.

## 66. Evidencia — `specs/435-Hardening-DevSecOps` (2026-11-29)
- **Mandato:** humano autorizó «implementa specs/435-Hardening-DevSecOps» y después «continúa con specs/435 y specs/436 secuencialmente», sin commit/push/merge/firma/despliegue, sin credenciales reales y sin datos financieros personales.
- **Documentación creada:** `spec.md`, `plan.md` y `task.md`; la tríada quedó `implementada_y_probada` con `verification: complete`.
- **Cambios productivos:** `app/build.gradle.kts` activa `isMinifyEnabled = true`, `isShrinkResources = true` y `proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")`, retirando `optimization { enable = false }`; `app/proguard-rules.pro` conserva Gson, `@SerializedName`, DTOs `mx.nexum.app.**.dto.**`, Retrofit, Coroutines y Firebase; `network_security_config.xml` usa `cleartextTrafficPermitted="false"`, solo `certificates src="system"` y tres dominios exactos (`d2lpmqy5w6x9es.cloudfront.net`, `nexum.mx`, `nexumpr.github.io`) con `includeSubdomains="false"`; `.github/workflows/android-ci.yml` añade `security-events: write`, `github/codeql-action/init@v3`/`analyze@v3` para `java-kotlin` y `actions/dependency-review-action@v4` en PR, conservando lint/tests; `.github/workflows/android-deploy.yml` no se modificó.
- **Pruebas:** `DevSecOpsHardeningTest.kt` creado con 5 tests de configuración release, keep rules, red, CI y rechazo de configuraciones inseguras sintéticas.
- **Entorno:** Windows 11 · PowerShell 5.1 · Gradle wrapper con configuration cache · Android Studio JBR · Kotlin 2.2.10 · AGP 9.3.3 · Compose Material 3 · JUnit 4 · Coroutines Test. Variables `KEYSTORE_FILE`, `KEYSTORE_PASSWORD`, `KEY_ALIAS` y `KEY_PASSWORD` ausentes; se pasaron explícitamente como `null` al comando de release.
- **Resultados de validación reales:**
  - `.\gradlew.bat testDebugUnitTest --tests "mx.nexum.app.core.security.DevSecOpsHardeningTest"` → **BUILD SUCCESSFUL in 2m 23s**; 5 tests, 0 fallos, 0 errores.
  - `.\gradlew.bat assembleRelease` sin `KEYSTORE_*` → primer intento detenido por timeout de herramienta durante `lintVitalRelease`; R8 ya había finalizado, por lo que no se interpreta como fallo de R8.
  - `.\gradlew.bat assembleRelease -x lintVitalRelease` sin `KEYSTORE_*` → **BUILD SUCCESSFUL in 7m 9s**; `:app:minifyReleaseWithR8` ejecutado; `app/build/outputs/mapping/release/mapping.txt`, `seeds.txt`, `usage.txt`, `configuration.txt`, `resources.txt`, `configanalyzer.*` y `app/build/outputs/apk/release/app-release-unsigned.apk` generados.
  - `.\gradlew.bat testDebugUnitTest` final → **BUILD SUCCESSFUL in 52s**; 60 suites, **436 tests, 0 fallos, 0 errores, 0 omitidos**.
  - `.\gradlew.bat lintDebug` final → **BUILD SUCCESSFUL in 7m 32s**; `app/build/reports/lint-results-debug.txt`: **0 errors, 39 warnings**; SARIF sin `"level": "error"`.
  - `git diff --check` → sin errores de whitespace; solo avisos LF→CRLF.
- **Riesgos y pendientes:** CodeQL y dependency review quedan `NO EJECUTADO LOCALMENTE` porque requieren GitHub Actions; no se probó firma real, Play Store ni backend real; el APK release es unsigned; `lintVitalRelease` no se ejecutó en la pasada final de release; no se ejecutó commit, push, merge ni despliegue.

## 67. Evidencia — `specs/436-Matriz-Evidencia-V602` (2026-11-29)
- **Mandato y decisiones humanas:** crear las tríadas faltantes 435/436; usar CodeQL más dependency review; eliminar el hardcode de versión E015; reconstruir la matriz desde documentación y código locales marcando `PENDIENTE` lo no verificable; `includeSubdomains="false"`. Sin commit/push/merge/despliegue.
- **Documentación creada/actualizada:** `specs/436-Matriz-Evidencia-V602/{spec.md,plan.md,task.md,matriz_evidencia_E001_E075.md,checklist_release_produccion.md}`; `specs/README.md`; esta sección. La tríada quedó `implementada_y_probada` con `verification: complete`.
- **Cambios productivos:** `AuthApiService.kt` expone `GET /privacy/notices/current` sin Bearer; `AuthUiState.kt` añade `privacyNoticeVersion`; `RegisterDtos.kt` deja `noticeVersion` sin literal por defecto; `RegisterViewModel.kt` carga la versión con `privacyNoticeVersionProvider`, falla cerrado si E015 falla o devuelve valor vacío y envía la versión recibida en E001.
- **Pruebas:** `PrivacyVersionV3ForwardCompatibilityTest.kt` con 4 tests sintéticos (`2026-12-v3`) para deserialización, propagación, endpoint público y ausencia de hardcodes en `app/src/main`; `RegisterViewModelTest.kt` usa proveedor `2026-12-v3`; un primer intento de reflectión con `getDeclaredMethod` falló por el parámetro `Continuation` de `suspend`, corregido usando `declaredMethods`.
- **Matriz y checklist:** `matriz_evidencia_E001_E075.md` contiene exactamente 75 filas verificadas con `Select-String`, sin hosts, JWT, tokens, correos ni importes personales; E029, E030 y E034 quedan `DOCUMENTADO · SIN CÓDIGO`. `checklist_release_produccion.md` separa compuertas `VERIFICADO`, `PENDIENTE`, `NO EJECUTADO LOCALMENTE` y `BLOQUEADO` sin afirmar publicación.
- **Resultados de validación reales:**
  - `.\gradlew.bat testDebugUnitTest --tests "mx.nexum.app.auth.PrivacyVersionV3ForwardCompatibilityTest" --tests "mx.nexum.app.auth.RegisterViewModelTest" --tests "mx.nexum.app.core.security.DevSecOpsHardeningTest"` → **BUILD SUCCESSFUL in 35s**; `RegisterViewModelTest` 11 tests, `DevSecOpsHardeningTest` 5 tests, `PrivacyVersionV3ForwardCompatibilityTest` 4 tests; 0 fallos, 0 errores.
  - `.\gradlew.bat testDebugUnitTest` final → **BUILD SUCCESSFUL in 52s**; 60 suites, **436 tests, 0 fallos, 0 errores, 0 omitidos**.
  - `.\gradlew.bat lintDebug` final → **BUILD SUCCESSFUL in 7m 32s**; **0 errors, 39 warnings**; SARIF sin `"level": "error"`.
  - `git diff --check` → sin errores de whitespace; solo avisos LF→CRLF.
- **Riesgos y pendientes:** no hay OpenAPI/Backend Go canónico local; la matriz es reconstrucción trazable, no autoridad de contrato; no se probó backend real ni instrumentación Compose posterior a estos cambios; CodeQL/dependency review requieren GitHub Actions; entrega FCM, firma, Google Play y publicación permanecen bloqueadas; no se ejecutó commit, push, merge ni despliegue.

## 68. Evidencia — `specs/437-Remediacion-OWASP-A05-M8-y-Hardening` (2026-11-29)
- **Mandato y decisiones humanas:** humano autorizó «implementa specs/437-Remediacion-OWASP-A05-M8-y-Hardening sin git commit ni git push». Decisiones confirmadas: `workflow_dispatch` con `environment: production` y gate humano; SBOM repo-local sin dependencias globales; moderación determinística es-MX; aplicación en UI antes de E075. Sin firma, publicación, merge ni despliegue.
- **Documentación creada/actualizada:** `specs/437-Remediacion-OWASP-A05-M8-y-Hardening/{spec.md,plan.md,task.md}`; `specs/README.md`; `specs/436-Matriz-Evidencia-V602/matriz_evidencia_E001_E075.md`; `specs/436-Matriz-Evidencia-V602/checklist_release_produccion.md`; esta sección. La tríada quedó `implementada_y_probada` con `verification: complete`.
- **Cambios productivos:** `.github/workflows/android-deploy.yml` elimina `push: main`, conserva `workflow_dispatch`, declara `environment: production`, `timeout-minutes: 25`, fail-closed para eventos no manuales, Temurin 21, generación/verificación de SBOM, `sha256sum` del AAB y upload de AAB+SBOM+hash; `app/build.gradle.kts` registra `generateReleaseSbom`/`verifyReleaseSbom` desde la configuración runtime resuelta, sin plugin ni dependencia nueva; `NetworkModule.kt` aplica 10/15/15/30s en `newSecureClientBuilder()` con logging BASIC solo en debug; `MainActivity.kt` aplica `FLAG_SECURE` solo con `!BuildConfig.DEBUG`; `VoiceAssistantDialog.kt` ejecuta `VoiceTextModerator` después de `VoiceTextValidator` y antes de `onParseVoice`; nuevo `VoiceTextModerator.kt` usa normalización sin acentos y lista determinística sintética.
- **Pruebas añadidas/ajustadas:** nuevo `VoiceTextModeratorTest.kt` con 4 tests; `DevSecOpsHardeningTest.kt` ampliado de 5 a 11 tests; `V607VoiceMovementFlowTest.kt` verifica la llamada al moderador; `V604HttpLoggingTest.kt` actualiza sus aserciones de ausencia de timeouts 445→446 por el nuevo requisito centralizado.
- **Matriz y checklist:** E029 usa `FinancialApiService.kt:141`, `FinancialRepository.kt:367`, `GatedFinancialRepository.kt:76`; E030 usa `FinancialApiService.kt:147`, `FinancialRepository.kt:374`, `GatedFinancialRepository.kt:78`; E034 usa `FinancialApiService.kt:175`, `FinancialRepository.kt:419`, `RecurringPaymentsViewModel.kt:204`; los tres pasan a `IMPLEMENTADO LOCAL · SIN UI`. La matriz conserva 75 filas; el checklist distingue gate configurado, environment humano pendiente y publicación bloqueada.
- **Entorno:** Windows 11 · PowerShell 5.1 · Gradle wrapper 9.5.0 · configuration cache · Android Studio JBR · AGP 9.3.3 · Kotlin 2.2.10 · Compose Material 3 · JUnit 4 · Coroutines Test. Sin `KEYSTORE_*`, sin `google-services.json` y sin Backend real.
- **Resultados de validación reales:**
  - `.\gradlew.bat generateReleaseSbom verifyReleaseSbom`: tres intentos fallidos registrados — dependencia implícita/configuration cache, configuración no disponible antes de `afterEvaluate`, e instanciación de clase interna no estática; cuarto intento `BUILD SUCCESSFUL in 24s`, `Configuration cache entry stored`, JSON parseado como CycloneDX 1.5 con 120 componentes. Queda un warning de Gradle por resolver `releaseRuntimeClasspath` en tiempo de configuración.
  - `.\gradlew.bat testDebugUnitTest --tests "mx.nexum.app.core.security.DevSecOpsHardeningTest" --tests "mx.nexum.app.financial.ui.VoiceTextModeratorTest" --tests "mx.nexum.app.financial.ui.V607VoiceMovementFlowTest"`: primer intento 24 tests con 1 fallo por escape de cadena en el test de build; corregido, segundo intento **BUILD SUCCESSFUL in 1m 50s**.
  - `.\gradlew.bat testDebugUnitTest`: primer intento 446 tests con 2 fallos en `V604HttpLoggingTest` por aserciones preexistentes que prohibían timeouts; corregidas, segundo intento **BUILD SUCCESSFUL in 2m 15s**; agregación XML: **61 suites, 446 tests, 0 fallos, 0 errores, 0 omitidos**.
  - `.\gradlew.bat lintDebug`: primer intento excedió timeout de 15 minutos; segundo intento terminó con error de herramienta `ChildProcess.kill`; tercer intento **BUILD SUCCESSFUL in 19s** reutilizando análisis up-to-date; `app/build/reports/lint-results-debug.txt`: **0 errors, 39 warnings**.
  - `git diff --check`: sin errores de whitespace; solo avisos LF→CRLF.
- **Riesgos y pendientes:** el `environment: production` real y sus aprobadores deben crearse en GitHub por humano; CodeQL/dependency review requieren GitHub Actions; el SBOM inventaría dependencias pero no sustituye escaneo de vulnerabilidades; la resolución en tiempo de configuración genera warning de rendimiento de Gradle; la moderación local puede tener falsos positivos y no sustituye moderación de Backend; E029/E030/E034 no tienen UI verificada; firma, Google Play, envío de hash en Actions y backend real permanecen `NO EJECUTADO LOCALMENTE`/bloqueados; la instrumentación Compose posterior a 437 no se ejecutó; no se ejecutó commit, push, merge ni despliegue.

## 69. Evidencia — `specs/438-Redesign-UI-UX-Fase-1` (2026-11-29)
- **Mandato y decisiones humanas:** humano aprobó «Crear 438» y luego pidió «salir de plan mode y ejecutar la unidad 438 completa» con precisiones: (1) `RecurringPaymentsScreen.kt` debe separar el título del rail de FABs y repartir pesos para que ni el nombre ni `EXPENSE • monthly` partan palabras; (2) `ProfileScreen.kt` debe ocultar el UUID, convertir “Configuración y Preferencias” en acordeón colapsado por defecto y mover “Exportar Mis Datos (E020)” al final. Sin commit, push, merge ni despliegue.
- **Documentación creada/actualizada:** `specs/438-Redesign-UI-UX-Fase-1/{spec.md,plan.md,task.md}`; `specs/README.md`; esta sección. La tríada quedó `implementada_y_probada` con `verification: complete`; `N438-T01..T09` marcados solo después de evidencia real.
- **Alcance ejecutado:** `N438-R01..R08` y planes `N438-P01..P08` de UI Compose únicamente. No se modificaron endpoints, DTOs, repositorios, contratos E001–E075, validaciones de negocio, ViewModels, manifiesto, Gradle ni dependencias.
- **Cambios productivos principales:**
  - `MainAppShell.kt`: Settings fuera de `tabs`, icono en Home abre `MainTab.Settings`, helpers `openVoiceOverlay()`/`openManualMovement()`, estado local `openManualMovementDialog` y `piggyCelebrationKey`, recolección de `GoalsEffect.ContributionCommitted`, carga condicional de Analytics desde Summary y paso de estado existente a Home/Movimientos/Goals; FABs globales conservados.
  - `FinancialSummaryScreen.kt`: cabecera “Hola”, badge literal `V6`, chips de estado/demo/racha, icono de Ajustes, tarjetas “Registrar por voz / E075” y “Agregar gasto / Manual”, `verticalScroll`, sin viewfinder ni título técnico.
  - `AnalyticsScreen.kt`: selector de periodo con `AnalyticsIntent.PeriodChanged`, racha eliminada, E053/E055 conservados y tokens de tema en lugar de blanco literal.
  - `RecurringPaymentsScreen.kt`: `padding(top = 80.dp, ...)` y tarjetas con `Modifier.weight(0.68f)` para nombre/tipo-frecuencia, `Modifier.weight(0.32f)` para importe, `maxLines = 1`, `TextOverflow.Ellipsis` y acciones en fila propia.
  - `GoalsScreen.kt` y nuevo `PiggyBankCelebration.kt`: animación local del puerquito disparada por `celebrationKey`; `GoalsUiState` intacto.
  - `MovementsScreen.kt`: parámetros `requestAddMovement`/`onAddMovementConsumed` para abrir y consumir el diálogo manual existente desde Home.
  - `ProfileScreen.kt`: UUID eliminado, acordeón `preferencesExpanded` colapsado por defecto, E020 como último elemento y colores del tema.
  - `SettingsScreen.kt`, `BudgetsScreen.kt`, `SkeuomorphicCard.kt`, `Color.kt`, `Theme.kt`: tokens `MaterialTheme`, magenta `HifiMagenta`/`AeroMagentaDark`, extensión `MaterialTheme.neonMagenta` y retiro de blancos duros en texto de pantallas del alcance; se conservó `Color.White.copy(alpha = specularAlpha)` solo como brillo especular del componente.
- **Pruebas añadidas:** `app/src/test/java/mx/nexum/app/financial/ui/U438UiRedesignContractTest.kt` con 7 pruebas de navegación/FABs, cabecera Home, Analytics, pesos de recurrentes, celebración de metas, precisión de Perfil y tokens de tema.
- **Entorno:** Windows 11 · PowerShell 5.1 · Gradle wrapper 9.5.0 con configuration cache · Android Studio JBR · Kotlin 2.2.10 · AGP 9.3.3 · Compose Material 3 · JUnit 4 · datos sintéticos · sin dispositivo/emulador autorizado para esta unidad.
- **Resultados de validación reales:**
  - Primer `cmd /c "gradlew.bat assembleDebug --console=plain"` → **BUILD FAILED**: `Unresolved reference 'registerViewModel'` y `movementsViewModel` en `MainAppShell.kt:182–199`; las funciones auxiliares estaban declaradas antes de los ViewModels. Corrección: mover `openVoiceOverlay()` y `openManualMovement()` después de las declaraciones de ViewModels.
  - `cmd /c "gradlew.bat assembleDebug --console=plain"` final → **BUILD SUCCESSFUL in 2m 47s**; 38 tareas accionables, 7 ejecutadas y 31 up-to-date; APK debug generado.
  - `cmd /c "gradlew.bat testDebugUnitTest --console=plain"` → **BUILD SUCCESSFUL in 1m 14s**; agregación de XML Gradle: **62 suites, 453 tests, 0 fallos, 0 errores, 0 omitidos**; `U438UiRedesignContractTest` 7/7.
  - `cmd /c "gradlew.bat lintDebug --console=plain"`: primer intento excedió timeout de 15 minutos; segundo terminó con error de herramienta `ChildProcess.kill`; tercer intento se lanzó en segundo plano con log temporal y terminó **BUILD SUCCESSFUL in 14s**; 29 tareas accionables, 1 ejecutada y 28 up-to-date.
  - `git diff --check` → sin errores de whitespace; solo avisos `LF will be replaced by CRLF` en archivos previamente editados.
  - `git status --short` → árbol con modificaciones preexistentes de unidades anteriores más los archivos propios de `438`; no se hizo `reset`, `stash`, `add`, commit ni push.
- **Riesgos y pendientes:** no se ejecutó verificación visual en 360dp/412dp ni Compose instrumentado porque no se autorizó dispositivo para esta unidad; los accesos rápidos y el acordeón se validaron estructuralmente y por compilación/pruebas unitarias, no pulsándolos en pantalla. El badge `V6` sigue siendo literal porque `versionName = 1.0`. El acordeón y la celebración usan estado local y no sobreviven a muerte de proceso. La nota de voz reutiliza el overlay E075 sin permisos nuevos. No se ejecutó commit, push, merge, firma ni despliegue.

## 70. Evidencia — `specs/439-Refinamiento-UI-UX-Fase-2` (2026-11-29)
- **Mandato y decisiones humanas:** humano aprobó crear SDD 439 y pidió «ejecutar la unidad 439 completa con validaciones y README/memoria §70, sin commit/push». Tres precisiones vigentes: (1) limpieza E0XX incluye literales de mensaje de ViewModels, sin tocar lógica/estado/intents/effects; (2) micrófono integrado como `NavigationBarItem` entre Pagos y Metas, conservando campana y eliminando FAB superior de voz; (3) solo se retiran `E0XX`, `// LCD_VIEWFINDER`, `// METADATA`, `V6` duplicado y `Racha`; permanecen `RFC3339`, `es-MX`, `PATCH`, IDs de categoría y referencias de infraestructura.
- **Documentación creada/actualizada:** `specs/439-Refinamiento-UI-UX-Fase-2/{spec.md,plan.md,task.md}` quedó `implementada_y_probada` con `verification: complete`; `specs/README.md` incorporó la fila de dependencia, el progreso de la unidad y el conteo de 460 unitarios; esta sección registra la evidencia.
- **Alcance ejecutado:** `N439-R01..R07` y planes `N439-P01..P07`. No se modificaron endpoints, DTOs, repositorios, contratos E001–E075, reglas de negocio, manifiesto, Gradle ni dependencias.
- **Cambios productivos principales:**
  - `MainAppShell.kt`: retirado el FAB superior de voz; campana conservada con `contentDescription = "Bandeja de Notificaciones"`; `NavigationBarItem` con `Icons.Default.Mic`, `contentDescription = "Registrar por voz"` y `onClick = ::openVoiceOverlay`, insertado después de `MainTab.Recurring` mediante `if (index == 2)`; Home ya no recibe `streakDays`, `onOpenVoice` ni `onOpenManualMovement`.
  - `FinancialSummaryScreen.kt`: saludo con `maxLines = 2` y `TextOverflow.Clip`; eliminados `V6`, chip de racha, `QuickActionCard` y `SALDO LÍQUIDO // LCD_VIEWFINDER`; títulos de resumen sin corchetes ni `letterSpacing`.
  - `SettingsScreen.kt`: textos sin E074/E008/E009/E020/E014; botón de sesiones con `defaultMinSize(minHeight = 52.dp)`, `padding(vertical = 12.dp)`, `TextAlign.Start` y `maxLines = 2` sin recorte vertical.
  - `ProfileScreen.kt`: título `PERFIL DE USUARIO`, `MetadataRow` con `Arrangement.SpaceBetween`, `Spacer(width = 12.dp)` y pesos; exportación final sin E020.
  - `AnalyticsScreen.kt`, `GoalsScreen.kt`, `RecurringPaymentsScreen.kt`, `RemindersScreen.kt`, `VoiceAssistantDialog.kt` y `ExportDataDialog.kt`: 0 códigos E0XX visibles en la carpeta UI; se conservaron `RFC3339`, `es-MX`, `PATCH` e IDs de datos.
  - `NotificationsViewModel.kt`, `RemindersViewModel.kt`, `RecurringPaymentsViewModel.kt` y `BudgetsViewModel.kt`: mensajes/toasts sin E063/E066/E067/E035 ni `200 OK`; sin cambios de comportamiento.
- **Pruebas añadidas/ajustadas:** `U438UiRedesignContractTest.kt` alineado al nuevo estado; `V607VoiceMovementComposeTest.kt` usa selector `Interpretar`; nuevo `U439UiRefinementContractTest.kt` con 7 pruebas de limpieza E0XX, voz en navegación, Home, Ajustes, Perfil, ViewModels e instrumentación.
- **Entorno:** Windows 11 · PowerShell 5.1 · Gradle wrapper 9.5.0 con configuration cache · Android Studio JBR · Kotlin 2.2.10 · AGP 9.3.3 · Compose Material 3 · JUnit 4 · datos sintéticos · sin dispositivo/emulador autorizado para esta unidad.
- **Resultados de validación reales:**
  - `cmd /c "gradlew.bat assembleDebug --console=plain"` → **BUILD SUCCESSFUL in 2m 57s**; 38 tareas accionables, 9 ejecutadas y 29 up-to-date.
  - `cmd /c "gradlew.bat testDebugUnitTest --console=plain"` → primer intento **FAILED**: 460 tests, 1 fallo en `U439UiRefinementContractTest.pantallasYViewModelsNoExponenCodigosE0XX` (`AssertionError` en línea 34) por `Vista previa E043` en `GoalsScreen.kt`; corrección aplicada; segundo intento **BUILD SUCCESSFUL in 45s**; tercer intento tras limpieza final de espacios **BUILD SUCCESSFUL in 3m 44s**.
  - Agregación XML final: **63 suites, 460 tests, 0 fallos, 0 errores, 0 omitidos**; `U438UiRedesignContractTest` 7/7 y `U439UiRefinementContractTest` 7/7.
  - `cmd /c "gradlew.bat lintDebug --console=plain"` → **BUILD SUCCESSFUL in 13m 43s**; 29 tareas accionables, 8 ejecutadas y 21 up-to-date.
  - `git diff --check` → primer resultado con 4 trailing whitespace; corregidos; resultado final sin errores, solo avisos `LF will be replaced by CRLF`.
  - **NO EJECUTADO:** reintento de `lintDebug` posterior al recorte de espacios en cadenas/comentarios terminó en error de herramienta `ChildProcess.kill`/timeout sin resultado; instrumentación Compose y verificación visual sin dispositivo autorizado.
- **Riesgos y pendientes:** el resultado de `lintDebug` es anterior al último recorte de cuatro espacios finales en literales/comentarios; ese cambio no altera lógica y quedó cubierto por compilación, pruebas y `git diff --check`, pero no se fabrica un segundo resultado de lint. La nueva posición de la voz debe validarse visualmente en dispositivo antes de cualquier release. No se ejecutó commit, push, merge, ramas, tags, firma ni despliegue.

## 71. Evidencia — Implementación y verificación de `specs/440-Fix-Registro-y-Terminos` (2026-11-29)
- **Mandato y decisiones humanas:** humano autorizó «salir de plan mode y ejecutar la unidad 440 completa con validaciones y README/memoria §71, sin commit ni push». Decisiones vigentes confirmadas: el contrato V6.0.2 de `specs/Nexum_Guia_Integracion_Android_E001_E011.md` prevalece sobre el legado y `specs/130-Registro-Usuario/spec.md` debe alinearse; categorías exactas `Vivienda`, `Servicios`, `Transporte`, `Comida`, `Otros`; importes como `String` de dos decimales sin convertir a numéricos; selector `ExposedDropdownMenuBox` con defecto `Vivienda`; errores 400/422 con texto saneado, breve y amigable por campo, sin `traceId`, tokens, correos ni detalles internos; texto de Términos exacto `Ver Términos y Condiciones en la web` con `spacer` de 24dp tras el botón. Sin commit, push, ramas, tags ni despliegue.
- **Documentación creada/actualizada:** `specs/440-Fix-Registro-y-Terminos/{spec.md,plan.md,task.md}` quedó `implementada_y_probada` con `verification: complete` y `N440-T01..T08` marcados solo tras evidencia; `specs/130-Registro-Usuario/spec.md` pasó a `version: 2.1.0` y quedó alineado a V6.0.2; `specs/README.md` incorporó la fila de dependencia, el progreso de 440 y el conteo de 474 unitarios; esta sección registra la evidencia.
- **Alcance ejecutado:** `N440-R01..R07` y planes `N440-P01..P08`. No se inventaron endpoints, pantallas financieras ni dependencias nuevas.
- **Cambios productivos principales:**
  - `AuthUiState.kt`: `ExpenseDraft.category` y `ExpenseDraft.categoryId` con defecto `Vivienda`.
  - `RegisterScreen.kt`: `REGISTER_EXPENSE_CATEGORIES` con cinco categorías; `ExposedDropdownMenuBox` de solo lectura con `ExposedDropdownMenuAnchorType.PrimaryNotEditable`; Términos con texto exacto, `weight(1f)`, `softWrap = true`, sin recorte por `maxLines`/`Ellipsis`, botón con `defaultMinSize(minHeight = 32.dp)` y `Spacer(Modifier.height(24.dp))` tras `Registrarse`.
  - `RegisterViewModel.kt`: `VALID_EXPENSE_CATEGORIES`, validación estricta de categoría, importes formateados como cadenas de dos decimales, consentimiento anidado `privacy{accepted,noticeVersion}`, éxito para `200`/`201`, parseo de errores 400/422 con `formatUserFacingApiError` y `retry = false`, y eliminación del fallback a `"Servicios"` en `buildRequest`.
  - `SafeApiCall.kt`: `parseApiErrorDetail` normaliza `error.details`, `detail`, `message` y `errors`; nuevos `formatUserFacingApiError`/`formatUserFacingApiErrorDetail` sanean correos, credenciales y valores largos; `formatApiErrorDetail` existente conservó su comportamiento financiero.
- **Pruebas añadidas/ajustadas:** `RegisterViewModelTest.kt` ampliado a 16 tests (éxito 200, defecto de categoría, rechazo de `Hogar`, 400 canónico, 422 top-level y fallback sin detalle); `HttpClientAdapterTest.kt` ampliado a 17 tests con variantes de error y saneado; nuevo `U440RegisterFixContractTest.kt` con 6 pruebas estructurales para payload V6.0.2, categorías, importes, Términos y alineación de la spec 130.
- **Entorno:** Windows 11 · PowerShell 5.1 · Gradle wrapper 9.5.0 con configuration cache · Android Studio JBR · Kotlin 2.2.10 · AGP 9.3.3 · Compose Material 3 1.4.0 · JUnit 4 · datos sintéticos · sin dispositivo/emulador autorizado para esta unidad.
- **Resultados de validación reales:**
  - `cmd /c "gradlew.bat assembleDebug --console=plain"` → primer intento **BUILD FAILED** por referencias no importables a `ExposedDropdownMenu`/`menuAnchor` como top-level en Material 3 1.4 y por `ifBlank` sobre `String?`; corregidos con extensiones del scope, `ExposedDropdownMenuAnchorType.PrimaryNotEditable` y `takeIf`; intento final **BUILD SUCCESSFUL in 54s**, 38 tareas accionables, 4 ejecutadas y 34 up-to-date.
  - `cmd /c "gradlew.bat testDebugUnitTest --console=plain"` → primer intento con 474 tests y 2 fallos por asunciones de prueba; segundo con 1 fallo por aserción amplia de `privacyNoticeVersion =`; correcciones aplicadas solo en pruebas; intento final **BUILD SUCCESSFUL in 43s**.
  - Agregación XML final: **64 suites, 474 tests, 0 fallos, 0 errores, 0 omitidos**; `U440RegisterFixContractTest` 6/6, `RegisterViewModelTest` 16/16 y `HttpClientAdapterTest` 17/17.
  - `cmd /c "gradlew.bat lintDebug --console=plain"` → **BUILD SUCCESSFUL in 10m 14s**; 29 tareas accionables, 8 ejecutadas y 21 up-to-date; reporte `Lint Report: 42 warnings and 1 hint`, 0 errores; único aviso en archivo tocado: `RegisterScreen.kt:297` por `Uri.parse` preexistente.
  - `git diff --check` → sin errores de whitespace; solo avisos `LF will be replaced by CRLF` en archivos del árbol de trabajo.
  - **NO EJECUTADO:** Compose instrumentado y verificación visual en 360dp–412dp por ausencia de dispositivo autorizado; llamadas a Backend Go y firma/publicación.
- **Riesgos y pendientes:** el formato de errores del Backend Go canónico debe ratificarse en producción; el parser acepta variantes tolerantes pero no sustituye un OpenAPI oficial. La UI del selector y de Términos quedó verificada por compilación, pruebas estructurales y lint, no pulsándola en pantalla. Los 42 warnings de lint no se atribuyen todos a esta unidad y no se fabricó una pasada sin ellos. No se ejecutó commit, push, merge, ramas, tags, firma ni despliegue.
- **Reversibilidad:** eliminar la tríada 440 y el test contractual nuevo, revertir los cambios de `specs/130-Registro-Usuario/spec.md`, `specs/README.md`, esta sección y los archivos de código/pruebas tocados; sin reset, stash, push ni rewrite de historial.

### Hotfix posterior de layout en `ExpenseCard` (2026-11-29)
- **Mandato y aprobación:** humano aprobó el plan del hotfix e incluyó explícitamente el punto 4: reforzar `U440RegisterFixContractTest.kt` con aserciones estructurales; restricción vigente de NO `git commit`, NO `git push`, NO ramas y NO tags.
- **Alcance ejecutado:** solo `app/src/main/java/mx/nexum/app/auth/ui/RegisterScreen.kt` dentro de `ExpenseCard` y `app/src/test/java/mx/nexum/app/auth/U440RegisterFixContractTest.kt`. Sin cambios a ViewModel, estado, intents, DTOs, repositorios, contratos E001–E075 ni dependencias.
- **Cambio de layout:** se eliminó la `Row` que comprimía Monto y Categoría con `weight(1f)`. Concepto → `Spacer(12.dp)` → Monto en `OutlinedTextField` propio con `Modifier.fillMaxWidth()`, `singleLine = true` y `KeyboardType.Decimal` → `Spacer(12.dp)` → Categoría en `ExposedDropdownMenuBox` con `Modifier.fillMaxWidth()`, campo interno `.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, enabled = enabled).fillMaxWidth()` y `ExposedDropdownMenu` con `Modifier.fillMaxWidth()` → `Spacer(12.dp)` → botón **Eliminar gasto**. Se retiraron los espaciadores anteriores de 8dp y 4dp.
- **Prueba reforzada:** se amplió `selectorDeCategoriaUsaCincoValoresYDefectoVivienda` sin crear nuevos tests: verifica una sola `Row` en `ExpenseCard`, exactamente tres `Spacer(Modifier.height(12.dp))`, ausencia de `Modifier.height(8.dp)`, `Modifier.height(4.dp)` y `Modifier.weight(1f)` en la tarjeta, además del ancho completo de Monto y del selector.
- **Resultados de validación reales:**
  - `.\gradlew.bat assembleDebug --console=plain` → **BUILD SUCCESSFUL in 2m 15s**; 38 tareas accionables, 9 ejecutadas y 29 up-to-date; configuration cache reutilizado.
  - `.\gradlew.bat testDebugUnitTest --console=plain` → primer intento **FAILED**: 474 tests, 1 fallo en `U440RegisterFixContractTest.kt:76` por buscar `ExposedDropdownMenuBox` después de la etiqueta Categoría; segundo intento **FAILED**: 474 tests, 1 fallo en la línea 81 por incluir la `Row` de **Eliminar gasto** dentro del substring; se corrigió el alcance de las aserciones, sin tocar el layout ya compilado. Intento final **BUILD SUCCESSFUL in 59s**.
  - Agregación XML final: **64 suites, 474 tests, 0 fallos, 0 errores, 0 omitidos**; `U440RegisterFixContractTest` 6/6 con `selectorDeCategoriaUsaCincoValoresYDefectoVivienda` en verde.
  - `git diff --check` → sin errores de whitespace; solo avisos `LF will be replaced by CRLF` en archivos del árbol de trabajo.
- **No ejecutado:** `lintDebug`, Compose instrumentado y verificación visual en 360dp–412dp; el ancho real del campo Monto queda validado por compilación y aserciones estructurales, no pulsándolo en pantalla. Tampoco se ejecutó commit, push, merge, ramas, tags, firma ni despliegue.
- **Reversibilidad:** revertir los dos archivos tocados y este sub-bullet mediante diff inverso; sin reset, stash, push ni rewrite de historial.

## 72. Evidencia — Hotfix de sesión post-registro dentro de `440-Fix-Registro-y-Terminos` (2026-11-29)
- **Mandato y decisiones humanas:** humano aprobó el plan completo para sincronizar la sesión después del registro y pidió ejecución inmediata sin Plan Mode. Decisión vigente: tras registro `200`/`201`, invocar y esperar E002 con el mismo email/password antes de navegar a Home, de modo que el `accessToken` quede disponible en memoria sin reiniciar la app. Fallo E002: snackbar seguro con mensaje genérico y `NavigateToLogin`, sin navegar a la app sin sesión. E001 V6.0.2 no se modifica: sigue sin devolver tokens; E002 se reutiliza por decisión de producto. Restricción vigente: NO `git commit`, NO `git push`, NO ramas ni tags.
- **Documentación actualizada:** `specs/440-Fix-Registro-y-Terminos/{spec.md,plan.md,task.md}` pasó a `version: 1.1.0`, conservó `implementada_y_probada`/`verification: complete`, añadió `N440-R08`, `N440-P09` y `N440-T09`; `specs/130-Registro-Usuario/spec.md` pasó a `version: 2.2.0` con auto-login y fallback; `specs/README.md` refleja el nuevo resultado y el conteo de 477 unitarios; esta sección registra la evidencia.
- **Alcance ejecutado:** solo código/pruebas de registro, sesión y documentación ya asociada a `440`; sin nuevos endpoints, DTOs, pantallas, dependencias ni funcionalidad financiera. No se tocó `AuthRepository.kt`: `AuthRepositoryImpl.login` ya guardaba sesión de forma síncrona con `tokenStorage.save(session)`.
- **Cambios productivos principales:**
  - `RegisterViewModel.kt`: nuevo parámetro `repository: AuthRepository`; en `200`/`201` construye `LoginRequest` con email normalizado, contraseña del formulario, `deviceId` efímero sintético, `android.os.Build.MODEL` y `platform = "android"`; espera `repository.login`; solo emite `NavigateToApp` en `AuthResult.Success`; en `AuthResult.Failure` emite `AuthEffect.ShowSnackbar(mensaje seguro, retry = false)` y `AuthEffect.NavigateToLogin`.
  - `AuthFlow.kt`: `RegisterViewModel(repository)` reutiliza el `AuthFlowViewModel.repository` existente.
  - `SessionManager.kt`: `@Volatile explicitSessionSet` impide que la `storage.load()` lanzada en `init` sobrescriba una sesión establecida con `setSession`; `setSession` marca la bandera y actualiza `_sessionFlow.value` antes de retornar; `logout` reinicia bandera y flow.
- **Pruebas añadidas/ajustadas:** `RegisterViewModelTest.kt` incorporó `FakeAutoLoginRepository` con `InMemoryTokenStorage`, 2 tests nuevos (token en memoria antes de navegar; fallback ante fallo E002) y pasó a 18/18; `PrivacyVersionV3ForwardCompatibilityTest.kt` inyectó el repositorio falso y quedó 4/4; `SessionManagerTest.kt` añadió almacenamiento con `load` retardado y quedó 4/4; `U440RegisterFixContractTest.kt` amplió su prueba estructural para exigir `repository.login(...)` antes de `NavigateToApp` y conservó 6/6.
- **Entorno:** Windows 11 · PowerShell 5.1 · Gradle wrapper 9.5.0 con configuration cache · Android Studio JBR · Kotlin 2.2.10 · AGP 9.3.3 · Compose Material 3 1.4.0 · JUnit 4 · datos sintéticos · sin dispositivo/emulador autorizado.
- **Resultados de validación reales:**
  - `.\gradlew.bat assembleDebug --console=plain` → primer intento **BUILD FAILED in 47s** por `LoginRequest` importado desde `mx.nexum.app.auth.data` en vez de `data.dto`; corregido; intento final **BUILD SUCCESSFUL in 1m 26s**, 38 tareas accionables, 5 ejecutadas y 33 up-to-date.
  - `.\gradlew.bat testDebugUnitTest --console=plain` → primer intento **FAILED** por `RegisterRequest`/`User` importados desde `data` en vez de `data.dto`; segundo **BUILD SUCCESSFUL in 2m 16s** con aviso de `ExperimentalCoroutinesApi`; se anotó `SessionManagerTest`; tercer intento **BUILD SUCCESSFUL in 1m 5s** sin avisos.
  - Agregación XML final: **64 suites, 477 tests, 0 fallos, 0 errores, 0 omitidos**; `RegisterViewModelTest` 18/18, `SessionManagerTest` 4/4, `PrivacyVersionV3ForwardCompatibilityTest` 4/4 y `U440RegisterFixContractTest` 6/6.
  - `git diff --check` → sin errores de whitespace; solo avisos `LF will be replaced by CRLF` en archivos del árbol de trabajo.
  - **NO EJECUTADO:** `lintDebug` tras este hotfix (no solicitado), Compose instrumentado y verificación visual en dispositivo; no se fabricó resultado alguno para esas pasadas.
- **Riesgos y pendientes:** el contrato E001 sigue prohibiendo tokens en su respuesta y la guía de integración conserva ese lenguaje; la decisión de auto-login quedó documentada en spec 130 y aquí, sin alterar E001 ni crear un contrato nuevo. La validación es JVM/build/diff; no se pulsó la pantalla en dispositivo. No se ejecutó commit, push, merge, ramas, tags, firma ni despliegue.
- **Reversibilidad:** revertir los archivos de código/pruebas listados, las versiones de la tríada y spec 130, `specs/README.md` y esta sección mediante diff inverso; sin reset, stash, push ni rewrite de historial.

## 73. Evidencia — Fix de visibilidad de badge Demo/Sandbox en Home (2026-11-29)
- **Mandato y decisiones humanas:** humano aprobó el plan para corregir que la píldora `SANDBOX` apareciera siempre en el Home y confirmó tres decisiones: inactivo muestra `CUENTA ACTIVA`, activo muestra `DEMO • SANDBOX`, “invitado” equivale al overlay Demo de Ajustes y la trazabilidad se registra como hotfix de `433`/`438` en esta sección sin nueva tríada. Restricción vigente: NO `git commit`, NO `git push`, NO ramas ni tags.
- **Causa diagnosticada:** `SettingsUiState.demoScope = "sandbox"` era disponibilidad de E074, no modo activo; `FinancialSummaryScreen.kt` lo pintaba sin condición. El estado real de activación vivía solo en `DemoModeGate.active`, sin exponerse a la UI. No se modificó E074 ni la semántica opt-in vigente.
- **Alcance ejecutado:** `SettingsViewModel.kt`, `MainAppShell.kt`, `FinancialSummaryScreen.kt`, `SettingsViewModelDemoBootstrapTest.kt`, `DemoBootstrapUiContractTest.kt`, `U438UiRedesignContractTest.kt`, `memoria.md` §73 y el conteo de `specs/README.md`. Sin cambios a `DemoModeGate.kt`, `DemoBootstrapScreen.kt`, contratos, DTOs, repositorios ni dependencias.
- **Cambios principales:**
  - `SettingsUiState` añadió `demoActive: Boolean = false`; `SettingsIntent.SetDemoActive(active)` actualiza ese campo por `setState`. `demoBootstrapEnabled` y `demoScope` conservan su significado de disponibilidad/configuración.
  - `MainAppShell.exitDemo()` desactiva el gate y envía `SetDemoActive(false)`; `SettingsEffect.NavigateToDemo` activa el gate y envía `SetDemoActive(true)`; `SettingsEffect.NavigateToLogin` llama `exitDemo()` antes de `onLogout()` para no cerrar sesión ni purgar tokens desde la ruta demo. El Home recibe `demoActive = settingsState.demoActive` junto al `demoScope` existente.
  - `FinancialSummaryScreen` calcula `demoBadgeText = if (demoActive) "DEMO • ${demoScope.uppercase()}" else "CUENTA ACTIVA"` y usa color magenta solo cuando la demo está activa. El preview quedó en estado inactivo.
- **Pruebas añadidas/ajustadas:** `SettingsViewModelDemoBootstrapTest` cubre que `demoActive` nace `false` y solo cambia con `SetDemoActive`; `DemoBootstrapUiContractTest` verifica sincronía gate/estado en entrada, salida y Home, más el texto condicional; `U438UiRedesignContractTest` exige `demoActive` en la llamada al Home y prohíbe el texto `demoScope.uppercase()` sin condición. `V605LogoutLifecycleTest` sigue en verde sin modificarse.
- **Entorno:** Windows 11 · PowerShell 5.1 · Gradle wrapper 9.5.0 con configuration cache · Android Studio JBR · Kotlin 2.2.10 · AGP 9.3.3 · Compose Material 3 1.4.0 · JUnit 4 · datos sintéticos · sin dispositivo/emulador autorizado.
- **Resultados de validación reales:**
  - `.\gradlew.bat assembleDebug --console=plain` → **BUILD SUCCESSFUL in 1m 52s**; 38 tareas accionables, 4 ejecutadas y 34 up-to-date; configuration cache reutilizado.
  - `.\gradlew.bat testDebugUnitTest --console=plain` → **BUILD SUCCESSFUL in 1m 13s**; 26 tareas accionables, 4 ejecutadas y 22 up-to-date; sin avisos de compilación.
  - Agregación XML final: **64 suites, 479 tests, 0 fallos, 0 errores, 0 omitidos**; `SettingsViewModelDemoBootstrapTest` 4/4, `DemoBootstrapUiContractTest` 4/4, `U438UiRedesignContractTest` 7/7 y `V605LogoutLifecycleTest` 10/10.
  - `git diff --check` → sin errores de whitespace; solo avisos `LF will be replaced by CRLF` en archivos del árbol de trabajo.
  - **NO EJECUTADO:** `lintDebug`, Compose instrumentado y verificación visual en dispositivo; el ancho real de `DEMO • SANDBOX` queda validado por compilación y contratos estructurales, no pulsándolo en pantalla.
- **Riesgos y pendientes:** no existe sesión de invitado separada; el único estado asimilable es el overlay Demo, según decisión humana. `StatusChip` conserva `maxLines = 1` con ellipsis, por lo que el ajuste no afirma ausencia de recorte visual. No se ejecutó commit, push, merge, ramas, tags, firma ni despliegue.
- **Reversibilidad:** revertir los siete archivos tocados y esta sección mediante diff inverso; sin reset, stash, push ni rewrite de historial.

## 74. Evidencia — Enmienda de `433`/`140`: “Ver Demo” con shell completo y datos sintéticos (2026-11-30)
- **Mandato y decisiones humanas:** humano aprobó enmendar `433-Demo-OptIn-Sandbox` y `140-Login` sin crear nueva unidad. Decisiones vigentes: el botón “Ver Demo” abre una sesión de invitado explícita; la demo de Ajustes y la de Login usan el mismo `MainAppShell`; E074 solo aporta `enabled`/`scope`; el dataset es sintético en memoria; se retira `DemoBootstrapScreen` del flujo; el invitado puede volver a Login o Registro; no se ejecuta commit, push, merge, ramas ni tags.
- **Documentación actualizada:** `specs/433-Demo-OptIn-Sandbox/{spec.md,plan.md,task.md}` pasó a `version: 2.0.0` con `verification: complete`; `specs/140-Login/spec.md` pasó a `version: 2.1.0` con `M140-R06/R07`; `specs/README.md` refleja 491 unitarios y la enmienda; esta sección registra la evidencia.
- **Alcance ejecutado:** código y pruebas de Login, AuthFlow, sesión Demo, shell, Home y documentación asociada. No se modificaron endpoints, DTOs del contrato E001–E075, dependencias Gradle, reglas de negocio reales ni servicios externos.
- **Cambios productivos principales:**
  - `financial/session/DemoSessionController.kt`: estado `active`/`guest`/`scope`, `DemoExitTarget`, `bindGate()` y `rememberDemoSession()`.
  - `core/di/AppContainer.kt`: `DefaultAppContainer.demoSession` como singleton lazy; la interfaz `AppContainer` no se amplió para preservar fakes.
  - `financial/data/GuestDemoData.kt` y `GuestDemoFinancialRepository.kt`: dataset sintético y decorador que sirve lecturas con gate activo y bloquea mutaciones con error no reintentable.
  - `auth/ui/AuthIntent.kt`, `LoginViewModel.kt`, `LoginScreen.kt` y `AuthFlow.kt`: `StartGuestDemo` → `NavigateToGuestDemo`, botón “Ver Demo” y salida sin tocar E002/E074/tokens.
  - `MainAppShell.kt`: wrapper `GuestDemoFinancialRepository(GatedFinancialRepository(...))`, `exitDemo(target)`, effects de Ajustes sin overlay y pase de `demoSession`/`guestDemo`/`onExitDemo`.
  - `FinancialSummaryScreen.kt`: banner `DATOS DEMOSTRATIVOS`, acción `Salir de Demo` y `Crear cuenta` solo para invitado; saludo `Hola, Invitado`.
- **Pruebas añadidas/ajustadas:** nuevos `LoginDemoAccessContractTest` (4), `DemoSessionControllerTest` (3) y `GuestDemoFinancialRepositoryContractTest` (4); `LoginViewModelTest`, `DemoBootstrapUiContractTest`, `GatedFinancialRepositoryContractTest`, `U438UiRedesignContractTest`, `AppContainerTest` y `V605LogoutLifecycleTest` alineados al nuevo flujo.
- **Entorno:** Windows 11 · PowerShell 5.1 · Gradle wrapper 9.5.0 con configuration cache · Android Studio JBR · Kotlin 2.2.10 · AGP 9.3.3 · Compose Material 3 · JUnit 4 · datos sintéticos · sin dispositivo/emulador autorizado.
- **Resultados de validación reales:**
  - `.\gradlew.bat testDebugUnitTest --console=plain` → primer intento **FAILED**: 491 tests, 3 fallos por aserciones fuente desactualizadas y por la versión de privacidad hardcodeada en el dataset; correcciones aplicadas solo en contratos/dataset; intento final **BUILD SUCCESSFUL in 2m 17s**.
  - Agregación XML final: **67 suites, 491 tests, 0 fallos, 0 errores, 0 omitidos**.
  - `.\gradlew.bat assembleDebug --console=plain` → **BUILD SUCCESSFUL in 1m 11s**; 38 tareas accionables, 5 ejecutadas y 33 up-to-date.
  - `git diff --check` → sin errores de whitespace; solo avisos `LF will be replaced by CRLF`.
  - **NO EJECUTADO:** `lintDebug`, Compose instrumentado y verificación visual; el flujo se validó por compilación, pruebas JVM y contratos estructurales, sin pulsarlo en pantalla.
- **Riesgos y pendientes:** la sesión Demo está en memoria y no sobrevive a process death; E074 no entrega identidad, por lo que el saludo de invitado es una decisión de UI; `DemoBootstrapScreen.kt` permanece como archivo no invocado; el banner y el saludo requieren validación visual antes de cualquier release. No se ejecutó commit, push, merge, ramas, tags, firma ni despliegue.
- **Reversibilidad:** revertir los archivos de código/pruebas listados, las versiones de las especificaciones, `specs/README.md` y esta sección mediante diff inverso; sin reset, stash, push ni rewrite de historial.

## 75. Evidencia — Actualización de branding con `nexum_icon.jpeg` (2026-11-30)
- **Mandato y decisiones humanas:** humano aprobó actualizar launcher icon, splash del sistema y encabezado de Login para usar `R.drawable.nexum_icon`, ejecutar `assembleDebug`, `testDebugUnitTest` y `git diff --check`, sin commit ni push. Durante la planificación aprobó dejar los WebP `mipmap-*` legacy como fallback no regenerado, porque `minSdk = 26` y el XML adaptativo vigente en `res/mipmap-anydpi` es el recurso efectivo.
- **Hallazgos previos:** `nexum_icon.jpeg` existe con `944×1116` px; la herramienta no pudo previsualizarlo, por lo que el tono base se infirió por muestreo de píxeles: esquinas `#000000` y centro `#D08003`. `AndroidManifest.xml` ya conserva `android:icon="@mipmap/ic_launcher"` y `android:roundIcon="@mipmap/ic_launcher_round"`. No existía `SplashScreen.kt`, `values-v31/themes.xml` ni `values-night/themes.xml`.
- **Cambios productivos ejecutados:**
  - Nuevos `res/drawable/nexum_icon_background.xml` (color base `@color/black`), `nexum_icon_foreground.xml` (`<inset android:inset="14dp">` + `<bitmap android:src="@drawable/nexum_icon">`) y `splash_icon.xml` (`layer-list` con óvalo negro y bitmap centrado).
  - `res/mipmap-anydpi/ic_launcher.xml` e `ic_launcher_round.xml`: background y foreground apuntan a los nuevos drawables; se retiró `<monochrome>` porque un JPEG opaco generaría una máscara sólida en iconos tematizados.
  - `res/values/themes.xml`: `Theme.Nexum` configura `android:windowSplashScreenBackground`, `android:windowSplashScreenAnimatedIcon=@drawable/splash_icon` y `android:windowSplashScreenIconBackgroundColor`; no se añadió dependencia `core-splashscreen`.
  - `auth/ui/LoginScreen.kt`: logo superior con `Image(painterResource(R.drawable.nexum_icon), ...)`, `ContentScale.Crop`, `RoundedCornerShape(24.dp)` y `contentDescription = "Logo Nexum"`.
  - `NexumFirebaseMessagingService.kt` no se modificó: su small icon de notificación requiere el vector monocromo `ic_launcher_foreground`.
- **Pruebas añadidas:** `app/src/test/java/mx/nexum/app/core/contract/AppBrandingContractTest.kt` con 4 contratos fuente para adaptive icon, splash/theme, Login y manifest.
- **Entorno:** Windows 11 · PowerShell 5.1 · Gradle wrapper 9.5.0 con configuration cache · Android Studio JBR · Kotlin 2.2.10 · AGP 9.3.3 · Compose Material 3 · JUnit 4 · sin dispositivo/emulador autorizado.
- **Resultados de validación reales:**
  - `.\gradlew.bat assembleDebug --console=plain` → primer intento **FAILED** por `attribute android:insetPercent not found` en `nexum_icon_foreground.xml`; se sustituyó por `android:inset="14dp"`. Intento final **BUILD SUCCESSFUL in 51s**; 38 tareas accionables, 11 ejecutadas y 27 up-to-date.
  - `.\gradlew.bat testDebugUnitTest --console=plain` → **BUILD SUCCESSFUL in 1m 1s**.
  - Agregación XML final: **68 suites, 495 tests, 0 fallos, 0 errores, 0 omitidos**.
  - `git diff --check` → sin errores de whitespace; solo avisos `LF will be replaced by CRLF`.
  - **NO EJECUTADO:** `lintDebug`, Compose instrumentado y verificación visual del icono/splash en dispositivo; la validación fue compilación `aapt2`, pruebas JVM y contratos estructurales.
- **Riesgos y pendientes:** el tono base se seleccionó por muestreo y no por previsualización de imagen; el splash usa drawable de sistema, por lo que su apariencia final depende del fabricante/OEM; los WebP legacy permanecen como fallback no usado en API ≥ 26. No se ejecutó commit, push, merge, ramas, tags, firma ni despliegue.
- **Reversibilidad:** revertir los archivos drawable/mipmap/values, `LoginScreen.kt`, `AppBrandingContractTest.kt` y esta sección mediante diff inverso; sin reset, stash, push ni rewrite de historial.

## 76. Evidencia — Fix de escalado y encuadre de `nexum_icon` (2026-11-30)
- **Mandato y decisión humana:** humano aprobó corregir el recorte del launcher y del splash sin generar PNG derivado; se mantiene la solución XML con márgenes en dp porque `android:insetPercent` ya falló en `aapt2` en la sección anterior. No se ejecutó commit, push, merge, ramas ni tags.
- **Diagnóstico:** `nexum_icon_foreground.xml` y `splash_icon.xml` usaban `<bitmap android:gravity="center" />`; `BitmapDrawable` conservaba el tamaño intrínseco de `nexum_icon.jpeg` (`944×1116`) y solo mostraba el centro dorado. El ratio de la imagen es `944/1116 = 0.846`; el borde muestreado es `#000000`, por lo que `@color/black` en `nexum_icon_background.xml` y `themes.xml` ya coincide con el fondo.
- **Cambios ejecutados:**
  - `res/drawable/nexum_icon_foreground.xml`: reemplazado `<inset android:inset="14dp">` por `android:insetLeft="21dp"`, `android:insetRight="21dp"`, `android:insetTop="15dp"` y `android:insetBottom="15dp"`; el canvas útil queda en `66×78dp`, con el mismo ratio que el JPEG.
  - `res/drawable/nexum_icon_foreground.xml`: `<bitmap>` pasó de `android:gravity="center"` a `android:gravity="fill"` para escalar la imagen completa dentro de ese canvas sin deformarla.
  - `res/drawable/splash_icon.xml`: óvalo de fondo ampliado a `183×212dp`; ítem del logo ajustado a `159×188dp` y su `<bitmap>` cambiado a `android:gravity="fill"`. Se conserva `android:gravity="center"` solo en los `<item>` del `layer-list`, porque allí centra posición y no recorta el bitmap.
  - `res/values/themes.xml`: verificado sin cambios; `windowSplashScreenBackground` y `windowSplashScreenIconBackgroundColor` permanecen en `@color/black`.
  - `AppBrandingContractTest.kt`: contratos actualizados para exigir los cuatro insets dp y `gravity="fill"`, prohibir `gravity="center"` en el `<bitmap>` del foreground, exigir `159dp × 188dp` y `fill` en el bitmap del splash, y verificar `@color/black` en background/theme.
- **Entorno:** Windows 11 · PowerShell 5.1 · Gradle wrapper 9.5.0 con configuration cache · Android Studio JBR · Kotlin 2.2.10 · AGP 9.3.3 · Compose Material 3 · JUnit 4 · sin dispositivo/emulador autorizado.
- **Resultados de validación reales:**
  - `.\gradlew.bat assembleDebug --console=plain` → **BUILD SUCCESSFUL in 1m 5s**; 38 tareas accionables, 13 ejecutadas y 25 up-to-date.
  - `.\gradlew.bat testDebugUnitTest --console=plain` → **BUILD SUCCESSFUL in 1m 23s**.
  - Agregación XML final: **68 suites, 495 tests, 0 fallos, 0 errores, 0 omitidos**.
  - `git diff --check` → sin errores de whitespace; solo avisos `LF will be replaced by CRLF`.
  - **NO EJECUTADO:** `lintDebug`, Compose instrumentado y verificación visual en launcher/splash; la corrección se validó por compilación `aapt2`, pruebas JVM y contratos estructurales.
- **Riesgos y pendientes:** el aspecto final del splash depende del fabricante/OEM; el logotipo completo queda dentro de `66×78dp` en el adaptive icon y `159×188dp` en el splash, pero requiere confirmación visual en dispositivo antes de release. No se ejecutó commit, push, merge, ramas, tags, firma ni despliegue.
- **Reversibilidad:** revertir `nexum_icon_foreground.xml`, `splash_icon.xml`, `AppBrandingContractTest.kt` y esta sección mediante diff inverso; sin reset, stash, push ni rewrite de historial.

## 77. Evidencia — Fix `[NewApi]` de Splash Screen con `values-v31` (2026-11-30)
- **Mandato y diagnóstico:** humano reportó 3 errores `lint [NewApi]` por declarar atributos de API 31 en `values/themes.xml` con `minSdk = 26`. Se aprobó separar el splash en `values-v31`, ejecutar `lintDebug`, `testDebugUnitTest` y `git diff --check`, sin commit ni push.
- **Cambios ejecutados:**
  - `app/src/main/res/values/themes.xml`: eliminados `android:windowSplashScreenBackground`, `android:windowSplashScreenAnimatedIcon` y `android:windowSplashScreenIconBackgroundColor`; conservado `parent="android:Theme.Material.Light.NoActionBar"` y añadido `android:windowBackground="@color/black"` para evitar destello blanco en API 26–30.
  - `app/src/main/res/values-v31/themes.xml`: nuevo recurso con el mismo parent, `android:windowBackground` y los tres atributos `windowSplashScreen*` apuntando a `@color/black` y `@drawable/splash_icon`. Se duplicó `windowBackground` porque un estilo calificado reemplaza, no fusiona, la definición base.
  - `AppBrandingContractTest.kt`: `temaConfiguraSplashConLogoNexum` ahora lee `values-v31/themes.xml`; nuevo test `temaBaseNoDeclaraAtributosSplashSinCalificador` verifica que `values/themes.xml` no contenga `windowSplashScreen` y que ambos estilos conserven el mismo parent.
  - `V603KeystoreCredentialStorageTest.kt`: ajuste mínimo no funcional en la aserción de inyección de `AppContainer`, sustituyendo una cadena literal dependiente de `\n` por la regex `constructor\\(\\s+tokenStorage: TokenStorage`, agnóstica a CRLF. No se modificó código productivo de Keystore ni sesión.
- **Entorno:** Windows 11 · PowerShell 5.1 · Gradle wrapper 9.5.0 con configuration cache · Android Studio JBR · Kotlin 2.2.10 · AGP 9.3.3 · JUnit 4 · lint SARIF/HTML · sin dispositivo/emulador autorizado.
- **Resultados de validación reales:**
  - `.\gradlew.bat lintDebug --console=plain` → primer intento tras mover los atributos **BUILD SUCCESSFUL in 7m 5s**; repetido sobre el estado final **BUILD SUCCESSFUL in 1m 51s**. SARIF final: sin hallazgos `NewApi` ni `windowSplashScreen`.
  - `.\gradlew.bat testDebugUnitTest --console=plain` → primer intento **FAILED**: 496 tests, 1 fallo en `V603KeystoreCredentialStorageTest.kt:87` por comparación literal de saltos de línea; segundo intento **FAILED** por regex sin `\\(`; tercer intento **BUILD SUCCESSFUL in 58s**.
  - Agregación XML final: **68 suites, 496 tests, 0 fallos, 0 errores, 0 omitidos**.
  - `git diff --check` → `exit=0`, sin errores de whitespace; solo avisos `LF will be replaced by CRLF`.
  - **NO EJECUTADO:** Compose instrumentado y verificación visual en dispositivo; lint sí quedó ejecutado sobre el estado final.
- **Riesgos y pendientes:** el archivo `values-v31` califica el estilo completo, por lo que cualquier item base futuro debe replicarse allí; la apariencia del splash sigue dependiendo del OEM. No se ejecutó commit, push, merge, ramas, tags, firma ni despliegue.
- **Reversibilidad:** revertir `values/themes.xml`, `values-v31/themes.xml`, `AppBrandingContractTest.kt`, `V603KeystoreCredentialStorageTest.kt` y esta sección mediante diff inverso; sin reset, stash, push ni rewrite de historial.

## 78. Evidencia - Unidad 441-Puerquito-Racha-Diaria (2026-11-30)
- **Mandato y decisiones humanas:** implementar la racha diaria en Home con mandato explícito «implementa `specs/441-Puerquito-Racha-Diaria`»; se aprobó `SharedPreferences` sin dependencia nueva, historial paginado con cursor, creación de `441` y enmienda de `439`. Sin commit, push, merge, ramas, tags, firma ni despliegue.
- **Cambios ejecutados:**
  - Dominio `financial/domain/streak/`: `PiggyStage` (0/1/4/8/15/30), `UserStreak` con progreso y récord, `StreakCalculator` con ancla hoy/ayer y corte por hueco, contrato `StreakRepository` y `GetUserStreakUseCase`.
  - Persistencia `financial/data/streak/`: `StreakSnapshot.markActivity`, `SharedPreferencesStreakStore` con archivo `streak_prefs` y claves `current_streak`, `longest_streak`, `last_activity_date`, `last_celebrated_streak`; `StreakRepositoryImpl` con `Mutex`, fallback sin red, demo sin escritura, celebración única y estimación optimista.
  - `FinancialRepository.getMovementsForStreak(pageSize = 100, maxPages = 12)` usando `nextCursor`; override en `GuestDemoFinancialRepository`.
  - MVI y UI: `FinancialSummaryViewModel` con `RefreshStreak`/`StreakLevelUp`; `MainAppShell` refresca tras `MovementRegistered`, `ContributionCommitted` y reentrada a Resumen, limpia en logout/eliminación y emite celebración; `FinancialSummaryScreen` inserta `DailyStreakPiggyCard` y overlay; `PiggyBankCelebration` parametrizado sin romper Metas.
  - Recursos: seis vectores `piggy_sleeping/baby/saving/bronze/gold/diamond.xml`.
  - Documentación: tríada `441`, enmienda N439-R03 en `439` (spec/plan/task), alta en `specs/README.md`; pruebas `StreakCalculatorTest`, `StreakRepositoryTest`, `FinancialSummaryViewModelTest`, `U441PiggyStreakContractTest` y ajustes a `U438`/`U439`.
- **Entorno:** Windows 11 · PowerShell 5.1 · Gradle wrapper 9.5.0 con configuration cache · Android Studio JBR · Kotlin 2.2.10 · AGP 9.3.3 · Compose Material 3 · JUnit 4 · datos sintéticos; sin dispositivo/emulador autorizado.
- **Resultados de validación reales:**
  - `.\gradlew.bat testDebugUnitTest --console=plain` → primer intento **FAILED**: 521 tests, 1 fallo en `StreakCalculatorTest.kt:36` (`daysToNextStage` esperado 1, real 3). Se corrigió la expectativa a 3; segundo intento **BUILD SUCCESSFUL in 31s**. Agregación XML final: **72 suites, 521 tests, 0 fallos, 0 errores, 0 omitidos**.
  - `.\gradlew.bat assembleDebug --console=plain` → **BUILD SUCCESSFUL in 1m 29s**; 38 tareas accionables, 5 ejecutadas y 33 up-to-date.
  - `.\gradlew.bat lintDebug --console=plain` → **BUILD SUCCESSFUL in 5m 28s**; reportes HTML/SARIF generados.
  - `git diff --check` → primer intento detectó un trailing whitespace en `specs/439-Refinamiento-UI-UX-Fase-2/task.md`; corregido; segundo intento `exit=0` sin errores de whitespace (solo aviso `LF will be replaced by CRLF`).
  - **NO EJECUTADO:** Compose instrumentado y verificación visual de la tarjeta/vectores en dispositivo; la validación fue JVM, compilación `aapt2`/Compose y lint.
- **Riesgos y pendientes:** el historial depende de la latencia del backend y se acota a 12 páginas; el estado local no está cifrado pero solo contiene fechas y contadores; la apariencia de los vectores requiere confirmación visual; una limpieza manual de datos reinicia la celebración.
- **Reversibilidad:** revertir los archivos de dominio/datos/UI, los seis drawables, las pruebas, la tríada `441`, la enmienda de `439`, las líneas de `specs/README.md` y esta sección mediante diff inverso; sin reset, stash, push ni rewrite de historial.

## 79. Evidencia - Unidad 442-Ui-Voz-y-Historial (2026-12-01)
- **Mandato y decisiones humanas:** el responsable aprobó salir de plan mode e implementar `specs/442-Ui-Voz-y-Historial` tal cual el plan, con la precisión adicional de que el `DropdownMenu` de categorías debe disparar `TypeChanged("income")` para Ingreso, `TypeChanged("saving")` para Ahorro y `TypeChanged("expense")` para el resto. Sin commit, push, merge, ramas, tags, firma ni despliegue.
- **Cambios ejecutados:**
  - `VoiceAssistantDialog.kt`: eliminado el `Row` con los tres `OutlinedButton` de tipos; importado `CategoryDto`; nueva función pura `movementTypeForCategory` que prioriza `category.type` válido y usa nombres/id en español como respaldo; `DropdownMenuItem` envía `CategoryChanged` y `TypeChanged` derivado. Confirmación y moderación de voz sin cambios.
  - `MovementsScreen.kt`: `MovementAmountStyle` con `income`→`colorScheme.tertiary`/`+`, `expense`→`colorScheme.error`/`-`, `saving`→`colorScheme.secondary`/sin signo y `else`→`onSurfaceVariant`/sin signo; el mismo acento se aplica a `SkeuomorphicCard` y al texto del monto.
  - `U442VoiceMovementUiContractTest.kt`: 5 pruebas de ausencia de la fila, disparo desde el menú, derivación de tipos y coincidencia del token `secondary` con `AHORROS` de Home.
  - Tríada `442`, alta en `specs/README.md` y actualización del estado de tests a 526.
- **Entorno:** Windows 11 · PowerShell 5.1 · Gradle wrapper 9.5.0 con configuration cache · Kotlin 2.2.10 · Compose Material 3 · JUnit 4 · datos sintéticos; sin dispositivo/emulador autorizado.
- **Resultados de validación reales:**
  - `.\gradlew.bat testDebugUnitTest --console=plain` → **BUILD SUCCESSFUL in 2m 27s**; 26 tareas accionables, 9 ejecutadas y 17 up-to-date. Agregación XML: **73 suites, 526 tests, 0 fallos, 0 errores, 0 omitidos**; `U442VoiceMovementUiContractTest` 5/5 en verde.
  - `.\gradlew.bat lintDebug --console=plain` → **BUILD SUCCESSFUL in 14m 23s**; reportes HTML/SARIF generados.
  - `git diff --check` → `exit=0`; único aviso `LF will be replaced by CRLF` en `FinancialSummaryViewModel.kt`.
  - **NO EJECUTADO:** Compose instrumentado y verificación visual en dispositivo; la validación fue JVM, compilación Compose y lint estático.
- **Riesgos y pendientes:** si el usuario no cambia de categoría, el borrador de voz conserva `type = "expense"` de `RegisterMovementViewModel.kt:241`; cambiar categoría ya limpiaba `voiceNotice`/`requiresManualCorrection` por `updateDraft`, comportamiento vigente no modificado; en tema claro `secondary` es púrpura, decisión aceptada por consistencia con Home.
- **Reversibilidad:** revertir `VoiceAssistantDialog.kt`, `MovementsScreen.kt`, `U442VoiceMovementUiContractTest.kt`, la tríada `442`, las líneas de `specs/README.md` y esta sección mediante diff inverso; sin reset, stash, push ni rewrite de historial.

## 80. Evidencia - Unidad 443-Categorias-y-Cards (2026-12-01)
- **Mandato y decisiones humanas:** el responsable aprobó salir de plan mode e implementar la nueva unidad `specs/443-Categorias-y-Cards` con cuatro decisiones explícitas: nueva unidad `443`, mapper **solo en presentación**, inclusión de `income` → `Ingresos`, y bloque porcentaje/monto de Analytics en `Column(Alignment.End)`. Sin commit, push, merge, ramas, tags, firma ni despliegue.
- **Cambios ejecutados:**
  - `CategoryLabelFormatter.kt`: `object` puro con mapa de diez claves normalizadas (`FOOD`/`SYNTHETIC_DEMO_CAT_FOOD`→`Comida`, HOUSING→`Vivienda`, TRANSPORT→`Transporte`, SERVICES→`Servicios`, INCOME→`Ingresos`) y fallback que recorta `SYNTHETIC_DEMO_CAT_`, reemplaza `_` por espacio y capitaliza cada palabra con `Locale.ROOT`.
  - `AnalyticsScreen.kt:183-197`: `Text` de categoría con `CategoryLabelFormatter.format`, `Modifier.weight(1f)`, `maxLines = 1` y `TextOverflow.Ellipsis`; `Spacer(Modifier.width(12.dp))`; `Column(horizontalAlignment = Alignment.End)` para `"${category.percentage}% ($${category.amount})"` con `maxLines = 1` y `softWrap = false`. Nuevos imports de `width` y `TextOverflow`.
  - `BudgetsScreen.kt:238-253`: mismo formatter en el nombre con `weight(1f)`/ellipsis y porcentaje `"$displayPercent%"` con `maxLines = 1`/`softWrap = false`. Nuevo import de `TextOverflow`.
  - Pruebas `CategoryLabelFormatterTest.kt` (3 casos de mapa/casing/fallback) y `U443CategoryCardsContractTest.kt` (3 pruebas de contrato de fuente e imports). Tríada `443`, alta en `specs/README.md` y actualización del estado a 532 unitarios.
  - **Sin cambios:** `GuestDemoData.kt`, `GuestDemoFinancialRepository.kt`, `FinancialDtos.kt`, ViewModels, endpoints, credenciales, dependencias ni recursos.
- **Entorno:** Windows 11 · PowerShell 5.1 · Gradle wrapper 9.5.0 con configuration cache · Kotlin 2.2.10 · Compose Material 3 · JUnit 4 · datos sintéticos; sin dispositivo/emulador autorizado.
- **Resultados de validación reales:**
  - `.\gradlew.bat testDebugUnitTest --console=plain` → **BUILD SUCCESSFUL in 2m 44s**; 26 tareas accionables, 9 ejecutadas y 17 up-to-date. Agregación XML: **75 suites, 532 tests, 0 fallos, 0 errores, 0 omitidos** (6 pruebas nuevas respecto a las 526 de `442`).
  - `.\gradlew.bat lintDebug --console=plain` → **BUILD SUCCESSFUL in 6m 32s**; 29 tareas accionables, 8 ejecutadas y 21 up-to-date; reportes HTML/SARIF generados; SARIF con 49 resultados informativos, 0 errores y 0 warnings.
  - `git diff --check` → `exit=0`; único aviso `LF will be replaced by CRLF` en `FinancialSummaryViewModel.kt`, archivo no tocado por esta unidad.
  - **NO EJECUTADO:** Compose instrumentado y verificación visual de ellipsis/alineación en dispositivo; la validación fue JVM, compilación Compose y lint estático.
- **Riesgos y pendientes:** los IDs planos de backend (`food`, `transport`) también se traducen al español por decisión aprobada; los IDs desconocidos dentro del prefijo demo se capitalizan en inglés por no existir catálogo español; `softWrap = false` prioriza que los dígitos no se partan y puede recortar en pantallas muy estrechas, mitigado por `weight` + ellipsis en el nombre.
- **Reversibilidad:** revertir `CategoryLabelFormatter.kt`, `AnalyticsScreen.kt`, `BudgetsScreen.kt`, los dos tests, la tríada `443`, las líneas de `specs/README.md` y esta sección mediante diff inverso; sin reset, stash, push ni rewrite de historial.

## Paso 4B — cierre de defectos contractuales y funcionales (rama `feat/mobile-diseno-integracion`, base 653104d)
- **Implementado:** A01–A05 (consentimientos por finalidad con cursor; aviso legible en Registro; onboarding E018/E019; bootstrap E021 como estado inicial; selectores E023 con id y equivalente mensual exacto), B01 (E026 sin reconstrucción, neto negativo preservado), B02 (E051 en Inicio), B03 (E027 con filtros/cursor, E029 detalle con ETag, E030 edición con If-Match y 412), B05 (detalle de meta E040, detalle de aportación E046), B06 (`FinancialMutationBus` por sesión), C01 (E052–E056 por bloque), C02 (E058 sin If-Match, todos los campos), C04 (edición de recordatorio con fecha, hora, frecuencia y estado; If-Match).
- **Duplicados Retrofit:** hay 14 declaraciones duplicadas (mismo método y ruta). Único consumidor activo incompatible: `GoalsViewModel.refreshGoalDetail` y la obtención de ETag en `updateGoal`, que usaban `GoalDto` (Double); ahora usan `getGoalDetailOleada2`. Las otras duplicadas heredadas (movimientos, pagos recurrentes, metas) no tienen consumidor de UI.
- **Matriz v3.0:** niveles HTTP_LOCAL 29, VM_LOCAL 31, UNITARIO_LOCAL 4, SOLO_RUTA_METODO 9, PASS_PRODUCTIVO 2. Corrige los conteos 71/25 del Paso 4, que no eran sostenibles.
- **Pruebas nuevas:** `Paso4bHttpContractTest` (11 pruebas MockWebServer). Aún sin prueba HTTP propia: E041, E042, E052–E055, E067, E059–E063 (solo VM/unitaria).
- **Pendiente real:** B04 (detalle E034 y pago solo por E037 con confirmación) y C03 no se ampliaron más allá de lo previo; E047/E043 conservan sus pruebas del Paso 4. UI instrumentada solo compilada. Producción: pendiente.
- **No modificado:** Nexum-Backend, infraestructura, prototipo. Sin push ni merge.

## Paso 5 — rediseño V6 y cierre funcional (base ed735c2)
- **Rediseño (Compose, sin WebView):** navegación inferior de 5 posiciones (Inicio, Movimientos, micrófono central, Metas con selector Metas/Presupuestos, Análisis); cabecera común con notificaciones, perfil y ajustes (`NexumTopBar`); pagos recurrentes accesibles desde Inicio ("Administrar"). Inicio recompuesto: tarjeta de saldo neto, racha con cerdito, acciones rápidas, pagos programados, distribución E053, movimientos recientes y consejo E055 solo si el servidor lo devuelve. Movimientos con iconos por categoría, fechas "Hoy/Ayer" y filtro de fechas plegable. Acceso (login, registro y formularios) con cabecera de marca y fondo V6. Análisis con selector segmentado y textos sin la etiqueta de IA.
- **No verificado visualmente:** no hay dispositivo ni emulador; solo compilación, pruebas JVM y previews (claro/oscuro) en Inicio y cabecera.
- **Hardcodeos eliminados:** lista fija de categorías del asistente de voz (ahora catálogo real), "comida" por defecto al desmarcar presupuesto o inferir categoría (ahora selección explícita; solo se propone si el texto nombra exactamente una categoría activa del catálogo), `CategoryNormalizer` eliminado (ya no se traducen ids antes de enviar), zonas horarias fijas (zona del dispositivo/preferencia), `MockAuthApi` movido a pruebas, ceros fabricados en importes inválidos (`moneyOrDash`, `updateIncomeExact`), y la coma decimal ya no se descarta ("1,5" se rechaza).
- **Funcional:** detalle de pago recurrente (E034) con ETag; pruebas HTTP nuevas `Paso5HttpContractTest` (9) para E034, E041, E042, E052–E056, E059–E063 y E067.
- **Matriz v4.0:** HTTP_LOCAL 43, VM_LOCAL 25, UNITARIO_LOCAL 3, SOLO_RUTA_METODO 2, PASS_PRODUCTIVO 2.
- **Pendiente real:** pruebas en teléfono físico (Paso 6); revisión visual de Metas/Presupuestos, Perfil y Ajustes contra V6 (solo heredan el sistema de tarjetas y colores); modo oscuro sin captura; E037 sin prueba HTTP nueva más allá de la previa.
- **Sin cambios en** Nexum-Backend, infraestructura ni prototipo. Sin push ni merge.


## Paso 6 (2026-12-03) — pruebas reales desde Android (parcial)
- Evidencia por operación: `specs/436-Matriz-Evidencia-V602/evidencia_paso6_android.md`. Commits locales `637b8df`, `45fe7a1` y posteriores; sin push.
- Causa raíz de sesión no persistente: `RefreshRequest.deviceId` enviaba el id de sesión (401). Aviso de privacidad: DTO desalineado con contrato. Pendientes: E004–E007, E014, E016–E019, E021, E029–E031, E054–E055, E059–E060, E070, E072–E073, revisión visual claro/oscuro.

- Paso 6 (cierre): ver specs/436-Matriz-Evidencia-V602/evidencia_paso6_android.md. Cuenta de prueba eliminada (E014) y confirmada en DynamoDB; demo verificado; veredicto NO APTO PARA PR por pendientes listados.
