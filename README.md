# BiblioTech

Sistema de préstamos de biblioteca. Proyecto del curso **Pruebas y Despliegue del Software**
(Universidad Peruana Unión, E.P. Ingeniería de Sistemas).

- **Estudiante:** Soto Zea, Mario Miguel
- **Docente:** Dayvis Victor Farfan Gavancho

## Arquitectura

| Capa | Tecnología |
|---|---|
| Backend | Java 21, Spring Boot 3.3, Spring Data JPA |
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
├── e2e/                Cypress (flujos/ y support/); cypress.config.js en la raíz
├── postman/            colección y entornos
└── docs/               estrategia, camino básico, casos de prueba, evidencias e informes
```

## Documentación

- [Estrategia de pruebas](docs/estrategia-pruebas.md)
- [Método del camino básico](docs/camino-basico.md)
- [Casos de prueba RN-01 y RN-02](docs/casos-de-prueba.md) ([Excel](docs/casos-de-prueba.xlsx))
