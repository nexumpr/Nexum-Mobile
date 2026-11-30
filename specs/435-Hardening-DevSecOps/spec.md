---
project: Nexum-Mobile
unit: 435-Hardening-DevSecOps
kind: technical-architecture-spec
version: 1.0.0
status: implementada_y_probada
implementation: mandato_explicito
deployment: none
---

# SPEC — Hardening DevSecOps de release, red y CI

## Propósito
Endurecer la configuración de release Android, la red y el pipeline de verificación sin publicar, firmar con llaves reales ni activar servicios externos con costo.

## Lugar en el plan SDD
- Depende de `010-base-android`, `080-pruebas-mvi-compose`, `090-devsecops-android`, `100-ci-versiones-android`, `110-distribucion-google-play`, `120-contratos-end-to-end`, `434-Push-FCM-Recordatorios`.
- La decisión P110-D01 sobre `android-deploy.yml` permanece pendiente; esta unidad no modifica ese workflow.
- La habilitación de R8/minify autorizada por el humano resuelve aquí CHK-A03/A04 para esta unidad; no autoriza firma ni publicación.

## Alcance permitido
- Activar `isMinifyEnabled` y `isShrinkResources` en `buildTypes.release`.
- Crear `app/proguard-rules.pro` con reglas mínimas para DTOs Gson/Retrofit, Coroutines y Firebase.
- Reducir `includeSubdomains` a `false` en los dominios permitidos de `network_security_config.xml`.
- Agregar CodeQL y dependency review a `.github/workflows/android-ci.yml`.
- Crear `DevSecOpsHardeningTest.kt` y ejecutar validaciones reales locales.

## Exclusiones explícitas
- No modificar `android-deploy.yml`, secretos, keystore, cuenta de Play ni servicios de pago.
- No requerir Docker, instalar herramientas globales ni ejecutar CodeQL localmente.
- No introducir certificados de pinning sin evidencia de certificados aprobados.
- No hacer `git commit`, push, merge ni despliegue.

## Requisitos y criterios verificables
| ID | Requisito obligatorio | Aceptación mínima |
| --- | --- | --- |
| **M435-R01** | Release usa R8 y shrinker sin `optimization { enable = false }`. | Config KTS contiene `isMinifyEnabled = true`, `isShrinkResources = true` y `proguardFiles(...)`. |
| **M435-R02** | Las reglas keep conservan DTOs/anotaciones, Retrofit/Gson, Coroutines y Firebase. | `app/proguard-rules.pro` existe y el test verifica marcas mínimas; R8 compila sin errores. |
| **M435-R03** | La red usa HTTPS estricto para hosts exactos autorizados. | `network_security_config.xml` prohíbe cleartext, usa solo trust anchors `system` y `includeSubdomains="false"`. |
| **M435-R04** | CI ejecuta SAST/SCA sin secretos nuevos ni Docker. | `android-ci.yml` contiene CodeQL `java-kotlin` y dependency review en PR; `contents: read` y `security-events: write`; `android-deploy.yml` intacto. |
| **M435-R05** | La verificación es real y trazable. | `DevSecOpsHardeningTest.kt` en verde; `assembleRelease` sin errores; evidencia en `task.md` y `memoria.md`. |

## Escenarios de prueba y evidencia
- Test unitario de configuración/keep rules con casos negativos sintéticos.
- Compilación release local sin variables `KEYSTORE_*` y sin firma real.
- Registro de limitación: CodeQL y dependency review no ejecutables localmente.

## Riesgos / bloqueos
- Las reglas overly-broad pueden reducir la efectividad de R8; se conserva solo lo necesario para serialización y bibliotecas.
- Reducir subdominios puede romper hosts no listados; los hosts actuales son los observados en `NetworkModule.kt` y `PrivacyContracts.kt`.
- CodeQL requiere permiso `security-events: write`; aprobado explícitamente en la planificación.

## Criterio de salida
- Tareas `N435-T01..T05` verificadas, R8 compilado, sin commit/push, y evidencia registrada.
