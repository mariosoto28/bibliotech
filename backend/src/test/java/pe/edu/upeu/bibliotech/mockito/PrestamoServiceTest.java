package pe.edu.upeu.bibliotech.mockito;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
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

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/** PrestamoService con repositorios simulados (patron de MatriculaServiceTest, Sesion 3). */
@ExtendWith(MockitoExtension.class)
@DisplayName("Mockito - PrestamoService")
class PrestamoServiceTest {

    @Mock private PrestamoRepository prestamoRepository;
    @Mock private LibroRepository libroRepository;
    @Mock private EstudianteRepository estudianteRepository;
    @InjectMocks private PrestamoService prestamoService;

    private Libro libro;
    private Estudiante estudiante;

    @BeforeEach
    void setUp() {
        libro = new Libro("978-1", "Clean Code", "Martin", 3);
        libro.setId(10L);
        estudiante = new Estudiante("70123456", "Mario", EstadoEstudiante.ACTIVO);
        estudiante.setId(1L);
    }

    @Test
    @DisplayName("Exito: registra el prestamo, baja un ejemplar y llama a save una vez")
    void registrarPrestamoExitoso() {
        // Arrange
        when(libroRepository.findById(10L)).thenReturn(Optional.of(libro));
        when(estudianteRepository.findById(1L)).thenReturn(Optional.of(estudiante));
        when(prestamoRepository.countByEstudianteIdAndEstado(1L, EstadoPrestamo.ACTIVO)).thenReturn(0L);
        when(prestamoRepository.save(any(Prestamo.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        Prestamo resultado = prestamoService.registrarPrestamo(1L, 10L);

        // Assert
        ArgumentCaptor<Prestamo> captor = ArgumentCaptor.forClass(Prestamo.class);
        verify(prestamoRepository, times(1)).save(captor.capture());
        verify(libroRepository).save(libro);
        assertSame(estudiante, captor.getValue().getEstudiante());
        assertEquals(EstadoPrestamo.ACTIVO, resultado.getEstado());
        assertEquals(2, libro.getEjemplaresDisponibles());
    }

    @Test
    @DisplayName("Rechazo: libro inexistente -> nunca consulta al estudiante ni guarda")
    void rechazaLibroInexistente() {
        // Arrange
        when(libroRepository.findById(10L)).thenReturn(Optional.empty());

        // Act
        assertThrows(RecursoNoEncontradoException.class, () -> prestamoService.registrarPrestamo(1L, 10L));

        // Assert
        verifyNoInteractions(estudianteRepository);
        verify(prestamoRepository, never()).save(any());
        verify(libroRepository, never()).save(any());
    }

    @Test
    @DisplayName("Rechazo: sin ejemplares -> never(save)")
    void rechazaSinEjemplares() {
        // Arrange
        libro.setEjemplaresDisponibles(0);
        when(libroRepository.findById(10L)).thenReturn(Optional.of(libro));

        // Act
        assertThrows(ReglaNegocioException.class, () -> prestamoService.registrarPrestamo(1L, 10L));

        // Assert
        verify(prestamoRepository, never()).save(any());
        verify(libroRepository, never()).save(any());
        assertEquals(0, libro.getEjemplaresDisponibles());
    }

    @Test
    @DisplayName("Rechazo: estudiante inexistente -> never(save)")
    void rechazaEstudianteInexistente() {
        // Arrange
        when(libroRepository.findById(10L)).thenReturn(Optional.of(libro));
        when(estudianteRepository.findById(1L)).thenReturn(Optional.empty());

        // Act
        assertThrows(ReglaNegocioException.class, () -> prestamoService.registrarPrestamo(1L, 10L));

        // Assert
        verify(prestamoRepository, never()).countByEstudianteIdAndEstado(anyLong(), any());
        verify(prestamoRepository, never()).save(any());
    }

    @Test
    @DisplayName("Rechazo: 3 prestamos activos -> never(save) y el ejemplar no baja")
    void rechazaLimiteDePrestamos() {
        // Arrange
        when(libroRepository.findById(10L)).thenReturn(Optional.of(libro));
        when(estudianteRepository.findById(1L)).thenReturn(Optional.of(estudiante));
        when(prestamoRepository.countByEstudianteIdAndEstado(1L, EstadoPrestamo.ACTIVO)).thenReturn(3L);

        // Act
        assertThrows(ReglaNegocioException.class, () -> prestamoService.registrarPrestamo(1L, 10L));

        // Assert
        verify(prestamoRepository, never()).save(any());
        verify(libroRepository, never()).save(any());
        assertEquals(3, libro.getEjemplaresDisponibles());
    }

    @Test
    @DisplayName("Exito: devolver sube un ejemplar y guarda el prestamo DEVUELTO")
    void devolverExitoso() {
        // Arrange
        Prestamo prestamo = new Prestamo(estudiante, libro);
        prestamo.setId(5L);
        when(prestamoRepository.findById(5L)).thenReturn(Optional.of(prestamo));
        when(prestamoRepository.save(prestamo)).thenReturn(prestamo);

        // Act
        Prestamo resultado = prestamoService.devolverLibro(5L);

        // Assert
        verify(libroRepository).save(libro);
        verify(prestamoRepository).save(prestamo);
        assertEquals(EstadoPrestamo.DEVUELTO, resultado.getEstado());
        assertEquals(4, libro.getEjemplaresDisponibles());
    }

    @Test
    @DisplayName("Rechazo: devolver un prestamo inexistente -> never(save)")
    void devolverInexistente() {
        // Arrange
        when(prestamoRepository.findById(5L)).thenReturn(Optional.empty());

        // Act
        assertThrows(RecursoNoEncontradoException.class, () -> prestamoService.devolverLibro(5L));

        // Assert
        verify(prestamoRepository, never()).save(any());
        verifyNoInteractions(libroRepository);
    }

    @Test
    @DisplayName("Rechazo: devolver dos veces -> never(save)")
    void devolverDosVeces() {
        // Arrange
        Prestamo prestamo = new Prestamo(estudiante, libro);
        prestamo.setEstado(EstadoPrestamo.DEVUELTO);
        when(prestamoRepository.findById(5L)).thenReturn(Optional.of(prestamo));

        // Act
        assertThrows(ReglaNegocioException.class, () -> prestamoService.devolverLibro(5L));

        // Assert
        verify(prestamoRepository, never()).save(any());
        verify(libroRepository, never()).save(any());
    }

    @Test
    @DisplayName("Listar delega en el repositorio")
    void listar() {
        // Arrange
        when(prestamoRepository.findAll()).thenReturn(List.of(new Prestamo(estudiante, libro)));

        // Act
        List<Prestamo> lista = prestamoService.listar();

        // Assert
        assertEquals(1, lista.size());
        verify(prestamoRepository).findAll();
    }
}
