# Task Tracker — Habilitación Incondicional de Confirmación al Seleccionar Presupuestos

- [x] **Fase 1: Corrección de `MovementInputValidator.validateCategory` en `RegisterMovementViewModel.kt`**
  - [x] Permitir que cualquier presupuesto seleccionado por el usuario (ej. `📌 PC de Miku`, `📌 Comida`) sea reconocido como válido para mantener el botón de confirmación (`canConfirmMovement`) **100% habilitado y activo**
- [x] **Fase 2: Verificación y Compilación**
  - [x] Ejecutar `./gradlew assembleDebug testDebugUnitTest` → **532 tests pasados en verde (BUILD SUCCESSFUL)**
