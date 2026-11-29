package pe.edu.upeu.bibliotech.unitarias;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import pe.edu.upeu.bibliotech.dto.LibroRequest;
import pe.edu.upeu.bibliotech.exception.ReglaNegocioException;
import pe.edu.upeu.bibliotech.model.EstadoLibro;
import pe.edu.upeu.bibliotech.model.Libro;
import pe.edu.upeu.bibliotech.service.ValidadorLibro;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** RN-01 Registrar libro. Casos CP01 a CP06 (docs/casos-de-prueba.md) con patron AAA. */
@DisplayName("RN-01 - Validaciones de libro")
class ValidadorLibroTest {

    @Test
    @DisplayName("CP01 - Libro con datos validos se acepta y queda DISPONIBLE")
    void cp01_libroValido() {
        // Arrange
        LibroRequest request = new LibroRequest("978-6123456789", "Clean Code", "Robert C. Martin", 5);

        // Act
        Libro libro = ValidadorLibro.validar(request);

        // Assert
        assertEquals("978-6123456789", libro.getIsbn());
        assertEquals(5, libro.getEjemplaresDisponibles());
        assertEquals(EstadoLibro.DISPONIBLE, libro.getEstado());
    }

    @ParameterizedTest(name = "CP02 - ISBN \"{0}\" se rechaza")
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t"})
    void cp02_isbnObligatorio(String isbn) {
        // Arrange
        LibroRequest request = new LibroRequest(isbn, "Clean Code", "Robert C. Martin", 5);

        // Act
        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class, () -> ValidadorLibro.validar(request));

        // Assert
        assertEquals("El ISBN es obligatorio", ex.getMessage());
    }

    @Test
    @DisplayName("CP03 - Titulo vacio se rechaza")
    void cp03_tituloObligatorio() {
        // Arrange
        LibroRequest request = new LibroRequest("978-1", "", "Robert C. Martin", 5);

        // Act
        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class, () -> ValidadorLibro.validar(request));

        // Assert
        assertEquals("El titulo es obligatorio", ex.getMessage());
    }

    @Test
    @DisplayName("CP04 - Autor nulo se rechaza")
    void cp04_autorObligatorio() {
        // Arrange
        LibroRequest request = new LibroRequest("978-1", "Clean Code", null, 5);

        // Act
        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class, () -> ValidadorLibro.validar(request));

        // Assert
        assertEquals("El autor es obligatorio", ex.getMessage());
    }

    @ParameterizedTest(name = "CP05 - ejemplares = {0} se rechaza (borde inferior)")
    @ValueSource(ints = {-1, -100})
    void cp05_ejemplaresNegativos(int ejemplares) {
        // Arrange
        LibroRequest request = new LibroRequest("978-1", "Clean Code", "Robert C. Martin", ejemplares);

        // Act
        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class, () -> ValidadorLibro.validar(request));

        // Assert
        assertEquals("Los ejemplares disponibles deben ser 0 o mas", ex.getMessage());
    }

    @Test
    @DisplayName("CP05b - ejemplares nulo se rechaza")
    void cp05b_ejemplaresNulo() {
        // Arrange
        LibroRequest request = new LibroRequest("978-1", "Clean Code", "Robert C. Martin", null);

        // Act + Assert
        assertThrows(ReglaNegocioException.class, () -> ValidadorLibro.validar(request));
    }

    @Test
    @DisplayName("CP06 - ejemplares = 0 se acepta (borde) y el libro queda NO_DISPONIBLE")
    void cp06_ejemplaresCeroEsBorde() {
        // Arrange
        LibroRequest request = new LibroRequest("978-1", "Clean Code", "Robert C. Martin", 0);

        // Act
        Libro libro = ValidadorLibro.validar(request);

        // Assert
        assertEquals(0, libro.getEjemplaresDisponibles());
        assertEquals(EstadoLibro.NO_DISPONIBLE, libro.getEstado());
    }

    @Test
    @DisplayName("Borde - ISBN de 20 caracteres se acepta y de 21 se rechaza")
    void isbnLongitudMaxima() {
        // Arrange
        LibroRequest limite = new LibroRequest("1".repeat(20), "T", "A", 1);
        LibroRequest excedido = new LibroRequest("1".repeat(21), "T", "A", 1);

        // Act
        Libro libro = ValidadorLibro.validar(limite);

        // Assert
        assertEquals(20, libro.getIsbn().length());
        assertThrows(ReglaNegocioException.class, () -> ValidadorLibro.validar(excedido));
    }

    @Test
    @DisplayName("Los espacios a los lados se eliminan antes de guardar")
    void normalizaEspacios() {
        // Arrange
        LibroRequest request = new LibroRequest("  978-1  ", "  Clean Code ", " Martin ", 1);

        // Act
        Libro libro = ValidadorLibro.validar(request);

        // Assert
        assertEquals("978-1", libro.getIsbn());
        assertEquals("Clean Code", libro.getTitulo());
        assertEquals("Martin", libro.getAutor());
    }

    @Test
    @DisplayName("Solicitud nula se rechaza")
    void solicitudNula() {
        assertThrows(ReglaNegocioException.class, () -> ValidadorLibro.validar(null));
    }
}
