---
project: Nexum-Mobile
unit: 432-Diagnostico-Salud
kind: functional-spec
version: 1.0.0
status: implementada_y_probada
implementation: only_on_explicit_request
---

# SPEC — Diagnóstico de Salud (E072/E073)

## Propósito
Cubrir únicamente por pruebas los endpoints de diagnóstico `GET /api/v1/health/live` (E072) y `GET /api/v1/health/ready` (E073), comprobando que son públicos, no cierran sesión y no aparecen en flujos normales de UI.

## Lugar en el plan SDD
- **Constitución:** [`.specify/memory/constitution.md`](../../.specify/memory/constitution.md).
- **Tecnología:** Kotlin, Retrofit, `FixtureHttpSimulator`, JUnit.
- **Dependencias:** `040-cliente-http-contratos`, `080-pruebas-mvi-compose`.

## Alcance permitido
- Pruebas de repositorio para live/ready con respuestas sintéticas.
- Verificación de que `503/500` produce `AuthResult.Failure` retryable sin `tokenStorage.clear()`.
- Verificación por código fuente de ausencia de sondas en `financial/ui`.

## Exclusiones explícitas
- No agregar pantallas, tarjetas, botones ni sondeo automático.
- No cambiar DTOs, endpoints ni manejo de errores global.
- No eliminar token ni emitir logout ante fallos de health.

## Requisitos y criterios verificables
| ID | Requisito obligatorio | Aceptación mínima |
| --- | --- | --- |
| **M432-R01** | Live y ready son públicos | Las peticiones no envían `Authorization`. |
| **M432-R02** | Respuesta sintética válida | `status` se deserializa desde fixture sin datos reales. |
| **M432-R03** | Fallo no destructivo | `503` produce Failure retryable, `statusCode=503` y el token permanece guardado. |
| **M432-R04** | Sin UI de diagnóstico | Ningún archivo bajo `financial/ui` invoca `getHealthLive` ni `getHealthReady`. |

## Escenarios de prueba
- `200` en live y ready → Success con DTO sintético.
- `503` en live y ready → Failure retryable, sesión intacta.
- Código fuente de UI sin llamadas health.

## Criterio de salida
Código de prueba, fixtures, `task.md` y evidencia en `memoria.md`; sin commit ni despliegue.
