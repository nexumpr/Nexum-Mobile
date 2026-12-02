# Plan de Implementación — Restauración Definitiva de Todas las Funcionalidades de Hoy

Este plan detalla la reincorporación exacta de los 8 bloques de características solicitados por el usuario, sin experimentos de diseño adicionales:

1. **Sincronización en Tiempo Real y Saldo Líquido Histórico (`MainAppShell.kt`, `FinancialRepository.kt`, `FinancialSummaryViewModel.kt`):**
   - Refresco automático al cambiar a Resumen, escucha de eventos de movimientos/metas para actualizar Presupuestos en tiempo real, y cálculo de Saldo Líquido acumulando el 100% de movimientos desde la creación de la cuenta (con fallback a `GET /income`).
2. **Últimos Movimientos en el Panel Principal (`FinancialSummaryScreen.kt`, `FinancialSummaryViewModel.kt`):**
   - Carga y renderizado de transacciones recientes en la pantalla de inicio.
3. **Gestión Integral de Presupuestos con Nombres Libres, `+ Gasto`, `✎` y `×` (`BudgetsScreen.kt`, `BudgetsViewModel.kt`):**
   - Soporte para nombres personalizados (ej. `"PC de Miku"`), botón directo `+ Gasto`, edición (`✎`) y borrado (`×`).
4. **Fusión Atómica de Consumo de Presupuestos (`BudgetsViewModel.kt`):**
   - Fusión del consumo del servidor con la suma de gastos locales para llenar las barras de avance en tiempo real.
5. **Asistente de Voz y Movimientos con Presupuestos `📌` (`VoiceAssistantDialog.kt`, `MovementsScreen.kt`, `RegisterMovementViewModel.kt`, `CategoryNormalizer.kt`):**
   - Normalizador canónico, chips `📌` para presupuestos del usuario en voz y movimientos, y validación flexible de categorías.
6. **Analítica con Mentoría Financiera IA (`AnalyticsScreen.kt`):**
   - Recomendaciones enriquecidas con estrategias financieras viables (50/30/20).
7. **Mascota Cerdito con Imágenes PNG (`DailyStreakPiggyCard.kt`):**
   - Uso de `piggy_*_custom.png`.

---

## Proposed Changes

### Archivos Financieros y UI en `mx.nexum.app.financial.ui` y `mx.nexum.app.financial.data`

#### [NEW] [CategoryNormalizer.kt](file:///C:/Users/Rayqu/StudioProjects/Nexum-Mobile/app/src/main/java/mx/nexum/app/financial/ui/CategoryNormalizer.kt)
#### [MODIFY] [FinancialRepository.kt](file:///C:/Users/Rayqu/StudioProjects/Nexum-Mobile/app/src/main/java/mx/nexum/app/financial/data/FinancialRepository.kt)
#### [MODIFY] [FinancialSummaryViewModel.kt](file:///C:/Users/Rayqu/StudioProjects/Nexum-Mobile/app/src/main/java/mx/nexum/app/financial/ui/FinancialSummaryViewModel.kt) & [FinancialSummaryScreen.kt](file:///C:/Users/Rayqu/StudioProjects/Nexum-Mobile/app/src/main/java/mx/nexum/app/financial/ui/FinancialSummaryScreen.kt)
#### [MODIFY] [BudgetsViewModel.kt](file:///C:/Users/Rayqu/StudioProjects/Nexum-Mobile/app/src/main/java/mx/nexum/app/financial/ui/BudgetsViewModel.kt) & [BudgetsScreen.kt](file:///C:/Users/Rayqu/StudioProjects/Nexum-Mobile/app/src/main/java/mx/nexum/app/financial/ui/BudgetsScreen.kt)
#### [MODIFY] [MovementsScreen.kt](file:///C:/Users/Rayqu/StudioProjects/Nexum-Mobile/app/src/main/java/mx/nexum/app/financial/ui/MovementsScreen.kt) & [VoiceAssistantDialog.kt](file:///C:/Users/Rayqu/StudioProjects/Nexum-Mobile/app/src/main/java/mx/nexum/app/financial/ui/VoiceAssistantDialog.kt) & [RegisterMovementViewModel.kt](file:///C:/Users/Rayqu/StudioProjects/Nexum-Mobile/app/src/main/java/mx/nexum/app/financial/ui/RegisterMovementViewModel.kt)
#### [MODIFY] [AnalyticsScreen.kt](file:///C:/Users/Rayqu/StudioProjects/Nexum-Mobile/app/src/main/java/mx/nexum/app/financial/ui/AnalyticsScreen.kt) & [DailyStreakPiggyCard.kt](file:///C:/Users/Rayqu/StudioProjects/Nexum-Mobile/app/src/main/java/mx/nexum/app/financial/ui/DailyStreakPiggyCard.kt) & [MainAppShell.kt](file:///C:/Users/Rayqu/StudioProjects/Nexum-Mobile/app/src/main/java/mx/nexum/app/financial/ui/MainAppShell.kt)

---

## Verification Plan

### Automated Tests
- Compilación del proyecto (`./gradlew assembleDebug`).
- Pruebas unitarias (`./gradlew testDebugUnitTest` → 532+ tests en verde).
