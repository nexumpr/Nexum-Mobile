---
project: Nexum-Mobile
unit: 435-Hardening-DevSecOps
kind: technical-architecture-plan
version: 1.0.0
status: implementada_y_probada
implementation: mandato_explicito
deployment: none
---

# PLAN — Hardening DevSecOps

## Estrategia técnica
1. Crear la tríada SDD y verificar dependencias/ decisiones previas.
2. Reemplazar la desactivación de optimización por configuración R8/shrinker.
3. Crear reglas keep mínimas y ejecutar compilación release local.
4. Endurecer la configuración de red con dominios exactos.
5. Agregar SAST/SCA a CI y verificar la configuración por test.
6. Registrar evidencia real y limitaciones.

## Cambios por archivo
| Archivo | Cambio previsto | Requisito |
| --- | --- | --- |
| `app/build.gradle.kts` | Activar minify/shrink y referenciar reglas R8. | M435-R01 |
| `app/proguard-rules.pro` | Reglas keep mínimas para DTOs, Retrofit/Gson, Coroutines y Firebase. | M435-R02 |
| `app/src/main/res/xml/network_security_config.xml` | Hosts exactos, sin cleartext y sin user CA. | M435-R03 |
| `.github/workflows/android-ci.yml` | CodeQL + dependency review. | M435-R04 |
| `app/src/test/java/mx/nexum/app/core/security/DevSecOpsHardeningTest.kt` | Verificación unitaria del hardening. | M435-R05 |

## Orden de implementación
| Paso | Acción | Requisito |
| --- | --- | --- |
| N435-P01 | Configurar R8 y reglas keep. | M435-R01/R02 |
| N435-P02 | Endurecer red y verificar por test. | M435-R03/R05 |
| N435-P03 | Agregar SAST/SCA a CI. | M435-R04 |
| N435-P04 | Ejecutar R8 y pruebas unitarias. | M435-R05 |

## Estrategia de pruebas
- `DevSecOpsHardeningTest.kt`: lectura de archivos del repo, aserciones positivas y negativas sintéticas.
- `assembleRelease` sin firma real: confirmar compilación y `mapping.txt`.
- `testDebugUnitTest` y `lintDebug` al cierre del lote.

## Riesgos
- Revisar que las reglas keep no conserven secretos ni logs.
- No modificar el workflow de deploy ni activar secretos.
- Registrar CodeQL/dependency review como no ejecutados localmente.

## Operación y reversibilidad
- Cambios revertiles por diff; no se generan artefactos firmados ni publicados.
