package com.uniajc.servicios;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.uniajc.dao.DocenteDAO;
import com.uniajc.dao.GrupoDAO;
import com.uniajc.dao.InscripcionDAO;
import com.uniajc.dao.MateriaDAO;
import com.uniajc.modelo.Docente;
import com.uniajc.modelo.Grupo;
import com.uniajc.modelo.Inscripcion;
import com.uniajc.modelo.Materia;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GrupoServiceTest {

    @Mock
    private GrupoDAO grupoDAO;

    @Mock
    private MateriaDAO materiaDAO;

    @Mock
    private DocenteDAO docenteDAO;

    @Mock
    private InscripcionDAO inscripcionDAO;

    private GrupoService servicio;

    @BeforeEach
    void configurar() {
        servicio = new GrupoService(grupoDAO, materiaDAO, docenteDAO, inscripcionDAO);
    }

    @Test
    void registrarGrupoValidoLlamaAlDaoUnaVez() {
        Grupo grupo = new Grupo(1, 2, "Aula 201", "Lunes 6pm - 8pm");
        when(materiaDAO.buscarPorId(1)).thenReturn(Optional.of(new Materia(1, "Cálculo I", 4, null)));
        when(docenteDAO.buscarPorId(2)).thenReturn(Optional.of(new Docente(2, "Prof. Pérez", "Mate", "p@u.co", null)));
        when(grupoDAO.insertar(grupo)).thenReturn(true);

        servicio.registrarGrupo(grupo);

        verify(grupoDAO, times(1)).insertar(grupo);
    }

    @Test
    void registrarGrupoConMateriaODocenteInexistenteLanzaExcepcion() {
        Grupo sinMateria = new Grupo(99, 2, "Aula 201", "Lunes 6pm");
        when(materiaDAO.buscarPorId(99)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> servicio.registrarGrupo(sinMateria));

        Grupo sinDocente = new Grupo(1, 99, "Aula 201", "Lunes 6pm");
        when(materiaDAO.buscarPorId(1)).thenReturn(Optional.of(new Materia(1, "Cálculo I", 4, null)));
        when(docenteDAO.buscarPorId(99)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> servicio.registrarGrupo(sinDocente));

        verify(grupoDAO, never()).insertar(any());
    }

    @Test
    void registrarGrupoConAulaOHorarioVacioOLargoLanzaExcepcion() {
        when(materiaDAO.buscarPorId(1)).thenReturn(Optional.of(new Materia(1, "Cálculo I", 4, null)));
        when(docenteDAO.buscarPorId(2)).thenReturn(Optional.of(new Docente(2, "Prof. Pérez", "Mate", "p@u.co", null)));

        Grupo aulaVacia = new Grupo(1, 2, "  ", "Lunes 6pm");
        Grupo horarioVacio = new Grupo(1, 2, "Aula 201", null);
        Grupo aulaLarga = new Grupo(1, 2, "A".repeat(51), "Lunes 6pm");
        Grupo horarioLargo = new Grupo(1, 2, "Aula 201", "H".repeat(101));

        assertThrows(IllegalArgumentException.class, () -> servicio.registrarGrupo(aulaVacia));
        assertThrows(IllegalArgumentException.class, () -> servicio.registrarGrupo(horarioVacio));
        assertThrows(IllegalArgumentException.class, () -> servicio.registrarGrupo(aulaLarga));
        assertThrows(IllegalArgumentException.class, () -> servicio.registrarGrupo(horarioLargo));
        verify(grupoDAO, never()).insertar(any());
    }

    @Test
    void actualizarGrupoConIdInvalidoOInexistenteLanzaExcepcion() {
        Grupo idInvalido = new Grupo(0, 1, 2, "Aula 101", "Martes", null);
        assertThrows(IllegalArgumentException.class, () -> servicio.actualizarGrupo(idInvalido));

        Grupo inexistente = new Grupo(33, 1, 2, "Aula 101", "Martes", null);
        when(grupoDAO.buscarPorId(33)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> servicio.actualizarGrupo(inexistente));
        verify(grupoDAO, never()).actualizar(any());
    }

    @Test
    void eliminarGrupoConIdInvalidoOInexistenteLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> servicio.eliminarGrupo(0));

        when(grupoDAO.buscarPorId(66)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> servicio.eliminarGrupo(66));
        verify(grupoDAO, never()).eliminar(66);
    }

    @Test
    void eliminarGrupoEnUsoConInscripcionesLanzaExcepcionAmable() {
        Grupo grupo = new Grupo(7, 1, 2, "Aula 201", "Lunes 6pm", null);
        Inscripcion ins = new Inscripcion(1, 10, 7, 4.0, "ACTIVO", null);
        when(grupoDAO.buscarPorId(7)).thenReturn(Optional.of(grupo));
        when(inscripcionDAO.obtenerTodas()).thenReturn(List.of(ins));

        IllegalArgumentException ex = assertThrows(
            IllegalArgumentException.class,
            () -> servicio.eliminarGrupo(7)
        );
        assertTrue(ex.getMessage().toLowerCase().contains("inscripciones"));
        verify(grupoDAO, never()).eliminar(7);
    }
}
