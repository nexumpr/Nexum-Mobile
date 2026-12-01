---
project: Nexum-Mobile
unit: 441-Puerquito-Racha-Diaria
kind: technical-architecture-plan
version: 1.0.0
status: implementada_y_probada
implementation: mandato_explicito
verification: complete
deployment: none
---

# PLAN — Puerquito de Racha Diaria

## Estrategia técnica
1. Crear la tríada SDD `441` y enmendar `439` (N439-R03) sin reescribir su historial.
2. Modelar etapas y cálculo consecutivo en dominio puro, con `LocalDate` y récord persistido.
3. Encapsular `SharedPreferences` tras `StreakStore` y combinar historial + estado local en `StreakRepositoryImpl` con `Mutex`.
4. Añadir `getMovementsForStreak` paginado con el cursor existente y mantenerlo fuera del contrato de red.
5. Extender `FinancialSummaryViewModel` con `RefreshStreak` y `StreakLevelUp`.
6. Integrar tarjeta y arte vectorial en Home; refrescar en registro, contribución y reentrada a Resumen.
7. Probar dominio, persistencia, ViewModel y contratos; ejecutar Gradle y registrar evidencia.

## Cambios por archivo
| Archivo | Cambio previsto | Requisito |
| --- | --- | --- |
| `financial/domain/streak/PiggyStage.kt` | Etapas y umbrales. | M-AR-441-01 |
| `financial/domain/streak/UserStreak.kt` | Estado inmutable y progreso. | M-AR-441-01/02 |
| `financial/domain/streak/StreakCalculator.kt` | Conteo consecutivo y récord. | M-AR-441-02 |
| `financial/domain/streak/StreakRepository.kt`, `GetUserStreakUseCase.kt` | Contrato y caso de uso. | M-AR-441-02/03 |
| `financial/data/streak/StreakStore.kt`, `SharedPreferencesStreakStore.kt` | Persistencia local. | M-AR-441-03 |
| `financial/data/streak/StreakRepositoryImpl.kt` | Historial + estado, fallback de red, demo sin escritura, celebración única. | M-AR-441-02/03 |
| `financial/data/FinancialRepository.kt`, `GuestDemoFinancialRepository.kt` | `getMovementsForStreak` paginado y demo. | M-AR-441-02 |
| `financial/ui/FinancialSummaryViewModel.kt` | Estado, intención y efecto de racha. | M-AR-441-04 |
| `financial/ui/MainAppShell.kt` | Inyección, refrescos, celebración y limpieza. | M-AR-441-03/04 |
| `financial/ui/FinancialSummaryScreen.kt` | Tarjeta y overlay de celebración. | M-AR-441-04 |
| `financial/ui/DailyStreakPiggyCard.kt` | Tarjeta y animación de flotación. | M-AR-441-04 |
| `financial/ui/PiggyBankCelebration.kt` | Mensaje/descripción parametrizables sin romper Metas. | M-AR-441-04 |
| `res/drawable/piggy_*.xml` | Seis etapas vectoriales. | M-AR-441-01/04 |
| `U438…Test`, `U439…Test`, `U441…Test` | Alineación contractual y nuevas invariantes. | M-AR-441-05 |
| `specs/439…`, `specs/README.md`, `memoria.md` | Enmienda y evidencia. | M-AR-441-05 |

## Orden de implementación
| Paso | Acción | Requisito |
| --- | --- | --- |
| M-AR-441-P01 | Tríada y enmienda 439. | M-AR-441-05 |
| M-AR-441-P02 | Dominio puro. | M-AR-441-01/02 |
| M-AR-441-P03 | Persistencia y repositorio. | M-AR-441-02/03 |
| M-AR-441-P04 | Repositorio de movimientos paginado. | M-AR-441-02 |
| M-AR-441-P05 | ViewModel, shell y UI. | M-AR-441-04 |
| M-AR-441-P06 | Pruebas. | M-AR-441-05 |
| M-AR-441-P07 | Gradle y evidencia. | M-AR-441-05 |

## Estrategia de pruebas
- `.\gradlew.bat testDebugUnitTest` con casos de umbral, hueco, ayer, récord, fallback, demo y celebración única.
- `.\gradlew.bat assembleDebug` para recursos vectoriales y compilación Compose.
- `.\gradlew.bat lintDebug` para calidad estática.
- `git diff --check` para whitespace.
- Compose instrumentado y verificación visual: **NO EJECUTADO** sin dispositivo autorizado.

## Trade-offs
- `SharedPreferences` evita una dependencia nueva y mantiene el alcance; se encapsula para permitir migración futura.
- El historial se pagina hasta 12 páginas; suficiente para rachas largas sin descargas sin límite.
- La estimación optimista tras registrar evita subcontar cuando el backend aún no refleja el movimiento.

## Riesgos
- El orden y la latencia de movimientos dependen del backend; el fallback y la marca local reducen el impacto.
- La celebración única depende del estado local; una limpieza manual de datos la reinicia.
- Los vectores requieren confirmación visual en dispositivo.

## Operación y reversibilidad
- Cambios por diff; sin dependencias nuevas, credenciales, firma, publicación, commit, push ni despliegue.
