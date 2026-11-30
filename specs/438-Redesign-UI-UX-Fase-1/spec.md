---
project: Nexum-Mobile
unit: 438-Redesign-UI-UX-Fase-1
kind: technical-architecture-spec
version: 1.0.0
status: implementada_y_probada
implementation: mandato_explicito
verification: complete
deployment: none
---

# SPEC — Rediseño UI/UX Fase 1

## Propósito
Alinear la jerarquía visual de las pantallas principales con una estética metálica oscura y neón, mejorar la legibilidad en anchos de 360dp–412dp y unificar el comportamiento de temas claro/oscuro sin alterar lógica financiera, contratos E001–E075, estados/intents/effects de ViewModel ni los FABs globales existentes.

## Lugar en el plan SDD
- Depende de `030-di-navegacion-ui`, `070-permisos-privacidad-accesibilidad`, `080-pruebas-mvi-compose`, `240-Perfil-Usuario`, `250-Editar-Perfil`, `330-Pagos-Recurrentes`, `350-Metas-Ahorro`, `435-Hardening-DevSecOps`, `436-Matriz-Evidencia-V602` y `437-Remediacion-OWASP-A05-M8-y-Hardening`.
- La evidencia de las dependencias precede a esta unidad en `memoria.md` §§37, 40, 41, 64–68 y en `specs/README.md`.

## Alcance permitido
- Reorganizar composables y parámetros de UI únicamente: shell, Home, Analytics, Pagos Recurrentes, Metas, Perfil, Ajustes, Movimientos, Presupuestos y componentes de tema.
- Pasar valores ya presentes en ViewModels existentes (`profileState.displayName`, `profileState.emailVerified`, `settingsState.demoScope`, `analyticsState.savingsStreak`) como parámetros de composable; no añadir campos, intents ni effects.
- Eliminar Ajustes de la barra inferior y abrirlo desde un icono en la cabecera de Home.
- Añadir selector visual de periodo que envíe el intent existente `AnalyticsIntent.PeriodChanged`.
- Añadir dos accesos rápidos en Home que reutilicen el overlay de voz existente y el diálogo manual existente en Movimientos mediante estado local de UI.
- Añadir una animación local del puerquito al recibir `GoalsEffect.ContributionCommitted`, ya emitido por `GoalsViewModel`.
- Corregir los pesos horizontales de las tarjetas de pago recurrente para impedir saltos de palabra en el título y en `EXPENSE • monthly`.
- Ocultar el UUID en Perfil, convertir “Configuración y Preferencias” en acordeón colapsado por defecto y mover “Exportar Mis Datos (E020)” al final de la pantalla.
- Sustituir colores literales por tokens de `MaterialTheme` de forma coherente en claro y oscuro.
- Crear verificaciones y documentar evidencia real.

## Exclusiones explícitas
- No modificar endpoints, DTOs, repositorios, contratos E001–E075, validaciones de negocio ni ViewModels.
- No modificar el comportamiento ni la composición visual de los FABs globales de notificaciones y voz.
- No eliminar acciones existentes de Perfil/Ajustes ni pantallas o datos financieros.
- No introducir dependencias Gradle, permisos Android, assets binarios, datos personales reales, secretos, commit, push, merge ni despliegue.
- No afirmar verificación visual en dispositivo sin ejecutarla.

## Requisitos y criterios verificables
| ID | Requisito obligatorio | Aceptación mínima |
| --- | --- | --- |
| **N438-R01** | Navegación y FABs. | `MainTab.Settings` desaparece de `tabs` en `NavigationBar`; el icono de Home abre `MainTab.Settings`; el overlay de FABs globales conserva notificaciones y voz con el mismo comportamiento. |
| **N438-R02** | Home rediseñado. | Desaparecen el viewfinder y el título técnico; aparecen saludo, badge `V6`, estado de cuenta, modo demo, racha, icono de Ajustes y dos tarjetas de acceso rápido funcionales; el contenido usa scroll para no cortar texto. |
| **N438-R03** | Analytics. | La racha se elimina de Analytics; existe un selector interactivo de periodo conectado a `AnalyticsIntent.PeriodChanged`; E053/E055 siguen presentes. |
| **N438-R04** | Pagos recurrentes. | El título no solapa el rail de FABs y cada tarjeta reparte pesos de forma que `payment.name` y `TYPE • frequency` no partan palabras en dos líneas en 360dp. |
| **N438-R05** | Metas. | Tras `ContributionCommitted` se muestra una animación local del puerquito sin nuevo estado en ViewModel y sin alterar el diálogo E043/E044. |
| **N438-R06** | Perfil. | No se muestra el UUID; la tarjeta de preferencias está colapsada por defecto y se expande/cierra; “Exportar Mis Datos (E020)” aparece al final y conserva su intent. |
| **N438-R07** | Tema y legibilidad. | Los textos y fondos usan `colorScheme`/tokens; no quedan `Color.White` sobre superficies claras en las pantallas del alcance; botones y diálogos conservan contraste. |
| **N438-R08** | Verificación y trazabilidad. | `assembleDebug`, `testDebugUnitTest`, `lintDebug` y `git diff --check` ejecutados con resultados reales; tríada y `memoria.md` §69 actualizados; sin commit/push. |

## Escenarios de prueba y evidencia
- En 360dp y 412dp, Home muestra cabecera, tarjetas y accesos rápidos sin recortes ni solape con FABs superiores.
- El acceso “Registrar por voz” abre el mismo overlay que el FAB; “Agregar gasto” navega a Movimientos y abre el diálogo manual existente.
- En Analytics, cambiar el periodo dispara `PeriodChanged` y la racha ya no aparece allí.
- En Pagos Recurrentes, nombres largos sintéticos y `EXPENSE • monthly` permanecen en una línea o parten por espacio semántico, nunca por carácter, dentro de la tarjeta.
- En Metas, una aportación confirmada sintética activa la animación; no hay nuevo campo de estado en `GoalsUiState`.
- En Perfil, no existe el literal “ID de Usuario”; el acordeón está cerrado en el estado inicial; el botón E020 es el último elemento.
- En claro y oscuro, los textos de tarjetas y diálogos son legibles y usan tokens del tema.

## Riesgos / bloqueos
- El saludo y el modo usan estado de otros ViewModels ya existentes; si aún no se cargan, muestran valores neutros sin inventar datos.
- Cargar Analytics desde Home puede adelantar llamadas ya modeladas en `AnalyticsViewModel`; no cambia contratos ni intents.
- El acordeón de Perfil usa estado local de Compose; no persiste tras recomposición completa ni cambia MVI.
- La verificación visual automatizada depende de dispositivo/emulador; si no está disponible se registra `NO EJECUTADO` y no se afirma aprobación visual.

## Criterio de salida
- Tareas `N438-T01..T09` verificadas o explícitamente pendientes, con evidencia en `memoria.md` §69.
- Sin commit, push, merge ni despliegue.
