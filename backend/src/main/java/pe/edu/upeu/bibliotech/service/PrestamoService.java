package pe.edu.upeu.bibliotech.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.upeu.bibliotech.exception.RecursoNoEncontradoException;
import pe.edu.upeu.bibliotech.exception.ReglaNegocioException;
import pe.edu.upeu.bibliotech.model.EstadoEstudiante;
import pe.edu.upeu.bibliotech.model.EstadoPrestamo;
import pe.edu.upeu.bibliotech.model.Estudiante;
import pe.edu.upeu.bibliotech.model.Libro;
import pe.edu.upeu.bibliotech.model.Prestamo;
import pe.edu.upeu.bibliotech.repository.EstudianteRepository;
import pe.edu.upeu.bibliotech.repository.LibroRepository;
import pe.edu.upeu.bibliotech.repository.PrestamoRepository;

import java.util.List;

/** RN-03 (registrar prestamo) y RN-04 (devolver libro). */
@Service
public class PrestamoService {

    public static final int MAX_PRESTAMOS_ACTIVOS = 3;

    private final PrestamoRepository prestamoRepository;
    private final LibroRepository libroRepository;
    private final EstudianteRepository estudianteRepository;

    public PrestamoService(PrestamoRepository prestamoRepository,
                           LibroRepository libroRepository,
                           EstudianteRepository estudianteRepository) {
        this.prestamoRepository = prestamoRepository;
        this.libroRepository = libroRepository;
        this.estudianteRepository = estudianteRepository;
    }

    @Transactional(readOnly = true)
    public List<Prestamo> listar() {
        return prestamoRepository.findAll();
    }

    /**
     * RN-03. Decisiones en el orden del enunciado (ver docs/camino-basico.md):
     * D1 libro existe, D2 hay ejemplares, D3 estudiante ACTIVO, D4 menos de 3 prestamos activos.
     */
    @Transactional
    public Prestamo registrarPrestamo(Long estudianteId, Long libroId) {
        Libro libro = libroRepository.findById(libroId).orElse(null);
        if (libro == null) {                                                         // D1
            throw new RecursoNoEncontradoException("El libro no existe");
        }
        if (libro.getEjemplaresDisponibles() <= 0) {                                 // D2
            throw new ReglaNegocioException("El libro no tiene ejemplares disponibles");
        }
        Estudiante estudiante = estudianteRepository.findById(estudianteId)
                .filter(e -> e.getEstado() == EstadoEstudiante.ACTIVO)
                .orElse(null);
        if (estudiante == null) {                                                    // D3
            throw new ReglaNegocioException("El estudiante no existe o no esta ACTIVO");
        }
        long activos = prestamoRepository.countByEstudianteIdAndEstado(estudianteId, EstadoPrestamo.ACTIVO);
        if (activos >= MAX_PRESTAMOS_ACTIVOS) {                                      // D4
            throw new ReglaNegocioException("El estudiante ya tiene " + MAX_PRESTAMOS_ACTIVOS + " prestamos activos");
        }
        libro.prestarEjemplar();
        libroRepository.save(libro);
        return prestamoRepository.save(new Prestamo(estudiante, libro));
    }

    /**
     * RN-04. Decisiones: D1 el prestamo existe, D2 el prestamo esta ACTIVO.
     */
    @Transactional
    public Prestamo devolverLibro(Long prestamoId) {
        Prestamo prestamo = prestamoRepository.findById(prestamoId).orElse(null);
        if (prestamo == null) {                                                      // D1
            throw new RecursoNoEncontradoException("El prestamo no existe");
        }
        if (prestamo.getEstado() != EstadoPrestamo.ACTIVO) {                         // D2
            throw new ReglaNegocioException("El prestamo ya fue devuelto");
        }
        Libro libro = prestamo.getLibro();
        libro.devolverEjemplar();
        libroRepository.save(libro);
        prestamo.setEstado(EstadoPrestamo.DEVUELTO);
        return prestamoRepository.save(prestamo);
    }
}
