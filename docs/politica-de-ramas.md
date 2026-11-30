# Política de ramas y revisión (Git Flow)

## Ramas

| Rama | Propósito | Quién escribe en ella |
|---|---|---|
| `main` | Código en producción. Cada integración dispara `cd.yml` (publicar imágenes y desplegar). | Solo por pull request desde `develop` (release). **Protegida.** |
| `develop` | Integración de las funcionalidades terminadas. | Solo por pull request desde `feature/*`. |
| `feature/<tema>` | Una funcionalidad o tarea (p. ej. `feature/docker`, `feature/cd-despliegue`). | El desarrollador; se crea desde `develop`. |

Flujo: `develop` → `feature/x` → commits → PR a `develop` → revisión + CI en verde → merge (`--no-ff`)
→ cuando `develop` está estable, PR de release `develop` → `main` → `cd.yml` despliega.

## Protección de `main`

- Requiere pull request antes de integrar (no se puede hacer push directo).
- No se permite force push ni borrar la rama.
- El CI (`ci.yml`) debe estar en verde.

## Convención de commits

Prefijos de *Conventional Commits*: `feat`, `fix`, `test`, `ci`, `cd`, `build`, `perf`, `docs`, `refactor`, `chore`.
El mensaje explica **qué** cambia y, si no es obvio, **por qué** (p. ej. `fix(ci): ejecutar SonarCloud solo en PR y main (límite del plan gratuito)`).

## Criterios de revisión de un pull request

Un PR se aprueba si cumple todo lo siguiente:

1. **CI en verde:** backend (`mvn verify` con JaCoCo ≥ 80 %), frontend (`ng test`), Docker (compose + Newman) y quality gate de SonarCloud aprobado.
2. **Pruebas:** cada regla nueva o corregida tiene su prueba; un defecto corregido se demuestra con una prueba que antes fallaba (p. ej. H-01, `PrestamoConcurrenciaIT`).
3. **Reglas de negocio:** el comportamiento coincide con RN-01 a RN-04 y con los códigos HTTP de la tabla de la API.
4. **Sin secretos:** no hay contraseñas, tokens ni `.env` en el diff; solo `.env.example`.
5. **Descripción:** el PR explica qué incluye, cómo probarlo y, si hubo, la falla encontrada y su corrección.
6. **Alcance:** un PR = un tema; no mezcla cambios no relacionados.

## Pull requests del proyecto

| PR | Rama | Tema |
|---|---|---|
| #1 | feature/backend-reglas-y-pruebas | Reglas RN-01 a RN-04 y suite de pruebas del backend |
| #2 | feature/ci-pipeline | ci.yml con SonarCloud |
| #3 | feature/frontend-pantallas | Pantallas Angular y sus pruebas |
| #4 | feature/e2e-y-api | Cypress y Postman/Newman |
| #5 | feature/docs-u1 | Documentación de la Unidad 1 |
| #6 | feature/ci-frontend | Job del frontend en CI |
| #7 | feature/docker | Dockerfiles multi-stage y Compose |
| #8 | feature/cd-despliegue | cd.yml: GHCR y Render |
| #9 | feature/rendimiento-seguridad | JMeter, OWASP/Trivy y reintento (H-03) |
| #10 | feature/cobertura | Mejora de cobertura a partir del reporte JaCoCo |
| #11 | develop → main | Release v1.0.0 (publica las imágenes) |
| #12 | feature/docs-u2 | Documentación de la Unidad 2, despliegue en producción e informes |
| #13 | develop → main | Release de la documentación y la prueba de humo |
