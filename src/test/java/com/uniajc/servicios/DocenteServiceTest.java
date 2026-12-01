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
import com.uniajc.modelo.Docente;
import com.uniajc.modelo.Grupo;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DocenteServiceTest {

    @Mock
    private DocenteDAO docenteDAO;

    @Mock
    private GrupoDAO grupoDAO;

    private DocenteService servicio;

    @BeforeEach
    void configurar() {
        servicio = new DocenteService(docenteDAO, grupoDAO);
    }

    @Test
    void registrarDocenteValidoLlamaAlDaoUnaVez() {
        Docente doc = new Docente("Carlos Pérez", "Bases de Datos", "carlos@uniajc.edu.co");
        when(docenteDAO.obtenerTodos()).thenReturn(List.of());
        when(docenteDAO.insertar(doc)).thenReturn(true);

        servicio.registrarDocente(doc);

        verify(docenteDAO, times(1)).insertar(doc);
    }

    @Test
    void registrarDocenteConCamposObligatoriosVaciosONulosLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> servicio.registrarDocente(null));
        assertThrows(IllegalArgumentException.class, () -> servicio.registrarDocente(new Docente("", "Redes", "a@b.co")));
        assertThrows(IllegalArgumentException.class, () -> servicio.registrarDocente(new Docente("Luis", " ", "a@b.co")));
        assertThrows(IllegalArgumentException.class, () -> servicio.registrarDocente(new Docente("Luis", "Redes", null)));
        verify(docenteDAO, never()).insertar(any());
    }

    @Test
    void registrarDocenteConEmailInvalidoLanzaExcepcion() {
        Docente doc = new Docente("Carlos Pérez", "Bases de Datos", "sin-arroba.com");

        assertThrows(IllegalArgumentException.class, () -> servicio.registrarDocente(doc));
        verify(docenteDAO, never()).insertar(any());
    }

    @Test
    void registrarDocenteConEmailRepetidoLanzaExcepcion() {
        Docente existente = new Docente(1, "Otro Docente", "IA", "carlos@uniajc.edu.co", null);
        Docente nuevo = new Docente("Carlos Pérez", "Bases de Datos", "CARLOS@uniajc.edu.co");
        when(docenteDAO.obtenerTodos()).thenReturn(List.of(existente));

        assertThrows(IllegalArgumentException.class, () -> servicio.registrarDocente(nuevo));
        verify(docenteDAO, never()).insertar(any());
    }

    @Test
    void actualizarDocenteConIdInvalidoOInexistenteLanzaExcepcion() {
        Docente idInvalido = new Docente(0, "Carlos", "BD", "carlos@uniajc.edu.co", null);
        assertThrows(IllegalArgumentException.class, () -> servicio.actualizarDocente(idInvalido));

        Docente noExiste = new Docente(88, "Carlos", "BD", "carlos@uniajc.edu.co", null);
        when(docenteDAO.buscarPorId(88)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> servicio.actualizarDocente(noExiste));
        verify(docenteDAO, never()).actualizar(any());
    }

    @Test
    void eliminarDocenteConIdInvalidoOInexistenteLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> servicio.eliminarDocente(-1));

        when(docenteDAO.buscarPorId(77)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> servicio.eliminarDocente(77));
        verify(docenteDAO, never()).eliminar(77);
    }

    @Test
    void eliminarDocenteEnUsoConGruposAsignadosLanzaExcepcionAmable() {
        Docente doc = new Docente(4, "Carlos Pérez", "BD", "carlos@uniajc.edu.co", null);
        Grupo grupo = new Grupo(1, 2, 4, "Aula 101", "Lunes 6pm", null);
        when(docenteDAO.buscarPorId(4)).thenReturn(Optional.of(doc));
        when(grupoDAO.obtenerTodos()).thenReturn(List.of(grupo));

        IllegalArgumentException ex = assertThrows(
            IllegalArgumentException.class,
            () -> servicio.eliminarDocente(4)
        );
        assertTrue(ex.getMessage().toLowerCase().contains("grupos"));
        verify(docenteDAO, never()).eliminar(4);
    }
}
