---
project: Nexum-Mobile
unit: 436-Matriz-Evidencia-V602
kind: release-checklist
version: 1.0.0
status: verificado
---

# Checklist de release a producción

## Trazabilidad
| Requisito | Plan | Tarea | Estado |
| --- | --- | --- | --- |
| M436-R04 | N436-P04 | N436-T04 | VERIFICADO |
| N437-R09 | N437-P07 | N437-T07 | VERIFICADO |

## Reglas
- `VERIFICADO`: evidencia real local ya registrada en `memoria.md`.
- `PENDIENTE`: debe ejecutarse o ratificarse antes de publicar.
- `BLOQUEADO`: requiere decisión humana, credenciales o sistema externo.
- `NO EJECUTADO LOCALMENTE`: solo puede ejecutarse en GitHub Actions/entorno autorizado.
- Este checklist no autoriza publicación, firma, merge ni push.

| Compuerta | Estado | Evidencia o razón |
| --- | --- | --- |
| Matriz E001-E075 sanitizada | VERIFICADO | `matriz_evidencia_E001_E075.md`; 75 filas sin secretos/PII. |
| E015 dinámico sin hardcode en producción | VERIFICADO | `AuthApiService.kt`, `RegisterViewModel.kt`, `PrivacyVersionV3ForwardCompatibilityTest.kt`; focused tests verdes. |
| Compatibilidad forward `2026-12-v3` | VERIFICADO | `PrivacyVersionV3ForwardCompatibilityTest.kt` con 4 tests; `RegisterViewModelTest.kt` con proveedor sintético. |
| R8 y resource shrinking en release | VERIFICADO | `app/build.gradle.kts`, `app/proguard-rules.pro`; `assembleRelease -x lintVitalRelease` BUILD SUCCESSFUL con `mapping.txt`. |
| Network security TLS y dominios exactos | VERIFICADO | `network_security_config.xml`; 3 dominios con `includeSubdomains="false"`. |
| SAST CodeQL en CI | NO EJECUTADO LOCALMENTE | Configurado en `.github/workflows/android-ci.yml`; requiere GitHub Actions. |
| SCA dependency review en PR | NO EJECUTADO LOCALMENTE | Configurado en `.github/workflows/android-ci.yml`; requiere GitHub Actions. |
| Gate manual y `environment: production` en CD | VERIFICADO | `.github/workflows/android-deploy.yml`: sin `push`, `workflow_dispatch`, environment, fail-closed y Temurin 21; creación de reviewers del environment queda humana. |
| SBOM repo-local y hash del AAB | VERIFICADO | `generateReleaseSbom verifyReleaseSbom` BUILD SUCCESSFUL; JSON CycloneDX 1.5 con 120 componentes; workflow añade `sha256sum` y upload. |
| Timeouts y `FLAG_SECURE` | VERIFICADO | `NetworkModule.kt` con 10/15/15/30s; `MainActivity.kt` protege solo no-debug; tests dedicados en verde. |
| Moderación local de voz | VERIFICADO | `VoiceTextModeratorTest` y `V607VoiceMovementFlowTest` verifican rechazo sintético antes de E075. |
| Suite unitaria completa | VERIFICADO | `testDebugUnitTest` → BUILD SUCCESSFUL en 2m 15s; 61 suites, 446 tests, 0 fallos, 0 errores, 0 omitidos. |
| Lint Android | VERIFICADO | `lintDebug` → BUILD SUCCESSFUL; `lint-results-debug.txt`: 0 errors, 39 warnings; SARIF sin `"level": "error"`. |
| Whitespace/diff | VERIFICADO | `git diff --check` → sin errores de whitespace; solo avisos LF→CRLF. |
| Instrumentación Compose posterior a 435/436/437 | PENDIENTE | Última corrida conectada cubre Lote A/434, no estos cambios. |
| `environment: production` con aprobadores reales | BLOQUEADO | Requiere configuración humana en GitHub fuera de este repositorio. |
| Ratificación de contrato por Backend Go | BLOQUEADO | La matriz es reconstrucción local; no hay OpenAPI canónico ni entorno autorizado. |
| Entrega real de FCM | BLOQUEADO | No existe `app/google-services.json` ni proyecto Firebase autorizado. |
| Firma de release y Google Play | BLOQUEADO | Requiere decisión humana, keystore y credenciales fuera de esta unidad. |
| Commit, push, merge o despliegue | BLOQUEADO | Prohibido por mandato y por `AGENTS.md`. |

## Cierre honesto
- No se afirma compatibilidad con backend real, entrega de push ni publicación.
- E029, E030 y E034 quedan `IMPLEMENTADO LOCAL · SIN UI` en la matriz; la unidad 437 solo alineó sus referencias de código.
- Los resultados finales se registran en `memoria.md` solo después de ejecutar los comandos reales.
