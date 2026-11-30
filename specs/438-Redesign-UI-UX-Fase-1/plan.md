---
project: Nexum-Mobile
unit: 438-Redesign-UI-UX-Fase-1
kind: technical-architecture-plan
version: 1.0.0
status: implementada_y_probada
implementation: mandato_explicito
verification: complete
deployment: none
---

# PLAN — Rediseño UI/UX Fase 1

## Estrategia técnica
1. Crear la tríada SDD y confirmar dependencias con evidencia previa.
2. Ajustar `MainAppShell` para navegación,Callbacks compartidos, estado local de apertura manual y recolección del effect de metas, conservando los FABs.
3. Rehacer la jerarquía de Home con datos existentes pasados como parámetros y accesos rápidos reutilizando flujos.
4. Reordenar Analytics y conectar el selector de periodo al intent existente.
5. Corregir el espacio superior y los pesos de las tarjetas de Pagos Recurrentes.
6. Añadir la celebración local del puerquito en Metas.
7. Reorganizar Perfil según la precisión humana y consolidar tokens de tema en los componentes compartidos.
8. Ejecutar build, pruebas, lint y diff; registrar evidencia y cerrar la tríada.

## Cambios por archivo
| Archivo | Cambio previsto | Requisito |
| --- | --- | --- |
| `spec.md`, `plan.md`, `task.md` de `438` | Tríada SDD de la unidad. | N438-R01..R08 |
| `MainAppShell.kt` | Quitar Settings del `NavigationBar`; pasar estado existente a Home; helpers de voz y movimiento manual; recolectar `GoalsEffect.ContributionCommitted`; cargar Analytics desde Summary si hace falta. | N438-R01/R02/R03/R05 |
| `FinancialSummaryScreen.kt` | Nueva cabecera, badge, estado, racha, accesos rápidos, scroll y limpieza del viewfinder. | N438-R02 |
| `AnalyticsScreen.kt` | Quitar racha; selector de periodo; conservar E053/E055. | N438-R03 |
| `RecurringPaymentsScreen.kt` | Padding superior del título y pesos estables en la tarjeta. | N438-R04 |
| `GoalsScreen.kt`, `PiggyBankCelebration.kt` | Disparo visual local y composable de animación. | N438-R05 |
| `MovementsScreen.kt` | Parámetro local para abrir el diálogo manual existente desde Home. | N438-R02 |
| `ProfileScreen.kt` | Ocultar UUID, acordeón y exportación al final. | N438-R06 |
| `BudgetsScreen.kt`, `SettingsScreen.kt`, `SkeuomorphicCard.kt`, `Theme.kt`, `Color.kt` | Consistencia de tema y contraste. | N438-R07 |
| `specs/README.md`, `memoria.md` | Trazabilidad y evidencia. | N438-R08 |

## Orden de implementación
| Paso | Acción | Requisito |
| --- | --- | --- |
| N438-P01 | Tríada y dependencias. | N438-R01..R08 |
| N438-P02 | Shell, navegación y callbacks compartidos. | N438-R01/R02/R05 |
| N438-P03 | Home y Movimientos. | N438-R02 |
| N438-P04 | Analytics. | N438-R03 |
| N438-P05 | Pagos recurrentes. | N438-R04 |
| N438-P06 | Metas y animación. | N438-R05 |
| N438-P07 | Perfil, Ajustes, Presupuestos y tema. | N438-R06/R07 |
| N438-P08 | Validación, documentación y cierre. | N438-R08 |

## Estrategia de pruebas
- Compilación real con `.\gradlew.bat assembleDebug`.
- Regresión unitaria con `.\gradlew.bat testDebugUnitTest`.
- Calidad estática con `.\gradlew.bat lintDebug`.
- Revisión de whitespace con `git diff --check`.
- Verificación estructural de fuentes: ausencia de `MainTab.Settings` en `tabs`, ausencia de “ID de Usuario”, presencia del acordeón, ausencia de `Color.White` problemático y conservación de FABs.
- Si hay dispositivo/emulador autorizado, ejecutar Compose instrumentado; si no, registrar `NO EJECUTADO`.

## Trade-offs
- Se pasan datos entre ViewModels y composables desde el shell en lugar de ampliar estados MVI: preserva la regla de no alterar ViewModels, pero acopla el shell a la composición de Home.
- El diálogo manual de Movimientos se abre mediante estado local del shell/screen en lugar de un intent: evita tocar MVI, pero no sobrevive a recomposición completa.
- La animación se dispara desde un effect ya existente con estado local: no cambia contratos, pero no se reproduce tras muerte de proceso.
- El badge `V6` es literal visual porque `versionName` actual es `1.0`; cambiar versionado queda fuera de alcance.

## Riesgos
- Alinear textos en 360dp puede exigir fuentes menores o `wrap` controlado; se prioriza no cortar y mantener áreas táctiles.
- El rail superior de FABs puede solapar cabeceras; se reserva espacio superior en las pantallas afectadas.
- Las pruebas instrumentadas pueden no ejecutarse si no hay dispositivo autorizado.

## Operación y reversibilidad
- Cambios por diff; sin dependencias nuevas, credenciales, firma, publicación, commit, push ni despliegue.
