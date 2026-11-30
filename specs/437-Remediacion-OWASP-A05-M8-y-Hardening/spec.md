---
project: Nexum-Mobile
unit: 437-Remediacion-OWASP-A05-M8-y-Hardening
kind: technical-architecture-spec
version: 1.0.0
status: implementada_y_probada
implementation: mandato_explicito
verification: complete
deployment: none
---

# SPEC — Remediación OWASP A05/M8 y hardening final

## Propósito
Cerrar las compuertas de configuración insegura pendientes del análisis DevSecOps: publicación sin gate humano, desalineación de JDK, ausencia de SBOM/verificación de artefactos, timeouts no centralizados, capturas de pantalla en release y texto de voz sin moderación local previa a E075.

## Lugar en el plan SDD
- Depende de `010-base-android`, `040-cliente-http-contratos`, `080-pruebas-mvi-compose`, `090-devsecops-android`, `100-ci-versiones-android`, `110-distribucion-google-play`, `120-contratos-end-to-end`, `434-Push-FCM-Recordatorios`, `435-Hardening-DevSecOps` y `436-Matriz-Evidencia-V602`.
- La evidencia de las dependencias precede a esta unidad en `memoria.md` §§64-67.

## Alcance permitido
- Restringir el workflow de Google Play a `workflow_dispatch` con `environment: production` y fail-closed si el evento no es manual.
- Alinear `android-deploy.yml` con JDK 21 y añadir `timeout-minutes`.
- Generar y verificar un SBOM repo-local sin plugins globales, más un hash SHA-256 del AAB.
- Centralizar timeouts de OkHttp en el constructor compartido de clientes.
- Añadir `FLAG_SECURE` únicamente en builds no debug.
- Añadir `VoiceTextModerator` determinístico en español y ejecutarlo en la UI antes de `onParseVoice`.
- Reflejar E029, E030 y E034 con las referencias reales de Retrofit/repository; ajustar el checklist de release.
- Crear y ejecutar pruebas unitarias de configuración y moderación.

## Exclusiones explícitas
- No crear entorno, secrets, credenciales ni proyecto en GitHub; solo dejar la configuración declarada en el workflow.
- No firmar, subir a Google Play, publicar, hacer commit, push, merge ni despliegue.
- No consultar Backend real ni repositorios externos.
- No agregar dependencias Gradle ni Actions nuevas fuera de las ya usadas en el repositorio.
- No inventar pantallas financieras, endpoints, DTOs, modelos de IA/ML ni permisos Android adicionales.

## Requisitos y criterios verificables
| ID | Requisito obligatorio | Aceptación mínima |
| --- | --- | --- |
| **N437-R01** | Gate humano de publicación. | `android-deploy.yml` no dispara por `push`, conserva `workflow_dispatch`, declara `environment: production` y falla si el evento no es manual. |
| **N437-R02** | JDK coherente. | `android-deploy.yml` usa Temurin 21 como `android-ci.yml`. |
| **N437-R03** | SBOM y verificación de artefacto. | Tareas Gradle locales generan/verifican `sbom-release.json`; el workflow calcula SHA-256 del AAB y sube SBOM más hash como artefactos. |
| **N437-R04** | Timeouts centralizados. | `newSecureClientBuilder()` aplica connect/read/write/call a clientes públicos y autenticados; sin logging en release. |
| **N437-R05** | Protección contra capturas. | `MainActivity` aplica `FLAG_SECURE` solo cuando `!BuildConfig.DEBUG`. |
| **N437-R06** | Moderación local de voz. | `VoiceTextModerator` normaliza y rechaza contenido ofensivo/amenazante sintético antes de E075; la UI usa el mismo objeto según contrato verificado por test. |
| **N437-R07** | Matriz honesta. | E029, E030 y E034 quedan con referencias exactas a `FinancialApiService.kt`/`FinancialRepository.kt`; estado `IMPLEMENTADO LOCAL · SIN UI`; la matriz conserva 75 filas. |
| **N437-R08** | Checklist honesto. | El checklist distingue configuración verificada, environment humano pendiente y publicación bloqueada. |
| **N437-R09** | Evidencia y regresión. | `DevSecOpsHardeningTest`, `VoiceTextModeratorTest`, `testDebugUnitTest`, `lintDebug`, tarea SBOM y `git diff --check` con resultados reales; memoria §68. |

## Escenarios de prueba y evidencia
- Workflow con evento `push` sería rechazado por el gate; la configuración se verifica por lectura del YAML.
- `generateReleaseSbom` produce JSON no vacío y `verifyReleaseSbom` falla si falta o está vacío.
- Cliente OkHttp compartido contiene los cuatro timeouts y mantiene logging solo en debug.
- `MainActivity` contiene `FLAG_SECURE` bajo condición `!BuildConfig.DEBUG`.
- Textos sintéticos neutrales pasan; textos ofensivos/amenazantes sintéticos son rechazados antes de E075.
- La matriz contiene 75 filas y ya no marca E029/E030/E034 como `DOCUMENTADO · SIN CÓDIGO`.

## Riesgos / bloqueos
- La protección real depende de que el responsable cree y configure `environment: production` con aprobadores en GitHub; esta unidad solo deja la declaración.
- El SBOM repo-local es una inventaria basada en dependencias resueltas, no una auditoría de vulnerabilidades ni sustituye a CodeQL/dependency review.
- La lista de moderación es local, determinística y susceptible a falsos positivos; no sustituye moderación del backend.
- GitHub Actions, firma, Google Play y backend real permanecen `NO EJECUTADO LOCALMENTE`/bloqueados.

## Criterio de salida
- Tareas `N437-T01..T09` verificadas o explícitamente pendientes, con evidencia en `memoria.md` §68.
- Sin commit, push, merge ni despliegue.
