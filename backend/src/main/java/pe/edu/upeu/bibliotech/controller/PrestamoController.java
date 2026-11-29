package pe.edu.upeu.bibliotech.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.upeu.bibliotech.dto.PrestamoRequest;
import pe.edu.upeu.bibliotech.dto.PrestamoResponse;
import pe.edu.upeu.bibliotech.exception.ReglaNegocioException;
import pe.edu.upeu.bibliotech.service.PrestamoService;
import pe.edu.upeu.bibliotech.service.ReintentoConcurrencia;

import java.util.List;

@RestController
@RequestMapping("/api/prestamos")
public class PrestamoController {

    private final PrestamoService prestamoService;
    private final ReintentoConcurrencia reintento;

    public PrestamoController(PrestamoService prestamoService, ReintentoConcurrencia reintento) {
        this.prestamoService = prestamoService;
        this.reintento = reintento;
    }

    @GetMapping
    public List<PrestamoResponse> listar() {
        return prestamoService.listar().stream().map(PrestamoResponse::de).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PrestamoResponse registrar(@RequestBody PrestamoRequest request) {
        if (request == null || request.estudianteId() == null || request.libroId() == null) {
            throw new ReglaNegocioException("estudianteId y libroId son obligatorios");
        }
        Long estudianteId = request.estudianteId();
        Long libroId = request.libroId();
        return PrestamoResponse.de(reintento.ejecutar(() -> prestamoService.registrarPrestamo(estudianteId, libroId)));
    }

    @PutMapping("/{id}/devolucion")
    public PrestamoResponse devolver(@PathVariable Long id) {
        return PrestamoResponse.de(reintento.ejecutar(() -> prestamoService.devolverLibro(id)));
    }
}
