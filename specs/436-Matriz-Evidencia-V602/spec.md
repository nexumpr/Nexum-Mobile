---
project: Nexum-Mobile
unit: 436-Matriz-Evidencia-V602
kind: technical-architecture-spec
version: 1.0.0
status: implementada_y_probada
implementation: mandato_explicito
deployment: none
---

# SPEC — Matriz de evidencia V602 y compatibilidad E015 v3

## Propósito
Consolidar la evidencia sanitizada de los contratos V6.0.2 y verificar que el aviso de privacidad E015 adopte versiones futuras sin literales hardcodeados.

## Lugar en el plan SDD
- Depende de `040-cliente-http-contratos`, `080-pruebas-mvi-compose`, `090-devsecops-android`, `100-ci-versiones-android`, `120-contratos-end-to-end`, `260-Eliminar-Cuenta`, `430-Modo-Sandbox-Demo`, `431-Ayuda-Educacion`, `432-Diagnostico-Salud`, `433-Demo-OptIn-Sandbox`, `434-Push-FCM-Recordatorios`, `435-Hardening-DevSecOps`.
- `270-Aviso-Privacidad-Vigente` permanece en Fase A; esta unidad solo cubre el contrato E015 ya presente en código y la propagación de su versión al registro.

## Alcance permitido
- Obtener dinámicamente `version` de E015 y propagarla a `PrivacyDto.noticeVersion`.
- Crear `PrivacyVersionV3ForwardCompatibilityTest.kt` con fixture sintética `2026-12-v3`.
- Generar `matriz_evidencia_E001_E075.md` desde guías, specs, servicios Retrofit y memoria local.
- Generar `checklist_release_produccion.md` con estado real de compuertas.

## Exclusiones explícitas
- No inventar endpoints, DTOs, pagos, datos personales ni credenciales.
- No consultar repositorios externos ni Backend real.
- No marcar como verificados contratos sin evidencia local; usar `PENDIENTE`.
- No hacer commit, push, merge ni despliegue.

## Requisitos y criterios verificables
| ID | Requisito obligatorio | Aceptación mínima |
| --- | --- | --- |
| **M436-R01** | E015 adopta `2026-12-v3` dinámicamente. | La versión llega desde la respuesta E015 al registro; no queda literal de versión en producción. |
| **M436-R02** | Existe prueba de compatibilidad forward. | `PrivacyVersionV3ForwardCompatibilityTest.kt` verde con datos sintéticos y escaneo de hardcode. |
| **M436-R03** | Matriz sanitizada E001-E075. | Documento con 75 filas, sin secretos/PII y con estado de evidencia local. |
| **M436-R04** | Checklist de release produce estado honesto. | Incluye compuertas verificadas, pendientes y bloqueadas; sin afirmar publicación. |

## Escenarios de prueba y evidencia
- Registro con E015 sintético `2026-12-v3` propaga exactamente esa versión.
- E015 con versión futura no requiere cambio de código.
- Matriz construida solo con fuentes locales y marcadores `PENDIENTE` cuando aplique.

## Riesgos / bloqueos
- No existe catálogo canónico local de 75 endpoints; la matriz es una reconstrucción trazable, no autoridad de Backend.
- La versión E015 debe estar disponible antes de `submit`; si falla, el registro debe fallar cerrado sin reutilizar versión antigua.
- Los pendientes de publicación/firma de `110` permanecen fuera de esta unidad.

## Criterio de salida
- Tareas `N436-T01..T04` verificadas o explícitamente pendientes, con evidencia en `memoria.md`.
