# Evidencia Paso 6 — pruebas reales desde Android (parcial)

Entorno: Samsung SM-S918B, Android 17 (SDK 37), app `com.nexum.nexum` (debug), backend productivo vía CloudFront, cuenta de pruebas desechable (sin credenciales en este documento). Fecha: 2026-12-02/03.
Estados: PASS_PRODUCTIVO_DESDE_ANDROID (probado por la UI real en el teléfono), PASS_HTTP_LOCAL, PASS_INSTRUMENTADO, PENDIENTE (no probado aún), BLOQUEADO (impedimento externo), FAIL.
Este archivo NO sustituye `matriz_evidencia_E001_E075.md` (cuyos tokens valida DevSecOpsHardeningTest); la complementa.

| Operación | Estado | Observación |
|---|---|---|
| E001 registro | PASS_PRODUCTIVO_DESDE_ANDROID | Cuenta creada desde el formulario real |
| E002 login | PASS_PRODUCTIVO_DESDE_ANDROID | |
| E003 refresh | PASS_PRODUCTIVO_DESDE_ANDROID | Corregido: enviaba sessionId como deviceId (401). Tras el arreglo, refresh OK en arranque en frío |
| E004 logout | PENDIENTE | |
| E005–E007 recuperar/cambiar contraseña | PENDIENTE | Requieren contraseña/correo del humano |
| E008 sesiones activas | PASS_PRODUCTIVO_DESDE_ANDROID | Lista 3 sesiones |
| E009 revocar sesión | PASS_PRODUCTIVO_DESDE_ANDROID | Sesión pasa a "Revocada" |
| E010 solicitar verificación | PASS_PRODUCTIVO_DESDE_ANDROID | "Solicitud aceptada", correo recibido |
| E011 confirmar verificación | PASS_PRODUCTIVO_DESDE_ANDROID | Perfil pasa a "Verificado" (tras corregir recarga del perfil) |
| E012 perfil | PASS_PRODUCTIVO_DESDE_ANDROID | |
| E013 editar perfil | PASS_PRODUCTIVO_DESDE_ANDROID | |
| E014 eliminar cuenta | PENDIENTE | Última operación; requiere confirmación independiente |
| E015 aviso de privacidad | PASS_PRODUCTIVO_DESDE_ANDROID | Corregido cierre (NPE): el DTO no seguía el contrato (effectiveAt/text/content) |
| E016–E017 consentimientos | PENDIENTE | Export muestra 2 consentimientos registrados |
| E018–E019 onboarding | PENDIENTE | |
| E020 exportación | PASS_PRODUCTIVO_DESDE_ANDROID | 19 movimientos, 2 metas, 2 consentimientos |
| E021 bootstrap | PENDIENTE | |
| E022 categorías | PASS_PRODUCTIVO_DESDE_ANDROID | Catálogo usado por los formularios |
| E023 frecuencias | PASS_PRODUCTIVO_DESDE_ANDROID | Chips de frecuencia del registro |
| E024–E025 ingreso habitual | PASS_PRODUCTIVO_DESDE_ANDROID | "Ingreso habitual configurado" en Home |
| E026 resumen | PASS_PRODUCTIVO_DESDE_ANDROID | Saldo cuadra con los movimientos |
| E027–E028 movimientos crear/listar | PASS_PRODUCTIVO_DESDE_ANDROID | 14 gastos, 1 ingreso, 1 por voz |
| E029–E031 detalle/editar/eliminar movimiento | PENDIENTE | |
| E032–E036 recurrentes | PASS_PRODUCTIVO_DESDE_ANDROID (crear/listar) | Editar/eliminar PENDIENTE |
| E037 registrar pago | PASS_PRODUCTIVO_DESDE_ANDROID | Crea movimiento y actualiza saldo. El backend NO avanzó `nextDueDate` en la lista (observación de backend, sin confirmar causa) |
| E038–E045 metas crear/listar/aportar/preview/repartida/historial | PASS_PRODUCTIVO_DESDE_ANDROID | |
| E046 detalle de meta | PASS_PRODUCTIVO_DESDE_ANDROID | Diálogo con datos del servidor |
| E047 reversión | PASS_PRODUCTIVO_DESDE_ANDROID | Saldo de la meta corregido |
| Editar/eliminar meta | PENDIENTE | |
| E048–E050 presupuestos crear/listar/consumo | PASS_PRODUCTIVO_DESDE_ANDROID | Comida 154.1 % excedido; total 3,811.50 |
| E051 dashboard | PASS_PRODUCTIVO_DESDE_ANDROID | Home con racha y mascota |
| E052 insights | PASS_PRODUCTIVO_DESDE_ANDROID | Hallazgo del servidor "modelo analytics-v1"; texto basado en 1 registro (proyección desactualizada, revisar) |
| E053 categorías | PASS_PRODUCTIVO_DESDE_ANDROID | |
| E054 patrones / E055 recomendaciones | PENDIENTE | No se observaron en pantalla; falta más historial |
| E056 racha | PASS_PRODUCTIVO_DESDE_ANDROID | |
| E057–E058 preferencias de notificación | PASS_PRODUCTIVO_DESDE_ANDROID | Lectura y activación de push |
| E059–E060 FCM registrar/revocar | PENDIENTE | Permiso Android concedido; registro de token no verificado |
| E059 registro push | PASS_PRODUCTIVO_DESDE_ANDROID | Token FCM obtenido y registrado (backend acepta) |
| E061–E063 bandeja | PASS_PRODUCTIVO_DESDE_ANDROID | Push de recordatorio recibido en la barra; aparece en bandeja; marcar leída OK; tocar el push abre la app. Un gasto que excede presupuesto no genera push (el backend solo emite push desde el planificador de recordatorios) |
| E064–E067 recordatorios | PASS_PRODUCTIVO_DESDE_ANDROID | Crear/listar/eliminar con confirmación |
| E068 preferencias de usuario | PASS_PRODUCTIVO_DESDE_ANDROID | Guardar perfil/idioma/zona |
| E069 ayuda/FAQ | PASS_PRODUCTIVO_DESDE_ANDROID | |
| E070 educación | PASS_PRODUCTIVO_DESDE_ANDROID | FAQ/ayuda carga |
| E071 health live | PASS_HTTP_LOCAL | HTTP 200 al inicio del Paso 6 |
| E072 health ready / E073 demo / E074 | PENDIENTE | |
| E075 voz | PASS_PRODUCTIVO_DESDE_ANDROID | Interpretó 250.00 MXN, categoría elegida por la persona, confirmación obligatoria |

