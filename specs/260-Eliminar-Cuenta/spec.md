---
project: Nexum-Mobile
unit: 260-Eliminar-Cuenta
kind: functional-spec
version: 2.0.0
status: implementada_y_probada
implementation: lote_75_75
deployment: none
---

# SPEC — Eliminación Definitiva de Cuenta (E014)

## Propósito
Permitir al usuario autenticado programar la eliminación de su cuenta desde **Ajustes**, reautenticándose con su contraseña actual y escribiendo la confirmación exacta `DELETE_MY_ACCOUNT`, conforme al contrato V6.0.2.

## Decisión vigente
La spec anterior (`ELIMINAR`, `password`, `204`, `deletionRequestId`, `pending|processing`, `Idempotency-Key` e igualación local en demo) quedó **superada**. Prevalece el contrato V6.0.2 elegido por decisión humana:
- `DELETE /api/v1/users/me` con `Authorization: Bearer <token>`.
- Body: `{"confirmation":"DELETE_MY_ACCOUNT","currentPassword":"..."}`.
- `202 Accepted` con `{"requestId":"...","requestedAt":"...","status":"scheduled","sessionsRevoked":true}`.
- Sin `Idempotency-Key`, sin `deletionRequestId` y sin eliminación local exenta de backend.

## Lugar en el plan SDD
- **Constitución:** [`.specify/memory/constitution.md`](../../.specify/memory/constitution.md).
- **Tecnología:** Android Kotlin, Jetpack Compose, MVI, repositorio financiero.
- **Dependencias:** `240-Perfil-Usuario`, `140-Login`, `150-Refresh-Token`, `160-Logout`, `040-cliente-http-contratos`, `050-sesion-credenciales`.
- **Relación E074:** el gate central de demo bloquea esta operación; no existe branching local de demo en esta unidad.

## Requisitos y criterios verificables
| ID | Requisito obligatorio | Aceptación mínima |
| --- | --- | --- |
| **M260-R01** | Diálogo desde Ajustes | Ajustes muestra advertencia de irrevabilidad, revocación de sesiones y enlace informativo seguro `DELETE_ACCOUNT_INFO_URL`; botón habilitado solo con contraseña no vacía y confirmación exacta. |
| **M260-R02** | Contrato V6.0.2 | `DeleteAccountRequest(confirmation, currentPassword)`; validación de `status == "scheduled"`; sin campos ni headers inventados. |
| **M260-R03** | Purga controlada | Tras `202` o timeout ambiguo se purga estado local y se navega a Login; ante `400/401/422` se conserva la sesión. |
| **M260-R04** | Cero secretos | Contraseña y confirmación se limpian al éxito, error y cancelación; no se registran en logs ni en mensajes. |
| **M260-R05** | Errores con detalles | `error.details` se propaga a la UI; `503` no cierra sesión; sin reintentos automáticos del borrado. |
| **M260-R06** | Pruebas | Contrato HTTP, ViewModel y forma V6.0.2 cubiertos con fixtures sintéticas. |

## Exclusiones explícitas
- No borrar cuentas ajenas, no inventar endpoints ni pantallas financieras.
- No eliminación local en modo demo; E074 decide el bloqueo central.
- No datos reales, logs de secretos, commit, push ni despliegue.

## Escenarios verificados
- `202 scheduled` → toast exacto, limpieza de secretos y `NavigateToLogin`.
- `400 currentPassword: does_not_match` → error con detalles, campos limpios, sesión intacta.
- Timeout → purga fail-secure; `503` → error retryable sin purga.
- Cancelación → campos limpios, sin petición.

## Criterio de salida
Código y pruebas verificados, `task.md` marcado y evidencia en `memoria.md`. Sin publicación.
