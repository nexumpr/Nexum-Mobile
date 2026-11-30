---
project: Nexum-Mobile
unit: 437-Remediacion-OWASP-A05-M8-y-Hardening
kind: technical-architecture-plan
version: 1.0.0
status: implementada_y_probada
implementation: mandato_explicito
verification: complete
deployment: none
---

# PLAN — Remediación OWASP A05/M8 y hardening final

## Estrategia técnica
1. Crear la tríada SDD y confirmar dependencias con evidencia en memoria.
2. Restringir el deploy a una compuerta manual protegida y alinear JDK/tiempo de ejecución.
3. Añadir tareas Gradle locales de SBOM y verificación de artefacto; enlazarlas desde el deploy.
4. Centralizar timeouts y activar `FLAG_SECURE` solo en release.
5. Añadir moderación local de voz y ejecutarla desde la UI antes de E075.
6. Alinear la matriz y el checklist con el código local real.
7. Ejecutar pruebas, lint, SBOM y diff; registrar evidencia.

## Cambios por archivo
| Archivo | Cambio previsto | Requisito |
| --- | --- | --- |
| `spec.md`, `plan.md`, `task.md` de `437` | Tríada SDD de la unidad. | N437-R01..R09 |
| `.github/workflows/android-deploy.yml` | Sin `push`, `workflow_dispatch`, `environment: production`, fail-closed, JDK 21, timeout, SBOM, SHA-256 y upload. | N437-R01/R02/R03 |
| `app/build.gradle.kts` | Tareas `generateReleaseSbom` y `verifyReleaseSbom` sin dependencias nuevas. | N437-R03 |
| `NetworkModule.kt` | Timeouts en `newSecureClientBuilder()`. | N437-R04 |
| `MainActivity.kt` | `FLAG_SECURE` condicionado a `!BuildConfig.DEBUG`. | N437-R05 |
| `VoiceTextModerator.kt`, `VoiceAssistantDialog.kt` | Moderación determinística previa a E075. | N437-R06 |
| `matriz_evidencia_E001_E075.md`, `checklist_release_produccion.md` | Refs exactas y estados honestos. | N437-R07/R08 |
| `DevSecOpsHardeningTest.kt`, `V607VoiceMovementFlowTest.kt`, `VoiceTextModeratorTest.kt` | Verificación de configuración y moderación. | N437-R09 |
| `specs/README.md`, `memoria.md` | Trazabilidad y evidencia. | N437-R09 |

## Orden de implementación
| Paso | Acción | Requisito |
| --- | --- | --- |
| N437-P01 | Tríada y dependencias. | N437-R01..R09 |
| N437-P02 | Gate CD, JDK y timeout de workflow. | N437-R01/R02 |
| N437-P03 | SBOM local, verificación y hash. | N437-R03 |
| N437-P04 | Timeouts OkHttp y `FLAG_SECURE`. | N437-R04/R05 |
| N437-P05 | Moderación de voz en UI. | N437-R06 |
| N437-P06 | Matriz y checklist. | N437-R07/R08 |
| N437-P07 | Pruebas, validación y evidencia. | N437-R09 |

## Estrategia de pruebas
- Tests JVM que lean archivos de configuración y comprueben cadenas exactas, sin depender de GitHub Actions.
- Test unitario de `VoiceTextModerator` con entradas sintéticas neutrales y ofensivas.
- Ejecución real de `.\gradlew.bat generateReleaseSbom` y `.\gradlew.bat verifyReleaseSbom`.
- Regresión con `.\gradlew.bat testDebugUnitTest` y `.\gradlew.bat lintDebug`.
- Revisión de `git diff --check`.

## Riesgos
- `environment: production` requiere configuración humana fuera del repositorio.
- La generación de SBOM depende de resolución de dependencias Gradle locales; se registra `NO EJECUTADO` si falla.
- La moderación puede tener falsos positivos; se limita a texto sintético local y no envía contenido a servicios externos.
- La matriz no es autoridad de contrato de Backend.

## Operación y reversibilidad
- Cambios por diff; sin deploy, publicación, credenciales, firma, commit ni push.
