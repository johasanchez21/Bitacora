package cl.duoc.bitacora.controller;

import cl.duoc.bitacora.model.Curso;
import cl.duoc.bitacora.service.CursoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cursos")
@CrossOrigin(origins = "*")
public class CursoController {

    private final CursoService cursoService;

    public CursoController(CursoService cursoService) {
        this.cursoService = cursoService;
    }

    @GetMapping
    public List<Curso> listarTodos() {
        return cursoService.listarTodos();
    }

    @GetMapping("/anio/{anio}")
    public List<Curso> listarPorAnio(@PathVariable Integer anio) {
        return cursoService.listarPorAnio(anio);
    }

    @PostMapping
    public ResponseEntity<?> registrarCurso(@Valid @RequestBody Curso curso) {
        try {
            Curso guardado = cursoService.registrarCurso(curso);
            return ResponseEntity.status(HttpStatus.CREATED).body(guardado);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}