package pe.edu.upeu.bibliotech.unitarias;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.edu.upeu.bibliotech.exception.RecursoNoEncontradoException;
import pe.edu.upeu.bibliotech.exception.ReglaNegocioException;
import pe.edu.upeu.bibliotech.model.EstadoEstudiante;
import pe.edu.upeu.bibliotech.model.EstadoPrestamo;
import pe.edu.upeu.bibliotech.model.Estudiante;
import pe.edu.upeu.bibliotech.model.Libro;
import pe.edu.upeu.bibliotech.model.Prestamo;
import pe.edu.upeu.bibliotech.repository.EstudianteRepository;
import pe.edu.upeu.bibliotech.repository.LibroRepository;
import pe.edu.upeu.bibliotech.repository.PrestamoRepository;
import pe.edu.upeu.bibliotech.service.PrestamoService;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * Metodo del camino basico para devolverLibro() (RN-04).
 * Decisiones: D1 el prestamo existe, D2 el prestamo esta ACTIVO. V(G) = 2 + 1 = 3.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Camino basico - devolverLibro() V(G)=3")
class CaminoBasicoDevolverLibroTest {

    @Mock private PrestamoRepository prestamoRepository;
    @Mock private LibroRepository libroRepository;
    @Mock private EstudianteRepository estudianteRepository;
    @InjectMocks private PrestamoService service;

    private Prestamo prestamoActivo() {
        Libro libro = new Libro("978-1", "Clean Code", "Martin", 0);
        Estudiante estudiante = new Estudiante("70123456", "Mario", EstadoEstudiante.ACTIVO);
        Prestamo prestamo = new Prestamo(estudiante, libro);
        prestamo.setId(5L);
        return prestamo;
    }

    @Test
    @DisplayName("Camino 1: 1-2-3-7 (D1 falso: el prestamo no existe)")
    void camino1_prestamoNoExiste() {
        // Arrange
        when(prestamoRepository.findById(99L)).thenReturn(Optional.empty());

        // Act + Assert
        RecursoNoEncontradoException ex = assertThrows(RecursoNoEncontradoException.class,
                () -> service.devolverLibro(99L));
        assertEquals("El prestamo no existe", ex.getMessage());
    }

    @Test
    @DisplayName("Camino 2: 1-2-4-5-7 (D2 falso: el prestamo ya fue DEVUELTO)")
    void camino2_prestamoYaDevuelto() {
        // Arrange
        Prestamo prestamo = prestamoActivo();
        prestamo.setEstado(EstadoPrestamo.DEVUELTO);
        when(prestamoRepository.findById(5L)).thenReturn(Optional.of(prestamo));

        // Act + Assert
        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class, () -> service.devolverLibro(5L));
        assertEquals("El prestamo ya fue devuelto", ex.getMessage());
        assertEquals(0, prestamo.getLibro().getEjemplaresDisponibles());
    }

    @Test
    @DisplayName("Camino 3: 1-2-4-6-7 (D1 y D2 verdaderas: devolucion exitosa)")
    void camino3_devolucionExitosa() {
        // Arrange
        Prestamo prestamo = prestamoActivo();
        when(prestamoRepository.findById(5L)).thenReturn(Optional.of(prestamo));
        when(prestamoRepository.save(any(Prestamo.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        Prestamo devuelto = service.devolverLibro(5L);

        // Assert
        assertEquals(EstadoPrestamo.DEVUELTO, devuelto.getEstado());
        assertEquals(1, devuelto.getLibro().getEjemplaresDisponibles());
    }
}
