---
project: Nexum-Mobile
unit: 430-Modo-Sandbox-Demo
kind: technical-plan
version: 1.0.0
status: implementada_y_probada
implementation: only_on_explicit_request
---

# PLAN — Modo Sandbox/Demo (E074)

## Estrategia técnica
1. `DemoModeGate` usa `Mutex`, token observado en cada llamada y caché por token.
2. `GatedFinancialRepository` delega por defecto y sobrescribe únicamente operaciones financieras, exportación y `deleteAccount`.
3. El bloqueo devuelve `AuthResult.Failure` con `AuthErrorKind.UNKNOWN`, `retryable=false` y mensaje de demo, sin borrar sesión.
4. `MainAppShell` crea el gate con `SharedTokenStorage.instance` y envuelve el repositorio real.
5. Pruebas unitarias con repositorio simulado y contador de bootstrap.

## Contratos y modelos
- Sin cambios en DTOs ni endpoints.
- Se usa `DemoBootstrapResponse.enabled`; `scope` no habilita excepciones.

## Orden de trabajo
| Paso | Acción | Requisito |
| --- | --- | --- |
| **N430-P01** | Implementar `DemoModeGate`. | M430-R01, M430-R02, M430-R04 |
| **N430-P02** | Implementar `GatedFinancialRepository`. | M430-R03 |
| **N430-P03** | Integrar en `MainAppShell` sin tocar ViewModels. | M430-R05 |
| **N430-P04** | Pruebas y evidencia. | M430-R01…R05 |

## Estrategia de pruebas
- `DemoModeGateContractTest`: single-flight, fail-closed, rotación y logout.
- `GatedFinancialRepositoryContractTest`: operaciones bloqueadas vs delegadas.
- Verificación por código fuente de que no hay cambios en ViewModels/screens.

## Riesgos
- La comparación de token depende de `TokenStorage.current()`; se implementa dentro del gate para no depender de Compose.
- La caché es en memoria y se rehidrata al reiniciar el proceso.
