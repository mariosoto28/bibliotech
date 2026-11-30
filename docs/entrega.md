# Entrega continua: versionado, imágenes, secretos, perfiles y estrategia

## Versionado

- **Versión semántica** `MAYOR.MENOR.PARCHE` tomada de una sola fuente: `<version>` de `backend/pom.xml` (hoy **1.0.0**).
- `cd.yml` la lee y etiqueta cada imagen con:
  - `v1.0.0` y `1.0.0`: la versión publicada.
  - `latest`: la última integrada en `main`.
  - `sha-<7 caracteres>`: el commit exacto. **Esta es la etiqueta que se despliega**, para que cada despliegue sea reproducible y reversible.
- Subir de versión = cambiar el pom en un PR (`1.0.1` corrección, `1.1.0` funcionalidad compatible, `2.0.0` cambio incompatible).

## Imágenes publicadas (GitHub Container Registry)

| Imagen | Etiquetas |
|---|---|
| `ghcr.io/mariosoto28/bibliotech-backend` | `v1.0.0`, `1.0.0`, `latest`, `sha-…` |
| `ghcr.io/mariosoto28/bibliotech-frontend` | `v1.0.0`, `1.0.0`, `latest`, `sha-…` |

```bash
docker pull ghcr.io/mariosoto28/bibliotech-backend:v1.0.0
docker pull ghcr.io/mariosoto28/bibliotech-frontend:v1.0.0
```

El push usa el `GITHUB_TOKEN` del propio workflow (permiso `packages: write`); no hay usuario ni contraseña guardados.

## Despliegue (Render, HTTPS)

| Componente | Servicio en Render | Origen |
|---|---|---|
| Base de datos | PostgreSQL (Free) | administrado por Render |
| Backend | Web Service desde imagen | `ghcr.io/mariosoto28/bibliotech-backend` |
| Frontend | Web Service desde imagen | `ghcr.io/mariosoto28/bibliotech-frontend` |

Render entrega certificados TLS automáticos (HTTPS) en `*.onrender.com`. El frontend (nginx) reenvía `/api`
al backend desplegado (`BACKEND_URL`), así que el navegador habla con un solo dominio HTTPS.

Flujo automático tras integrar en `main` (`cd.yml`):
1. `version` → 2. `publicar` (backend y frontend en paralelo, con caché de capas)
→ 3. `desplegar`: deploy hook del backend con `imgURL=…:sha-xxxx`, espera `/actuator/health = UP`,
deploy hook del frontend, y **prueba de humo** `GET https://<frontend>/api/libros` (frontend → backend → BD).

### Despliegue real

| Componente | URL (HTTPS) | Origen |
|---|---|---|
| Frontend | https://bibliotech-web-m4px.onrender.com | `ghcr.io/mariosoto28/bibliotech-frontend` |
| Backend | https://bibliotech-api-smlx.onrender.com (`/actuator/health`, `/api/libros`) | `ghcr.io/mariosoto28/bibliotech-backend` |
| Base de datos | PostgreSQL 18 administrado (red interna de Render, región Oregon) | — |

Render agrega un sufijo al subdominio (`-m4px`, `-smlx`). Por eso las URL se guardan en las variables
`URL_FRONTEND` y `URL_BACKEND` de GitHub y en `CORS_ORIGENES` del backend, en lugar de estar fijas en el código.

### Hallazgos del despliegue

| Id | Qué pasó | Causa | Acción |
|---|---|---|---|
| H-04 | Newman contra producción: 1 de 35 aserciones falló (la primera escritura tardó 1994 ms; el umbral era 1000 ms). | Instancia gratuita de Render en Oregon: la primera escritura llega en frío y suma la latencia de red. | El umbral de tiempo pasó a ser una variable (`maxMs`): 1000 ms en local y Docker, 3000 ms en `postman/entorno-produccion.json`. Resultado: 35/35, promedio 588 ms. |
| H-05 | Desde el navegador, `POST /api/libros` en producción respondía **403**; con Newman funcionaba. | El navegador envía la cabecera `Origin` y el backend tenía `CORS_ORIGENES` con la URL prevista (`bibliotech-web.onrender.com`), no con la real con sufijo. Newman no envía `Origin`, por eso no lo detectó. | Se corrigió `CORS_ORIGENES` y se redesplegó. La prueba de humo de `cd.yml` ahora hace un `POST` con `Origin` del frontend, como un navegador, para detectar este error en cada despliegue. |

