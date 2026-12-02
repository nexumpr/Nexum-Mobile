# Plan de Implementación — Gráfica de Barras de Gastos en Analítica (`AnalyticsScreen.kt`)

Este plan detalla la creación e integración de una **Gráfica de Barras Interactiva (`CategoryBarChartCard`)** en la pantalla de **Analítica e IA Financiera (`AnalyticsScreen.kt`)**:
1. **Componente de Gráfica de Barras Verticales en Jetpack Compose:**
   - Un contenedor visual en Canvas/Surface que dibuja barras verticales de colores para cada categoría de gasto registrada en el periodo activo.
   - Muestra el monto consumido en la parte superior de cada barra, el porcentaje relativo y la etiqueta de la categoría en la base.
2. **Visualización Dual:**
   - Permite al usuario ver tanto la distribución porcentual en tarjetas como la nueva gráfica de barras comparativa de gastos.

---

## User Review Required

> [!IMPORTANT]
> Revisa la propuesta para la Gráfica de Barras de Gastos en Analítica:

1. **Gráfica de Barras de Gastos:**
   - Visualización gráfica de barras verticales agrupadas por categoría con montos y porcentajes.

---

## Proposed Changes

### Pantalla de Analítica (`mx.nexum.app.financial.ui`)

#### [MODIFY] [AnalyticsScreen.kt](file:///C:/Users/Rayqu/StudioProjects/Nexum-Mobile/app/src/main/java/mx/nexum/app/financial/ui/AnalyticsScreen.kt)
- Crear el composable `CategoryBarChartCard(categories: List<CategoryAnalyticDto>)` y renderizarlo arriba de la distribución por tarjetas.

---

## Verification Plan

### Automated Tests
- Compilación del proyecto (`./gradlew assembleDebug`).
- Pruebas unitarias (`./gradlew testDebugUnitTest` → 532+ tests en verde).
