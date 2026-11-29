package pe.edu.upeu.bibliotech.mockito;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.edu.upeu.bibliotech.dto.LibroRequest;
import pe.edu.upeu.bibliotech.exception.DuplicadoException;
import pe.edu.upeu.bibliotech.exception.RecursoNoEncontradoException;
import pe.edu.upeu.bibliotech.exception.ReglaNegocioException;
import pe.edu.upeu.bibliotech.model.Libro;
import pe.edu.upeu.bibliotech.repository.LibroRepository;
import pe.edu.upeu.bibliotech.service.LibroService;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Mockito - LibroService (RN-01 unicidad del ISBN)")
class LibroServiceTest {

    @Mock private LibroRepository libroRepository;
    @InjectMocks private LibroService libroService;

    @Test
    @DisplayName("Registra un libro valido y llama a save")
    void registraLibro() {
        // Arrange
        when(libroRepository.existsByIsbn("978-1")).thenReturn(false);
        when(libroRepository.save(any(Libro.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        Libro libro = libroService.registrar(new LibroRequest("978-1", "Clean Code", "Martin", 2));

        // Assert
        verify(libroRepository).save(any(Libro.class));
        assertEquals("978-1", libro.getIsbn());
    }

    @Test
    @DisplayName("ISBN duplicado se rechaza con never(save)")
    void isbnDuplicado() {
        // Arrange
        when(libroRepository.existsByIsbn("978-1")).thenReturn(true);

        // Act
        assertThrows(DuplicadoException.class,
                () -> libroService.registrar(new LibroRequest("978-1", "Clean Code", "Martin", 2)));

        // Assert
        verify(libroRepository, never()).save(any());
    }

    @Test
    @DisplayName("Dato invalido no consulta la base de datos")
    void datoInvalidoNoConsulta() {
        // Act
        assertThrows(ReglaNegocioException.class,
                () -> libroService.registrar(new LibroRequest("", "Clean Code", "Martin", 2)));

        // Assert
        verify(libroRepository, never()).existsByIsbn(any());
        verify(libroRepository, never()).save(any());
    }

    @Test
    @DisplayName("Buscar por id inexistente lanza 404")
    void buscarInexistente() {
        // Arrange
        when(libroRepository.findById(7L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(RecursoNoEncontradoException.class, () -> libroService.buscarPorId(7L));
    }

    @Test
    @DisplayName("Buscar y listar delegan en el repositorio")
    void buscarYListar() {
        // Arrange
        Libro libro = new Libro("978-1", "T", "A", 1);
        when(libroRepository.findById(1L)).thenReturn(Optional.of(libro));
        when(libroRepository.findAll()).thenReturn(List.of(libro));

        // Act + Assert
        assertEquals(libro, libroService.buscarPorId(1L));
        assertEquals(1, libroService.listar().size());
    }
}
