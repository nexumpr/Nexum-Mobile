---
project: Nexum-Mobile
unit: 432-Diagnostico-Salud
kind: technical-plan
version: 1.0.0
status: implementada_y_probada
implementation: only_on_explicit_request
---

# PLAN — Diagnóstico de Salud (E072/E073)

## Estrategia técnica
1. No modificar `FinancialApiService`, DTOs ni repositorio; el producto ya expone `getHealthLive()` y `getHealthReady()`.
2. Agregar fixtures `health_live_503.json` y `health_ready_503.json` para errores sintéticos.
3. `HealthDiagnosticsContractTest` verifica rutas, ausencia de Bearer, parseo y errores retryable.
4. Verificar por código fuente que `financial/ui` no contiene sondas ni tarjetas de salud.
5. Registrar evidencia con comandos reales.

## Contratos y modelos
- Respuestas de error con envelope `{ error: { code, message, details, traceId } }`.
- `HealthDto` conserva `status`; la fixture actual también incluye metadatos sintéticos opcionales.

## Orden de trabajo
| Paso | Acción | Requisito |
| --- | --- | --- |
| **N432-P01** | Fixtures sintéticas de error. | M432-R03 |
| **N432-P02** | Pruebas de repositorio y headers. | M432-R01, M432-R02, M432-R03 |
| **N432-P03** | Verificación de ausencia en UI. | M432-R04 |
| **N432-P04** | Evidencia y cierre. | M432-R01…R04 |

## Estrategia de pruebas
- `FixtureHttpSimulator` con claves `GET /api/v1/health/live` y `GET /api/v1/health/ready`.
- Aserciones sobre `AuthResult.Success/Failure`, `error.retryable`, `statusCode` y `InMemoryTokenStorage.current()`.
- Escaneo de archivos Kotlin en `app/src/main/java/mx/nexum/app/financial/ui`.

## Riesgos
- Ninguno funcional: la unidad no introduce cambios de producción.
