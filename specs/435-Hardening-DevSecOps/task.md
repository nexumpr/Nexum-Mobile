---
project: Nexum-Mobile
unit: 435-Hardening-DevSecOps
kind: implementation-tasks
version: 1.0.0
status: implementada_y_probada
implementation: mandato_explicito
verification: complete
deployment: none
---

# TASK — Hardening DevSecOps

**Estado:** implementación y verificación completas.  
**Dependencias:** 010, 080, 090, 100, 110, 120, 434; `android-deploy.yml` no modificado.

## Actividades verificables
- [x] **N435-T01 — R8 y keep rules.**
  - **Requisito:** M435-R01/M435-R02 · **Plan:** N435-P01.
  - **Archivos:** `app/build.gradle.kts`, `app/proguard-rules.pro`.
  - **Evidencia:** `isMinifyEnabled = true`, `isShrinkResources = true`, `proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")`; reglas keep para Gson, Retrofit, Coroutines y Firebase.
- [x] **N435-T02 — Red estricta.**
  - **Requisito:** M435-R03 · **Plan:** N435-P02.
  - **Archivo:** `app/src/main/res/xml/network_security_config.xml`.
  - **Evidencia:** `cleartextTrafficPermitted="false"`, solo `certificates src="system"` y tres dominios con `includeSubdomains="false"`.
- [x] **N435-T03 — SAST/SCA en CI.**
  - **Requisito:** M435-R04 · **Plan:** N435-P03.
  - **Archivo:** `.github/workflows/android-ci.yml`.
  - **Evidencia:** CodeQL `java-kotlin` init/analyze, `security-events: write`, `actions/dependency-review-action@v4` en PRs; lint y tests conservados; `android-deploy.yml` sin cambios.
- [x] **N435-T04 — Test de hardening.**
  - **Requisito:** M435-R05 · **Plan:** N435-P02/P03.
  - **Evidencia:** `DevSecOpsHardeningTest.kt` → BUILD SUCCESSFUL en 2m 23s; 5 tests, 0 fallos, 0 errores.
- [x] **N435-T05 — Validación R8 y cierre.**
  - **Requisito:** M435-R05 · **Plan:** N435-P04.
  - **Evidencia:** `assembleRelease -x lintVitalRelease` sin variables `KEYSTORE_*` → BUILD SUCCESSFUL en 7m 9s; `:app:minifyReleaseWithR8` ejecutado; `app/build/outputs/mapping/release/mapping.txt` y `app-release-unsigned.apk` generados. Primer intento completo detenido por timeout de herramienta en `lintVitalRelease`; R8 ya había finalizado y no se interpreta como error de R8.

## Entorno y comandos
- `.\gradlew.bat testDebugUnitTest`
- `.\gradlew.bat lintDebug`
- `.\gradlew.bat assembleRelease -x lintVitalRelease` sin variables `KEYSTORE_*`
- `git diff --check`
- CodeQL/dependency review: `NO EJECUTADO LOCALMENTE` (requiere GitHub Actions).

## Cierre
- Sin commit, push, merge, firma real ni despliegue.
