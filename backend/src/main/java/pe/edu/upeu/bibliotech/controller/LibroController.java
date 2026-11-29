package pe.edu.upeu.bibliotech.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.upeu.bibliotech.dto.LibroRequest;
import pe.edu.upeu.bibliotech.dto.LibroResponse;
import pe.edu.upeu.bibliotech.service.LibroService;

import java.util.List;

@RestController
@RequestMapping("/api/libros")
public class LibroController {

    private final LibroService libroService;

    public LibroController(LibroService libroService) {
        this.libroService = libroService;
    }

    @GetMapping
    public List<LibroResponse> listar() {
        return libroService.listar().stream().map(LibroResponse::de).toList();
    }

    @GetMapping("/{id}")
    public LibroResponse buscar(@PathVariable Long id) {
        return LibroResponse.de(libroService.buscarPorId(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LibroResponse registrar(@RequestBody LibroRequest request) {
        return LibroResponse.de(libroService.registrar(request));
    }
}
