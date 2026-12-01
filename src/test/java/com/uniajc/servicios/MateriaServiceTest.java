package com.uniajc.servicios;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.uniajc.dao.GrupoDAO;
import com.uniajc.dao.MateriaDAO;
import com.uniajc.modelo.Grupo;
import com.uniajc.modelo.Materia;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MateriaServiceTest {

    @Mock
    private MateriaDAO materiaDAO;

    @Mock
    private GrupoDAO grupoDAO;

    private MateriaService servicio;

    @BeforeEach
    void configurar() {
        servicio = new MateriaService(materiaDAO, grupoDAO);
    }

    @Test
    void registrarMateriaValidaLlamaAlDaoUnaVez() {
        Materia materia = new Materia("Cálculo I", 4);
        when(materiaDAO.insertar(materia)).thenReturn(true);

        servicio.registrarMateria(materia);

        verify(materiaDAO, times(1)).insertar(materia);
    }

    @Test
    void registrarMateriaConNombreVacioONuloLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> servicio.registrarMateria(null));
        assertThrows(IllegalArgumentException.class, () -> servicio.registrarMateria(new Materia("", 3)));
        assertThrows(IllegalArgumentException.class, () -> servicio.registrarMateria(new Materia(null, 3)));
        verify(materiaDAO, never()).insertar(any());
    }

    @Test
    void registrarMateriaConCreditosFueraDeRangoLanzaExcepcion() {
        Materia ceroCreditos = new Materia("Física", 0);
        Materia onceCreditos = new Materia("Física", 11);

        assertThrows(IllegalArgumentException.class, () -> servicio.registrarMateria(ceroCreditos));
        assertThrows(IllegalArgumentException.class, () -> servicio.registrarMateria(onceCreditos));
        verify(materiaDAO, never()).insertar(any());
    }

    @Test
    void actualizarMateriaConIdInvalidoOInexistenteLanzaExcepcion() {
        Materia idCero = new Materia(0, "Cálculo I", 4, null);
        assertThrows(IllegalArgumentException.class, () -> servicio.actualizarMateria(idCero));

        Materia inexistente = new Materia(40, "Cálculo I", 4, null);
        when(materiaDAO.buscarPorId(40)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> servicio.actualizarMateria(inexistente));
        verify(materiaDAO, never()).actualizar(any());
    }

    @Test
    void eliminarMateriaConIdInvalidoOInexistenteLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> servicio.eliminarMateria(0));

        when(materiaDAO.buscarPorId(25)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> servicio.eliminarMateria(25));
        verify(materiaDAO, never()).eliminar(25);
    }

    @Test
    void eliminarMateriaEnUsoConGruposAsociadosLanzaExcepcionAmable() {
        Materia materia = new Materia(2, "Cálculo I", 4, null);
        Grupo grupo = new Grupo(1, 2, 1, "Aula 201", "Martes 8am", null);
        when(materiaDAO.buscarPorId(2)).thenReturn(Optional.of(materia));
        when(grupoDAO.obtenerTodos()).thenReturn(List.of(grupo));

        IllegalArgumentException ex = assertThrows(
            IllegalArgumentException.class,
            () -> servicio.eliminarMateria(2)
        );
        assertTrue(ex.getMessage().toLowerCase().contains("grupos"));
        verify(materiaDAO, never()).eliminar(2);
    }
}
