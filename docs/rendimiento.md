# Pruebas de rendimiento (JMeter)

Plan: [`performance/bibliotech-plan.jmx`](../performance/bibliotech-plan.jmx) (JMeter 5.5).

## Escenarios

| Escenario | Petición | Usuarios concurrentes | Iteraciones | Pausa | Aserción |
|---|---|---|---|---|---|
| Preparación (setUp) | `POST /api/libros` (1 libro con 100 000 ejemplares) | 1 | 1 | — | — |
| 1 · Consulta del catálogo | `GET /api/libros` | 50 (rampa 10 s) | 20 | 200 ms | código 200 |
| 2 · Préstamo y devolución | `POST /api/estudiantes` (una vez por usuario), `POST /api/prestamos`, `PUT /api/prestamos/{id}/devolucion` | 20 (rampa 10 s) | 10 | 200 ms | 201 / 200 |

En el escenario 2 los 20 usuarios piden **el mismo libro** a la vez, que es el peor caso de concurrencia.

```bash
jmeter -n -t performance/bibliotech-plan.jmx -Jhost=localhost -Jport=8080 \
       -Jusuarios=50 -Jiteraciones=20 -JusuariosPrestamo=20 -JiteracionesPrestamo=10 \
       -l performance/resultados/r.jtl -e -o performance/resultados/reporte
```

Entorno: `docker compose` (PostgreSQL 16 + backend en contenedor), JMeter en contenedor `justb4/jmeter:5.5`.

## Resultados

### Antes (con el bloqueo optimista de H-01, sin reintento)

| Petición | Muestras | Prom. (ms) | p90 | p95 | Máx. | % error |
|---|---|---|---|---|---|---|
| GET /api/libros | 1000 | 4 | 6 | 7 | 19 | 0 % |
| POST /api/prestamos | 200 | 13 | 16 | 18 | 161 | **14.5 %** (29 × 409) |
| PUT …/devolucion | 171 | 9 | 11 | 12 | 35 | 2.3 % (4 × 409) |
| **Total** | 1392 | — | — | — | — | **2.37 %** · 92.4 req/s |

### Después (con `ReintentoConcurrencia`)

| Petición | Muestras | Prom. (ms) | p90 | p95 | Máx. | % error |
|---|---|---|---|---|---|---|
| GET /api/libros | 1000 | 6 | 9 | 11 | 43 | 0 % |
| POST /api/prestamos | 200 | 21 | 41 | 49 | 263 | **0 %** |
| PUT …/devolucion | 200 | 10 | 14 | 18 | 80 | 0 % |
| **Total** | 1421 | — | — | — | — | **0 %** · 91.7 req/s |

Resúmenes completos: `docs/evidencias/jmeter/resumen-antes.txt` y `resumen-despues.txt`.

## Hallazgo H-03 y acción

| | |
|---|---|
| **Qué se observó** | Con 20 préstamos simultáneos del mismo libro, el 14.5 % de `POST /api/prestamos` respondía **409**. |
| **Causa** | El bloqueo optimista (`@Version`) agregado en H-01 evita ejemplares negativos, pero la transacción que pierde la carrera falla en lugar de esperar. |
| **Acción** | `ReintentoConcurrencia`: el controlador reintenta la operación completa (hasta 5 intentos, espera incremental con aleatoriedad) solo ante `OptimisticLockingFailureException`. Las reglas de negocio (400/404) no se reintentan. |
| **Verificación** | Error 14.5 % → 0 %. Costo: el promedio de `POST /api/prestamos` sube de 13 a 21 ms (p95 49 ms), muy por debajo de un objetivo de 500 ms. Prueba unitaria `ReintentoConcurrenciaTest`. |

Objetivo de servicio usado como referencia: p95 < 500 ms y error < 1 % con 50 usuarios en lectura y 20 en escritura. **Se cumple.**
