---
project: Nexum-Mobile
unit: 443-Categorias-y-Cards
kind: technical-architecture-plan
version: 1.0.0
status: verificado
implementation: mandato_explicito
verification: ejecutada
deployment: none
---

# PLAN — Categorías legibles y tarjetas sin desbordamiento

## Estrategia técnica
1. Crear tríada y confirmar dependencias/decisiones.
2. Implementar `CategoryLabelFormatter` como `object` puro con mapa normalizado y fallback.
3. Sustituir `.uppercase()` por el formatter en Analytics y reestructurar su `Row` superior.
4. Sustituir `.uppercase()` por el formatter en Budgets y asegurar el porcentaje de una sola línea.
5. Añadir `CategoryLabelFormatterTest.kt` y `U443CategoryCardsContractTest.kt`.
6. Ejecutar `.\gradlew.bat testDebugUnitTest` y `.\gradlew.bat lintDebug`, registrar evidencia y cerrar sin push.

## Cambios por archivo
| Archivo | Cambio previsto | Requisito |
| --- | --- | --- |
| `spec.md`, `plan.md`, `task.md` | Tríada de la unidad. | M-AR-443-04 |
| `CategoryLabelFormatter.kt` | Mapa de cinco categorías y fallback. | M-AR-443-01 |
| `AnalyticsScreen.kt` | Formatter + `weight`/ellipsis/`Spacer(12.dp)`/`Column(End)`/`softWrap=false`. | M-AR-443-01/02 |
| `BudgetsScreen.kt` | Formatter + `weight`/ellipsis/`softWrap=false`. | M-AR-443-01/03 |
| `CategoryLabelFormatterTest.kt`, `U443CategoryCardsContractTest.kt` | Pruebas unitarias y contrato. | M-AR-443-04 |
| `specs/README.md`, `memoria.md` | Alta y evidencia. | M-AR-443-04 |

## Orden de implementación
| Paso | Acción | Requisito |
| --- | --- | --- |
| M-AR-443-P01 | Tríada y README. | M-AR-443-04 |
| M-AR-443-P02 | Formatter. | M-AR-443-01 |
| M-AR-443-P03 | Analytics. | M-AR-443-02 |
| M-AR-443-P04 | Budgets. | M-AR-443-03 |
| M-AR-443-P05 | Pruebas y validación. | M-AR-443-04 |

## Estrategia de pruebas
- JUnit directo sobre `format` con los diez literales conocidos, prefijo desconocido, prefijo con dos palabras y texto sin prefijo.
- Contrato de fuente sobre las dos pantallas: llamadas al formatter, ausencia de `.uppercase()` en esas etiquetas y presencia de los modificadores de layout aprobados.
- Regresión completa con `testDebugUnitTest`; calidad estática con `lintDebug`.
- Compose instrumentado y verificación visual: **NO EJECUTADO** sin dispositivo.

## Trade-offs
- Formatter en UI en vez de datos demo: evita tocar contratos y beneficia também a respuestas reales con IDs planos.
- `Column(Alignment.End)` en Analytics agrupa porcentaje y monto sin depender de `SpaceBetween`.
- El fallback capitaliza en inglés para IDs desconocidos porque no hay catálogo español para ellos.

## Riesgos
- Cambios de fuente pueden invalidar contratos estructurales; se ejecuta la suite completa.
- `softWrap=false` recorta antes que partir; se acepta por priorizar dígitos legibles.

## Operación y reversibilidad
- Cambios por diff inverso; sin dependencias nuevas, credenciales, firma, publicación, commit ni push.
