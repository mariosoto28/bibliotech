package pe.edu.upeu.bibliotech.unitarias;

import org.junit.jupiter.api.BeforeEach;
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
 * Metodo del camino basico para registrarPrestamo() (RN-03).
 * Grafo y calculo en docs/camino-basico.md: V(G) = 4 decisiones + 1 = 5 caminos independientes.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Camino basico - registrarPrestamo() V(G)=5")
class CaminoBasicoRegistrarPrestamoTest {

    @Mock private PrestamoRepository prestamoRepository;
    @Mock private LibroRepository libroRepository;
    @Mock private EstudianteRepository estudianteRepository;
    @InjectMocks private PrestamoService service;

    private Libro libro;
    private Estudiante estudiante;

    @BeforeEach
    void setUp() {
        libro = new Libro("978-1", "Clean Code", "Martin", 2);
        libro.setId(10L);
        estudiante = new Estudiante("70123456", "Mario", EstadoEstudiante.ACTIVO);
        estudiante.setId(1L);
    }

    @Test
    @DisplayName("Camino 1: 1-2-3-11 (D1 falso: el libro no existe)")
    void camino1_libroNoExiste() {
        // Arrange
        when(libroRepository.findById(10L)).thenReturn(Optional.empty());

        // Act + Assert
        RecursoNoEncontradoException ex = assertThrows(RecursoNoEncontradoException.class,
                () -> service.registrarPrestamo(1L, 10L));
        assertEquals("El libro no existe", ex.getMessage());
    }

    @Test
    @DisplayName("Camino 2: 1-2-4-5-11 (D2 falso: sin ejemplares)")
    void camino2_sinEjemplares() {
        // Arrange
        libro.setEjemplaresDisponibles(0);
        when(libroRepository.findById(10L)).thenReturn(Optional.of(libro));

        // Act + Assert
        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                () -> service.registrarPrestamo(1L, 10L));
        assertEquals("El libro no tiene ejemplares disponibles", ex.getMessage());
    }

    @Test
    @DisplayName("Camino 3: 1-2-4-6-7-11 (D3 falso: estudiante INACTIVO)")
    void camino3_estudianteInactivo() {
        // Arrange
        estudiante.setEstado(EstadoEstudiante.INACTIVO);
        when(libroRepository.findById(10L)).thenReturn(Optional.of(libro));
        when(estudianteRepository.findById(1L)).thenReturn(Optional.of(estudiante));

        // Act + Assert
        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                () -> service.registrarPrestamo(1L, 10L));
        assertEquals("El estudiante no existe o no esta ACTIVO", ex.getMessage());
    }

    @Test
    @DisplayName("Camino 4: 1-2-4-6-8-9-11 (D4 falso: ya tiene 3 prestamos activos)")
    void camino4_limiteDePrestamos() {
        // Arrange
        when(libroRepository.findById(10L)).thenReturn(Optional.of(libro));
        when(estudianteRepository.findById(1L)).thenReturn(Optional.of(estudiante));
        when(prestamoRepository.countByEstudianteIdAndEstado(1L, EstadoPrestamo.ACTIVO)).thenReturn(3L);

        // Act + Assert
        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                () -> service.registrarPrestamo(1L, 10L));
        assertEquals("El estudiante ya tiene 3 prestamos activos", ex.getMessage());
    }

    @Test
    @DisplayName("Camino 5: 1-2-4-6-8-10-11 (todas verdaderas: prestamo registrado)")
    void camino5_prestamoExitoso() {
        // Arrange (borde: 2 prestamos activos todavia permite prestar)
        when(libroRepository.findById(10L)).thenReturn(Optional.of(libro));
        when(estudianteRepository.findById(1L)).thenReturn(Optional.of(estudiante));
        when(prestamoRepository.countByEstudianteIdAndEstado(1L, EstadoPrestamo.ACTIVO)).thenReturn(2L);
        when(prestamoRepository.save(any(Prestamo.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        Prestamo prestamo = service.registrarPrestamo(1L, 10L);

        // Assert
        assertEquals(EstadoPrestamo.ACTIVO, prestamo.getEstado());
        assertEquals(1, libro.getEjemplaresDisponibles());
    }
}
