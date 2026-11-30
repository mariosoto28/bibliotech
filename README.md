# BiblioTech

Sistema de préstamos de biblioteca. Proyecto del curso **Pruebas y Despliegue del Software**
(Universidad Peruana Unión, E.P. Ingeniería de Sistemas).

- **Estudiante:** Soto Zea, Mario Miguel
- **Docente:** Dayvis Victor Farfan Gavancho

## Arquitectura

| Capa | Tecnología |
|---|---|
| Backend | Java 21, Spring Boot 3.5, Spring Data JPA |
| Base de datos | PostgreSQL 16 (H2 en memoria para las pruebas) |
| Frontend | Angular 18 (componentes standalone) |
| Pruebas | JUnit 5, Mockito, MockMvc, JaCoCo, Jasmine/Karma, Cypress, Postman/Newman |

## Reglas de negocio

| Código | Función | Reglas |
|---|---|---|
| RN-01 | Registrar libro | ISBN obligatorio y único; título y autor obligatorios; ejemplares ≥ 0; estado según ejemplares |
| RN-02 | Registrar estudiante | DNI obligatorio (8 dígitos) y único; nombre obligatorio; estado inicial ACTIVO |
| RN-03 | Registrar préstamo | El libro debe existir; ejemplares > 0; estudiante ACTIVO; máximo 3 préstamos activos |
| RN-04 | Devolver libro | El préstamo debe existir y estar ACTIVO; sube un ejemplar y pasa a DEVUELTO |

## API

| Método | Ruta | Respuesta |
|---|---|---|
| GET | `/api/libros` | 200, lista con estado calculado |
| GET | `/api/libros/{id}` | 200 o 404 (agregado para probar el caso "no encontrado" del controlador) |
| POST | `/api/libros` | 201 o 400 (dato inválido o ISBN duplicado) |
| GET / POST | `/api/estudiantes` | 200 / 201 o 400 (dato inválido o DNI duplicado) |
| GET / POST | `/api/prestamos` | 200 / 201, 400 o 404 |
| PUT | `/api/prestamos/{id}/devolucion` | 200, 400 (ya devuelto) o 404 |

Los errores siempre devuelven `{ "status": 400, "mensaje": "..." }`. El único 409 es el conflicto
de concurrencia del hallazgo H-01 (dos préstamos simultáneos del último ejemplar).

## Sistema desplegado

- **Frontend (HTTPS):** https://bibliotech-web-m4px.onrender.com
- **API (HTTPS):** https://bibliotech-api-smlx.onrender.com/api/libros
- **Imágenes:** `ghcr.io/mariosoto28/bibliotech-backend:v1.0.0` y `ghcr.io/mariosoto28/bibliotech-frontend:v1.0.0`

## Con Docker (todo el sistema)

```bash
cp .env.example .env          # cambiar POSTGRES_PASSWORD
docker compose up -d --build  # PostgreSQL + backend + frontend
docker compose ps             # los tres contenedores "healthy"
```

Frontend en http://localhost y API en http://localhost:8080/api/libros.

## Pipeline CI/CD

![Pipeline](docs/diagramas/pipeline.png)

| Workflow | Cuándo | Qué hace |
|---|---|---|
| `ci.yml` | push y pull request | Backend (`mvn verify` + JaCoCo + SonarCloud), frontend (`ng test`, `ng build`), Docker (`compose up --build` + Newman) |
| `seguridad.yml` | pull request y cada lunes | OWASP Dependency-Check y Trivy sobre las dependencias del backend |
| `cd.yml` | integración en `main` | Publica las imágenes en GHCR (`v1.0.0`, `latest`, `sha-…`) y despliega en Render con prueba de humo por HTTPS |

## Entorno de desarrollo

Requisitos: JDK 21, Maven 3.9, Node 20+ y PostgreSQL 16 (o Docker).

```bash
# 1. Base de datos (perfil dev: bibliotech/bibliotech en localhost:5432)
docker run -d --name bibliotech-db -e POSTGRES_DB=bibliotech -e POSTGRES_USER=bibliotech \
  -e POSTGRES_PASSWORD=bibliotech -p 5432:5432 postgres:16-alpine

# 2. Backend en http://localhost:8080
cd backend && mvn spring-boot:run

# 3. Frontend en http://localhost:4200 (proxy /api -> 8080)
cd frontend && npm install && npm start
```

## Pruebas

| Comando | Qué comprueba |
|---|---|
| `cd backend && mvn test` | Unitarias, camino básico, Mockito y @WebMvcTest |
| `cd backend && mvn verify` | Integración @SpringBootTest y reporte JaCoCo (umbral 80 %) en `backend/target/site/jacoco/index.html` |
| `cd frontend && npx ng test --watch=false --code-coverage` | Pruebas Angular |
| `npm install` (en la raíz, una vez) | Instala Cypress y Newman |
| `npx cypress run` | Flujos E2E de `e2e/flujos` (backend y frontend levantados) |
| `npx newman run postman/coleccion.json` | Pruebas de la API (backend en el puerto 8080) |

## Estructura

```
bibliotech/
├── backend/            Spring Boot (controller, service, repository, model)
│   └── src/test/java/
│       ├── unitarias/   JUnit 5 + camino básico
│       ├── mockito/     PrestamoService y demás servicios con @Mock
│       └── integracion/ @WebMvcTest y @SpringBootTest
├── frontend/           Angular: libros/ (Pantalla 1) y prestamos/ (Pantalla 2)
├── .github/workflows/   ci.yml, cd.yml y seguridad.yml
├── e2e/                Cypress (flujos/ y support/); cypress.config.js en la raíz
├── postman/            colección y entornos
├── performance/        plan de JMeter
├── docker-compose.yml  PostgreSQL + backend + frontend
├── .env.example        variables sin valores secretos
└── docs/               estrategia, camino básico, casos de prueba, evidencias e informes
```

## Documentación

**Informes (PDF):** [Unidad 1](docs/informes/informe-unidad-1.pdf) · [Unidad 2](docs/informes/informe-unidad-2.pdf) · [Índice de evidencias](docs/evidencias/README.md)

**Unidad 1**
- [Estrategia de pruebas](docs/estrategia-pruebas.md)
- [Método del camino básico](docs/camino-basico.md)
- [Casos de prueba RN-01 y RN-02](docs/casos-de-prueba.md) ([Excel](docs/casos-de-prueba.xlsx))

**Unidad 2**
- [Política de ramas y revisión](docs/politica-de-ramas.md)
- [Contenedores](docs/contenedores.md)
- [Entrega: versionado, secretos, perfiles, blue-green y rollback](docs/entrega.md)
- [Rendimiento (JMeter)](docs/rendimiento.md) · plan en `performance/`
- [Seguridad (OWASP Dependency-Check y Trivy)](docs/seguridad.md)
