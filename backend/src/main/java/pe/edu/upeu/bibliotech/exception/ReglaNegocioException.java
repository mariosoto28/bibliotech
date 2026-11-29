package pe.edu.upeu.bibliotech.exception;

/** Se lanza cuando los datos violan una regla de negocio (HTTP 400). */
public class ReglaNegocioException extends RuntimeException {
    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
