---
project: Nexum-Mobile
unit: 430-Modo-Sandbox-Demo
kind: functional-spec
version: 1.0.0
status: implementada_y_probada
implementation: only_on_explicit_request
---

# SPEC — Modo Sandbox/Demo (E074)

## Propósito
Bloquear centralmente las operaciones financieras y de exportación cuando `GET /api/v1/demo/bootstrap` indique modo demo, sin tocar ViewModels ni pantallas.

## Lugar en el plan SDD
- **Constitución:** [`.specify/memory/constitution.md`](../../.specify/memory/constitution.md).
- **Tecnología:** Kotlin coroutines, repositorio MVI existente.
- **Dependencias:** `040-cliente-http-contratos`, `030-di-navegacion-ui`, `080-pruebas-mvi-compose`.

## Alcance permitido
- `DemoModeGate`: consulta `getDemoBootstrap()`, cachea single-flight por token y falla cerrado ante error o token vacío.
- `GatedFinancialRepository`: decorador que bloquea operaciones financieras, `deleteAccount` y exportación.
- Invalidación automática cuando cambia el token; el logout deja token vacío y bloquea.
- Tiempo de espera, error HTTP y respuesta malformada se tratan como demo activa.

## Exclusiones explícitas
- No gatear perfil, privacidad, consentimientos, preferencias, FAQ/tips, notificaciones, recordatorios, push tokens ni health E072/E073.
- No modificar ViewModels, screens ni flujos de navegación.
- No agregar endpoints, pantallas ni credenciales.

## Requisitos y criterios verificables
| ID | Requisito obligatorio | Aceptación mínima |
| --- | --- | --- |
| **M430-R01** | Bootstrap central con single-flight | Múltiples llamadas concurrentes producen una sola consulta de bootstrap para el mismo token. |
| **M430-R02** | Fail-closed | Error,timeout, cuerpo inválido o token vacío bloquean todas las operaciones cubiertas. |
| **M430-R03** | Alcance financiero + export | Movimientos, recurrente, metas, presupuestos, análisis, exportación y `deleteAccount` devuelven Failure de demo; perfil, FAQ, health y notificaciones delegan sin bloqueo. |
| **M430-R04** | Invalidación | Cambiar el token provoca una nueva consulta de bootstrap; logout con token vacío bloquea. |
| **M430-R05** | Sin cambios UI/VM | Ningún ViewModel ni pantalla se modifica para E074. |

## Escenarios de prueba
- `enabled=true` → bloqueo de movimientos y exportación.
- `enabled=false` → delegación normal.
- Bootstrap `Failure` → bloqueo; una sola consulta bajo concurrencia.
- Token rotado → nueva consulta; token vacío → bloqueo sin consulta.

## Criterio de salida
Código, pruebas, `task.md` y evidencia en `memoria.md`; sin commit ni despliegue.
