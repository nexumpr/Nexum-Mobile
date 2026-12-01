---
project: Nexum-Mobile
unit: 443-Categorias-y-Cards
kind: implementation-tasks
version: 1.0.0
status: verificado
implementation: mandato_explicito
verification: ejecutada
deployment: none
---

# TASK — Categorías legibles y tarjetas sin desbordamiento

**Estado:** verificado el 2026-12-01; todas las tareas ejecutadas y comprobadas.
**Dependencias:** 030, 080, 433, 438, 439 y 442; evidencia previa en `memoria.md` §§37, 41, 69, 70 y 79.
**Decisión adicional del mandato:** mapper solo en presentación, con `income` → `Ingresos` y `Column` derecha en Analytics.

## Actividades verificables
- [x] **M-AR-443-T01 — Tríada y alta.**
  - **Requisito:** M-AR-443-04 · **Plan:** M-AR-443-P01.
  - **Archivos:** `specs/443-Categorias-y-Cards/{spec.md,plan.md,task.md}`, `specs/README.md`.
  - **Evidencia:** unidad listada en el mapa y en el resumen de progreso.
- [x] **M-AR-443-T02 — Formatter.**
  - **Requisito:** M-AR-443-01 · **Plan:** M-AR-443-P02.
  - **Archivos:** `CategoryLabelFormatter.kt`.
  - **Criterio:** cinco IDs en ambos casings y fallback de prefijo desconocido capitalizado; verificado por `CategoryLabelFormatterTest` 3/3.
- [x] **M-AR-443-T03 — Analytics.**
  - **Requisito:** M-AR-443-02 · **Plan:** M-AR-443-P03.
  - **Archivos:** `AnalyticsScreen.kt`.
  - **Criterio:** `weight(1f)`/ellipsis/`Spacer(12.dp)`/`Column(End)`/`softWrap=false` y sin `.uppercase()` en la etiqueta; verificado por `U443CategoryCardsContractTest`.
- [x] **M-AR-443-T04 — Budgets.**
  - **Requisito:** M-AR-443-03 · **Plan:** M-AR-443-P04.
  - **Archivos:** `BudgetsScreen.kt`.
  - **Criterio:** `weight(1f)`/ellipsis en nombre y porcentaje con `maxLines=1`/`softWrap=false`; verificado por `U443CategoryCardsContractTest`.
- [x] **M-AR-443-T05 — Validación y evidencia.**
  - **Requisito:** M-AR-443-04 · **Plan:** M-AR-443-P05.
  - **Comandos:** `.\gradlew.bat testDebugUnitTest --console=plain` (BUILD SUCCESSFUL in 2m 44s; 75 suites, 532 tests, 0/0/0), `.\gradlew.bat lintDebug --console=plain` (BUILD SUCCESSFUL in 6m 32s; 49 resultados informativos, 0 errores y 0 warnings), `git diff --check` (exit=0).
  - **Evidencia:** registrada en `memoria.md` §80.

## Entorno y comandos
- Windows 11 · PowerShell 5.1 · Gradle wrapper 9.5.0 · Kotlin 2.2.10 · Compose Material 3 · JUnit 4 · datos sintéticos.

## Cierre real
- Verificado sin commit, push, merge, ramas, tags, firma ni despliegue. Compose instrumentado y verificación visual: **NO EJECUTADO** sin dispositivo autorizado.
