package cl.duoc.bitacora.controller;

import cl.duoc.bitacora.model.EntradaBitacora;
import cl.duoc.bitacora.service.EntradaBitacoraService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/entradas")
@CrossOrigin(origins = "*")
public class EntradaBitacoraController {

    private final EntradaBitacoraService entradaService;

    public EntradaBitacoraController(EntradaBitacoraService entradaService) {
        this.entradaService = entradaService;
    }

    @GetMapping
    public List<EntradaBitacora> listarTodas() {
        return entradaService.listarTodas();
    }

    @GetMapping("/estudiante/{estudianteId}")
    public List<EntradaBitacora> listarPorEstudiante(@PathVariable Long estudianteId) {
        return entradaService.listarPorEstudiante(estudianteId);
    }

    @GetMapping("/enviadas")
    public List<EntradaBitacora> listarEnviadas() {
        return entradaService.listarEnviadas();
    }

    @PostMapping
    public ResponseEntity<?> crearEntrada(@Valid @RequestBody EntradaBitacora entrada) {
        EntradaBitacora guardada = entradaService.crearEntrada(entrada);
        return ResponseEntity.status(HttpStatus.CREATED).body(guardada);
    }

    @PutMapping("/{id}/revisar")
    public ResponseEntity<?> revisarEntrada(@PathVariable Long id, @RequestBody Map<String, String> body) {
        try {
            return entradaService.revisarEntrada(id, body.get("comentario"))
                    .map(ResponseEntity::ok)
                    .orElseGet(() -> ResponseEntity.notFound().build());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}