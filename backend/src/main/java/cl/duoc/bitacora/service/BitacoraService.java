package cl.duoc.bitacora.service;

import cl.duoc.bitacora.model.Bitacora;
import cl.duoc.bitacora.model.EstadoBitacora;
import cl.duoc.bitacora.repository.BitacoraRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class BitacoraService {

    private final BitacoraRepository bitacoraRepository;

    public BitacoraService(BitacoraRepository bitacoraRepository) {
        this.bitacoraRepository = bitacoraRepository;
    }

    public List<Bitacora> listarTodas() {
        return bitacoraRepository.findAll();
    }

    public List<Bitacora> listarPorCurso(Long cursoId) {
        return bitacoraRepository.findByCursoId(cursoId);
    }

    public Bitacora crearBitacora(Bitacora bitacora) {
        bitacora.setId(null);
        if (bitacora.getCursoId() == null || bitacora.getCursoId() <= 0) {
            throw new IllegalArgumentException("La bitácora debe ser asignada a un curso en particular");
        }
        if (bitacora.getEstado() == null) {
            bitacora.setEstado(EstadoBitacora.PUBLICADA);
        }
        return bitacoraRepository.save(bitacora);
    }

    public Optional<Bitacora> publicarBitacora(Long id) {
        return bitacoraRepository.findById(id).map(b -> {
            b.setEstado(EstadoBitacora.PUBLICADA);
            return bitacoraRepository.save(b);
        });
    }
}