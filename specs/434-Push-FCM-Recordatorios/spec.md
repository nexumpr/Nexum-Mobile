---
project: Nexum-Mobile
unit: 434-Push-FCM-Recordatorios
kind: technical-architecture-spec
version: 1.0.0
status: implemented
implementation: completed
---

# SPEC — Push FCM y acceso a recordatorios

## Propósito
Habilitar notificaciones push de Firebase Cloud Messaging sin credenciales reales en el repositorio, manteniendo el flujo manual utilizable y exponiendo la pantalla existente de recordatorios desde Ajustes.

## Lugar en el plan SDD
- **Constitución:** `.specify/memory/constitution.md` (vigente).
- **Tecnología:** Android Kotlin, Jetpack Compose, Material 3, MVI.
- **Dependencias previas:** `030-di-navegacion-ui`, `040-cliente-http-contratos`, `070-permisos-privacidad-accesibilidad`, `080-pruebas-mvi-compose`, `140-Login`, `160-Logout`.
- **Naturaleza:** integración técnica de plataforma, no funcionalidad financiera nueva.
- **Estado:** implementada y probada bajo mandato explícito; compilación, unitarias, lint, empaquetado instrumentado y 9 pruebas conectadas verificados.

## Alcance permitido
Se permiten exclusivamente dependencias Firebase, configuración condicional de `google-services`, permiso `POST_NOTIFICATIONS`, servicio FCM, registro del token mediante el contrato E059 existente, acceso desde Ajustes al overlay `reminders` y verificaciones asociadas.

## Exclusiones explícitas
No crear proyectos Firebase, credenciales, `google-services.json`, endpoints nuevos, pantallas financieras nuevas, envío de datos financieros en notificaciones,ML/IA, publicación, firma ni despliegue. No modificar repositorios ajenos.

## Requisitos y criterios verificables
| ID | Requisito obligatorio | Aceptación mínima |
| --- | --- | --- |
| **M434-R01** | El cliente debe compilar con Firebase BoM compatible y `firebase-messaging`. | `libs.versions.toml` y `app/build.gradle.kts` declaran BoM y librería; el plugin `google-services` solo se aplica si `app/google-services.json` existe. |
| **M434-R02** | Tras login válido se debe solicitar `POST_NOTIFICATIONS` en Android 13+ de forma no bloqueante y obtener el token FCM con manejo controlado de fallos. | El permiso no impide entrar a la app; `FirebaseMessaging.getInstance().token` se envuelve con `runCatching`; el token se envía únicamente mediante `NotificationsIntent.RegisterPushToken`. |
| **M434-R03** | `onNewToken` debe registrar el token vía E059 cuando exista sesión activa y `onMessageReceived` debe crear una notificación del sistema con canal en Android 8+. | Servicio declarado con `com.google.firebase.MESSAGING_EVENT`; sin tokens, credenciales ni datos financieros en logs; rotación FCM cubierta por el servicio. |
| **M434-R04** | Ajustes debe ofrecer acceso a la pantalla existente de recordatorios. | Nueva intención/efecto MVI, botón accesible y apertura del overlay `"reminders"`. |
| **M434-R05** | El cierre de sesión debe conservar el orden E060 antes de E004. | `V605LogoutLifecycleTest` y la implementación existente siguen verificando revocación de push token antes de logout local. |
| **M434-R06** | La integración no debe romper compilación, pruebas unitarias, lint ni empaquetado instrumentado. | Comandos de `runbook.md` ejecutados con resultados reales; `connectedDebugAndroidTest` marcado `NO EJECUTADO` si no hay dispositivo o si está `unauthorized`. |

## Escenarios de prueba y evidencia
- **Caso favorable:** compilación con y sin `google-services.json`; token FCM sintético registrado mediante E059; notificación del sistema con mensaje de datos sintéticos.
- **Caso de fallo:** ausencia de configuración Firebase o fallo al obtener token no detiene el login ni expone secretos.
- **Caso de permiso denegado:** el usuario continúa en la app y conserva todas las funciones manuales.
- **Regresión:** tests unitarios V6.0.2 existentes, contratos de logout y suites instrumentadas de `080` permanecen válidos.
- **Evidencia exigida:** comandos, salidas, archivos tocados, dispositivo usado si aplica y limitaciones.

## Riesgos / bloqueos
- Sin `google-services.json` no se inicializa Firebase; el código debe degradar sin fallos ni falsos éxitos.
- `firebase-messaging` incorpora dependencias de Google Play services; se documenta la versión del BoM y no se activan servicios de costo.
- No se puede comprobar entrega real de push sin proyecto Firebase y dispositivo autorizado.

## Criterio de salida de la unidad
Todas las tareas de `task.md` tienen evidencia real o quedan explícitamente pendientes; no hay cambios fuera del alcance; no se realizan commit, push, merge ni despliegue.
