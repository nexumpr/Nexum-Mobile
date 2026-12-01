---
project: Nexum-Mobile
unit: 442-Ui-Voz-y-Historial
kind: technical-architecture-plan
version: 1.0.0
status: implementada_y_probada
implementation: mandato_explicito
verification: complete
deployment: none
---

# PLAN — Ajustes UI/UX de Voz e Historial

## Estrategia técnica
1. Crear la tríada `442` y registrar dependencias/decisiones.
2. En `VoiceAssistantDialog.kt`, eliminar el `Row` de tipos y añadir una función pura que derive el tipo desde `CategoryDto`.
3. En el `DropdownMenuItem`, enviar `CategoryChanged` y `TypeChanged(derivedType)` en el mismo `onClick`.
4. En `MovementsScreen.kt`, extraer un estilo por tipo (`accent`, `prefix`) y aplicarlo a `SkeuomorphicCard` y al texto del monto.
5. Añadir `U442VoiceMovementUiContractTest.kt` y ejecutar `.\gradlew.bat testDebugUnitTest`.
6. Registrar evidencia real y cerrar la tríada sin push ni despliegue.

## Cambios por archivo
| Archivo | Cambio previsto | Requisito |
| --- | --- | --- |
| `spec.md`, `plan.md`, `task.md` | Tríada de la unidad. | M-AR-442-04 |
| `VoiceAssistantDialog.kt` | Quitar fila de tres botones; importar `CategoryDto`; helper `movementTypeForCategory`; despachar `TypeChanged` desde el menú. | M-AR-442-01/02 |
| `MovementsScreen.kt` | `when` exhaustivo para acento y prefijo de monto; `saving` → `secondary` y sin `-`. | M-AR-442-03 |
| `U442VoiceMovementUiContractTest.kt` | Contrato de fuente y pruebas del helper de categoría. | M-AR-442-04 |
| `specs/README.md`, `memoria.md` | Alta de unidad y evidencia. | M-AR-442-04 |

## Orden de implementación
| Paso | Acción | Requisito |
| --- | --- | --- |
| M-AR-442-P01 | Tríada y alta en README. | M-AR-442-04 |
| M-AR-442-P02 | Diálogo de voz. | M-AR-442-01/02 |
| M-AR-442-P03 | Tarjeta de Historial. | M-AR-442-03 |
| M-AR-442-P04 | Prueba contrato. | M-AR-442-04 |
| M-AR-442-P05 | `testDebugUnitTest` y evidencia. | M-AR-442-04 |

## Estrategia de pruebas
- JUnit: `movementTypeForCategory` con categorías `income`, `saving`, `expense`, nombres en español y `type = null`.
- Contrato de fuente: ausencia de la fila eliminada; presencia de `TypeChanged` en el `DropdownMenuItem`; tres ramas de estilo en `MovementItemCard`.
- Regresión de `V607`, `U438`, `U439` y `U441` con el comando exigido.
- Instrumentación y verificación visual: **NO EJECUTADO** sin dispositivo.

## Trade-offs
- No se crea un botón ciclista nuevo: el usuario eligió eliminar solo la fila; el cambio de tipo queda acoplado a la categoría.
- Se usa `secondary` en lugar de un color fijo para permanecer idéntico a Home, aunque el tema claro no sea ámbar.
- El helper admite `category.type` y nombres en español para cubrir catálogos con y sin campo `type`.

## Riesgos
- Si el catálogo no incluye categorías `Ingreso`/`Ahorro`, el tipo permanece `expense`.
- Cambiar de categoría limpia avisos de corrección de voz, comportamiento ya vigente en `updateDraft`.
- Contratos de fuente pueden requerir ajuste ante reformateos futuros.

## Operación y reversibilidad
- Cambios por diff inverso; sin dependencias nuevas, credenciales, firma, publicación, commit ni push.
