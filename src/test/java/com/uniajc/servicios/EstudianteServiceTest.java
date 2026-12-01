package com.uniajc.servicios;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.uniajc.dao.EstudianteDAO;
import com.uniajc.dao.InscripcionDAO;
import com.uniajc.modelo.Estudiante;
import com.uniajc.modelo.Inscripcion;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EstudianteServiceTest {

    @Mock
    private EstudianteDAO estudianteDAO;

    @Mock
    private InscripcionDAO inscripcionDAO;

    private EstudianteService servicio;

    @BeforeEach
    void configurar() {
        servicio = new EstudianteService(estudianteDAO, inscripcionDAO);
    }

    @Test
    void registrarEstudianteValidoLlamaAlDaoUnaVez() {
        Estudiante est = new Estudiante("Ana Gómez", "Ingeniería de Sistemas", "ana@uniajc.edu.co");
        when(estudianteDAO.obtenerTodos()).thenReturn(List.of());
        when(estudianteDAO.insertar(est)).thenReturn(true);

        servicio.registrarEstudiante(est);

        verify(estudianteDAO, times(1)).insertar(est);
    }

    @Test
    void registrarEstudianteConNombreVacioONuloLanzaExcepcion() {
        Estudiante sinNombre = new Estudiante("  ", "Sistemas", "ana@uniajc.edu.co");
        Estudiante nombreCorto = new Estudiante("Al", "Sistemas", "al@uniajc.edu.co");
        Estudiante nulo = new Estudiante(null, "Sistemas", "nulo@uniajc.edu.co");

        assertThrows(IllegalArgumentException.class, () -> servicio.registrarEstudiante(sinNombre));
        assertThrows(IllegalArgumentException.class, () -> servicio.registrarEstudiante(nombreCorto));
        assertThrows(IllegalArgumentException.class, () -> servicio.registrarEstudiante(nulo));
        verify(estudianteDAO, never()).insertar(any());
    }

    @Test
    void registrarEstudianteConProgramaVacioLanzaExcepcion() {
        Estudiante est = new Estudiante("Ana Gómez", "", "ana@uniajc.edu.co");

        assertThrows(IllegalArgumentException.class, () -> servicio.registrarEstudiante(est));
        verify(estudianteDAO, never()).insertar(any());
    }

    @Test
    void registrarEstudianteConEmailInvalidoLanzaExcepcion() {
        Estudiante est = new Estudiante("Ana Gómez", "Sistemas", "correo-invalido");

        assertThrows(IllegalArgumentException.class, () -> servicio.registrarEstudiante(est));
        verify(estudianteDAO, never()).insertar(any());
    }

    @Test
    void registrarEstudianteConEmailRepetidoLanzaExcepcion() {
        Estudiante existente = new Estudiante(1, "Carlos Ruiz", "Industrial", "ana@uniajc.edu.co", null);
        Estudiante nuevo = new Estudiante("Ana Gómez", "Sistemas", "ANA@uniajc.edu.co");
        when(estudianteDAO.obtenerTodos()).thenReturn(List.of(existente));

        assertThrows(IllegalArgumentException.class, () -> servicio.registrarEstudiante(nuevo));
        verify(estudianteDAO, never()).insertar(any());
    }

    @Test
    void registrarEstudianteCuandoDaoDevuelveFalseLanzaExcepcion() {
        Estudiante est = new Estudiante("Ana Gómez", "Sistemas", "ana@uniajc.edu.co");
        when(estudianteDAO.obtenerTodos()).thenReturn(List.of());
        when(estudianteDAO.insertar(est)).thenReturn(false);

        assertThrows(IllegalArgumentException.class, () -> servicio.registrarEstudiante(est));
    }

    @Test
    void actualizarEstudianteConIdInvalidoOInexistenteLanzaExcepcion() {
        Estudiante idCero = new Estudiante(0, "Ana Gómez", "Sistemas", "ana@uniajc.edu.co", null);
        assertThrows(IllegalArgumentException.class, () -> servicio.actualizarEstudiante(idCero));

        Estudiante inexistente = new Estudiante(99, "Ana Gómez", "Sistemas", "ana@uniajc.edu.co", null);
        when(estudianteDAO.buscarPorId(99)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> servicio.actualizarEstudiante(inexistente));
        verify(estudianteDAO, never()).actualizar(any());
    }

    @Test
    void actualizarEstudianteValidoPermiteMantenerSuPropioEmail() {
        Estudiante actual = new Estudiante(5, "Ana Gómez", "Sistemas", "ana@uniajc.edu.co", null);
        when(estudianteDAO.buscarPorId(5)).thenReturn(Optional.of(actual));
        when(estudianteDAO.obtenerTodos()).thenReturn(List.of(actual));
        when(estudianteDAO.actualizar(actual)).thenReturn(true);

        servicio.actualizarEstudiante(actual);

        verify(estudianteDAO, times(1)).actualizar(actual);
    }

    @Test
    void eliminarEstudianteConIdInvalidoOInexistenteLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> servicio.eliminarEstudiante(0));

        when(estudianteDAO.buscarPorId(50)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> servicio.eliminarEstudiante(50));
        verify(estudianteDAO, never()).eliminar(50);
    }

    @Test
    void eliminarEstudianteEnUsoConInscripcionesLanzaExcepcionAmable() {
        Estudiante existente = new Estudiante(3, "Ana Gómez", "Sistemas", "ana@uniajc.edu.co", null);
        Inscripcion ins = new Inscripcion(10, 3, 1, 4.2, "ACTIVO", null);
        when(estudianteDAO.buscarPorId(3)).thenReturn(Optional.of(existente));
        when(inscripcionDAO.obtenerTodas()).thenReturn(List.of(ins));

        IllegalArgumentException ex = assertThrows(
            IllegalArgumentException.class,
            () -> servicio.eliminarEstudiante(3)
        );
        assertTrue(ex.getMessage().toLowerCase().contains("inscripciones"));
        verify(estudianteDAO, never()).eliminar(3);
    }

    @Test
    void buscarEstudiantePorIdDevuelveResultadoCuandoExiste() {
        Estudiante est = new Estudiante(1, "Ana Gómez", "Sistemas", "ana@uniajc.edu.co", null);
        when(estudianteDAO.buscarPorId(1)).thenReturn(Optional.of(est));

        Optional<Estudiante> resultado = servicio.buscarEstudiantePorId(1);

        assertTrue(resultado.isPresent());
        assertEquals("Ana Gómez", resultado.get().getName());
    }
}
