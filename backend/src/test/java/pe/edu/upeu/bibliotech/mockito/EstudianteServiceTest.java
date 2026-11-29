package pe.edu.upeu.bibliotech.mockito;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.edu.upeu.bibliotech.dto.EstudianteRequest;
import pe.edu.upeu.bibliotech.exception.DuplicadoException;
import pe.edu.upeu.bibliotech.model.EstadoEstudiante;
import pe.edu.upeu.bibliotech.model.Estudiante;
import pe.edu.upeu.bibliotech.repository.EstudianteRepository;
import pe.edu.upeu.bibliotech.service.EstudianteService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Mockito - EstudianteService (RN-02 unicidad del DNI)")
class EstudianteServiceTest {

    @Mock private EstudianteRepository estudianteRepository;
    @InjectMocks private EstudianteService estudianteService;

    @Test
    @DisplayName("Registra al estudiante con estado ACTIVO")
    void registraActivo() {
        // Arrange
        when(estudianteRepository.existsByDni("70123456")).thenReturn(false);
        when(estudianteRepository.save(any(Estudiante.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        Estudiante e = estudianteService.registrar(new EstudianteRequest("70123456", "Mario"));

        // Assert
        verify(estudianteRepository).save(any(Estudiante.class));
        assertEquals(EstadoEstudiante.ACTIVO, e.getEstado());
    }

    @Test
    @DisplayName("DNI duplicado se rechaza con never(save)")
    void dniDuplicado() {
        // Arrange
        when(estudianteRepository.existsByDni("70123456")).thenReturn(true);

        // Act
        assertThrows(DuplicadoException.class,
                () -> estudianteService.registrar(new EstudianteRequest("70123456", "Mario")));

        // Assert
        verify(estudianteRepository, never()).save(any());
    }

    @Test
    @DisplayName("Listar delega en el repositorio")
    void listar() {
        // Arrange
        when(estudianteRepository.findAll()).thenReturn(List.of());

        // Act + Assert
        assertEquals(0, estudianteService.listar().size());
    }
}
