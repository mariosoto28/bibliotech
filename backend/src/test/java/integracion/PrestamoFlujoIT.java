package integracion;

import pe.edu.upeu.bibliotech.BibliotechApplication;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import pe.edu.upeu.bibliotech.model.EstadoEstudiante;
import pe.edu.upeu.bibliotech.model.EstadoPrestamo;
import pe.edu.upeu.bibliotech.model.Estudiante;
import pe.edu.upeu.bibliotech.model.Libro;
import pe.edu.upeu.bibliotech.repository.EstudianteRepository;
import pe.edu.upeu.bibliotech.repository.LibroRepository;
import pe.edu.upeu.bibliotech.repository.PrestamoRepository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * @SpringBootTest del flujo completo con base de datos H2 de prueba (perfil test).
 * Los datos se crean en @BeforeEach: no dependen de datos manuales.
 */
@SpringBootTest(classes = BibliotechApplication.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("@SpringBootTest - Flujo de prestamo y devolucion")
class PrestamoFlujoIT {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private LibroRepository libroRepository;
    @Autowired private EstudianteRepository estudianteRepository;
    @Autowired private PrestamoRepository prestamoRepository;

    private Libro libro;
    private Estudiante estudiante;

    @BeforeEach
    void datosControlados() {
        prestamoRepository.deleteAll();
        libroRepository.deleteAll();
        estudianteRepository.deleteAll();
        libro = libroRepository.save(new Libro("978-IT-1", "Refactoring", "Fowler", 1));
        estudiante = estudianteRepository.save(new Estudiante("70000001", "Ana", EstadoEstudiante.ACTIVO));
    }

    private String json(Long estudianteId, Long libroId) {
        return "{\"estudianteId\":" + estudianteId + ",\"libroId\":" + libroId + "}";
    }

    @Test
    @DisplayName("Registrar prestamo baja un ejemplar en la base de datos")
    void prestarBajaEjemplar() throws Exception {
        mockMvc.perform(post("/api/prestamos").contentType(MediaType.APPLICATION_JSON)
                        .content(json(estudiante.getId(), libro.getId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.ejemplaresDisponibles").value(0));

        assertEquals(0, libroRepository.findById(libro.getId()).orElseThrow().getEjemplaresDisponibles());
        assertEquals(1, prestamoRepository.countByEstudianteIdAndEstado(estudiante.getId(), EstadoPrestamo.ACTIVO));
    }

    @Test
    @DisplayName("Sin ejemplares el prestamo se rechaza (400) y no se guarda nada")
    void sinEjemplaresSeRechaza() throws Exception {
        libro.setEjemplaresDisponibles(0);
        libroRepository.save(libro);

        mockMvc.perform(post("/api/prestamos").contentType(MediaType.APPLICATION_JSON)
                        .content(json(estudiante.getId(), libro.getId())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("El libro no tiene ejemplares disponibles"));

        assertEquals(0, prestamoRepository.count());
    }

    @Test
    @DisplayName("Devolver restituye el ejemplar y una segunda devolucion se rechaza")
    void devolverRestituye() throws Exception {
        String respuesta = mockMvc.perform(post("/api/prestamos").contentType(MediaType.APPLICATION_JSON)
                        .content(json(estudiante.getId(), libro.getId())))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        JsonNode prestamo = objectMapper.readTree(respuesta);
        long prestamoId = prestamo.get("id").asLong();

        mockMvc.perform(put("/api/prestamos/" + prestamoId + "/devolucion"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("DEVUELTO"))
                .andExpect(jsonPath("$.ejemplaresDisponibles").value(1));
        assertEquals(1, libroRepository.findById(libro.getId()).orElseThrow().getEjemplaresDisponibles());

        mockMvc.perform(put("/api/prestamos/" + prestamoId + "/devolucion"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Un estudiante no puede tener mas de 3 prestamos activos")
    void limiteDeTresPrestamos() throws Exception {
        libro.setEjemplaresDisponibles(10);
        libroRepository.save(libro);
        for (int i = 0; i < 3; i++) {
            mockMvc.perform(post("/api/prestamos").contentType(MediaType.APPLICATION_JSON)
                            .content(json(estudiante.getId(), libro.getId())))
                    .andExpect(status().isCreated());
        }

        mockMvc.perform(post("/api/prestamos").contentType(MediaType.APPLICATION_JSON)
                        .content(json(estudiante.getId(), libro.getId())))
                .andExpect(status().isBadRequest());
        assertEquals(7, libroRepository.findById(libro.getId()).orElseThrow().getEjemplaresDisponibles());
    }

    @Test
    @DisplayName("Devolver un prestamo inexistente -> 404")
    void devolverInexistente() throws Exception {
        mockMvc.perform(put("/api/prestamos/999999/devolucion"))
                .andExpect(status().isNotFound());
    }
}
