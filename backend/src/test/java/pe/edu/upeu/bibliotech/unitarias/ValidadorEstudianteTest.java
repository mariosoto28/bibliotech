package pe.edu.upeu.bibliotech.unitarias;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import pe.edu.upeu.bibliotech.dto.EstudianteRequest;
import pe.edu.upeu.bibliotech.exception.ReglaNegocioException;
import pe.edu.upeu.bibliotech.model.EstadoEstudiante;
import pe.edu.upeu.bibliotech.model.Estudiante;
import pe.edu.upeu.bibliotech.service.ValidadorEstudiante;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** RN-02 Registrar estudiante. Casos CP07 a CP10 con patron AAA. */
@DisplayName("RN-02 - Validaciones de estudiante")
class ValidadorEstudianteTest {

    @Test
    @DisplayName("CP07 - Estudiante valido se acepta con estado inicial ACTIVO")
    void cp07_estudianteValidoQuedaActivo() {
        // Arrange
        EstudianteRequest request = new EstudianteRequest("70123456", "Mario Soto");

        // Act
        Estudiante estudiante = ValidadorEstudiante.validar(request);

        // Assert
        assertEquals("70123456", estudiante.getDni());
        assertEquals("Mario Soto", estudiante.getNombre());
        assertEquals(EstadoEstudiante.ACTIVO, estudiante.getEstado());
    }

    @ParameterizedTest(name = "CP08 - DNI \"{0}\" se rechaza por obligatorio")
    @NullAndEmptySource
    @ValueSource(strings = {"  "})
    void cp08_dniObligatorio(String dni) {
        // Arrange
        EstudianteRequest request = new EstudianteRequest(dni, "Mario Soto");

        // Act
        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class, () -> ValidadorEstudiante.validar(request));

        // Assert
        assertEquals("El DNI es obligatorio", ex.getMessage());
    }

    @ParameterizedTest(name = "CP09 - DNI \"{0}\" tiene formato invalido")
    @ValueSource(strings = {"1234567", "123456789", "7012345A", "7012-456"})
    void cp09_dniFormato(String dni) {
        // Arrange
        EstudianteRequest request = new EstudianteRequest(dni, "Mario Soto");

        // Act
        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class, () -> ValidadorEstudiante.validar(request));

        // Assert
        assertEquals("El DNI debe tener exactamente 8 digitos", ex.getMessage());
    }

    @ParameterizedTest(name = "CP10 - nombre \"{0}\" se rechaza")
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void cp10_nombreObligatorio(String nombre) {
        // Arrange
        EstudianteRequest request = new EstudianteRequest("70123456", nombre);

        // Act
        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class, () -> ValidadorEstudiante.validar(request));

        // Assert
        assertEquals("El nombre es obligatorio", ex.getMessage());
    }

    @Test
    @DisplayName("Solicitud nula se rechaza")
    void solicitudNula() {
        assertThrows(ReglaNegocioException.class, () -> ValidadorEstudiante.validar(null));
    }
}
