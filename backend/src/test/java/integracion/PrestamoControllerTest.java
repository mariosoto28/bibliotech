package integracion;

import pe.edu.upeu.bibliotech.BibliotechApplication;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.test.web.servlet.MockMvc;
import pe.edu.upeu.bibliotech.controller.EstudianteController;
import pe.edu.upeu.bibliotech.controller.PrestamoController;
import pe.edu.upeu.bibliotech.dto.EstudianteRequest;
import pe.edu.upeu.bibliotech.exception.RecursoNoEncontradoException;
import pe.edu.upeu.bibliotech.model.EstadoEstudiante;
import pe.edu.upeu.bibliotech.model.EstadoPrestamo;
import pe.edu.upeu.bibliotech.model.Estudiante;
import pe.edu.upeu.bibliotech.model.Libro;
import pe.edu.upeu.bibliotech.model.Prestamo;
import pe.edu.upeu.bibliotech.service.EstudianteService;
import pe.edu.upeu.bibliotech.service.PrestamoService;
import pe.edu.upeu.bibliotech.service.ReintentoConcurrencia;

import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest({PrestamoController.class, EstudianteController.class})
@Import(ReintentoConcurrencia.class)
@ContextConfiguration(classes = BibliotechApplication.class)
@DisplayName("@WebMvcTest - PrestamoController y EstudianteController")
class PrestamoControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockitoBean private PrestamoService prestamoService;
    @MockitoBean private EstudianteService estudianteService;

    private Prestamo prestamo() {
        Estudiante e = new Estudiante("70123456", "Mario", EstadoEstudiante.ACTIVO);
        e.setId(1L);
        Libro l = new Libro("978-1", "Clean Code", "Martin", 1);
        l.setId(10L);
        Prestamo p = new Prestamo(e, l);
        p.setId(5L);
        return p;
    }

    @Test
    @DisplayName("POST /api/prestamos -> 201")
    void registrar201() throws Exception {
        when(prestamoService.registrarPrestamo(1L, 10L)).thenReturn(prestamo());

        mockMvc.perform(post("/api/prestamos").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estudianteId\":1,\"libroId\":10}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("ACTIVO"))
                .andExpect(jsonPath("$.libroTitulo").value("Clean Code"));
    }

    @Test
    @DisplayName("POST /api/prestamos sin libroId -> 400 y no llama al servicio")
    void registrarSinIds400() throws Exception {
        mockMvc.perform(post("/api/prestamos").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estudianteId\":1}"))
                .andExpect(status().isBadRequest());
        verify(prestamoService, never()).registrarPrestamo(anyLong(), anyLong());
    }

    @Test
    @DisplayName("POST /api/prestamos sin estudianteId -> 400 y no llama al servicio")
    void registrarSinEstudiante400() throws Exception {
        mockMvc.perform(post("/api/prestamos").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"libroId\":10}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("estudianteId y libroId son obligatorios"));
        verify(prestamoService, never()).registrarPrestamo(anyLong(), anyLong());
    }

    @Test
    @DisplayName("POST /api/prestamos con cuerpo null -> 400")
    void registrarCuerpoNulo400() throws Exception {
        mockMvc.perform(post("/api/prestamos").contentType(MediaType.APPLICATION_JSON).content("null"))
                .andExpect(status().isBadRequest());
        verify(prestamoService, never()).registrarPrestamo(anyLong(), anyLong());
    }

    @Test
    @DisplayName("PUT /api/prestamos/{id}/devolucion -> 200 DEVUELTO")
    void devolver200() throws Exception {
        Prestamo p = prestamo();
        p.setEstado(EstadoPrestamo.DEVUELTO);
        when(prestamoService.devolverLibro(5L)).thenReturn(p);

        mockMvc.perform(put("/api/prestamos/5/devolucion"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("DEVUELTO"));
    }

    @Test
    @DisplayName("PUT /api/prestamos/{id}/devolucion inexistente -> 404")
    void devolver404() throws Exception {
        when(prestamoService.devolverLibro(99L)).thenThrow(new RecursoNoEncontradoException("El prestamo no existe"));

        mockMvc.perform(put("/api/prestamos/99/devolucion"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("POST /api/prestamos con conflicto persistente -> 409 tras los reintentos (H-01/H-03)")
    void registrarConflicto409() throws Exception {
        when(prestamoService.registrarPrestamo(1L, 10L))
                .thenThrow(new ObjectOptimisticLockingFailureException(Libro.class, 10L));

        mockMvc.perform(post("/api/prestamos").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estudianteId\":1,\"libroId\":10}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensaje").value("El registro fue modificado por otra operacion, intente nuevamente"));
    }

    @Test
    @DisplayName("GET /api/prestamos -> 200")
    void listar() throws Exception {
        when(prestamoService.listar()).thenReturn(List.of(prestamo()));

        mockMvc.perform(get("/api/prestamos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    @DisplayName("POST /api/estudiantes -> 201 ACTIVO y GET -> 200")
    void estudiantes() throws Exception {
        Estudiante e = new Estudiante("70123456", "Mario", EstadoEstudiante.ACTIVO);
        e.setId(1L);
        when(estudianteService.registrar(any(EstudianteRequest.class))).thenReturn(e);
        when(estudianteService.listar()).thenReturn(List.of(e));

        mockMvc.perform(post("/api/estudiantes").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"dni\":\"70123456\",\"nombre\":\"Mario\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("ACTIVO"));
        mockMvc.perform(get("/api/estudiantes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].dni").value("70123456"));
    }
}
