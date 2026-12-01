---
project: Nexum-Mobile
unit: 439-Refinamiento-UI-UX-Fase-2
kind: technical-architecture-spec
version: 1.0.0
status: implementada_y_probada
implementation: mandato_explicito
verification: complete
deployment: none
---

# SPEC — Refinamiento UI/UX Fase 2

## Propósito
Refinar la presentación visual de Nexum-Mobile eliminando códigos técnicos visibles, retirar el FAB superior de micrófono, integrar la voz en la barra de navegación inferior y mejorar la jerarquía de Home, Ajustes y Perfil sin alterar lógica de negocio, contratos E001–E075, estados/intents/effects de ViewModels ni dependencias.

## Lugar en el plan SDD
- Depende de `030-di-navegacion-ui`, `070-permisos-privacidad-accesibilidad`, `080-pruebas-mvi-compose`, `435-Hardening-DevSecOps`, `436-Matriz-Evidencia-V602`, `437-Remediacion-OWASP-A05-M8-y-Hardening` y `438-Redesign-UI-UX-Fase-1`.
- La evidencia precedente está en `memoria.md` §§37, 40, 41, 65–69 y en `specs/README.md`.

## Decisiones humanas vigentes
- La limpieza de E0XX incluye literales visibles de ViewModels, pero **solo mensajes**: no se cambia lógica, estado, intents, effects ni contratos.
- El micrófono se integra como `NavigationBarItem` entre Pagos y Metas, conservando las siete pestañas existentes; se elimina el FAB superior de voz y se conserva el FAB de notificaciones con texto accesible limpio.
- La limpieza técnica se limita a E0XX y a las etiquetas listadas en el mandato (`// LCD_VIEWFINDER`, `// METADATA`, `V6` duplicado y `Racha`). Quedan fuera `RFC3339`, `es-MX`, `PATCH`, IDs y referencias a infraestructura.
- **Enmienda 2026-11-30:** la retirada de `Racha` queda sustituida por `441-Puerquito-Racha-Diaria`; `439` mantiene Home sin chips de racha y `441` añade la tarjeta dedicada sin duplicar el indicador.

## Alcance permitido
- Eliminar códigos E0XX visibles en composables y en mensajes/toasts de ViewModels autorizados.
- Modificar `MainAppShell.kt` para retirar el FAB de voz y añadir el acceso central de voz a `NavigationBar`, reutilizando `openVoiceOverlay()`.
- Reorganizar `FinancialSummaryScreen.kt`: saludo completo, badge `V6` único, fila de chips sin indicador de racha duplicado (delegado a `441`), sin tarjetas rápidas, saldo protagonista y tarjetas de resumen legibles.
- Ajustar el botón de dispositivos/sesiones en `SettingsScreen.kt`.
- Limpiar título, filas de identidad y exportación en `ProfileScreen.kt`.
- Ajustar textos visibles en `AnalyticsScreen.kt`, `GoalsScreen.kt`, `RecurringPaymentsScreen.kt`, `RemindersScreen.kt`, `VoiceAssistantDialog.kt` y `ExportDataDialog.kt`.
- Actualizar pruebas afectadas y crear verificaciones estructurales de la unidad.
- Documentar evidencia real en `specs/README.md` y `memoria.md` §70.

## Exclusiones explícitas
- No modificar endpoints, DTOs, repositorios, API, redes, contratos E001–E075 ni validaciones financieras.
- No añadir campos, intents, effects ni lógica a ViewModels; solo literales de mensaje autorizados.
- No introducir dependencias Gradle, permisos Android, assets binarios ni datos personales reales.
- No ejecutar commit, push, merge, ramas, tags ni despliegue.
- No afirmar verificación visual en dispositivo sin ejecutarla.

## Requisitos y criterios verificables
| ID | Requisito obligatorio | Aceptación mínima |
| --- | --- | --- |
| **N439-R01** | Limpieza E0XX. | Ningún literal visible con `(E0XX)` o código E0XX suelto en pantallas/diálogos y mensajes de ViewModels del alcance. |
| **N439-R02** | Barra inferior y voz. | No existe FAB superior de micrófono; campana conservada; `NavigationBar` contiene un ítem de micrófono destacado que llama a `openVoiceOverlay()`. |
| **N439-R03** | Home: cabecera y badges. | Nombre completo en hasta dos líneas sin corte por ellipsis; una sola etiqueta `V6`; badges `V6`/estado/alcance alineados; la racha diaria se delega a `441-Puerquito-Racha-Diaria` y no se duplica en chips. |
| **N439-R04** | Home: jerarquía y resumen. | Sin tarjetas “Registrar por voz” ni “Agregar gasto”; saldo sin `LCD_VIEWFINDER`; `GASTOS VARIABLES` completo y contraste/padding mejorados. |
| **N439-R05** | Ajustes. | Botón `Dispositivos y Sesiones Activas` sin código, con `minHeight = 52.dp`, padding vertical 12.dp y texto sin recorte vertical. |
| **N439-R06** | Perfil. | Título `PERFIL DE USUARIO`; filas de identidad con separación horizontal; `Exportar Mis Datos` al final y sin E020. |
| **N439-R07** | Verificación y trazabilidad. | `assembleDebug`, `testDebugUnitTest`, `lintDebug` y `git diff --check` ejecutados con resultados reales; tríada, `specs/README.md` y `memoria.md` §70 actualizados; sin commit/push. |

## Escenarios de prueba y evidencia
- Búsqueda de literales E0XX en archivos del alcance: 0 coincidencias en texto visible.
- `MainAppShell.kt`: no hay `Text("🎙️")` ni `SmallFloatingActionButton` de voz; hay `NavigationBarItem` con `Icons.Default.Mic` y `onClick = ::openVoiceOverlay`.
- Home: sin `QuickActionCard`, sin `LCD_VIEWFINDER` y sin indicador de racha duplicado; la tarjeta de racha corresponde a `441`; saludo usa `maxLines = 2` y `TextOverflow.Clip`.
- Ajustes: botón de sesiones usa `defaultMinSize(minHeight = 52.dp)` y padding vertical 12.dp.
- Perfil: título exacto `PERFIL DE USUARIO`, `Spacer(Modifier.width(12.dp))` en `MetadataRow`, exportación sin E020 como último elemento.
- Compilación, pruebas unitarias, lint y diff reales; instrumentación y verificación visual quedan `NO EJECUTADO` si no hay dispositivo autorizado.

## Enmienda 2026-11-30 — N439-R03
- La decisión original de retirar `Racha` se conserva como historial, pero queda **sustituida** por `441-Puerquito-Racha-Diaria`.
- `439` mantiene Home sin chips de racha y sin duplicar el indicador; `441` añade `DailyStreakPiggyCard`, su estado MVI y su celebración.
- `U438UiRedesignContractTest` y `U439UiRefinementContractTest` se alinean con la tarjeta delegada. Evidencia en `memoria.md` §78.

## Riesgos / bloqueos
- Ocho iconos en `NavigationBar` pueden reducir espacio en 360dp; se compensa con iconos 24dp y acento en voz, sin afirmar resultado visual.
- El nombre completo y `GASTOS VARIABLES` dependen de fuentes/padding; se ajustan sin nueva dependencia de autoescalado.
- Los mensajes de ViewModels se cambian solo como literales; cualquier refactor adicional queda fuera de alcance.

## Criterio de salida
- Tareas `N439-T01..T08` verificadas o explícitamente pendientes con evidencia en `memoria.md` §70.
- Sin commit, push, merge, ramas, tags ni despliegue.
