package com.uniajc.servicios;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.uniajc.dao.EstudianteDAO;
import com.uniajc.dao.GrupoDAO;
import com.uniajc.dao.InscripcionDAO;
import com.uniajc.modelo.Estudiante;
import com.uniajc.modelo.Grupo;
import com.uniajc.modelo.Inscripcion;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class InscripcionServiceTest {

    @Mock
    private InscripcionDAO inscripcionDAO;

    @Mock
    private EstudianteDAO estudianteDAO;

    @Mock
    private GrupoDAO grupoDAO;

    private InscripcionService servicio;

    @BeforeEach
    void configurar() {
        servicio = new InscripcionService(inscripcionDAO, estudianteDAO, grupoDAO);
    }

    @Test
    void registrarInscripcionValidaLlamaAlDaoUnaVezYAsignaEstadoPorDefecto() {
        Inscripcion ins = new Inscripcion(1, 2, 0.0, null);
        when(estudianteDAO.buscarPorId(1)).thenReturn(Optional.of(new Estudiante(1, "Ana", "Sistemas", "a@u.co", null)));
        when(grupoDAO.buscarPorId(2)).thenReturn(Optional.of(new Grupo(2, 1, 1, "201", "Lunes", null)));
        when(inscripcionDAO.obtenerTodas()).thenReturn(List.of());
        when(inscripcionDAO.insertar(ins)).thenReturn(true);

        servicio.registrarInscripcion(ins);

        assertEquals("ACTIVO", ins.getStatus());
        verify(inscripcionDAO, times(1)).insertar(ins);
    }

    @Test
    void registrarInscripcionConEstudianteOGrupoInexistenteLanzaExcepcion() {
        Inscripcion sinEst = new Inscripcion(99, 2, 4.0, "ACTIVO");
        when(estudianteDAO.buscarPorId(99)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> servicio.registrarInscripcion(sinEst));

        Inscripcion sinGrupo = new Inscripcion(1, 99, 4.0, "ACTIVO");
        when(estudianteDAO.buscarPorId(1)).thenReturn(Optional.of(new Estudiante(1, "Ana", "Sistemas", "a@u.co", null)));
        when(grupoDAO.buscarPorId(99)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> servicio.registrarInscripcion(sinGrupo));
        verify(inscripcionDAO, never()).insertar(any());
    }

    @Test
    void registrarInscripcionConNotaFueraDeRangoLanzaExcepcion() {
        when(estudianteDAO.buscarPorId(1)).thenReturn(Optional.of(new Estudiante(1, "Ana", "Sistemas", "a@u.co", null)));
        when(grupoDAO.buscarPorId(2)).thenReturn(Optional.of(new Grupo(2, 1, 1, "201", "Lunes", null)));

        Inscripcion notaNegativa = new Inscripcion(1, 2, -1.0, "ACTIVO");
        Inscripcion notaAlta = new Inscripcion(1, 2, 5.1, "APROBADO");

        assertThrows(IllegalArgumentException.class, () -> servicio.registrarInscripcion(notaNegativa));
        assertThrows(IllegalArgumentException.class, () -> servicio.registrarInscripcion(notaAlta));
        verify(inscripcionDAO, never()).insertar(any());
    }

    @Test
    void registrarInscripcionConEstadoInvalidoLanzaExcepcion() {
        when(estudianteDAO.buscarPorId(1)).thenReturn(Optional.of(new Estudiante(1, "Ana", "Sistemas", "a@u.co", null)));
        when(grupoDAO.buscarPorId(2)).thenReturn(Optional.of(new Grupo(2, 1, 1, "201", "Lunes", null)));

        Inscripcion estadoMalo = new Inscripcion(1, 2, 3.5, "PENDIENTE");

        assertThrows(IllegalArgumentException.class, () -> servicio.registrarInscripcion(estadoMalo));
        verify(inscripcionDAO, never()).insertar(any());
    }

    @Test
    void registrarInscripcionDuplicadaEstudianteGrupoLanzaExcepcion() {
        Inscripcion existente = new Inscripcion(10, 1, 2, 4.0, "ACTIVO", null);
        Inscripcion duplicada = new Inscripcion(1, 2, 3.0, "ACTIVO");
        when(estudianteDAO.buscarPorId(1)).thenReturn(Optional.of(new Estudiante(1, "Ana", "Sistemas", "a@u.co", null)));
        when(grupoDAO.buscarPorId(2)).thenReturn(Optional.of(new Grupo(2, 1, 1, "201", "Lunes", null)));
        when(inscripcionDAO.obtenerTodas()).thenReturn(List.of(existente));

        assertThrows(IllegalArgumentException.class, () -> servicio.registrarInscripcion(duplicada));
        verify(inscripcionDAO, never()).insertar(any());
    }

    @Test
    void actualizarInscripcionConIdInvalidoOInexistenteLanzaExcepcion() {
        Inscripcion idCero = new Inscripcion(0, 1, 2, 4.0, "ACTIVO", null);
        assertThrows(IllegalArgumentException.class, () -> servicio.actualizarInscripcion(idCero));

        Inscripcion inexistente = new Inscripcion(44, 1, 2, 4.0, "ACTIVO", null);
        when(inscripcionDAO.buscarPorId(44)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> servicio.actualizarInscripcion(inexistente));
        verify(inscripcionDAO, never()).actualizar(any());
    }

    @Test
    void eliminarInscripcionConIdInvalidoOInexistenteLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> servicio.eliminarInscripcion(0));

        when(inscripcionDAO.buscarPorId(55)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> servicio.eliminarInscripcion(55));
        verify(inscripcionDAO, never()).eliminar(55);
    }

    @Test
    void eliminarInscripcionCuandoDaoFallaLanzaExcepcion() {
        Inscripcion ins = new Inscripcion(5, 1, 2, 4.5, "APROBADO", null);
        when(inscripcionDAO.buscarPorId(5)).thenReturn(Optional.of(ins));
        when(inscripcionDAO.eliminar(5)).thenReturn(false);

        assertThrows(IllegalArgumentException.class, () -> servicio.eliminarInscripcion(5));
    }
}
