---
project: Nexum-Mobile
unit: 442-Ui-Voz-y-Historial
kind: technical-architecture-spec
version: 1.0.0
status: implementada_y_probada
implementation: mandato_explicito
verification: complete
deployment: none
---

# SPEC — Ajustes UI/UX de Voz e Historial

## Propósito
Ajustar dos superficies ya existentes del cliente: simplificar la revisión editable del Asistente de Voz y diferenciar visualmente los movimientos `SAVING` en el Historial, reutilizando el token de color aprobado para `AHORROS` en Home. Sin tocar backend, DTOs de red, contratos E001–E075 ni lógica financiera.

## Lugar en el plan SDD
- Depende de `030-di-navegacion-ui`, `080-pruebas-mvi-compose`, `390-Listar-Movimientos`, `400-Registrar-Movimiento`, `438-Redesign-UI-UX-Fase-1`, `439-Refinamiento-UI-UX-Fase-2` y `441-Puerquito-Racha-Diaria`.
- Evidencia precedente vigente en `memoria.md` §§37, 41, 65, 69, 70 y 78, y en `specs/README.md`.
- El mandato humano aprueba esta unidad concreta con el detalle adicional del selector de categorías.

## Decisiones humanas vigentes
- Eliminar **solo** la fila de tres botones (`Gasto`, `Ingreso`, `Ahorro`) de "Revisión editable"; no sustituirla por otro control dentro del diálogo.
- El `DropdownMenu` de categorías debe disparar `RegisterMovementIntent.TypeChanged` además de `CategoryChanged`: `Ingreso`/`Ahorro` → `income`/`saving`; el resto → `expense`. Así el tipo no queda fijo en `expense` al retirar los botones.
- El token de color para `SAVING` es `MaterialTheme.colorScheme.secondary`, el mismo que usa la tarjeta `AHORROS` de Home; en tema claro resuelve a púrpura por el tema vigente, decisión aceptada.
- El monto `SAVING` se muestra sin signo (`$10.00`), igual que el resumen `AHORROS`; `INCOME` mantiene `+`, `EXPENSE` mantiene `-`.

## Alcance permitido
- `VoiceAssistantDialog.kt`: suprimir el `Row` de `OutlinedButton` de tipos y derivar el tipo desde la categoría seleccionada.
- `MovementsScreen.kt`: evaluar los tres tipos en `MovementItemCard` para acento y formato de monto.
- Prueba contrato `U442VoiceMovementUiContractTest.kt` y ejecución de `testDebugUnitTest`.
- Tríada `442`, alta en `specs/README.md` y evidencia en `memoria.md`.

## Exclusiones explícitas
- No modificar `RegisterMovementViewModel`, DTOs, repositorios, API ni contratos de red.
- No introducir dependencias, permisos ni pantallas nuevas.
- No cambiar el botón `Confirmar y guardar`, su condición `canConfirmMovement` ni el flujo de moderación de voz.
- No ejecutar commit, push, merge, ramas, tags, firma ni despliegue.

## Requisitos y criterios verificables
| ID | Requisito obligatorio | Aceptación mínima |
| --- | --- | --- |
| **M-AR-442-01** | Diálogo de voz sin fila de tipos. | No existe `listOf("expense", "income", "saving")` ni el `Row` de tres `OutlinedButton` en `VoiceAssistantDialog.kt`; "Confirmar y guardar" sigue enviando `Save` con `enabled = state.canConfirmMovement`. |
| **M-AR-442-02** | Tipo derivado de la categoría. | Al pulsar una categoría se envían `CategoryChanged` y `TypeChanged`; `Ingreso`/`Ingresos` → `income`, `Ahorro`/`Ahorros` → `saving`, resto → `expense`, respetando `category.type` cuando ya es válido. |
| **M-AR-442-03** | Historial con tres estilos. | `INCOME` usa `tertiary` y `+`, `EXPENSE` usa `error` y `-`, `SAVING` usa `secondary` y `$${amount}` sin signo; acento de borde y monto coinciden. |
| **M-AR-442-04** | Trazabilidad y pruebas. | Contrato `U442`, tests existentes en verde con `.\gradlew.bat testDebugUnitTest`, evidencia real en `memoria.md` y `task.md`; sin commit/push. |

## Escenarios de prueba y evidencia
- Función pura `movementTypeForCategory`: categoría `Ingresos` con `type = "income"` → `income`; `Ahorro` con `type = null` → `saving`; `Comida`/`Vivienda` → `expense`.
- Contrato de fuente: diálogo sin los tres botones; `DropdownMenuItem` contiene ambas intenciones; Historial contiene los tres casos y `secondary` solo para `saving`.
- Regresión: `V607VoiceMovementFlowTest`, `U438UiRedesignContractTest`, `U439UiRefinementContractTest`, `U441PiggyStreakContractTest`.
- `testDebugUnitTest` ejecutado; Compose instrumentado y verificación visual quedan `NO EJECUTADO` sin dispositivo.

## Riesgos / bloqueos
- Al eliminar los botones, el único cambio de tipo en el diálogo ocurre al elegir categoría; si el usuario no cambia la categoría, el borrador de voz conserva `expense` (`RegisterMovementViewModel.kt:241`).
- `updateDraft` ya limpia `voiceNotice`/`requiresManualCorrection` en cualquier cambio de campo; se mantiene el comportamiento vigente.
- En tema claro `secondary` no es ámbar; decisión aceptada por consistencia con Home.
- Las pruebas de fuente son sensibles a reformateos; se acotan a literales estables.

## Criterio de salida
- Tareas `M-AR-442-T01..T05` verificadas o explícitamente pendientes con evidencia en `memoria.md`.
- Sin commit, push, merge, ramas, tags ni despliegue.
