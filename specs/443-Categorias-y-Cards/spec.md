---
project: Nexum-Mobile
unit: 443-Categorias-y-Cards
kind: technical-architecture-spec
version: 1.0.0
status: verificado
implementation: mandato_explicito
verification: ejecutada
deployment: none
---

# SPEC — Categorías legibles y tarjetas sin desbordamiento

## Propósito
Mostrar nombres legibles en español en lugar de identificadores sintéticos en las tarjetas de Analítica e IA Financiera y de Presupuestos y Consumo, y evitar que el nombre de categoría o el porcentaje se partan en varias líneas. Cambio de presentación únicamente, sin modificar datos demo, DTOs ni contratos.

## Lugar en el plan SDD
- Depende de `030-di-navegacion-ui`, `080-pruebas-mvi-compose`, `433-Demo-OptIn-Sandbox`, `438-Redesign-UI-UX-Fase-1`, `439-Refinamiento-UI-UX-Fase-2` y `442-Ui-Voz-y-Historial`.
- Evidencia precedente vigente en `memoria.md` §§37, 41, 69, 70 y 79, y en `specs/README.md`.

## Decisiones humanas vigentes
- Aplicar el mapeo **solo en presentación** mediante un helper compartido `CategoryLabelFormatter`; no alterar `GuestDemoData.kt`, `GuestDemoFinancialRepository.kt` ni DTOs.
- Mapear también `SYNTHETIC_DEMO_CAT_INCOME`/`income` a `Ingresos`, por coherencia con el catálogo demo.
- En Analytics, el bloque porcentaje/monto va en una `Column(horizontalAlignment = Alignment.End)` con `maxLines = 1` y `softWrap = false`; el nombre usa `weight(1f)` + ellipsis y hay un `Spacer(12.dp)` entre ambos.
- Los IDs reales demo son minúsculos (`synthetic_demo_cat_food`); la forma mayúscula se genera al renderizar. El formatter acepta ambos.

## Alcance permitido
- Nuevo `CategoryLabelFormatter.kt` en `financial/ui`.
- Ajustes de los `Row` superiores en `AnalyticsScreen.kt` y `BudgetsScreen.kt`.
- Pruebas unitarias del formatter y contrato estructural de ambas pantallas.
- Tríada `443`, alta en `specs/README.md` y evidencia en `memoria.md`.

## Exclusiones explícitas
- No cambiar valores numéricos, cálculo de porcentajes, periodos ni progreso.
- No modificar `CategoryAnalyticDto`, `BudgetUsageDto`, `GuestDemoData` ni repositorios.
- No introducir dependencias, permisos ni recursos nuevos.
- No ejecutar commit, push, merge, ramas, tags ni despliegue.

## Requisitos y criterios verificables
| ID | Requisito obligatorio | Aceptación mínima |
| --- | --- | --- |
| **M-AR-443-01** | Formateador compartido. | `CategoryLabelFormatter.format` mapea los cinco IDs conocidos en ambos casings y limpia/capitaliza cualquier `SYNTHETIC_DEMO_CAT_*` desconocido. |
| **M-AR-443-02** | Tarjetas de Analytics. | El `Row` superior usa `weight(1f)`, `maxLines = 1`, `TextOverflow.Ellipsis`, `Spacer(width = 12.dp)` y `Column(Alignment.End)` con `softWrap = false` para `28% ($3120.00)`. |
| **M-AR-443-03** | Tarjetas de Budgets. | El nombre usa `weight(1f)`, `maxLines = 1`, `TextOverflow.Ellipsis`; el porcentaje usa `maxLines = 1` y `softWrap = false`. |
| **M-AR-443-04** | Trazabilidad y pruebas. | Pruebas nuevas en verde, regresión de la suite con `testDebugUnitTest`, `lintDebug` ejecutado, evidencia real en `memoria.md` y `task.md`; sin commit/push. |

## Escenarios de prueba y evidencia
- `SYNTHETIC_DEMO_CAT_FOOD`, `synthetic_demo_cat_food` y `food` → `Comida`; igual para housing/transport/services/income.
- `SYNTHETIC_DEMO_CAT_EDUCATION` → `Education`; `SYNTHETIC_DEMO_CAT_HOME_OFFICE` → `Home Office`.
- Contrato de fuente: ambas pantallas llaman al formatter y no usan `.uppercase()` en la etiqueta; Analytics conserva el formato exacto del valor; Budgets conserva `$displayPercent%`.
- `assembleDebug` no requerido: `testDebugUnitTest` compila Compose; `lintDebug` verifica estática; instrumentación y verificación visual quedan `NO EJECUTADO`.

## Riesgos / bloqueos
- IDs planos del backend (`food`, `transport`) también se traducen; decisión aprobada.
- `softWrap = false` puede recortar en pantallas estrechas; el peso y ellipsis del nombre mitigan el desbordamiento.
- Las pruebas de fuente son sensibles a reformateos; se acotan a literales estables.

## Criterio de salida
- Tareas `M-AR-443-T01..T05` verificadas o pendientes explícitas con evidencia en `memoria.md`.
- Sin commit, push, merge, ramas, tags ni despliegue.
