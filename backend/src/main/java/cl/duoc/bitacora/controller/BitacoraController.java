package cl.duoc.bitacora.controller;

import cl.duoc.bitacora.model.Bitacora;
import cl.duoc.bitacora.service.BitacoraService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bitacoras")
@CrossOrigin(origins = "*")
public class BitacoraController {

    private final BitacoraService bitacoraService;

    public BitacoraController(BitacoraService bitacoraService) {
        this.bitacoraService = bitacoraService;
    }

    @GetMapping
    public List<Bitacora> listarTodas() {
        return bitacoraService.listarTodas();
    }

    @GetMapping("/curso/{cursoId}")
    public List<Bitacora> listarPorCurso(@PathVariable Long cursoId) {
        return bitacoraService.listarPorCurso(cursoId);
    }

    @PostMapping
    public ResponseEntity<?> crearBitacora(@Valid @RequestBody Bitacora bitacora) {
        try {
            Bitacora guardada = bitacoraService.crearBitacora(bitacora);
            return ResponseEntity.status(HttpStatus.CREATED).body(guardada);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}/publicar")
    public ResponseEntity<?> publicarBitacora(@PathVariable Long id) {
        return bitacoraService.publicarBitacora(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}