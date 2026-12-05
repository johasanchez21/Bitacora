package cl.duoc.bitacora.service;

import cl.duoc.bitacora.model.Curso;
import cl.duoc.bitacora.repository.CursoRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CursoService {

    private final CursoRepository cursoRepository;

    public CursoService(CursoRepository cursoRepository) {
        this.cursoRepository = cursoRepository;
    }

    public List<Curso> listarTodos() {
        return cursoRepository.findAll();
    }

    public List<Curso> listarPorAnio(Integer anio) {
        return cursoRepository.findByAnio(anio);
    }

    public Curso registrarCurso(Curso curso) {
        curso.setId(null);
        if (curso.getNombre() == null || curso.getNombre().isBlank()) {
            throw new IllegalArgumentException("El nombre del curso es obligatorio");
        }
        long cursosEnAnio = cursoRepository.countByAnio(curso.getAnio());
        if (cursosEnAnio >= 2) {
            throw new IllegalArgumentException(
                    "No se pueden registrar más de 2 cursos por año (El año " + curso.getAnio() + " ya tiene " + cursosEnAnio + " cursos)."
            );
        }
        return cursoRepository.save(curso);
    }
}