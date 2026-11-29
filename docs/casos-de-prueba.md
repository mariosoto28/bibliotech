# Casos de prueba de RN-01 y RN-02

El detalle completo (técnica, datos, resultado esperado y prueba automatizada) está en
[`casos-de-prueba.xlsx`](casos-de-prueba.xlsx).

| Código | Regla | Caso | Esperado | Tipo |
|---|---|---|---|---|
| CP01 | RN-01 | Libro con datos válidos | Se acepta, DISPONIBLE | Válido |
| CP02 | RN-01 | ISBN nulo, vacío o solo espacios | 400 "El ISBN es obligatorio" | Inválido |
| CP03 | RN-01 | Título vacío | 400 | Inválido |
| CP04 | RN-01 | Autor nulo | 400 | Inválido |
| CP05 | RN-01 | Ejemplares −1, −100 o nulo | 400 | Borde / inválido |
| CP06 | RN-01 | Ejemplares = 0 | Se acepta, NO_DISPONIBLE | Borde / válido |
| CP07 | RN-02 | Estudiante válido | Se acepta, ACTIVO | Válido |
| CP08 | RN-02 | DNI nulo o vacío | 400 | Inválido |
| CP09 | RN-02 | DNI de 7 o 9 dígitos, o con letras | 400 | Borde / inválido |
| CP10 | RN-02 | Nombre vacío | 400 | Inválido |

La unicidad del ISBN y del DNI necesita el repositorio, por eso se prueba con Mockito
(`LibroServiceTest.isbnDuplicado`, `EstudianteServiceTest.dniDuplicado`) y de punta a punta
en `LibroApiIT` y en Postman.
