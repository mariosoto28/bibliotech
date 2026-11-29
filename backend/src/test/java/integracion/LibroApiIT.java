package integracion;

import pe.edu.upeu.bibliotech.BibliotechApplication;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import pe.edu.upeu.bibliotech.repository.EstudianteRepository;
import pe.edu.upeu.bibliotech.repository.LibroRepository;
import pe.edu.upeu.bibliotech.repository.PrestamoRepository;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = BibliotechApplication.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("@SpringBootTest - Registro de libros y estudiantes contra H2")
class LibroApiIT {

    @Autowired private MockMvc mockMvc;
    @Autowired private LibroRepository libroRepository;
    @Autowired private EstudianteRepository estudianteRepository;
    @Autowired private PrestamoRepository prestamoRepository;

    @BeforeEach
    void limpiar() {
        prestamoRepository.deleteAll();
        libroRepository.deleteAll();
        estudianteRepository.deleteAll();
    }

    @Test
    @DisplayName("Registrar un libro y verlo en la lista; el ISBN repetido devuelve 400")
    void registrarYListar() throws Exception {
        String body = "{\"isbn\":\"978-IT-2\",\"titulo\":\"DDD\",\"autor\":\"Evans\",\"ejemplaresDisponibles\":0}";
        mockMvc.perform(post("/api/libros").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("NO_DISPONIBLE"));

        mockMvc.perform(get("/api/libros"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].isbn").value("978-IT-2"));

        mockMvc.perform(post("/api/libros").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Registrar estudiante queda ACTIVO; DNI repetido -> 400; DNI invalido -> 400")
    void registrarEstudiante() throws Exception {
        String body = "{\"dni\":\"71234567\",\"nombre\":\"Luis\"}";
        mockMvc.perform(post("/api/estudiantes").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("ACTIVO"));
        mockMvc.perform(post("/api/estudiantes").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/estudiantes").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"dni\":\"123\",\"nombre\":\"Luis\"}"))
                .andExpect(status().isBadRequest());
    }
}
