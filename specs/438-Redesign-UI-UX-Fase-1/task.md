---
project: Nexum-Mobile
unit: 438-Redesign-UI-UX-Fase-1
kind: implementation-tasks
version: 1.0.0
status: implementada_y_probada
implementation: mandato_explicito
verification: complete
deployment: none
---

# TASK — Rediseño UI/UX Fase 1

**Estado:** implementada y probada el 2026-11-29 (evidencia en `memoria.md` §69).  
**Dependencias:** 030, 070, 080, 240, 250, 330, 350, 435, 436 y 437.  
**Resultados:** `assembleDebug` BUILD SUCCESSFUL; `testDebugUnitTest` 62 suites / 453 tests / 0 fallos; `lintDebug` BUILD SUCCESSFUL; `git diff --check` sin errores de whitespace.

## Actividades verificables
- [x] **N438-T01 — Tríada y dependencias.**
  - **Requisito:** N438-R01..R08 · **Plan:** N438-P01.
  - **Evidencia esperada:** `spec.md`, `plan.md`, `task.md`; dependencias con evidencia en `memoria.md` §§37, 40, 41, 64–68 y `specs/README.md`.
- [x] **N438-T02 — Shell y navegación.**
  - **Requisito:** N438-R01/R02/R03/R05 · **Plan:** N438-P02.
  - **Archivos:** `MainAppShell.kt`.
  - **Evidencia esperada:** Settings fuera de `tabs`, icono en Home abre `MainTab.Settings`, FABs sin cambios, callbacks de voz/movimiento manual, effect de metas recolectado.
- [x] **N438-T03 — Home y acceso manual.**
  - **Requisito:** N438-R02 · **Plan:** N438-P03.
  - **Archivos:** `FinancialSummaryScreen.kt`, `MovementsScreen.kt`.
  - **Evidencia esperada:** cabecera nueva, badge `V6`, estado, racha, dos tarjetas funcionales, scroll y sin viewfinder.
- [x] **N438-T04 — Analytics.**
  - **Requisito:** N438-R03 · **Plan:** N438-P04.
  - **Archivo:** `AnalyticsScreen.kt`.
  - **Evidencia esperada:** racha ausente, selector conectado a `PeriodChanged`, E053/E055 intactos.
- [x] **N438-T05 — Pagos recurrentes.**
  - **Requisito:** N438-R04 · **Plan:** N438-P05.
  - **Archivo:** `RecurringPaymentsScreen.kt`.
  - **Evidencia esperada:** título separado del rail de FABs; pesos estables en nombre, tipo/frecuencia, importe y acciones.
- [x] **N438-T06 — Metas y puerquito.**
  - **Requisito:** N438-R05 · **Plan:** N438-P06.
  - **Archivos:** `GoalsScreen.kt`, `PiggyBankCelebration.kt`.
  - **Evidencia esperada:** animación local tras `ContributionCommitted`; sin cambios en `GoalsUiState`.
- [x] **N438-T07 — Perfil, Ajustes y tema.**
  - **Requisito:** N438-R06/R07 · **Plan:** N438-P07.
  - **Archivos:** `ProfileScreen.kt`, `SettingsScreen.kt`, `BudgetsScreen.kt`, `SkeuomorphicCard.kt`, `Theme.kt`, `Color.kt`.
  - **Evidencia esperada:** UUID oculto, acordeón colapsado, E020 al final, colores del tema en claro/oscuro.
- [x] **N438-T08 — Verificaciones.**
  - **Requisito:** N438-R08 · **Plan:** N438-P08.
  - **Evidencia esperada:** `assembleDebug`, `testDebugUnitTest`, `lintDebug` y `git diff --check` con resultados reales.
- [x] **N438-T09 — Trazabilidad final.**
  - **Requisito:** N438-R08 · **Plan:** N438-P08.
  - **Evidencia esperada:** `specs/README.md` y `memoria.md` §69 actualizados; tríada en `implementada_y_probada` con `verification: complete`.

## Entorno y comandos previstos
- `.\gradlew.bat assembleDebug`
- `.\gradlew.bat testDebugUnitTest`
- `.\gradlew.bat lintDebug`
- `git diff --check`
- Compose instrumentado: **NO EJECUTADO** si no hay dispositivo/emulador autorizado.

## Cierre previsto
- Sin commit, push, merge ni despliegue.
