---
project: Nexum-Mobile
unit: 436-Matriz-Evidencia-V602
kind: evidence-matrix
version: 1.0.0
status: sintetico_verificado
---

# Matriz de evidencia E001–E075

## Trazabilidad
| Requisito | Plan | Tarea | Estado |
| --- | --- | --- | --- |
| M436-R03 | N436-P03 | N436-T03 | VERIFICADO LOCAL |

## Reglas de lectura
- Las rutas son relativas a `/api/v1`; no se registra hosts, JWT, tokens, correos reales ni importes personales.
- `VERIFICADO LOCAL` significa que existe evidencia documental o código en este repositorio; no acredita aceptación de Backend Go ni prueba contra un entorno real.
- La fuente canónica externa (`OpenAPI`/`sdd/03-endpoints`) no está disponible localmente; esta matriz es una reconstrucción trazable, no autoridad de contrato.
- Los identificadores `{...}` son marcadores de ruta sanitizados.

| ID | Método | Ruta sanitizada | Bearer | Evidencia local | Estado |
| --- | --- | --- | --- | --- | --- |
| E001 | POST | `/auth/register` | No | `Nexum_Guia_Integracion_Android_E001_E011.md:33`; `AuthApiService.kt` | VERIFICADO LOCAL |
| E002 | POST | `/auth/login` | No | `Nexum_Guia_Integracion_Android_E001_E011.md:34`; `AuthApiService.kt` | VERIFICADO LOCAL |
| E003 | POST | `/auth/refresh` | No | `Nexum_Guia_Integracion_Android_E001_E011.md:35`; `AuthApiService.kt` | VERIFICADO LOCAL |
| E004 | POST | `/auth/logout` | Sí | `Nexum_Guia_Integracion_Android_E001_E011.md:36`; `AuthApiService.kt` | VERIFICADO LOCAL |
| E005 | POST | `/auth/password/forgot` | No | `Nexum_Guia_Integracion_Android_E001_E011.md:37`; `AuthApiService.kt` | VERIFICADO LOCAL |
| E006 | POST | `/auth/password/reset` | No | `Nexum_Guia_Integracion_Android_E001_E011.md:38`; `AuthApiService.kt` | VERIFICADO LOCAL |
| E007 | POST | `/auth/password/change` | Sí | `Nexum_Guia_Integracion_Android_E001_E011.md:39`; `AuthApiService.kt` | VERIFICADO LOCAL |
| E008 | GET | `/auth/sessions` | Sí | `Nexum_Guia_Integracion_Android_E001_E011.md:40`; `AuthApiService.kt` | VERIFICADO LOCAL |
| E009 | DELETE | `/auth/sessions/{sessionId}` | Sí | `Nexum_Guia_Integracion_Android_E001_E011.md:41`; `AuthApiService.kt` | VERIFICADO LOCAL |
| E010 | POST | `/auth/email-verification/request` | Sí | `Nexum_Guia_Integracion_Android_E001_E011.md:42`; `AuthApiService.kt` | VERIFICADO LOCAL |
| E011 | POST | `/auth/email-verification/confirm` | No | `Nexum_Guia_Integracion_Android_E001_E011.md:43`; `AuthApiService.kt` | VERIFICADO LOCAL |
| E012 | GET | `/users/me` | Sí | Guía oleada 1:22; `FinancialApiService.kt` | VERIFICADO LOCAL |
| E013 | PATCH | `/users/me` | Sí | Guía oleada 1:23; `FinancialApiService.kt` | VERIFICADO LOCAL |
| E014 | DELETE | `/users/me` | Sí | `260-Eliminar-Cuenta`; `FinancialApiService.kt:296` | VERIFICADO LOCAL |
| E015 | GET | `/privacy/notices/current` | No | Guía oleada 1:24; `AuthApiService.kt`; `FinancialApiService.kt:256` | VERIFICADO LOCAL |
| E016 | GET | `/users/me/consents` | Sí | Guía oleada 1:25; `FinancialApiService.kt:261` | VERIFICADO LOCAL |
| E017 | POST | `/users/me/consents` | Sí | Guía oleada 1:26; `FinancialApiService.kt:266` | VERIFICADO LOCAL |
| E018 | GET | `/users/me/onboarding` | Sí | Guía oleada 1:27; `FinancialApiService.kt` | VERIFICADO LOCAL |
| E019 | PATCH | `/users/me/onboarding` | Sí | Guía oleada 1:28; `FinancialApiService.kt` | VERIFICADO LOCAL |
| E020 | GET | `/users/me/export` | Sí | `memoria.md` §45/§63; `FinancialApiService.kt:371` | VERIFICADO LOCAL |
| E021 | GET | `/bootstrap` | Sí | `330-Bootstrap-Inicial/spec.md:13`; `FinancialApiService.kt` | VERIFICADO LOCAL |
| E022 | GET | `/catalogs/categories` | No | Guía oleada 1:29; `FinancialApiService.kt` | VERIFICADO LOCAL |
| E023 | GET | `/catalogs/frequencies` | No | Guía oleada 1:30; `FinancialApiService.kt` | VERIFICADO LOCAL |
| E024 | GET | `/income` | Sí | Guía oleada 1:31; `FinancialApiService.kt` | VERIFICADO LOCAL |
| E025 | PUT | `/income` | Sí | Guía oleada 1:32; `FinancialApiService.kt` | VERIFICADO LOCAL |
| E026 | GET | `/financial-summary` | Sí | `memoria.md:331-335`; `FinancialApiService.kt:378` | VERIFICADO LOCAL |
| E027 | GET | `/movements` | Sí | `memoria.md:341-345`; `FinancialApiService.kt:302` | VERIFICADO LOCAL |
| E028 | POST | `/movements` | Sí | `memoria.md:351-355`; `FinancialApiService.kt:312` | VERIFICADO LOCAL |
| E029 | GET | `/movements/{movementId}` | Sí | `memoria.md:361-365`; `FinancialApiService.kt:141`; `FinancialRepository.kt:367`; `GatedFinancialRepository.kt:76` | IMPLEMENTADO LOCAL · SIN UI |
| E030 | PATCH | `/movements/{movementId}` | Sí | `memoria.md:371-375`; `FinancialApiService.kt:147`; `FinancialRepository.kt:374`; `GatedFinancialRepository.kt:78` | IMPLEMENTADO LOCAL · SIN UI |
| E031 | DELETE | `/movements/{movementId}` | Sí | `320-Eliminar-Movimiento/spec.md`; `memoria.md:402-406` | VERIFICADO LOCAL |
| E032 | GET | `/recurring-payments` | Sí | `memoria.md:412-416`; `FinancialApiService.kt:325` | VERIFICADO LOCAL |
| E033 | POST | `/recurring-payments` | Sí | `memoria.md:412-416`; `FinancialApiService.kt:334` | VERIFICADO LOCAL |
| E034 | GET | `/recurring-payments/{recurringPaymentId}` | Sí | `memoria.md:412-416`; `FinancialApiService.kt:175`; `FinancialRepository.kt:419`; `RecurringPaymentsViewModel.kt:204` | IMPLEMENTADO LOCAL · SIN UI |
| E035 | PATCH | `/recurring-payments/{recurringPaymentId}` | Sí | `memoria.md:412-416`; `FinancialApiService.kt:341` | VERIFICADO LOCAL |
| E036 | DELETE | `/recurring-payments/{recurringPaymentId}` | Sí | `memoria.md:412-416`; `FinancialApiService.kt:349` | VERIFICADO LOCAL |
| E037 | POST | `/recurring-payments/{recurringPaymentId}/payments` | Sí | `memoria.md:422-426`; `FinancialApiService.kt:384` | VERIFICADO LOCAL |
| E038 | GET | `/goals` | Sí | `memoria.md:432-436`; `FinancialApiService.kt:355` | VERIFICADO LOCAL |
| E039 | POST | `/goals` | Sí | `memoria.md:432-436`; `FinancialApiService.kt:363` | VERIFICADO LOCAL |
| E040 | GET | `/goals/{goalId}` | Sí | `memoria.md:432-436` | VERIFICADO LOCAL |
| E041 | PATCH | `/goals/{goalId}` | Sí | `memoria.md:1018-1019`; `V602ContractShapeTest.kt` | VERIFICADO LOCAL |
| E042 | DELETE | `/goals/{goalId}` | Sí | `FinancialApiService.kt:392` | VERIFICADO LOCAL |
| E043 | POST | `/goal-contributions/preview` | Sí | `memoria.md:1139-1157`; `FinancialApiService.kt:398` | VERIFICADO LOCAL |
| E044 | POST | `/goal-contributions` | Sí | `memoria.md:1139-1157`; `FinancialApiService.kt:404` | VERIFICADO LOCAL |
| E045 | GET | `/goal-contributions` | Sí | `FinancialApiService.kt:411` | VERIFICADO LOCAL |
| E046 | GET | `/goal-contributions/{contributionId}` | Sí | `FinancialApiService.kt:422` | VERIFICADO LOCAL |
| E047 | POST | `/goal-contributions/{contributionId}/reverse` | Sí | `FinancialApiService.kt:428` | VERIFICADO LOCAL |
| E048 | GET | `/budgets` | Sí | `memoria.md:1044-1046`; `FinancialApiService.kt:436` | VERIFICADO LOCAL |
| E049 | PUT | `/budgets` | Sí | `memoria.md:1044-1046`; `FinancialApiService.kt:444` | VERIFICADO LOCAL |
| E050 | GET | `/budgets/usage` | Sí | `FinancialApiService.kt:451` | VERIFICADO LOCAL |
| E051 | GET | `/dashboard` | Sí | `memoria.md:1160-1173`; `FinancialApiService.kt:457` | VERIFICADO LOCAL |
| E052 | GET | `/analytics/insights` | Sí | `memoria.md:999`; `FinancialApiService.kt:465` | VERIFICADO LOCAL |
| E053 | GET | `/analytics/categories` | Sí | `memoria.md:999`; `FinancialApiService.kt:471` | VERIFICADO LOCAL |
| E054 | GET | `/analytics/spending-patterns` | Sí | `FinancialDtos.kt:538`; `FinancialApiService.kt:477` | VERIFICADO LOCAL |
| E055 | GET | `/analytics/recommendations` | Sí | `memoria.md:999`; `FinancialApiService.kt:483` | VERIFICADO LOCAL |
| E056 | GET | `/analytics/savings-streak` | Sí | `FinancialDtos.kt:580`; `FinancialApiService.kt:489` | VERIFICADO LOCAL |
| E057 | GET | `/notification-preferences` | Sí | `memoria.md:999`; `FinancialApiService.kt:494` | VERIFICADO LOCAL |
| E058 | PUT | `/notification-preferences` | Sí | `memoria.md:1044-1046`; `FinancialApiService.kt:499` | VERIFICADO LOCAL |
| E059 | POST | `/devices/push-tokens` | Sí | `memoria.md:1115-1137`; `FinancialApiService.kt:506` | VERIFICADO LOCAL |
| E060 | DELETE | `/devices/push-tokens/{deviceRegistrationId}` | Sí | `memoria.md:1115-1137`; `FinancialApiService.kt:513` | VERIFICADO LOCAL |
| E061 | GET | `/notifications` | Sí | `memoria.md:999`; `FinancialApiService.kt:519` | VERIFICADO LOCAL |
| E062 | PATCH | `/notifications/{notificationId}/read` | Sí | `FinancialApiService.kt:528` | VERIFICADO LOCAL |
| E063 | POST | `/notifications/read-all` | Sí | `memoria.md:1018-1019`; `FinancialApiService.kt:534` | VERIFICADO LOCAL |
| E064 | GET | `/reminders` | Sí | `memoria.md:999`; `FinancialApiService.kt:539` | VERIFICADO LOCAL |
| E065 | POST | `/reminders` | Sí | `RemindersScreen.kt:157`; `FinancialApiService.kt:547` | VERIFICADO LOCAL |
| E066 | PATCH | `/reminders/{reminderId}` | Sí | `RemindersViewModel.kt:100`; `FinancialApiService.kt:554` | VERIFICADO LOCAL |
| E067 | DELETE | `/reminders/{reminderId}` | Sí | `RemindersViewModel.kt:127`; `FinancialApiService.kt:562` | VERIFICADO LOCAL |
| E068 | GET | `/users/me/preferences` | Sí | Guía oleada 1:33; `memoria.md:965-970` | VERIFICADO LOCAL |
| E069 | PATCH | `/users/me/preferences` | Sí | Guía oleada 1:34; `FinancialApiService.kt:278` | VERIFICADO LOCAL |
| E070 | GET | `/help/faq` | No | Guía oleada 1:35; `memoria.md:1189` | VERIFICADO LOCAL |
| E071 | GET | `/education/tips` | No | Guía oleada 1:36; `memoria.md:1189` | VERIFICADO LOCAL |
| E072 | GET | `/health/live` | No | `432-Diagnostico-Salud`; `FinancialApiService.kt:568` | VERIFICADO LOCAL |
| E073 | GET | `/health/ready` | No | `432-Diagnostico-Salud`; `FinancialApiService.kt:571` | VERIFICADO LOCAL |
| E074 | GET | `/demo/bootstrap` | Sí | `430-Modo-Sandbox-Demo`; `memoria.md:1201`; `FinancialApiService.kt:574` | VERIFICADO LOCAL |
| E075 | POST | `/voice/parse` | Sí | `memoria.md:1159-1173`; `FinancialApiService.kt:579` | VERIFICADO LOCAL |

## Pendientes transversales
- Ratificación de Backend Go de catálogo canónico, códigos de error y formatos de `details`/`traceId`.
- E029, E030 y E034 tienen método Retrofit y repository local, pero no pantalla dedicada verificada; no se inventó UI.
- Ninguna fila implica prueba contra entorno real ni aceptación de publicación.
