package cl.duoc.bitacora.service;

import cl.duoc.bitacora.model.EntradaBitacora;
import cl.duoc.bitacora.model.EstadoEntrada;
import cl.duoc.bitacora.repository.EntradaBitacoraRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class EntradaBitacoraService {

    private final EntradaBitacoraRepository entradaRepository;

    public EntradaBitacoraService(EntradaBitacoraRepository entradaRepository) {
        this.entradaRepository = entradaRepository;
    }

    public List<EntradaBitacora> listarTodas() {
        return entradaRepository.findAll();
    }

    public List<EntradaBitacora> listarPorEstudiante(Long estudianteId) {
        return entradaRepository.findByEstudianteIdOrderByIdDesc(estudianteId);
    }

    public List<EntradaBitacora> listarEnviadas() {
        return entradaRepository.findByEstadoOrderByIdDesc(EstadoEntrada.ENVIADA);
    }

    public EntradaBitacora crearEntrada(EntradaBitacora entrada) {
        entrada.setId(null);
        if (entrada.getEstado() == null) {
            entrada.setEstado(EstadoEntrada.BORRADOR);
        }
        return entradaRepository.save(entrada);
    }

    public Optional<EntradaBitacora> revisarEntrada(Long id, String comentario) {
        if (comentario == null || comentario.isBlank()) {
            throw new IllegalArgumentException("El comentario de revisión es obligatorio");
        }
        return entradaRepository.findById(id).map(e -> {
            e.setComentarioProfesor(comentario.trim());
            e.setEstado(EstadoEntrada.REVISADA);
            return entradaRepository.save(e);
        });
    }
}