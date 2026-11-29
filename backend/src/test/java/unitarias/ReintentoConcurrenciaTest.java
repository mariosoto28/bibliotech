package unitarias;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import pe.edu.upeu.bibliotech.model.Libro;
import pe.edu.upeu.bibliotech.service.ReintentoConcurrencia;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** H-03: reintento ante conflictos de bloqueo optimista. */
@DisplayName("H-03 - Reintento ante conflictos de concurrencia")
class ReintentoConcurrenciaTest {

    private final ReintentoConcurrencia reintento = new ReintentoConcurrencia();

    @Test
    @DisplayName("Si el primer intento choca, el segundo devuelve el resultado")
    void reintentaYTieneExito() {
        // Arrange
        AtomicInteger llamadas = new AtomicInteger();

        // Act
        String resultado = reintento.ejecutar(() -> {
            if (llamadas.incrementAndGet() == 1) {
                throw new ObjectOptimisticLockingFailureException(Libro.class, 1L);
            }
            return "ok";
        });

        // Assert
        assertEquals("ok", resultado);
        assertEquals(2, llamadas.get());
    }

    @Test
    @DisplayName("Si el conflicto persiste, se propaga tras el maximo de intentos")
    void conflictoPersistenteSePropaga() {
        // Arrange
        AtomicInteger llamadas = new AtomicInteger();

        // Act
        assertThrows(ObjectOptimisticLockingFailureException.class, () -> reintento.ejecutar(() -> {
            llamadas.incrementAndGet();
            throw new ObjectOptimisticLockingFailureException(Libro.class, 1L);
        }));

        // Assert
        assertEquals(ReintentoConcurrencia.MAX_INTENTOS, llamadas.get());
    }

    @Test
    @DisplayName("Las reglas de negocio no se reintentan")
    void otrasExcepcionesNoSeReintentan() {
        // Arrange
        AtomicInteger llamadas = new AtomicInteger();

        // Act
        assertThrows(IllegalStateException.class, () -> reintento.ejecutar(() -> {
            llamadas.incrementAndGet();
            throw new IllegalStateException("regla");
        }));

        // Assert
        assertEquals(1, llamadas.get());
    }
}
