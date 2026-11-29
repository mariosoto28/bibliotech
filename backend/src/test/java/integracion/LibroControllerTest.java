package integracion;

import pe.edu.upeu.bibliotech.BibliotechApplication;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import pe.edu.upeu.bibliotech.controller.LibroController;
import pe.edu.upeu.bibliotech.dto.LibroRequest;
import pe.edu.upeu.bibliotech.exception.DuplicadoException;
import pe.edu.upeu.bibliotech.exception.RecursoNoEncontradoException;
import pe.edu.upeu.bibliotech.exception.ReglaNegocioException;
import pe.edu.upeu.bibliotech.model.Libro;
import pe.edu.upeu.bibliotech.service.LibroService;

import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** @WebMvcTest + MockMvc sobre el controlador de libros (Sesion 4). */
@WebMvcTest(LibroController.class)
@ContextConfiguration(classes = BibliotechApplication.class)
@DisplayName("@WebMvcTest - LibroController")
class LibroControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockitoBean private LibroService libroService;

    private Libro libro(Long id, String isbn, int ejemplares) {
        Libro l = new Libro(isbn, "Clean Code", "Martin", ejemplares);
        l.setId(id);
        return l;
    }

    @Test
    @DisplayName("GET /api/libros -> 200 con la lista y el estado calculado")
    void listar200() throws Exception {
        when(libroService.listar()).thenReturn(List.of(libro(1L, "978-1", 2), libro(2L, "978-2", 0)));

        mockMvc.perform(get("/api/libros"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].estado").value("DISPONIBLE"))
                .andExpect(jsonPath("$[1].estado").value("NO_DISPONIBLE"));
    }

    @Test
    @DisplayName("POST /api/libros valido -> 201")
    void registrar201() throws Exception {
        when(libroService.registrar(any(LibroRequest.class))).thenReturn(libro(1L, "978-1", 3));

        mockMvc.perform(post("/api/libros").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"isbn\":\"978-1\",\"titulo\":\"Clean Code\",\"autor\":\"Martin\",\"ejemplaresDisponibles\":3}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.isbn").value("978-1"));
    }

    @Test
    @DisplayName("POST /api/libros con dato invalido -> 400 con mensaje")
    void registrar400() throws Exception {
        when(libroService.registrar(any(LibroRequest.class)))
                .thenThrow(new ReglaNegocioException("El ISBN es obligatorio"));

        mockMvc.perform(post("/api/libros").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"isbn\":\"\",\"titulo\":\"Clean Code\",\"autor\":\"Martin\",\"ejemplaresDisponibles\":3}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.mensaje").value("El ISBN es obligatorio"));
    }

    @Test
    @DisplayName("POST /api/libros con JSON mal formado -> 400")
    void registrarJsonInvalido() throws Exception {
        mockMvc.perform(post("/api/libros").contentType(MediaType.APPLICATION_JSON).content("{isbn:"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/libros con ISBN duplicado -> 400")
    void registrarDuplicado400() throws Exception {
        when(libroService.registrar(any(LibroRequest.class)))
                .thenThrow(new DuplicadoException("Ya existe un libro con el ISBN 978-1"));

        mockMvc.perform(post("/api/libros").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"isbn\":\"978-1\",\"titulo\":\"T\",\"autor\":\"A\",\"ejemplaresDisponibles\":1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("Ya existe un libro con el ISBN 978-1"));
    }

    @Test
    @DisplayName("GET /api/libros/{id} inexistente -> 404")
    void buscar404() throws Exception {
        when(libroService.buscarPorId(99L)).thenThrow(new RecursoNoEncontradoException("El libro con id 99 no existe"));

        mockMvc.perform(get("/api/libros/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensaje").value("El libro con id 99 no existe"));
    }

    @Test
    @DisplayName("GET /api/libros/{id} existente -> 200")
    void buscar200() throws Exception {
        when(libroService.buscarPorId(1L)).thenReturn(libro(1L, "978-1", 1));

        mockMvc.perform(get("/api/libros/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Clean Code"));
    }
}
