package pe.edu.upeu.bibliotech.service;

final class Texto {

    private Texto() {
    }

    /** Devuelve el texto sin espacios a los lados, o null si es nulo o queda vacio. */
    static String limpiar(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        return valor.trim();
    }
}
