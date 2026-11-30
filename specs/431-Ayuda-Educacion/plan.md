---
project: Nexum-Mobile
unit: 431-Ayuda-Educacion
kind: technical-plan
version: 1.0.0
status: implementada_y_probada
implementation: only_on_explicit_request
---

# PLAN — Ayuda y Educación (E070/E071)

## Estrategia técnica
1. Simplificar `HelpEducationUiState` a `faqs`, `tips`, `isLoading`, `hasLoaded` y `errorMessage`.
2. Reducir intenciones a `LoadHelpData` y `RetryHelpData`; eliminar efectos no usados.
3. `loadData()` consulta solo `FinancialRepository.getFaq()` y `getEducationTips()` en paralelo secuencial, conserva listas vacías y distingue errores retryable.
4. `HelpEducationScreen` elimina la tarjeta de salud y los fallbacks; muestra mensaje vacío y botón de reintento.
5. `MainAppShell` pasa `onIntent` al `helpViewModel`.
6. Pruebas HTTP con `FixtureHttpSimulator` y pruebas de estado MVI.

## Contratos y modelos
- Sin cambios en `FinancialApiService`, DTOs ni interfaz de repositorio.
- `PageOfFaqResponse.items` y `PageOfTipResponse.items` ya están disponibles.

## Orden de trabajo
| Paso | Acción | Requisito |
| --- | --- | --- |
| **N431-P01** | Quitar salud del ViewModel y de la pantalla. | M431-R03 |
| **N431-P02** | Implementar estados vacío/error/reintento. | M431-R04 |
| **N431-P03** | Verificar ausencia de Bearer y parseo de items. | M431-R01, M431-R02 |
| **N431-P04** | Registrar pruebas y evidencia. | M431-R01…R04 |

## Estrategia de pruebas
- `HelpContentHttpContractTest`: rutas, headers, items, vacío y errores.
- Test de ViewModel: sin efectos de logout, listas vacías reales y reintento.
- Verificación por código fuente de que no aparecen `getHealthLive`, `getHealthReady` ni tarjetas E072/E073 en esta unidad.

## Riesgos
- No hay dependencia Compose UI test; la cobertura se hace en ViewModel, repositorio y código fuente.
- La paginación real queda fuera del alcance aprobado.
