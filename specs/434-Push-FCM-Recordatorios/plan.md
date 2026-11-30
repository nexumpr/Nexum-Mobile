---
project: Nexum-Mobile
unit: 434-Push-FCM-Recordatorios
kind: technical-architecture-plan
version: 1.0.0
status: implemented
implementation: completed
---

# PLAN — Push FCM y acceso a recordatorios

## Estrategia técnica
Usar el BoM de Firebase para fijar una versión compatible de `firebase-messaging`. Aplicar el plugin `google-services` solo cuando exista `app/google-services.json`, de modo que debug/CI sin configuración Firebase siga compilando. La obtención de token y el permiso de notificaciones se gestionan al entrar al shell autenticado; el servicio FCM cubre la rotación del token. El registro remoto reutiliza E059 y el borrado E060 permanece antes de E004.

## Orden de trabajo
| Paso | Acción | Requisito rector |
| --- | --- | --- |
| **N434-P01** | Declarar dependencias y manifiesto con permiso y servicio FCM. | M434-R01, M434-R03 |
| **N434-P02** | Implementar servicio y registro controlado de token con permiso no bloqueante. | M434-R02, M434-R03 |
| **N434-P03** | Conectar acceso a recordatorios desde Ajustes y conservar orden de logout. | M434-R04, M434-R05 |
| **N434-P04** | Ejecutar validación y documentar evidencia/limitaciones. | M434-R06 |

## Dependencias y decisiones
- Requiere unidades listadas en `spec.md`.
- No crear credenciales Firebase ni configurar proyectos externos.
- No introducir rutas HTTP ni DTOs nuevos: E059/E060 ya están implementados.
- No introducir Docker ni servicios de costo.

## Estrategia de pruebas
- **Unitarias:** ejecutar la suite V6.0.2 existente, con énfasis en `V605LogoutLifecycleTest`.
- **Compilación:** `assembleDebug` y `assembleDebugAndroidTest`.
- **Estático:** `lintDebug`.
- **Instrumentadas:** `connectedDebugAndroidTest` solo con dispositivo autorizado; si no hay dispositivo o está `unauthorized`, registrar `NO EJECUTADO`.
- **Datos:** tokens y mensajes sintéticos; nunca credenciales ni datos financieros reales.

## Riesgos
- Firebase sin `google-services.json`: degradación controlada, sin afirmar éxito de registro.
- Permiso denegado: la app sigue utilizable y no se envía token.
- Entrega real de push no verificable sin proyecto Firebase/dispositivo.

## Operación y reversibilidad
Los cambios se limitan a los archivos listados en `task.md`. Revertir mediante diff inverso de esos archivos y eliminar los nuevos si falla la validación. No reset, push, merge ni despliegue.
