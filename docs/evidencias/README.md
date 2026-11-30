# Evidencias de BiblioTech

Todas las capturas están en [`capturas/`](capturas/). Los informes en PDF están en [`../informes/`](../informes/).

## Unidad 1 — Estrategia integral de pruebas

| Criterio de la rúbrica | Evidencia |
|---|---|
| Pruebas unitarias JUnit 5 y camino básico | `capturas/u1-mvn-test.png` (70 pruebas con `mvn test`) |
| Mockito | `capturas/u1-mvn-test.png` (paquete `mockito`) |
| Integración @WebMvcTest / @SpringBootTest | `capturas/u1-mvn-test.png`, `capturas/u1-mvn-verify.png` |
| Cobertura JaCoCo ≥ 80 % | `capturas/u1-jacoco-paquetes.png` (96 %), `capturas/jacoco-despues.png` (99 % tras la mejora), `capturas/u1-jacoco-service.png` |
| Pruebas Angular | `capturas/u1-ng-test.png`, `capturas/u1-karma-cobertura.png` |
| E2E Cypress | `capturas/u1-cypress.png` y `cypress/` (capturas de los 3 flujos) |
| API Postman/Newman | `capturas/u1-newman.png` |
| Hallazgo H-01 (concurrencia) | `capturas/u1-h01.png`, `h01-concurrencia-antes.txt`, `h01-concurrencia-despues.txt` |

## Unidad 2 — Pipeline CI/CD y despliegue

| Criterio de la rúbrica | Evidencia |
|---|---|
| Flujo Git y revisión | `capturas/u2-git-graph.png` y los pull requests #1 a #13 del repositorio |
| Integración continua (ejecución exitosa) | `capturas/gh-ci-ok-main.png`, `capturas/u2-ci-ok.png` |
| Integración continua (ejecuciones fallidas y corrección) | `capturas/u2-ci-fallo-sonar.png`, `capturas/u2-ci-fallo-npm.png`, `capturas/gh-ci-fallo-main.png` |
| Análisis estático (SonarCloud) | `capturas/sonar-main.png` |
| Contenedores y Compose | `capturas/u2-compose-ps.png` |
| Imágenes versionadas en GHCR | `capturas/u2-imagenes.png` |
| Despliegue con HTTPS | `capturas/prod-libros-url.png`, `capturas/prod-prestamos-url.png`, `capturas/prod-render.png`, `capturas/u2-cd-despliegue.png` |
| API en producción | `capturas/prod-newman.png`, `newman-produccion.txt` |
| Secretos y variables | `capturas/gh-secrets.png`, `capturas/gh-variables.png` |
| Rendimiento (JMeter) | `capturas/u2-jmeter-antes.png`, `capturas/u2-jmeter-despues.png`, `jmeter/` |
| Seguridad (OWASP / Trivy) | `seguridad/` (salidas de los 4 escaneos) |

## Enlaces

- Repositorio: https://github.com/mariosoto28/bibliotech
- Ejecuciones del pipeline: https://github.com/mariosoto28/bibliotech/actions
- Imágenes: https://github.com/mariosoto28?tab=packages
- Sistema desplegado: https://bibliotech-web-m4px.onrender.com