## Pruebas automáticas
- `assembleDebug testDebugUnitTest assembleDebugAndroidTest lintDebug`: exit 0.
- Instrumentadas (9 con V603 ejecutada por error al excluirla con paquete equivocado; limpió la sesión y se re-inició sesión): PASS_INSTRUMENTADO. Antes 7 (Espresso 3.5.1 fallaba en Android 17 con `InputManager.getInstance`; subido a 3.7.0). V603 contiene `clear` de sesión: excluir con `-e notClass mx.nexum.app.V603KeystoreHardwareInstrumentedTest`.

## Defectos corregidos
Sesión no persistía (refresh 401 + sin restauración); cierre en Aviso de Privacidad (DTO ≠ contrato); perfil sin refrescar tras verificar correo; Notificaciones sin scroll; importes inválidos mostrados como 0; enlaces del registro recortados; categorías sin autoselección; reminders con hora elegida; diálogos adaptativos.

## Verificaciones adicionales (cierre)
- E029–E031 movimiento: detalle, edición y eliminación OK; saldo recalculado. Edición de pago recurrente, meta y presupuesto OK.
- Cambio de cuenta (tenis ↔ leobarrera): corregida fuga de estado entre sesiones (ViewModels por sesión); verificado sin mezcla.
- Modo oscuro: Home, Metas y Movimientos legibles (contraste OK).
- Observaciones backend: `nextDueDate` del recurrente no avanza tras registrar el pago; Home Ahorro (1,000) vs Metas ahorrado (1,500) por periodo/reversas sin confirmar.
- NO EJECUTADO: pérdida de conexión (modo avión es ajuste general del equipo), E005–E007, E014, E016–E019, E054/E055 (sin historial suficiente), E060 y modo demo (cierre final).

