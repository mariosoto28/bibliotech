# Estrategia de pruebas de BiblioTech

## Pirámide de pruebas

```
                    ▲  E2E Cypress: 6 pruebas (3 flujos)                    lentas, frágiles, alto valor de negocio
                   ▲▲▲  API Postman/Newman: 16 requests, 35 aserciones
                 ▲▲▲▲▲  Integración @SpringBootTest: 8 · Angular TestBed/HttpTestingController: 22
               ▲▲▲▲▲▲▲  Controlador @WebMvcTest + MockMvc: 14
            ▲▲▲▲▲▲▲▲▲▲  Mockito (servicios con repositorios simulados): 17
        ▲▲▲▲▲▲▲▲▲▲▲▲▲▲  Unitarias JUnit 5 (RN-01, RN-02, CA-06/07): 31 · Camino básico: 8
```

| Nivel | Herramienta | Cantidad | Por qué esa cantidad |
|---|---|---|---|
| Unitarias | JUnit 5 (AAA, `@ParameterizedTest`) | 31 | Las reglas RN-01 y RN-02 son las que más cambian y más combinaciones tienen (vacío, nulo, espacios, bordes 0/−1, 7/8/9 dígitos). Son pruebas de milisegundos, así que conviene cubrir todos los casos aquí. |
| Camino básico | JUnit 5 + Mockito | 8 | Exactamente una prueba por camino independiente: V(G)=5 en `registrarPrestamo()` y V(G)=3 en `devolverLibro()`. |
| Dobles de prueba | Mockito (`@Mock`, `@InjectMocks`, `verify`, `never()`) | 17 | Comprueban las interacciones: que un rechazo **nunca** llame a `save` y que el éxito guarde una sola vez. No necesitan base de datos. |
| Controlador | `@WebMvcTest` + MockMvc | 14 | Verifican el contrato HTTP (200/201/400/404/409 y el cuerpo `{status, mensaje}`) con el servicio simulado. |
| Integración | `@SpringBootTest` + H2 | 8 | Pocas porque son las más lentas del backend (~10 s). Cubren lo que los mocks no ven: la transacción real (los ejemplares bajan y suben en la BD) y la concurrencia (hallazgo H-01). |
| Frontend | Angular TestBed + HttpTestingController | 22 | Validaciones del formulario, renderizado de la lista y peticiones HTTP de las dos pantallas. |
| API | Postman + Newman | 16 requests | Contrato público de la API contra el backend desplegado, incluidos los casos de error. |
| E2E | Cypress | 6 | Solo los 3 flujos críticos de negocio. Son las más lentas y dependen de todo el sistema levantado. |

**Decisiones que guía la pirámide:**
- Cada regla se prueba **en el nivel más bajo posible**. Por ejemplo, "ISBN vacío" tiene 4 variantes en unitarias, 1 en controlador, 1 en Angular, 1 en Postman y 1 en Cypress. No se repiten las 4 variantes arriba.
- La unicidad (ISBN/DNI duplicado) necesita repositorio: se prueba con Mockito y luego en integración.
- Lo que solo aparece con la base de datos real (transacciones y concurrencia) se deja para `@SpringBootTest`.
- Cypress no valida reglas una por una: valida que las piezas estén conectadas (pantalla → API → BD → pantalla).

## Cobertura

JaCoCo con umbral obligatorio del 80 % de líneas **y** de ramas (`mvn verify` falla si no se cumple).

| Métrica | Backend (JaCoCo) | Frontend (Karma/Istanbul) |
|---|---|---|
| Líneas | 95.9 % | 96.5 % |
| Ramas | 94.4 % | 100 % |
| Instrucciones / sentencias | 96.4 % | 93.8 % |
| Métodos / funciones | 91.0 % | 85.7 % |

## Comandos

| Comando | Qué ejecuta |
|---|---|
| `cd backend && mvn test` | Unitarias, camino básico, Mockito y @WebMvcTest (70 pruebas) |
| `cd backend && mvn verify` | Lo anterior + @SpringBootTest (8) + reporte y umbral JaCoCo |
| `cd frontend && ng test --watch=false --code-coverage` | 22 pruebas Angular con cobertura |
| `cd e2e && npx cypress run` | 3 flujos E2E (con backend y frontend levantados) |
| `newman run postman/coleccion.json` | 16 requests de API (con backend en el puerto 8080) |
