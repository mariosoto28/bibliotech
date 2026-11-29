package integracion;

import pe.edu.upeu.bibliotech.BibliotechApplication;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import pe.edu.upeu.bibliotech.model.EstadoEstudiante;
import pe.edu.upeu.bibliotech.model.Estudiante;
import pe.edu.upeu.bibliotech.model.Libro;
import pe.edu.upeu.bibliotech.repository.EstudianteRepository;
import pe.edu.upeu.bibliotech.repository.LibroRepository;
import pe.edu.upeu.bibliotech.repository.PrestamoRepository;
import pe.edu.upeu.bibliotech.service.PrestamoService;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Hallazgo H-01: dos prestamos simultaneos del ultimo ejemplar.
 * Varios estudiantes intentan prestar a la vez un libro con 1 ejemplar:
 * solo uno debe lograrlo y los ejemplares nunca deben quedar negativos.
 */
@SpringBootTest(classes = BibliotechApplication.class)
@ActiveProfiles("test")
@DisplayName("@SpringBootTest - Concurrencia en el ultimo ejemplar")
class PrestamoConcurrenciaIT {

    private static final int HILOS = 8;

    @Autowired private PrestamoService prestamoService;
    @Autowired private LibroRepository libroRepository;
    @Autowired private EstudianteRepository estudianteRepository;
    @Autowired private PrestamoRepository prestamoRepository;

    @Test
    @DisplayName("Solo un prestamo gana el ultimo ejemplar")
    void soloUnPrestamoGanaElUltimoEjemplar() throws Exception {
        prestamoRepository.deleteAll();
        libroRepository.deleteAll();
        estudianteRepository.deleteAll();
        Libro libro = libroRepository.save(new Libro("978-CONC", "Concurrencia", "Goetz", 1));
        List<Long> estudiantes = new ArrayList<>();
        for (int i = 0; i < HILOS; i++) {
            estudiantes.add(estudianteRepository
                    .save(new Estudiante(String.format("8000000%d", i), "Hilo " + i, EstadoEstudiante.ACTIVO)).getId());
        }

        CountDownLatch salida = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(HILOS);
        List<Future<Boolean>> resultados = new ArrayList<>();
        for (Long estudianteId : estudiantes) {
            Callable<Boolean> tarea = () -> {
                salida.await();
                try {
                    prestamoService.registrarPrestamo(estudianteId, libro.getId());
                    return true;
                } catch (RuntimeException rechazo) {
                    return false;
                }
            };
            resultados.add(pool.submit(tarea));
        }
        salida.countDown();
        int exitosos = 0;
        for (Future<Boolean> r : resultados) {
            if (r.get()) {
                exitosos++;
            }
        }
        pool.shutdown();

        assertEquals(1, exitosos, "solo un prestamo debe registrarse");
        assertEquals(0, libroRepository.findById(libro.getId()).orElseThrow().getEjemplaresDisponibles());
        assertEquals(1, prestamoRepository.count());
    }
}
