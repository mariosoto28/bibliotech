# Seguridad: escaneo de dependencias del backend

## Herramientas

| Herramienta | Cómo se ejecuta | Fuente de vulnerabilidades |
|---|---|---|
| **OWASP Dependency-Check 12.1** | `cd backend && mvn -Pseguridad verify` (workflow `seguridad.yml`, job *OWASP*) | NVD (con `NVD_API_KEY` en GitHub Secrets) |
| **Trivy 0.56** | `docker run aquasec/trivy fs --scanners vuln backend` (job *Trivy*) | GitHub Advisory Database / OSV |

Se ejecutan en cada pull request a `develop`/`main` y todos los lunes (para detectar CVE nuevos sin cambios en el código).
Solo se analizan las dependencias que llegan a producción (`skipTestScope`).

## Evolución

| Escaneo | Cambio aplicado | OWASP: hallazgos (dependencias) | CRITICAL (CVE distintos) | Trivy |
|---|---|---|---|---|
| 1 | Spring Boot 3.3.5 (inicial) | **160** (11) | 32 (24) | 4 HIGH |
| 2 | Spring Boot 3.5.16 + PostgreSQL 42.7.15 | 63 (7) | 20 (14) | **0** |
| 3 | + Tomcat 10.1.62 + log4j 2.26.1 | 37 (5) | 12 (6) | 0 |
| 4 (final) | + Jackson 2.21.9 | **36** (4) | 12 (6), todos no aplicables | **0** |

Salidas completas en `docs/evidencias/seguridad/`.

## Hallazgos y acción por cada uno

### Corregidos (actualización de dependencias)

| Dependencia (antes → después) | CVE principales | Severidad | Acción |
|---|---|---|---|
| spring-boot / starters 3.3.5 → **3.5.16** | CVE-2026-40974 (9.8), CVE-2026-22733 (8.1, bypass de autenticación en Actuator), CVE-2026-40972/73/75 | CRITICAL / HIGH | Actualizar el *parent* de Spring Boot a la última 3.5.x |
| spring-core / spring-web 6.1.14 → **6.2.19** | 34 CVE de la rama 6.1 | CRITICAL–LOW | Viene con Spring Boot 3.5.16 |
| tomcat-embed-core 10.1.31 → **10.1.62** | 54 CVE (p. ej. CVE-2026-65637, CVE-2026-65905, 9.8) | CRITICAL | `<tomcat.version>10.1.62</tomcat.version>` |
| postgresql 42.7.4 → **42.7.15** | CVE-2025-49146 (autenticación insegura en *channel binding*), CVE-2026-42198 (DoS SCRAM), CVE-2026-54291 (MITM SCRAM-PLUS) | HIGH | `<postgresql.version>42.7.15</postgresql.version>` |
| log4j-api 2.23.1 → **2.26.1** | CVE-2026-34477…34481, CVE-2026-49844, CVE-2025-68161 | MEDIUM | `<log4j2.version>2.26.1</log4j2.version>` |
| jackson-databind 2.17.2 → **2.21.9** | CVE-2026-54512/13 (8.1), CVE-2026-54514/15 | HIGH / MEDIUM | `<jackson-bom.version>2.21.9</jackson-bom.version>` |

Después de cada actualización se ejecutó la suite completa (`mvn verify`: 81 pruebas y JaCoCo ≥ 80 %) y el job Docker con Newman: **sin regresiones**.

### Residuales: analizados, no aplicables a BiblioTech

Spring Framework **6.2.19** es la última versión pública de la rama 6.2 (la 6.2.20 solo se publica con soporte comercial);
las correcciones públicas están en la 7.0.x (Spring Boot 4). Se revisó la descripción de cada CVE contra el código:

| CVE | Sev. | Afecta a… | ¿BiblioTech lo usa? | Acción |
|---|---|---|---|---|
| CVE-2026-47884 | CRITICAL 9.8 | `XsltView` en Spring MVC | No (API REST JSON, sin vistas) | No aplica |
| CVE-2026-47890, CVE-2026-59313 | CRITICAL 9.8 | Server-Sent Events con fragmentos de vista / framework funcional | No (sin SSE ni rutas funcionales) | No aplica |
| CVE-2026-47891, -47892, -47885, -47889, -47893 | CRITICAL / HIGH | Spring **WebFlux** (Aalto XML, endpoints funcionales, multipart, Jetty 12, WebSocket) | No (Spring MVC sobre Tomcat) | No aplica |
| CVE-2026-47888 | HIGH 7.5 | Spring **RSocket** | No | No aplica |
| CVE-2026-47886, CVE-2026-59283 | HIGH / CRITICAL | Evaluación de **SpEL** con texto del usuario | No (no se evalúan expresiones del usuario) | No aplica |
| CVE-2026-59282 | HIGH 7.5 | *Data binding* de rutas de propiedades enviadas por el usuario | No (`@RequestBody` con records y `@PathVariable Long`) | No aplica |
| CVE-2026-47883, -47887 | MEDIUM | `UrlHandlerFilter`, `UrlFileNameViewController` | No | No aplica |
| CVE-2026-59280 | MEDIUM | Integración con FreeMarker | No | No aplica |
| CVE-2026-59281 | MEDIUM | `Errors` con escape HTML en vistas | No | No aplica |
| CVE-2026-59314 | LOW | `Content-Disposition` construido con datos del usuario | No | No aplica |
| CVE-2026-47834 (spring-data-jpa 3.5.13) | MEDIUM 6.5 | Validación de `Sort` con parámetros no confiables | No (ningún endpoint acepta `Sort`); 3.5.14 no es pública | No aplica |
| CVE-2025-7962 (angus-activation 2.0.3) | MEDIUM | Inyección SMTP en Jakarta **Mail** | No (no se envía correo; la librería solo llega como dependencia transitiva); falso positivo por CPE | No aplica |

Los 17 CVE se repiten en `spring-core` y `spring-web` (mismo producto), por eso OWASP cuenta 36.

**Plan:** migrar a **Spring Boot 4 / Spring Framework 7.0.x** en la versión 1.1.0, lo que elimina estos residuales. Mientras tanto el
escaneo semanal avisa si aparece un CVE que sí afecte a una función usada.

## Otras medidas de seguridad del proyecto

- Secretos solo en GitHub Secrets y en variables de Render; `.env` ignorado por git (ver `docs/entrega.md`).
- Perfil `prod` sin valores por defecto y sin stacktraces en las respuestas (`server.error.include-stacktrace: never`).
- Imagen del backend con usuario sin privilegios y solo el JRE (sin Maven ni código fuente).
- Actuator expone únicamente `health` e `info`.
- HTTPS en producción (Render).
