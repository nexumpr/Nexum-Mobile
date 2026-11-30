---
project: Nexum-Mobile
unit: 260-Eliminar-Cuenta
kind: technical-plan
version: 2.0.0
status: implementada_y_probada
implementation: lote_75_75
deployment: none
---

# PLAN — Eliminación Definitiva de Cuenta (E014)

## Estrategia técnica
1. `FinancialApiService.deleteAccount` usa `DELETE users/me` con `DeleteAccountRequest(confirmation, currentPassword)`.
2. `FinancialRepositoryImpl.deleteAccount` valida `status == "scheduled"`; purga en `finally` solo para éxito o timeout ambiguo; no reintenta.
3. `MainAppShell` inyecta un callback de limpieza que ejecuta `AuthRepository.purgeLocalState()`; los errores HTTP no purgan.
4. `SettingsViewModel` limpia contraseña/confirmación en éxito, error y cancelación; propaga `error.details` y navega a Login tras programar el borrado.
5. `SettingsScreen` muestra advertencia textual, URL informativa y botón habilitado con `DELETE_MY_ACCOUNT` + contraseña no vacía.
6. Pruebas con `FixtureHttpSimulator`, DTOs y ViewModel real.

## Contratos y modelos
- `DeleteAccountRequest`: `confirmation`, `currentPassword`.
- `DeleteAccountResponse`: `requestId`, `requestedAt`, `status`, `sessionsRevoked`.
- `PrivacyContracts.DELETE_ACCOUNT_INFO_URL`.
- `AuthRepository.purgeLocalState()` (antes `clearLocalState()`).

## Orden de trabajo
| Paso | Acción | Requisito |
| --- | --- | --- |
| **N260-P01** | Alinear DTOs, API y fixture V6.0.2. | M260-R02 |
| **N260-P02** | Implementar purga controlada y callback central. | M260-R03 |
| **N260-P03** | Implementar diálogo y estado MVI en Ajustes. | M260-R01, M260-R04, M260-R05 |
| **N260-P04** | Pruebas de contrato, ViewModel y forma V6.0.2. | M260-R01…R06 |

## Estrategia de pruebas
- `E014AccountDeletionContractTest`: 202/400/timeout/503 y limpieza.
- `E014DeleteAccountViewModelTest`: secretos, mensaje, navegación y errores.
- `V602ContractShapeTest`: forma exacta del payload y URL.
- `NoSensitiveDataContractTest`: fixtures sin secretos.

## Riesgos
- La programación exitosa no implica borrado inmediato en backend; la UI lo comunica como "programada".
- El timeout obliga a purgar de forma conservadora para no dejar una sesión utilizable tras una mutación ambigua.
