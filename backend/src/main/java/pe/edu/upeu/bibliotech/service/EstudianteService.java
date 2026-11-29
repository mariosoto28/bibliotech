package pe.edu.upeu.bibliotech.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.upeu.bibliotech.dto.EstudianteRequest;
import pe.edu.upeu.bibliotech.exception.DuplicadoException;
import pe.edu.upeu.bibliotech.model.Estudiante;
import pe.edu.upeu.bibliotech.repository.EstudianteRepository;

import java.util.List;

/** RN-02: Registrar estudiante. */
@Service
public class EstudianteService {

    private final EstudianteRepository estudianteRepository;

    public EstudianteService(EstudianteRepository estudianteRepository) {
        this.estudianteRepository = estudianteRepository;
    }

    @Transactional(readOnly = true)
    public List<Estudiante> listar() {
        return estudianteRepository.findAll();
    }

    @Transactional
    public Estudiante registrar(EstudianteRequest request) {
        Estudiante estudiante = ValidadorEstudiante.validar(request);   // estado inicial ACTIVO
        if (estudianteRepository.existsByDni(estudiante.getDni())) {
            throw new DuplicadoException("Ya existe un estudiante con el DNI " + estudiante.getDni());
        }
        return estudianteRepository.save(estudiante);
    }
}
