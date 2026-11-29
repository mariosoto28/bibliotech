# Método del camino básico

Se aplica a los dos métodos de `PrestamoService` que concentran la lógica de decisión:
`registrarPrestamo()` (RN-03) y `devolverLibro()` (RN-04).

Fórmulas usadas: **V(G) = E − N + 2** = **P + 1** (P = nodos predicado) = **número de regiones**.

---

## 1. `registrarPrestamo(estudianteId, libroId)` — RN-03

### Código y numeración de nodos

```java
public Prestamo registrarPrestamo(Long estudianteId, Long libroId) {
    Libro libro = libroRepository.findById(libroId).orElse(null);           // 1
    if (libro == null) {                                                    // 2  (D1 ¿el libro existe?)
        throw new RecursoNoEncontradoException("El libro no existe");       // 3
    }
    if (libro.getEjemplaresDisponibles() <= 0) {                            // 4  (D2 ¿tiene ejemplares?)
        throw new ReglaNegocioException("El libro no tiene ejemplares...");  // 5
    }
    Estudiante estudiante = estudianteRepository.findById(estudianteId)
            .filter(e -> e.getEstado() == EstadoEstudiante.ACTIVO)
            .orElse(null);
    if (estudiante == null) {                                               // 6  (D3 ¿estudiante ACTIVO?)
        throw new ReglaNegocioException("El estudiante no existe o no...");  // 7
    }
    long activos = prestamoRepository.countByEstudianteIdAndEstado(...);
    if (activos >= MAX_PRESTAMOS_ACTIVOS) {                                 // 8  (D4 ¿menos de 3 activos?)
        throw new ReglaNegocioException("El estudiante ya tiene 3...");      // 9
    }
    libro.prestarEjemplar();                                                // 10
    libroRepository.save(libro);
    return prestamoRepository.save(new Prestamo(estudiante, libro));
}                                                                           // 11 (salida)
```

> D3 agrupa "no existe" y "no está ACTIVO" en una sola decisión: el estudiante se busca
> filtrando por estado ACTIVO, así que el método evalúa exactamente las cuatro decisiones
> del enunciado, en el mismo orden.

### Grafo de flujo

![Grafo registrarPrestamo](grafos/registrarPrestamo.png)

### Complejidad ciclomática

| Método | Cálculo | V(G) |
|---|---|---|
| Aristas y nodos | E = 14, N = 11 → 14 − 11 + 2 | **5** |
| Nodos predicado | P = 4 (nodos 2, 4, 6, 8) → 4 + 1 | **5** |
| Regiones | 4 regiones internas + 1 externa | **5** |

### Caminos independientes y casos de prueba

| Camino | Recorrido | D1 | D2 | D3 | D4 | Entrada | Resultado esperado | Prueba JUnit |
|---|---|---|---|---|---|---|---|---|
| C1 | 1-2-3-11 | F | – | – | – | libroId inexistente | 404 "El libro no existe" | `camino1_libroNoExiste` |
| C2 | 1-2-4-5-11 | V | F | – | – | libro con 0 ejemplares | 400 "no tiene ejemplares" | `camino2_sinEjemplares` |
| C3 | 1-2-4-6-7-11 | V | V | F | – | estudiante INACTIVO | 400 "no existe o no está ACTIVO" | `camino3_estudianteInactivo` |
| C4 | 1-2-4-6-8-9-11 | V | V | V | F | estudiante con 3 préstamos activos | 400 "ya tiene 3 préstamos" | `camino4_limiteDePrestamos` |
| C5 | 1-2-4-6-8-10-11 | V | V | V | V | libro con 2 ejemplares, estudiante con 2 activos (borde) | 201, préstamo ACTIVO, ejemplares 2 → 1 | `camino5_prestamoExitoso` |

Archivo: `backend/src/test/java/pe/edu/upeu/bibliotech/unitarias/CaminoBasicoRegistrarPrestamoTest.java`

---

## 2. `devolverLibro(prestamoId)` — RN-04

### Decisiones identificadas a partir de la regla

RN-04 dice: *"El préstamo debe existir y estar ACTIVO; al devolver sube un ejemplar y el préstamo pasa a DEVUELTO"*.

- **D1:** ¿el préstamo existe?
- **D2:** ¿el préstamo está ACTIVO?

### Código y numeración de nodos

```java
public Prestamo devolverLibro(Long prestamoId) {
    Prestamo prestamo = prestamoRepository.findById(prestamoId).orElse(null); // 1
    if (prestamo == null) {                                                   // 2 (D1)
        throw new RecursoNoEncontradoException("El prestamo no existe");      // 3
    }
    if (prestamo.getEstado() != EstadoPrestamo.ACTIVO) {                      // 4 (D2)
        throw new ReglaNegocioException("El prestamo ya fue devuelto");       // 5
    }
    Libro libro = prestamo.getLibro();                                        // 6
    libro.devolverEjemplar();
    libroRepository.save(libro);
    prestamo.setEstado(EstadoPrestamo.DEVUELTO);
    return prestamoRepository.save(prestamo);
}                                                                             // 7 (salida)
```

### Grafo de flujo

![Grafo devolverLibro](grafos/devolverLibro.png)

### Complejidad ciclomática

| Método | Cálculo | V(G) |
|---|---|---|
| Aristas y nodos | E = 8, N = 7 → 8 − 7 + 2 | **3** |
| Nodos predicado | P = 2 (nodos 2 y 4) → 2 + 1 | **3** |
| Regiones | 2 internas + 1 externa | **3** |

### Caminos independientes y casos de prueba

| Camino | Recorrido | D1 | D2 | Entrada | Resultado esperado | Prueba JUnit |
|---|---|---|---|---|---|---|
| C1 | 1-2-3-7 | F | – | prestamoId inexistente | 404 "El prestamo no existe" | `camino1_prestamoNoExiste` |
| C2 | 1-2-4-5-7 | V | F | préstamo DEVUELTO | 400 "ya fue devuelto", ejemplares sin cambio | `camino2_prestamoYaDevuelto` |
| C3 | 1-2-4-6-7 | V | V | préstamo ACTIVO de un libro con 0 ejemplares | 200, DEVUELTO, ejemplares 0 → 1 | `camino3_devolucionExitosa` |

Archivo: `backend/src/test/java/pe/edu/upeu/bibliotech/unitarias/CaminoBasicoDevolverLibroTest.java`
