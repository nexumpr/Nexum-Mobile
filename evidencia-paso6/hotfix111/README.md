# Hotfix 1.1.1 — evidencia física (3 dic 2026)

Entorno: Samsung SM-S918B (ADB), backend CloudFront `/api/v1`, APK debug 1.1.1, cuenta de prueba, sesión conservada durante toda la sesión de pruebas.

| Defecto | Evidencia | Resultado |
|---|---|---|
| Crash `Key was already used` en bandeja | Bandeja abierta, desplazada, marcar individual (PATCH 200) y marcar todas (E063 202 + sondeo) sin excepciones nuevas en Logcat | OK |
| E003 renovación de sesión | POST `/reminders` (E065) disparó un único `/auth/refresh` 200 y terminó con 201 sin pedir contraseña; arranque en frío vía FCM también renovó (200) y conservó sesión (`e003_log.txt`) | OK |
| Push FCM | PruebaFCM1 (app abierta), PruebaFCM2 (segundo plano), PruebaFCM3 (app retirada de recientes, sin `force-stop`): llegada a la barra Android y apertura de la bandeja al pulsar, sin duplicados | OK |

Hallazgos adicionales corregidos:
- La preferencia «Notificaciones push» estaba desactivada en la cuenta de prueba (se activó desde la UI).
- E063 devuelve 202; el sondeo era de ~0,75 s. Ahora backoff de ~10,5 s y mensaje honesto si el servidor sigue procesando.
- «Marcar leídas» se mostraba siempre; ahora solo con no leídas.
- Refresh coordinado por proceso (mutex compartido entre las tres instancias de `AuthRepositoryImpl`), sin colgar seguidores ante cancelación, y descarte de respuestas de una sesión anterior.
- Respaldo de `sessionRepository` cuando Firebase arranca el proceso antes que la UI.

Contratos afectados: E003, E059, E061, E063, E065 (sin cambios de contrato; solo cliente móvil).
Pruebas: `SessionRefreshIntegrationTest` (MockWebServer, cliente productivo): 6 casos. Suite completa: 587 pruebas, 0 fallos.
Nota: el movimiento de prueba `PruebaHotfix111` ($1.11) y los recordatorios PruebaFCM1-3 quedaron en la cuenta de prueba.
