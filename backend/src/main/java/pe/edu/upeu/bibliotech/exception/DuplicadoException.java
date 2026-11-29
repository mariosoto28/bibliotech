package pe.edu.upeu.bibliotech.exception;

/** Se lanza cuando se intenta registrar un ISBN o DNI que ya existe (HTTP 409). */
public class DuplicadoException extends RuntimeException {
    public DuplicadoException(String mensaje) {
        super(mensaje);
    }
}
