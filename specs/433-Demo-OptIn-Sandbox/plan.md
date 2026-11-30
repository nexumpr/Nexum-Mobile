---
project: Nexum-Mobile
unit: 433-Demo-OptIn-Sandbox
kind: technical-plan
version: 2.0.0
status: implementada_y_probada
implementation: mandato_explicito
verification: complete
deployment: none
---

# PLAN — Demo opt-in: invitado y sandbox completo (E074)

## Estrategia
1. `DemoModeGate` permanece como interruptor explícito; `GatedFinancialRepository` conserva `guarded()` y el mensaje fail-closed.
2. `DemoSessionController` mantiene `active`, `guest` y `scope`, enlaza el gate y decide el destino de salida.
3. `DefaultAppContainer` expone un único `demoSession` compartido por composables; la interfaz `AppContainer` no se amplía para no romper fakes.
4. `GuestDemoData` centraliza el dataset sintético; `GuestDemoFinancialRepository` sirve lecturas con gate activo y bloquea escrituras.
5. `LoginScreen`/`LoginViewModel`/`AuthFlow` añaden el intento `StartGuestDemo` y el efecto `NavigateToGuestDemo` sin tocar E002, E074 ni tokens.
6. `MainAppShell` sustituye el overlay por el shell completo, envía `demoSession`/`guestDemo`/`onExitDemo` al Home y conserva la creación del gate dentro de shell.
7. `FinancialSummaryScreen` añade el banner de datos demostrativos con `Salir de Demo` y `Crear cuenta` solo para invitado.

## Cambios por archivo
- `financial/session/DemoSessionController.kt`: nuevo estado compartido, `DemoExitTarget` y `rememberDemoSession`.
- `core/di/AppContainer.kt`: `demoSession` lazy singleton solo en `DefaultAppContainer`.
- `financial/data/GuestDemoData.kt`: dataset sintético en memoria, sin secretos ni dominios personales.
- `financial/data/GuestDemoFinancialRepository.kt`: decorador de lecturas sintéticas y escrituras bloqueadas.
- `auth/ui/AuthIntent.kt`, `LoginViewModel.kt`, `LoginScreen.kt`, `AuthFlow.kt`: acceso invitado y salida.
- `financial/ui/MainAppShell.kt`: repositorio compuesto, sincronización de sesión, effects de Ajustes y salida.
- `financial/ui/FinancialSummaryScreen.kt`: banner Demo y acciones de salida/registro.
- Pruebas nuevas/ajustadas: `LoginDemoAccessContractTest`, `DemoSessionControllerTest`, `GuestDemoFinancialRepositoryContractTest`, `LoginViewModelTest`, `DemoBootstrapUiContractTest`, `GatedFinancialRepositoryContractTest`, `U438UiRedesignContractTest`, `AppContainerTest`, `V605LogoutLifecycleTest`.

## Orden de implementación
| Paso | Acción | Requisito |
| --- | --- | --- |
| N433-P01 | Gate, repositorio compuesto y dataset sintético. | M433-R06, M433-R08 |
| N433-P02 | Sesión compartida y singleton. | M433-R03, M433-R07 |
| N433-P03 | Acceso invitado desde Login y AuthFlow. | M433-R04, M433-R09 |
| N433-P04 | Shell completo y banner del Home. | M433-R01, M433-R03, M433-R05, M433-R06 |
| N433-P05 | Salida a Login/Registro sin purga. | M433-R07 |
| N433-P06 | Pruebas y validación real. | M433-R10 |

## Estrategia de pruebas
- Contratos fuente: Login expone “Ver Demo”; AuthFlow no conoce gate ni bootstrap; shell sí crea `DemoModeGate(`/`GatedFinancialRepository(`.
- Pruebas de repositorio: lecturas demo sin red, bootstrap siempre habilitado, mutaciones bloqueadas y delegación con gate inactivo.
- Pruebas de sesión: invitado vs Ajustes, gate enlazado y destino de salida.
- Regresión: E074 HTTP intacto, logout intacto, UI redesign intacta y utils de privacidad sin versiones hardcodeadas.

## Riesgos
- Process death vuelve al modo normal: el estado del gate y de la sesión Demo está en memoria.
- E074 no entrega identidad ni datos financieros: el nombre de invitado se deriva de la decisión de UI, no del backend.
- `DemoBootstrapScreen.kt` permanece en el árbol como archivo muerto; no se invoca desde el flujo.
- No se ejecutó lint ni Compose instrumentado en esta enmienda; la validación es JVM/build/diff.
