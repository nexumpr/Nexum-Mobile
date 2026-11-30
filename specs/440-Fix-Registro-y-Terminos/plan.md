---
project: Nexum-Mobile
unit: 440-Fix-Registro-y-Terminos
kind: implementation-plan
version: 1.1.0
status: implementada_y_probada
implementation: mandato_explicito
verification: complete
deployment: none
---

# PLAN — Fix Registro y Términos

**Estado:** ejecutado y verificado; evidencia en `memoria.md` §71 y en `task.md`.  
**Dependencias:** 040, 080, 120, 130, 270 y 439; evidencia vigente en `memoria.md` §§8, 38, 41, 45, 67 y 70.

## Secuencia
1. **N440-P01 — Documentación.** Crear la tríada y alinear `specs/130-Registro-Usuario/spec.md` a V6.0.2. Cubre `N440-R01`, `N440-R03`, `N440-R06`.
2. **N440-P02 — Parser de errores.** Extender `SafeApiCall.kt` para normalizar `error.details`, `detail`, `message` y `errors`; añadir formateo saneado para UI sin cambiar `formatApiErrorDetail` ni `HttpContracts.kt`. Cubre `N440-R03`.
3. **N440-P03 — ViewModel.** Validar categoría, conservar importes como cadenas de dos decimales, usar `privacy{accepted,noticeVersion}`, aceptar `200`/`201`, esperar E002 antes de navegar y mostrar errores 400/422 saneados con `retry = false`. Cubre `N440-R01`, `N440-R03`, `N440-R08`.
4. **N440-P04 — Categoría en Compose.** Fijar el defecto `Vivienda` en `ExpenseDraft` y sustituir el `OutlinedTextField` libre por `ExposedDropdownMenuBox` con cinco categorías. Cubre `N440-R02`.
5. **N440-P05 — Términos y botón.** Ajustar texto, `weight(1f)`, `softWrap`, ausencia de recorte, altura mínima y `Spacer(24.dp)` tras `Registrarse`. Cubre `N440-R04`, `N440-R05`.
6. **N440-P06 — Pruebas.** Actualizar `RegisterViewModelTest.kt` y `HttpClientAdapterTest.kt`; crear prueba estructural de UI. Cubre `N440-R01..R05`.
7. **N440-P07 — Validaciones.** Ejecutar `assembleDebug`, `testDebugUnitTest`, `lintDebug` y `git diff --check`, registrando resultados reales o `NO EJECUTADO`. Cubre `N440-R07`.
8. **N440-P08 — Trazabilidad.** Actualizar `specs/README.md` y `memoria.md` §71; marcar solo tareas verificadas. Cubre `N440-R07`.
9. **N440-P09 — Sincronización de sesión.** Inyectar `AuthRepository` en `RegisterViewModel` desde `AuthFlow`; reutilizar `repository.login` con las credenciales del registro antes de `NavigateToApp`; proteger `SessionManager` contra la carga asíncrona inicial; cubrir fallback de E002 y actualizar `specs/130` a la decisión humana. Cubre `N440-R01`, `N440-R08`.

## Trazabilidad
| Requisito | Plan | Tarea |
| --- | --- | --- |
| N440-R01 | N440-P01, N440-P03, N440-P09 | N440-T01, N440-T03, N440-T06, N440-T09 |
| N440-R02 | N440-P04 | N440-T04, N440-T06 |
| N440-R03 | N440-P01..P03 | N440-T01..T03, N440-T06 |
| N440-R04 | N440-P05 | N440-T05, N440-T06 |
| N440-R05 | N440-P05 | N440-T05, N440-T06 |
| N440-R06 | N440-P01 | N440-T01 |
| N440-R07 | N440-P07, N440-P08 | N440-T07, N440-T08 |
| N440-R08 | N440-P03, N440-P06, N440-P09 | N440-T03, N440-T06, N440-T09 |

## Restricciones de ejecución
- Sin dependencias Gradle, permisos, assets, backend real ni datos personales.
- Sin cambios fuera de los archivos listados en la spec.
- Sin commit, push, merge, ramas, tags ni despliegue.
