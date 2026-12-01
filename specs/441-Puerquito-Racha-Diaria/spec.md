---
project: Nexum-Mobile
unit: 441-Puerquito-Racha-Diaria
kind: technical-architecture-spec
version: 1.0.0
status: implementada_y_probada
implementation: mandato_explicito
verification: complete
deployment: none
---

# SPEC — Puerquito de Racha Diaria

## Propósito
Mostrar en Home una tarjeta de racha diaria que evoluciona según los días consecutivos con actividad financiera registrada por el usuario. La racha se calcula y persiste **solo en el cliente**, sin cambios de backend, endpoints, DTOs de red ni contratos E001–E075.

## Lugar en el plan SDD
- Depende de `030-di-navegacion-ui`, `040-cliente-http-contratos`, `080-pruebas-mvi-compose`, `438-Redesign-UI-UX-Fase-1`, `439-Refinamiento-UI-UX-Fase-2` y `440-Fix-Registro-y-Terminos`.
- Enmienda la decisión N439-R03 de `439`, que retiraba la racha de Home; esta unidad la reintroduce con requisitos propios.
- Evidencia previa en `memoria.md` §§37, 38, 41, 69–72 y `specs/README.md`.

## Decisiones humanas vigentes
- Persistencia local con **`SharedPreferences`** (sin dependencia Gradle nueva): archivo `streak_prefs` con claves `current_streak`, `longest_streak`, `last_activity_date` y `last_celebrated_streak`.
- Historial de movimientos con **método paginado** `getMovementsForStreak` sobre el cursor existente de `GET /api/v1/movements`; sin endpoint nuevo.
- Documentar la unidad `441` y **enmendar** `439` en lugar de editar silenciosamente su decisión.

## Alcance permitido
- Capa de dominio de racha: etapas, cálculo consecutivo, modelo de estado y caso de uso.
- Persistencia local `SharedPreferences` encapsulada tras `StreakStore`.
- Repositorio de racha que combina historial de movimientos + estado local y tolera fallos de red.
- Extensión MVI de `FinancialSummaryViewModel` con `RefreshStreak` y efecto de subida.
- Tarjeta `DailyStreakPiggyCard`, arte vectorial por etapa e integración en Home.
- Refresco tras registro manual/voz, contribución a metas y reentrada a Home.
- Limpieza de la racha local en logout/eliminación de cuenta.
- Pruebas unitarias y contractuales; enmienda documental de `439`.

## Exclusiones explícitas
- No modificar backend, endpoints, DTOs de red, validaciones financieras ni contratos.
- No añadir dependencias Gradle, permisos Android, analítica remota ni notificaciones.
- No persistir ni mostrar datos personales reales; pruebas con fechas sintéticas.
- No implementar racha en modo Demo como dato persistente: se calcula efímera y no se escribe.
- No ejecutar commit, push, merge, ramas, tags ni despliegue.

## Requisitos y criterios verificables
| ID | Requisito obligatorio | Aceptación mínima |
| --- | --- | --- |
| **M-AR-441-01** | Etapas del puerquito. | `PiggyStage` con umbrales `SLEEPING 0`, `BABY 1`, `SAVING 4`, `BRONZE 8`, `GOLD 15`, `DIAMOND 30` y títulos/descripciones visibles. |
| **M-AR-441-02** | Cálculo consecutivo. | `StreakCalculator` ancla en hoy o ayer, corta en el primer hueco, marca `completedToday`, conserva el récord y devuelve `0/SLEEPING` si la última actividad es anterior a ayer. |
| **M-AR-441-03** | Persistencia local. | `SharedPreferencesStreakStore` usa `streak_prefs` y las cuatro claves aprobadas; logout y eliminación de cuenta limpian la racha. |
| **M-AR-441-04** | UI y refresco. | Home muestra `DailyStreakPiggyCard` con racha, etapa, progreso, récord y mensaje diario; se refresca tras `MovementRegistered`, `ContributionCommitted` y al volver a Resumen; la subida dispara `StreakLevelUp`. |
| **M-AR-441-05** | Trazabilidad y pruebas. | Pruebas unitarias de cálculo/persistencia/ViewModel y contrato estructural `U441PiggyStreakContractTest`; enmienda de `439`; evidencia real de Gradle en `memoria.md`. |

## Escenarios de prueba y evidencia
- 0 movimientos → `0`, `SLEEPING`, sin completar hoy.
- Solo hoy → `1`, `BABY`, completado.
- Hoy + ayer + anteayer → `3`, `BABY`, progreso completo de etapa.
- Solo ayer → `1` vivo, no completado hoy.
- Última actividad hace 2 días → `0`, `SLEEPING`, récord persistido intacto.
- Hueco entre días → la racha se corta en el hueco.
- Falla la red → se usa la racha persistida y no se celebra.
- Registro reciente con historial aún no sincronizado → estimación optimista y luego reconciliación.
- Demo activo → racha efímera, cero escrituras locales.
- `assembleDebug`, `testDebugUnitTest`, `lintDebug` y `git diff --check` ejecutados; instrumentación y verificación visual `NO EJECUTADO` sin dispositivo.

## Riesgos / bloqueos
- El cursor de movimientos depende del backend; se acota a 12 páginas para evitar descargas ilimitadas.
- El historial puede llegar con latencia; la marca local `last_activity_date` y la estimación optimista mitigan el subconteo.
- La racha local no está cifrada; no contiene datos personales, solo fechas y contadores.
- La apariencia final de los vectores requiere validación visual en dispositivo.

## Criterio de salida
- Tareas `M-AR-441-T01..T08` verificadas o pendientes explícitas con evidencia en `memoria.md`.
- Sin commit, push, merge, ramas, tags ni despliegue.
