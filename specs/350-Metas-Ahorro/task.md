---
project: Nexum-Mobile
unit: 350-Metas-Ahorro
kind: implementation-tasks
version: 1.0.0
status: ready
implementation: only_on_explicit_request
---

# TASK — Gestión de Metas de Ahorro (Savings Goals CRUD & Details)

**Estado:** Lote 6 ejecutado y verificado el 2026-11-28. No se avanzó al Lote 7 ni se hicieron commit/push.

- [ ] **N350-T01 — Definir DTOs y métodos en `GoalsApi`.**
- [ ] **N350-T02 — Implementar `GoalsRepository` con soporte para listado, creación y detalle.**
- [ ] **N350-T03 — Implementar simulación en `MockGoalsApi`.**
- [ ] **N350-T04 — Construir ViewModel MVI para gestión de metas y cálculo de progreso.**
- [ ] **N350-T05 — Integrar tarjetas de metas y formulario de creación en Compose.**
- [ ] **N350-T06 — Añadir pruebas unitarias con `kotlinx-coroutines-test`.**

## Aportaciones E043→E044 V6.0.2 — Lote 6 (2026-11-28)
- [x] **N350-T07 — Validar la intención de aporte antes de E043.**
  - **Requisito:** `M350-R04`, `M350-R05` · **Plan:** `specs/350-Metas-Ahorro/plan.md` §2 (Estados MVI y UI).
  - **Aceptación:** `GoalContributionValidator` exige `amount` decimal exacto de dos cifras, `currency = "MXN"`, entre 1 y 12 `goalId` únicos, importes positivos y suma exacta en centavos mediante `BigDecimal.longValueExact()`. La UI muestra error de validación y mantiene deshabilitada la confirmación.
  - **Pruebas:** `V606GoalContributionFlowTest.validacionDecimalExactaYAsignaciones` y `previewFallidaConCanCommitFalseMantieneConfirmacionDeshabilitada`.
  - **Evidencia:** `.\gradlew.bat testDebugUnitTest` → BUILD SUCCESSFUL; 377 tests, 0 fallos, 0 errores.
- [x] **N350-T08 — Previsualizar E043 y condicionar E044 a confirmación humana.**
  - **Requisito:** `M350-R04`, `M350-R05` · **Plan:** `specs/350-Metas-Ahorro/plan.md` §2 (Estados MVI y UI).
  - **Aceptación:** `PreviewContribution` invoca `FinancialRepository.previewGoalContribution` y expone `allocations`, `remaining` y `canCommit`; `GoalsScreen.kt` habilita `ConfirmContribution` únicamente cuando `state.canConfirmContribution` es verdadero. `ConfirmContribution` envía `occurredAt` RFC3339 UTC y solo se ejecuta tras intención explícita.
  - **Pruebas:** `V606GoalContributionFlowTest.confirmacionRequierePreviewCanCommitTrue`, `previewHabilitaConfirmacionYExitoRefrescaMetasDetalleYResumen` y `fuentesDelFlujoRespetanContratosE043YE044`.
  - **Evidencia:** `.\gradlew.bat assembleDebug` → BUILD SUCCESSFUL en 1m 2s; APK debug generado.
- [x] **N350-T09 — Reutilizar una sola Idempotency-Key por intención incierta.**
  - **Requisito:** `M350-R04`, `M350-R05` · **Plan:** `specs/350-Metas-Ahorro/plan.md` §2 (Estados MVI y UI).
  - **Aceptación:** la clave UUID se genera en la primera previsualización, se reutiliza ante reintento de previsualización o fallo de red/timeout de E044, se descarta tras éxito y se renueva al modificar montos, abrir nueva intención o cancelar. No se expone en estado ni en logs.
  - **Pruebas:** `V606GoalContributionFlowTest.idempotencyKeySeReutilizaAnteFalloYSeRenuevaAlModificarMontos`.
  - **Evidencia:** UUID validado con `UUID.fromString`; clave distinta tras modificar montos.
- [x] **N350-T10 — Refrescar metas, detalle y resumen tras HTTP 201 y registrar evidencia.**
  - **Requisito:** `M350-R04`, `M350-R05` · **Plan:** `specs/350-Metas-Ahorro/plan.md` §3 (Simulación en Mock).
  - **Aceptación:** tras `AuthResult.Success` de E044 se limpia previsualización/estado de confirmación, se consume la clave, se recarga `getGoalsOleada2()`, se consulta `getGoalDetail()` por cada meta única y se invoca `getFinancialSummary()`. Evidencia registrada en `task.md` y `memoria.md` §61.
  - **Pruebas:** `V606GoalContributionFlowTest.previewHabilitaConfirmacionYExitoRefrescaMetasDetalleYResumen`.
  - **Evidencia:** `.\gradlew.bat lintDebug` → BUILD SUCCESSFUL en 3m 13s; SARIF sin `"level": "error"`.
- **Cierre del Lote 6:** comandos ejecutados `.\gradlew.bat testDebugUnitTest`, `.\gradlew.bat assembleDebug`, `.\gradlew.bat lintDebug` y `git diff --check`; 377 tests, 0 fallos, 0 errores; `git diff --check` sin errores de whitespace, solo avisos CRLF. No se probó backend real, Compose instrumentado ni HTTP 201 caja negra; el repositorio existente interpreta la respuesta `201` como `AuthResult.Success`. No se avanzó al Lote 7 (`specs/400-Registrar-Movimiento`); no se realizó commit, push, merge ni despliegue.
