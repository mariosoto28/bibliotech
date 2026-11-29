package pe.edu.upeu.bibliotech.dto;

import pe.edu.upeu.bibliotech.model.EstadoLibro;
import pe.edu.upeu.bibliotech.model.Libro;

public record LibroResponse(Long id, String isbn, String titulo, String autor,
                            Integer ejemplaresDisponibles, EstadoLibro estado) {

    public static LibroResponse de(Libro libro) {
        return new LibroResponse(libro.getId(), libro.getIsbn(), libro.getTitulo(), libro.getAutor(),
                libro.getEjemplaresDisponibles(), libro.getEstado());
    }
}
