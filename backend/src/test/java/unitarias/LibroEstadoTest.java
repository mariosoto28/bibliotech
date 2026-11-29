package unitarias;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import pe.edu.upeu.bibliotech.model.EstadoLibro;
import pe.edu.upeu.bibliotech.model.Libro;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** CA-06 / CA-07: el estado del libro se calcula a partir de ejemplares_disponibles. */
@DisplayName("CA-06/CA-07 - Estado calculado del libro")
class LibroEstadoTest {

    @ParameterizedTest(name = "{0} ejemplares -> {1}")
    @CsvSource({"0, NO_DISPONIBLE", "1, DISPONIBLE", "10, DISPONIBLE"})
    void estadoSegunEjemplares(int ejemplares, EstadoLibro esperado) {
        // Arrange
        Libro libro = new Libro("978-1", "T", "A", ejemplares);

        // Act
        EstadoLibro estado = libro.getEstado();

        // Assert
        assertEquals(esperado, estado);
    }

    @Test
    @DisplayName("Ejemplares nulos se consideran NO_DISPONIBLE (rama no cubierta en JaCoCo)")
    void ejemplaresNulos() {
        // Arrange
        Libro libro = new Libro("978-1", "T", "A", null);

        // Act
        EstadoLibro estado = libro.getEstado();

        // Assert
        assertEquals(EstadoLibro.NO_DISPONIBLE, estado);
    }

    @ParameterizedTest(name = "prestar desde {0} deja {1}")
    @CsvSource({"1, 0", "3, 2"})
    void prestarYDevolverEjemplar(int inicial, int despuesDePrestar) {
        // Arrange
        Libro libro = new Libro("978-1", "T", "A", inicial);

        // Act
        libro.prestarEjemplar();
        int trasPrestar = libro.getEjemplaresDisponibles();
        libro.devolverEjemplar();

        // Assert
        assertEquals(despuesDePrestar, trasPrestar);
        assertEquals(inicial, libro.getEjemplaresDisponibles());
    }
}
