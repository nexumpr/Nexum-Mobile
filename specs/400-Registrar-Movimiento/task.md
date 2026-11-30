---
project: Nexum-Mobile
unit: 400-Registrar-Movimiento
kind: implementation-tasks
version: 1.0.0
status: ready
implementation: only_on_explicit_request
---

# TASK — Registro de Movimiento (Gasto Realizado) (Create Movement)

**Estado:** Lote 7 ejecutado y verificado el 2026-11-28. Las tareas N400-T01…T06 de Fase A se conservan sin marcar porque el mandato V6.0.2 redefinió tipos y alcance de voz; ver sección Lote 7.

**Dependencias:** [`390-Listar-Movimientos`](../390-Listar-Movimientos/spec.md), [`340-Catalogo-Categorias`](../340-Catalogo-Categorias/spec.md), [`380-Resumen-Financiero`](../380-Resumen-Financiero/spec.md), [`140-Login`](../140-Login/spec.md), [`150-Refresh-Token`](../150-Refresh-Token/spec.md), [`030-di-navegacion-ui`](../030-di-navegacion-ui/spec.md), [`040-cliente-http-contratos`](../040-cliente-http-contratos/spec.md). **Regla:** no implementar código hasta recibir mandato explícito «implementa specs/400-Registrar-Movimiento».

## Actividades verificables
- [ ] **N400-T01 — Crear los modelos del contrato NEXUM-E028 (`CreateMovementRequest`, `CreateMovementResponse`, `MovementDraft`, `RegisteredMovement`) y `MovementInputValidator`.**
  - **Requisito:** `M400-R02` · **Plan:** `N400-P01`.
  - **Aceptación:** Modelos inmutables; importes como `String`; validador con `BigDecimal` que exige importe mayor que cero, dos decimales y tipo `ant`/`fixed`; sin `Float`/`Double`.
  - **Pruebas:** Pruebas unitarias de serialización y validación en `./gradlew testDebugUnitTest`; `./gradlew assembleDebug`.
  - **Evidencia a registrar:** archivos creados, comandos, salida real, fecha y limitaciones.

- [ ] **N400-T02 — Ampliar `AuthApi` y `AuthRepository` con el alta y la `Idempotency-Key`.**
  - **Requisito:** `M400-R02`, `M400-R04` · **Plan:** `N400-P02`.
  - **Aceptación:** `suspend fun createMovement(accessToken, request, idempotencyKey): CreateMovementResponse` en `AuthApi` y `suspend fun createMovement(draft, idempotencyKey): AuthResult<RegisteredMovement>` en `AuthRepository`; sin `userId`; `409` y error estándar con `traceId`.
  - **Pruebas:** `./gradlew testDebugUnitTest`; `./gradlew assembleDebug`.
  - **Evidencia a registrar:** diff de interfaces, salida real de compilación y limitaciones.

- [ ] **N400-T03 — Implementar simulación en `MockAuthApi`.**
  - **Requisito:** `M400-R05` · **Plan:** `N400-P03`.
  - **Aceptación:** Retardo de 300–700 ms; validación de importe y tipo; `201` con `movementId`, `record` y `updatedSummary`; deduplicación por `Idempotency-Key`; centinelas `net@error.test` y `rule_error_movement`.
  - **Pruebas:** Pruebas unitarias en `MockAuthApiTest`.
  - **Evidencia a registrar:** casos de prueba ejecutados, salida real, fecha y limitaciones.

- [ ] **N400-T04 — Construir `RegisterMovementViewModel` MVI con validación, voz y conservación del borrador.**
  - **Requisito:** `M400-R01`, `M400-R03`, `M400-R04` · **Plan:** `N400-P04`.
  - **Aceptación:** Reducer con cambios de campo, `ApplyVoiceDraft`, `Save`, `Retry`, `DismissError` y `ConsumeRegistered`; doble toque controlado; llave estable durante reintentos; error no finge éxito.
  - **Pruebas:** Pruebas unitarias en `RegisterMovementViewModelTest` con `kotlinx-coroutines-test`.
  - **Evidencia a registrar:** pruebas de ViewModel ejecutadas, salida real, fecha y limitaciones.

- [ ] **N400-T05 — Integrar el formulario "Agregar gasto" y la confirmación por voz en Compose con Material 3.**
  - **Requisito:** `M400-R01`, `M400-R03` · **Plan:** `N400-P05`.
  - **Aceptación:** Concepto, importe con teclado decimal, selector de categoría, tipo Hormiga/Obligatorio, fecha del evento, errores por campo, botón con progreso y confirmación; la ruta de voz precarga la propuesta y no crea recurrencia.
  - **Pruebas:** Revisión de componentes Compose; `./gradlew assembleDebug`.
  - **Evidencia a registrar:** archivos de UI modificados, salida real y limitaciones.

- [ ] **N400-T06 — Añadir suite completa de pruebas unitarias de registro de movimiento.**
  - **Requisito:** `M400-R01`…`M400-R06` · **Plan:** `N400-P06`.
  - **Aceptación:** Cobertura de alta manual, propuesta de voz, `"0.00"`/`"-5.00"`/`"10.5"`, doble toque, idempotencia en reintento, `400`/`401`/`403`/`404`/`409`/`422`/`429`/`500` y sin conexión.
  - **Pruebas:** `./gradlew testDebugUnitTest`; `./gradlew lintDebug`.
  - **Evidencia a registrar:** reporte de pruebas unitarias, conteo total de tests, salida real, fecha y limitaciones.

