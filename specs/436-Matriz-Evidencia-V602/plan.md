---
project: Nexum-Mobile
unit: 436-Matriz-Evidencia-V602
kind: technical-architecture-plan
version: 1.0.0
status: implementada_y_probada
implementation: mandato_explicito
deployment: none
---

# PLAN — Matriz de evidencia V602

## Estrategia técnica
1. Crear la tríada SDD y revisar dependencias.
2. Eliminar el hardcode de versión en el registro y usar E015 como fuente.
3. Crear el test de compatibilidad `2026-12-v3`.
4. Reconstruir la matriz E001-E075 desde fuentes locales con estado de evidencia.
5. Crear checklist de release y ejecutar validaciones finales.

## Cambios por archivo
| Archivo | Cambio previsto | Requisito |
| --- | --- | --- |
| `AuthApiService.kt`, `RegisterViewModel.kt`, `AuthUiState.kt`, `RegisterDtos.kt` | Carga y propagación dinámica de versión E015. | M436-R01 |
| `PrivacyVersionV3ForwardCompatibilityTest.kt` | Compatibilidad forward y escaneo de hardcode. | M436-R02 |
| `matriz_evidencia_E001_E075.md` | 75 entradas sanitizadas. | M436-R03 |
| `checklist_release_produccion.md` | Compuertas de release con estado real. | M436-R04 |

## Orden de implementación
| Paso | Acción | Requisito |
| --- | --- | --- |
| N436-P01 | Propagación dinámica de versión E015. | M436-R01 |
| N436-P02 | Test de compatibilidad v3. | M436-R02 |
| N436-P03 | Matriz sanitizada. | M436-R03 |
| N436-P04 | Checklist y validación final. | M436-R04 |

## Estrategia de pruebas
- Test JVM con API sintética y fixture E015.
- Escaneo de literales de versión en `app/src/main`.
- Validación final `testDebugUnitTest` y `lintDebug`.

## Riesgos
- La API pública de auth debe exponer E015 sin Bearer.
- Si E015 falla, no se debe registrar con versión anterior.
- La matriz no sustituye el OpenAPI/Backend Go.

## Operación y reversibilidad
- Cambios por diff; sin deploy, publicación ni credenciales reales.
