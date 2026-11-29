package pe.edu.upeu.bibliotech.dto;

import pe.edu.upeu.bibliotech.model.EstadoPrestamo;
import pe.edu.upeu.bibliotech.model.Prestamo;

import java.time.LocalDate;

public record PrestamoResponse(Long id, LocalDate fechaPrestamo, EstadoPrestamo estado,
                               Long estudianteId, String estudianteNombre,
                               Long libroId, String libroTitulo, Integer ejemplaresDisponibles) {

    public static PrestamoResponse de(Prestamo p) {
        return new PrestamoResponse(p.getId(), p.getFechaPrestamo(), p.getEstado(),
                p.getEstudiante().getId(), p.getEstudiante().getNombre(),
                p.getLibro().getId(), p.getLibro().getTitulo(), p.getLibro().getEjemplaresDisponibles());
    }
}