## Cierre y evidencia
- **Fase A (documental):** especificación, plan técnico y actividades creadas. **Ninguna tarea implementada ni ejecutada en esta fase.**
- **Fase B (pendiente de mandato explícito):** requerirá orden humana expresa para modificar archivos `.kt`, ejecutar pruebas Gradle y registrar evidencia en `memoria.md`.
- No alterar código de producción, no realizar push ni despliegues en esta fase.

## Flujo de voz E075 y alta confirmada E028 — Lote 7 (2026-11-28)
- **Mandato:** humano autorizó únicamente este lote para alinear `E075` y `E028` con V6.0.2 §2/§4. El mandato prevalece sobre la exclusión documental de captura de voz y sobre el tipo `ant`/`fixed` de Fase A: ahora se usan `expense`, `income` y `saving`.
- [x] **N400-T07 — Validar la entrada de texto local para E075.**
  - **Requisito:** `M400-R01`, `M400-R06` · **Plan:** `N400-P05`.
  - **Aceptación:** `VoiceTextValidator` exige texto `trimmed` de 1–500 caracteres antes de invocar `parseVoice`; `MainAppShell` envía `locale = "es-MX"`; el contrato existente usa `@Body VoiceParseRequest`, sin audio ni `@Multipart`. Con `RECORD_AUDIO` denegado o ausente, el campo manual permanece habilitado y no se agrega el permiso al manifiesto.
  - **Pruebas:** `V607VoiceMovementFlowTest.textoDeVozSeValidaRecortadoYHasta500Caracteres`, `voiceParseDeserializaContratoE075` y `fuentesGarantizanTextoLocalSinMultipartYConfirmacionHumana`.
  - **Evidencia:** `.\gradlew.bat testDebugUnitTest` → BUILD SUCCESSFUL; 386 tests, 0 fallos, 0 errores.
- [x] **N400-T08 — Precarregar revisión editable sin crear movimiento automáticamente.**
  - **Requisito:** `M400-R01`, `M400-R03` · **Plan:** `N400-P04`.
  - **Aceptación:** `ApplyVoiceDraft` precarga descripción, monto decimal exacto, moneda `MXN`, tipo (`expense`/`income`/`saving`), `categoryId` activo del catálogo E022 y `occurredAt` RFC3339 UTC. `intent = unknown`, `requiresConfirmation = false`, moneda distinta o monto `"0.00"` muestran aviso y bloquean la confirmación hasta corrección manual. Ninguna ruta de parseo llama a E028.
  - **Pruebas:** `V607VoiceMovementFlowTest.applyVoiceDraftPrecargaFormularioSinDispararE028` e `intencionDesconocidaOMontoCeroPideCorreccionManual`.
  - **Evidencia:** `.\gradlew.bat assembleDebug` → BUILD SUCCESSFUL en 37s.
- [x] **N400-T09 — Crear movimiento solo por confirmación explícita con una clave de idempotencia.**
  - **Requisito:** `M400-R02`, `M400-R04` · **Plan:** `N400-P02`.
  - **Aceptación:** `RegisterMovementIntent.Save` y `MovementsListIntent.RetryCreateMovement` envían `CreateMovementOleada2Request` con importe `String` y `Idempotency-Key` UUID; la misma clave se reutiliza ante fallo de red de la misma carga, se consume tras éxito y se renueva al modificar el borrador.
  - **Pruebas:** `V607VoiceMovementFlowTest.confirmacionExplicitaReutilizaClaveYGeneraOtraTrasExito` y `movimientosValidaDecimalYCategoriaYReutilizaClaveEnReintentos`.
  - **Evidencia:** UUID validado por cadenas estables en pruebas; no se expone en estado ni en logs.
- [x] **N400-T10 — Refrescar listado y agregados tras confirmación servidora.**
  - **Requisito:** `M400-R02`, `M400-R04` · **Plan:** `N400-P03`.
  - **Aceptación:** tras `AuthResult.Success` se emiten `MovementRegistered` y `CloseReview`, se recargan E027 (`getMovementsOleada2`), E026 (`getFinancialSummaryOleada3`), E051 (`getInsights`) y E050 (`getDashboard`). `MainAppShell` además recarga los ViewModels de movimientos, resumen y analítica.
  - **Pruebas:** `V607VoiceMovementFlowTest.confirmacionExitosaRefrescaListadosYAgregadosYEmiteEfectos`.
  - **Evidencia:** `.\gradlew.bat lintDebug` → BUILD SUCCESSFUL en 4m 53s; SARIF sin `"level": "error"`.
- [x] **N400-T11 — Registrar evidencia global del lote sin subir cambios.**
  - **Requisito:** `M400-R06` · **Plan:** `N400-P06`.
  - **Aceptación:** `git status` y `git diff --stat` ejecutados; evidencia en `memoria.md` §62; sin `git commit`, `git push`, merge ni despliegue.
  - **Evidencia:** rama `developer` sin cambios staged; 40 archivos modificados y 8 archivos sin seguimiento; `git diff --stat` reporta 2609 inserciones y 434 borrados en archivos rastreados (no incluye el nuevo `V607VoiceMovementFlowTest.kt`).
- **Cierre del Lote 7:** comandos ejecutados `.\gradlew.bat testDebugUnitTest`, `.\gradlew.bat assembleDebug`, `.\gradlew.bat lintDebug`, `git status`, `git diff --stat` y `git diff --check`; 386 tests, 0 fallos, 0 errores; SARIF sin errores; `git diff --check` sin errores de whitespace, solo avisos CRLF. No se probó backend real, HTTP 201 caja negra, Compose instrumentado ni micrófono en dispositivo. No se avanzó a otra unidad; no se realizó commit, push, merge ni despliegue.
