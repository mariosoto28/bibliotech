package pe.edu.upeu.bibliotech.service;

import pe.edu.upeu.bibliotech.dto.LibroRequest;
import pe.edu.upeu.bibliotech.exception.ReglaNegocioException;
import pe.edu.upeu.bibliotech.model.Libro;

/** Reglas de RN-01 que no necesitan base de datos (la unicidad del ISBN la verifica LibroService). */
public final class ValidadorLibro {

    public static final int ISBN_MAX = 20;

    private ValidadorLibro() {
    }

    /** Valida los datos y devuelve un Libro con los textos normalizados (sin espacios a los lados). */
    public static Libro validar(LibroRequest request) {
        if (request == null) {
            throw new ReglaNegocioException("Los datos del libro son obligatorios");
        }
        String isbn = Texto.limpiar(request.isbn());
        String titulo = Texto.limpiar(request.titulo());
        String autor = Texto.limpiar(request.autor());
        Integer ejemplares = request.ejemplaresDisponibles();

        if (isbn == null) {
            throw new ReglaNegocioException("El ISBN es obligatorio");
        }
        if (isbn.length() > ISBN_MAX) {
            throw new ReglaNegocioException("El ISBN no puede tener mas de " + ISBN_MAX + " caracteres");
        }
        if (titulo == null) {
            throw new ReglaNegocioException("El titulo es obligatorio");
        }
        if (autor == null) {
            throw new ReglaNegocioException("El autor es obligatorio");
        }
        if (ejemplares == null || ejemplares < 0) {
            throw new ReglaNegocioException("Los ejemplares disponibles deben ser 0 o mas");
        }
        return new Libro(isbn, titulo, autor, ejemplares);
    }
}
