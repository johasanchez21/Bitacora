package cl.duoc.bitacora.service;

import cl.duoc.bitacora.model.Curso;
import cl.duoc.bitacora.repository.CursoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CursoServiceTest {

    @Mock
    private CursoRepository cursoRepository;

    @InjectMocks
    private CursoService cursoService;

    @Test
    void registrarCurso_exitoso_cuandoHayMenosDeDosCursosEnElAnio() {
        Curso nuevoCurso = new Curso();
        nuevoCurso.setNombre("Segundo Medio A");
        nuevoCurso.setAnio(2026);

        when(cursoRepository.countByAnio(2026)).thenReturn(1L);
        when(cursoRepository.save(any(Curso.class))).thenAnswer(invocation -> {
            Curso c = invocation.getArgument(0);
            c.setId(10L);
            return c;
        });

        Curso resultado = cursoService.registrarCurso(nuevoCurso);

        assertNotNull(resultado.getId());
        assertEquals("Segundo Medio A", resultado.getNombre());
        assertEquals(2026, resultado.getAnio());
        verify(cursoRepository, times(1)).save(nuevoCurso);
    }

    @Test
    void registrarCurso_lanzaExcepcion_cuandoYaExistenDosCursosEnElAnio() {
        Curso tercerCurso = new Curso();
        tercerCurso.setNombre("Tercero Medio C");
        tercerCurso.setAnio(2026);

        when(cursoRepository.countByAnio(2026)).thenReturn(2L);

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> cursoService.registrarCurso(tercerCurso)
        );

        assertTrue(ex.getMessage().contains("No se pueden registrar más de 2 cursos por año"));
        verify(cursoRepository, never()).save(any());
    }

    @Test
    void registrarCurso_lanzaExcepcion_cuandoNombreEsVacio() {
        Curso cursoSinNombre = new Curso();
        cursoSinNombre.setNombre("   ");
        cursoSinNombre.setAnio(2026);

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> cursoService.registrarCurso(cursoSinNombre)
        );

        assertEquals("El nombre del curso es obligatorio", ex.getMessage());
        verify(cursoRepository, never()).save(any());
    }

    @Test
    void listarPorAnio_retornaCursosCorrespondientes() {
        Curso c1 = new Curso();
        c1.setNombre("Primero Medio A");
        c1.setAnio(2026);

        when(cursoRepository.findByAnio(2026)).thenReturn(List.of(c1));

        List<Curso> resultado = cursoService.listarPorAnio(2026);

        assertEquals(1, resultado.size());
        assertEquals("Primero Medio A", resultado.get(0).getNombre());
    }
}