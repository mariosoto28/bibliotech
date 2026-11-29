package pe.edu.upeu.bibliotech.dto;

import pe.edu.upeu.bibliotech.model.EstadoEstudiante;
import pe.edu.upeu.bibliotech.model.Estudiante;

public record EstudianteResponse(Long id, String dni, String nombre, EstadoEstudiante estado) {

    public static EstudianteResponse de(Estudiante e) {
        return new EstudianteResponse(e.getId(), e.getDni(), e.getNombre(), e.getEstado());
    }
}
