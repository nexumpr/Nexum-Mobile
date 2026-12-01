---
project: Nexum-Mobile
unit: 439-Refinamiento-UI-UX-Fase-2
kind: technical-architecture-plan
version: 1.0.0
status: implementada_y_probada
implementation: mandato_explicito
verification: complete
deployment: none
---

# PLAN — Refinamiento UI/UX Fase 2

## Estrategia técnica
1. Crear la tríada SDD y confirmar dependencia con `438-Redesign-UI-UX-Fase-1`.
2. Limpiar literales E0XX visibles en composables y mensajes autorizados de ViewModels.
3. Retirar el FAB de voz y añadir el ítem central de voz en `NavigationBar`, reutilizando el overlay existente.
4. Rehacer la cabecera y jerarquía de Home; delegar la racha a `441` y suprimir accesos rápidos; mejorar Saldo y resumen.
5. Ajustar Ajustes y Perfil según las precisiones humanas.
6. Actualizar pruebas afectadas y añadir `U439UiRefinementContractTest.kt`.
7. Ejecutar build, tests, lint y diff; documentar evidencia y cerrar la tríada.

## Cambios por archivo
| Archivo | Cambio previsto | Requisito |
| --- | --- | --- |
| `MainAppShell.kt` | Quitar FAB de voz; limpiar campana; añadir `NavigationBarItem` de micrófono con `openVoiceOverlay()`; retirar params de Home que ya no se usan. | N439-R02 |
| `FinancialSummaryScreen.kt` | Saludo en dos líneas, `V6` único, chips sin racha duplicada (delegada a `441`), sin tarjetas rápidas, saldo limpio y resumen legible. | N439-R03/R04 |
| `SettingsScreen.kt` | Textos sin E0XX; botón de sesiones con `minHeight = 52.dp` y padding vertical 12.dp. | N439-R01/R05 |
| `ProfileScreen.kt` | Título limpio, `MetadataRow` con spacer y exportación final sin E020. | N439-R01/R06 |
| `AnalyticsScreen.kt`, `GoalsScreen.kt`, `RecurringPaymentsScreen.kt`, `RemindersScreen.kt`, `VoiceAssistantDialog.kt`, `ExportDataDialog.kt` | Limpiar E0XX visibles. | N439-R01 |
| `NotificationsViewModel.kt`, `RemindersViewModel.kt`, `RecurringPaymentsViewModel.kt`, `BudgetsViewModel.kt` | Solo literales de toasts/mensajes sin E0XX ni `200 OK`. | N439-R01 |
| `U438UiRedesignContractTest.kt`, `V607VoiceMovementComposeTest.kt`, `U439UiRefinementContractTest.kt` | Alinear aserciones y añadir invariantes de Fase 2. | N439-R01..R07 |
| `spec.md`, `plan.md`, `task.md`, `specs/README.md`, `memoria.md` | Trazabilidad y evidencia. | N439-R07 |

## Orden de implementación
| Paso | Acción | Requisito |
| --- | --- | --- |
| N439-P01 | Tríada y dependencias. | N439-R01..R07 |
| N439-P02 | Limpieza E0XX en UI y mensajes de ViewModel. | N439-R01 |
| N439-P03 | Barra inferior y FABs. | N439-R02 |
| N439-P04 | Home. | N439-R03/R04 |
| N439-P05 | Ajustes y Perfil. | N439-R05/R06 |
| N439-P06 | Pruebas. | N439-R01..R06 |
| N439-P07 | Validación, documentación y cierre. | N439-R07 |

## Estrategia de pruebas
- Compilación real con `.\gradlew.bat assembleDebug`.
- Regresión unitaria con `.\gradlew.bat testDebugUnitTest`.
- Calidad estática con `.\gradlew.bat lintDebug`.
- Revisión de whitespace con `git diff --check`.
- Pruebas estructurales de fuentes para ausencia de E0XX visibles, FAB de voz, racha duplicada en chips (la tarjeta se delega a `441`), tarjetas rápidas y textos limpios.
- Compose instrumentado: **NO EJECUTADO** salvo dispositivo autorizado; se actualizan selectores para que compilation no rompa.

## Trade-offs
- Ocho iconos en `NavigationBar` conservan todas las pestañas, pero reducen espacio por icono; se prioriza no eliminar funciones.
- Se retiran callbacks de Home para voz/movimiento manual; el diálogo manual existente en Movimientos queda intacto aunque sin disparador desde Home.
- La limpieza de ViewModels se limita a literales para no alterar MVI ni contratos.

## Riesgos
- No se puede afirmar que el nombre o `GASTOS VARIABLES` se vean completos en 360dp sin verificación visual.
- La barra inferior puede verse densa; el acento del micrófono mitiga jerarquía, no sustituye prueba visual.
- Mensajes de ViewModel pueden aparecer en superficies no recorridas por pruebas unitarias; se auditan por fuente.

## Operación y reversibilidad
- Cambios por diff; sin dependencias nuevas, credenciales, firma, publicación, commit, push ni despliegue.