## Secretos y configuración

| Nombre | Dónde vive | Tipo | Uso |
|---|---|---|---|
| `SONAR_TOKEN` | GitHub Secrets | secreto | Análisis de SonarCloud en CI |
| `NVD_API_KEY` | GitHub Secrets | secreto | OWASP Dependency-Check |
| `RENDER_DEPLOY_HOOK_BACKEND` | GitHub Secrets | secreto | Disparar el despliegue del backend |
| `RENDER_DEPLOY_HOOK_FRONTEND` | GitHub Secrets | secreto | Disparar el despliegue del frontend |
| `GITHUB_TOKEN` | lo genera Actions en cada ejecución | secreto efímero | Push a GHCR |
| `URL_BACKEND`, `URL_FRONTEND` | GitHub Variables | no secreto | Health check y prueba de humo |
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | Variables de entorno del servicio en Render | secreto | Conexión del backend a PostgreSQL |
| `CORS_ORIGENES` | Render | no secreto | URL del frontend |
| `POSTGRES_PASSWORD` | `.env` local (ignorado por git) | secreto | Compose local |

**En el repositorio hay 0 secretos:** solo `.env.example` con valores de ejemplo.

## Perfiles de Spring

| Perfil | Archivo | Cuándo | Características |
|---|---|---|---|
| `dev` (por defecto) | `application-dev.yml` | desarrollo local | PostgreSQL en `localhost` con valores por defecto, `show-sql`, log DEBUG |
| `prod` | `application-prod.yml` | Docker y Render (`SPRING_PROFILES_ACTIVE=prod`, ya fijado en la imagen) | **Sin valores por defecto**: si falta `DB_URL`, `DB_PASSWORD` o `CORS_ORIGENES` el arranque falla en lugar de usar algo inseguro; puerto `${PORT}`; sin stacktraces en respuestas |
| `test` | `src/test/resources/application-test.yml` | pruebas | H2 en memoria, `create-drop` |

## Estrategia de entrega elegida: **blue-green**

**Por qué blue-green para BiblioTech:**
- Es un sistema pequeño (1 instancia por componente): *canary* necesita varias instancias y un balanceador que reparta porcentajes de tráfico, lo que no aporta con una sola instancia.
- *Rolling* reemplaza instancias de a poco; con una sola instancia equivale a apagar y prender (hay corte).
- Blue-green levanta la versión nueva (**green**) **junto a** la actual (**blue**), comprueba su health check y recién entonces cambia todo el tráfico: no hay corte y la versión anterior sigue disponible para volver.
- Es lo que Render hace en cada despliegue: el servicio nuevo arranca, debe responder en `/actuator/health`, y solo entonces se conmuta el tráfico; si no pasa el health check, el tráfico se queda en la versión anterior.

**Base de datos:** blue y green comparten PostgreSQL. Por eso los cambios de esquema deben ser **compatibles hacia atrás** (solo agregar columnas o tablas; nunca renombrar o borrar en la misma versión). `ddl-auto: update` solo agrega.

## Rollback

| Situación | Cómo se vuelve atrás | Tiempo |
|---|---|---|
| La versión nueva no pasa el health check | Automático: Render no conmuta el tráfico, sigue sirviendo la anterior | 0 |
| Falla la prueba de humo de `cd.yml` | El workflow queda en rojo y avisa; se ejecuta el rollback manual | minutos |
| Error detectado en producción | **Opción A:** en Render → *Events* → **Rollback** al despliegue anterior. **Opción B:** volver a desplegar la imagen anterior por su etiqueta: `curl -X POST "$RENDER_DEPLOY_HOOK_BACKEND&imgURL=ghcr.io/mariosoto28/bibliotech-backend:sha-<anterior>"`. **Opción C (Git):** `git revert` del merge en `main` → `cd.yml` publica y despliega la versión corregida. | 1–3 min |

Como cada imagen está etiquetada con su `sha`, siempre se sabe qué commit está en producción y a cuál volver.
