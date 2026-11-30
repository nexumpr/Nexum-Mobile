---
project: Nexum-Mobile
unit: 431-Ayuda-Educacion
kind: functional-spec
version: 1.0.0
status: implementada_y_probada
implementation: only_on_explicit_request
---

# SPEC — Ayuda y Educación (E070/E071)

## Propósito
Mostrar preguntas frecuentes y consejos educativos del contrato V6.0.2 usando `GET /api/v1/help/faq` (E070) y `GET /api/v1/education/tips` (E071), sin `Authorization`, como texto plano y con estados vacíos y de error recuperables.

## Lugar en el plan SDD
- **Constitución:** [`.specify/memory/constitution.md`](../../.specify/memory/constitution.md).
- **Tecnología:** Android Kotlin, Jetpack Compose, MVI.
- **Dependencias:** `040-cliente-http-contratos`, `030-di-navegacion-ui`, `080-pruebas-mvi-compose`.
- **Unidad hermana:** `432-Diagnostico-Salud` cubre E072/E073 fuera de pantallas normales.

## Alcance permitido
- `HelpEducationViewModel` consume exclusivamente `getFaq()` y `getEducationTips()`.
- `HelpEducationScreen` renderiza `question`/`answer` y `title`/`content` con `Text`, sin HTML ni contenido inventado.
- Estados de carga, vacío, error y reintento manual.
- Pruebas sintéticas con `FixtureHttpSimulator`.

## Exclusiones explícitas
- No llamar `getHealthLive()` ni `getHealthReady()` desde esta pantalla.
- No implementar `cursor`, `limit` ni `nextCursor`; el alcance aprobado es solo `items`.
- No agregar pantallas financieras, endpoints nuevos ni dependencias de test.

## Requisitos y criterios verificables
| ID | Requisito obligatorio | Aceptación mínima |
| --- | --- | --- |
| **M431-R01** | E070 público y seguro | La petición `GET /api/v1/help/faq` no envía `Authorization` y parsea `items` con `question`/`answer` como texto. |
| **M431-R02** | E071 público y seguro | La petición `GET /api/v1/education/tips` no envía `Authorization` y parsea `items` con `title`/`content` o `text`. |
| **M431-R03** | UI MVI sin salud | El estado no contiene `HealthDto`; la pantalla no muestra la tarjeta E072/E073 ni fallbacks inventados. |
| **M431-R04** | Error recuperable | `500/503` produce error `retryable=true` con reintento manual; `400` no reintentable; ningún error provoca logout. |

## Escenarios de prueba
- `200` con `items` → listas reales visibles.
- `200` con `items: []` → listas vacías, sin FAQ/consejo fabricado.
- `500/503` → mensaje recuperable y reintento sin purga de sesión.
- `400` → error no recuperable y sesión intacta.
- Compilación y pruebas unitarias sin dependencias nuevas.

## Criterio de salida
Código, pruebas, `task.md` y evidencia en `memoria.md`; sin commit ni despliegue.
