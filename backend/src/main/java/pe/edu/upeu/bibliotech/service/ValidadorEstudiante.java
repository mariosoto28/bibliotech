package pe.edu.upeu.bibliotech.service;

import pe.edu.upeu.bibliotech.dto.EstudianteRequest;
import pe.edu.upeu.bibliotech.exception.ReglaNegocioException;
import pe.edu.upeu.bibliotech.model.EstadoEstudiante;
import pe.edu.upeu.bibliotech.model.Estudiante;

/** Reglas de RN-02 que no necesitan base de datos (la unicidad del DNI la verifica EstudianteService). */
public final class ValidadorEstudiante {

    private ValidadorEstudiante() {
    }

    /** Valida los datos y devuelve un Estudiante con estado inicial ACTIVO. */
    public static Estudiante validar(EstudianteRequest request) {
        if (request == null) {
            throw new ReglaNegocioException("Los datos del estudiante son obligatorios");
        }
        String dni = Texto.limpiar(request.dni());
        String nombre = Texto.limpiar(request.nombre());

        if (dni == null) {
            throw new ReglaNegocioException("El DNI es obligatorio");
        }
        if (!dni.matches("\\d{8}")) {
            throw new ReglaNegocioException("El DNI debe tener exactamente 8 digitos");
        }
        if (nombre == null) {
            throw new ReglaNegocioException("El nombre es obligatorio");
        }
        return new Estudiante(dni, nombre, EstadoEstudiante.ACTIVO);
    }
}