## Cierre de cuenta de prueba
- E005 solicitar recuperación, E006 restablecer con código del correo y E007 cambiar contraseña desde Ajustes: PASS_PRODUCTIVO_DESDE_ANDROID (contraseñas y código escritos por la persona; no se registran).
- Ingreso real de 1,200.00: Home actualizó ingresos (7,500 → 8,700) y saldo neto; lista con signo + y color correcto.
- Voz E075: transcripción real 'tacos $50' → 50.00 MXN detectado; categoría y confirmación manuales; gasto guardado.
- Push de recordatorio: recibido en barra y bandeja (E059–E063).
- E014 eliminar cuenta: la app aceptó la solicitud (frase fija DELETE_MY_ACCOUNT + contraseña escrita por la persona) y volvió al Login. Confirmado por la persona en DynamoDB: escaneo con email igual a la cuenta devolvió 0 elementos (1,614 escaneados). Observación: el Login queda con correo y contraseña precargados tras restablecer/eliminar.
- E072/E073 modo demo: PASS_PRODUCTIVO_DESDE_ANDROID. 'Ver Demo' desde el Login muestra datos sintéticos (Hola, Invitado; saldo 8,500.00), pestañas Movimientos/Metas/Análisis con modelo synthetic-demo-1; registrar un movimiento muestra 'Modo demostración activo: las operaciones financieras están deshabilitadas'; 'Salir de Demo' vuelve al Login.
- Veredicto: NO APTO PARA PR hasta resolver pendientes: E016-E019, E054/E055 (sin historial), E021, pérdida de conexión; observaciones de backend (nextDueDate, ahorro Home vs Metas) y Login con campos precargados tras restablecer/eliminar.

## Análisis: selector de mes, historial sintético y recomendaciones (SM-S918B, cuenta de pruebas)

- **Selector**: ventana fija de los 3 últimos meses reales (ya no se desplaza con el mes elegido), "Elegir otro mes" (año + mes en español, meses futuros deshabilitados), "Volver al mes actual", etiqueta del mes elegido. Verificado: mes anterior, otro año (Mar 2025 → estado vacío), volver al actual, cambios rápidos Oct/Nov/Dic/Nov (queda Nov con sus datos).
- **Sin bucles**: la carga solo se dispara por intención (abrir pestaña, cambiar mes, reintentar, mutación); elegir el mismo mes no recarga; al cambiar de mes se limpian los datos del mes previo.
- **Registro con fecha**: "Nuevo Movimiento" tiene calendario (hoy por defecto, sin futuro); prueba unitaria `movimientosRegistraEnLaFechaElegidaYSinFechaUsaAhora`.
- **Datos registrados desde la app** (14 gastos, todos confirmados en la lista): Café 45 (hoy), Café 48 (05/11), Café 42 (07/11), Tacos 85 (06/11), Café 55 (10/11), Café 50 (12/11), Café 47 (14/11), Tacos 90 (13/11), Comida rápida 95 (20/11), Uber 120/135/125/140 (04, 11, 18, 25/11), Transporte público 35 (08/11). Además existe "Hist Sep Supermercado" 1,800 (05/09) de una prueba previa.
- **Resultado E052–E055 (periodo 2026-11)**: patrones (comida: 8 movimientos; transporte: 5), distribución (Transporte $555.00 / Comida $512.00) y recomendación real de `kmeans-v2`: "Revisar el grupo de movimientos de comida" (grupo de 13 movimientos, mediana 85.00 MXN). Con 5 movimientos (antes de cargar más) E055 respondió sin recomendaciones y la app mostró el estado de historial insuficiente.
- **Regla del backend (solo lectura)**: con periodo `YYYY-MM` usa solo los movimientos de ese mes; mínimo 12 con importe > 0 y 2 categorías; cada grupo requiere ≥3 movimientos y ≥20 %.
- **Retirado**: `getViableAdvice()` y el bloque "Estrategia Financiera Viable" (texto fijo en el cliente).
- **Hallazgo**: a mitad de una carga larga (~18 min tras iniciar sesión) las peticiones devolvieron "credenciales inválidas o token expirado"; al reiniciar la app la sesión persistida seguía válida. Pendiente de investigar el refresco en caliente (no se tocó backend).
- Evidencia: `evidencia-paso6/analisis_recomendaciones_2026-11.png`, `evidencia-paso6/analisis_mes_sin_registros.png`. Gradle: `assembleDebug testDebugUnitTest` EXIT=0.
