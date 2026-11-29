package pe.edu.upeu.bibliotech.service;

import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Component;

import java.util.function.Supplier;

/**
 * Hallazgo H-03 (JMeter): con muchos prestamos simultaneos del mismo libro, el bloqueo optimista (H-01)
 * devolvia 409 en el 14.5 % de las solicitudes. Se reintenta la operacion completa en una transaccion
 * nueva; si el conflicto persiste tras los intentos, se propaga (409).
 */
@Component
public class ReintentoConcurrencia {

    public static final int MAX_INTENTOS = 5;
    private static final long ESPERA_BASE_MS = 15;

    public <T> T ejecutar(Supplier<T> operacion) {
        OptimisticLockingFailureException ultimo = null;
        for (int intento = 1; intento <= MAX_INTENTOS; intento++) {
            try {
                return operacion.get();
            } catch (OptimisticLockingFailureException conflicto) {
                ultimo = conflicto;
                esperar(intento);
            }
        }
        throw ultimo;
    }

    private void esperar(int intento) {
        try {
            Thread.sleep(ESPERA_BASE_MS * intento + (long) (Math.random() * ESPERA_BASE_MS));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
