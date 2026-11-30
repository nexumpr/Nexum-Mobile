---
project: Nexum-Mobile
unit: 433-Demo-OptIn-Sandbox
kind: functional-spec
version: 2.0.0
status: implementada_y_probada
implementation: mandato_explicito
verification: complete
deployment: none
---

# SPEC — Demo opt-in: invitado y sandbox completo (E074)

## Propósito
Mantener el arranque normal tras E002 y el sandbox estrictamente opt-in, pero hacer que el modo Demo use el `MainAppShell` completo con datos financieros sintéticos coherentes. La salida del invitado vuelve a Login o Registro sin cerrar sesiones reales ni purgar tokens.

## Relación con unidades previas
- Completa `430-Modo-Sandbox-Demo` sin borrar su contrato HTTP ni su alcance fail-closed.
- La versión `1.0.0` de esta unidad definía un overlay estático; esa decisión queda **superada** por la enmienda `2.0.0`.
- Dependencias: `040-cliente-http-contratos`, `030-di-navegacion-ui`, `080-pruebas-mvi-compose`, `140-Login`, `160-Logout`, `438-Redesign-UI-UX-Fase-1`.

## Enmienda vigente 2.0.0
- El botón **“Ver Demo”** de Login abre una sesión de invitado explícita; no equivale a un login automático.
- El botón **“Demo”** de Ajustes sigue apareciendo solo si E074 informa `enabled=true`.
- Ambas entradas abren el mismo `MainAppShell`; se retira `DemoBootstrapScreen` del flujo.
- E074 solo aporta disponibilidad (`enabled`) y ámbito (`scope`); no activa el gate ni entrega datos financieros.
- Los datos se generan en memoria desde `GuestDemoData`; ningún identificador, correo ni versión sintética simula un secreto o dato real.
- No se crea una nueva unidad SDD para este cambio.

## Decisiones humanas vigentes
- El acceso desde Login es visible, explícito y no solicitante de credenciales ni tokens.
- El acceso desde Ajustes es condicional a `demoBootstrapEnabled`.
- `DemoSessionController` es el único estado compartido de la sesión Demo y enlaza un `DemoModeGate`.
- `GuestDemoFinancialRepository` envuelve a `GatedFinancialRepository`: lecturas sintéticas con gate activo; mutaciones bloqueadas incluso en operaciones no estrictamente financieras.
- El Home muestra el badge `DEMO • SANDBOX` y un banner de datos demostrativos con `Salir de Demo`; para invitado también ofrece `Crear cuenta`.
- Salir de Demo nunca ejecuta `logout()`, `purgeLocalState()` ni limpieza de `tokenStorage`.

## Requisitos y criterios verificables
| ID | Requisito obligatorio | Aceptación mínima |
| --- | --- | --- |
| **M433-R01** | Arranque normal | Tras login, `AuthFlow` entra a `MainAppShell` sin activar gate, aunque E074 esté habilitado. |
| **M433-R02** | Bootstrap en segundo plano | `SettingsViewModel` consulta `getDemoBootstrap()` y expone `demoBootstrapEnabled`/`demoScope`; el fallo no activa ni cierra sesión. |
| **M433-R03** | Entrada opt-in desde Ajustes | El botón “Demo” aparece solo si `enabled=true`; al tocarlo se activa la sesión Demo y se permanece en el shell. |
| **M433-R04** | Acceso invitado desde Login | “Ver Demo” emite `NavigateToGuestDemo` sin `login()`, sin E074 desde Login y sin token; el shell recibe `guestDemo=true`. |
| **M433-R05** | Sandbox completo | El modo Demo usa `MainAppShell` con `GuestDemoFinancialRepository`; no se abre `DemoBootstrapScreen` como overlay. |
| **M433-R06** | Datos sintéticos | Bootstrap, resumen, movimientos, recurrentes, metas, presupuestos, analítica, perfil, FAQ y recordatorios devuelven datos en memoria; mutaciones devuelven error no reintentable. |
| **M433-R07** | Salida limpia | El invitado vuelve a Login o Registro; la demo de Ajustes vuelve a la sesión real; en ningún caso se cierra sesión ni se purgan tokens. |
| **M433-R08** | Gate fail-closed | `DemoModeGate.isBlocked()` es `false` por defecto; `activate()` bloquea mutaciones; `deactivate()` restaura la delegación. |
| **M433-R09** | Aislamiento de capas | Login/AuthFlow no conocen `DemoModeGate` ni `getDemoBootstrap`; el gate se integra en `MainAppShell`. |
| **M433-R10** | Pruebas | Cockpit de gate, repositorio, sesión Demo, Login, shell, Home, logout y singleton; sin credenciales ni datos reales. |

## Exclusiones explícitas
- No modificar el contrato HTTP de E074 ni añadir endpoints.
- No inventar pantallas financieras nuevas; se reutiliza el shell existente.
- No logging de tokens ni de datos de demo.
- No commit, push, merge, ramas, tags ni despliegue.

## Criterio de salida
`assembleDebug`, `testDebugUnitTest` y `git diff --check` ejecutados con éxito; `task.md` y `memoria.md §74` con evidencia real. `lintDebug`, instrumentación y verificación visual quedan `NO EJECUTADO` en esta enmienda.
