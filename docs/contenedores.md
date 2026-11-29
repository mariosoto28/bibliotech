# Contenedores

## Backend — `backend/Dockerfile` (multi-stage)

| Etapa | Imagen base | Qué hace |
|---|---|---|
| `build` | `maven:3.9-eclipse-temurin-21` | Copia primero solo `pom.xml` y ejecuta `dependency:go-offline` (capa en caché mientras el pom no cambie); luego copia `src` y ejecuta `mvn package -DskipTests` (las pruebas ya corrieron en CI). |
| final | `eclipse-temurin:21-jre-alpine` | Solo el JRE y el jar (sin Maven ni código fuente). Corre con el usuario sin privilegios `bibliotech`, perfil `prod` y `HEALTHCHECK` sobre `/actuator/health`. |

## Frontend — `frontend/Dockerfile` (multi-stage)

| Etapa | Imagen base | Qué hace |
|---|---|---|
| `build` | `node:20-alpine` | `npm ci` y `ng build --configuration production`. |
| final | `nginx:1.27-alpine` | Sirve `dist/frontend/browser`. La plantilla `nginx.conf.template` se procesa al arrancar: `location /api/` hace de proxy a `BACKEND_URL` y las rutas de Angular (`/libros`, `/prestamos`) devuelven `index.html`. |

El frontend llama siempre a `/api` (ruta relativa); por eso la misma imagen funciona en local
(`BACKEND_URL=http://backend:8080`) y en producción (`BACKEND_URL=https://<backend>.onrender.com`), sin CORS.

## `docker-compose.yml`

| Servicio | Imagen | Puerto | Depende de | Healthcheck |
|---|---|---|---|---|
| `db` | `postgres:16-alpine` | interno 5432 | — | `pg_isready` |
| `backend` | build `./backend` | `${BACKEND_PORT:-8080}:8080` | `db` healthy | `/actuator/health` = UP |
| `frontend` | build `./frontend` | `${FRONTEND_PORT:-80}:80` | `backend` healthy | `GET /` |

Volumen `pgdata` para los datos de PostgreSQL.

## Variables (`.env`, a partir de `.env.example`)

| Variable | Uso | Ejemplo |
|---|---|---|
| `POSTGRES_DB`, `POSTGRES_USER` | Base de datos y usuario | `bibliotech` |
| `POSTGRES_PASSWORD` | Contraseña de la BD (**secreta**, solo en `.env`) | — |
| `SPRING_PROFILES_ACTIVE` | Perfil de Spring | `prod` |
| `CORS_ORIGENES` | Orígenes permitidos | `http://localhost` |
| `BACKEND_PORT`, `FRONTEND_PORT` | Puertos publicados | `8080`, `80` |

El backend recibe `DB_URL`, `DB_USERNAME` y `DB_PASSWORD` armados por Compose a partir de esas variables.
`.env` está en `.gitignore`; en el repositorio solo existe `.env.example`.

## Comandos

```bash
cp .env.example .env        # y cambiar POSTGRES_PASSWORD
docker compose up -d --build
docker compose ps           # db, backend y frontend "healthy"
# frontend: http://localhost    API: http://localhost:8080/api/libros
docker compose down         # (-v borra también los datos)
```

En CI, el job **Docker** de `ci.yml` ejecuta `docker compose up -d --build --wait` y corre la colección
Newman contra el sistema levantado (frontend nginx → backend → PostgreSQL).
