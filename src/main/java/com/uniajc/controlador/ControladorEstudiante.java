package com.uniajc.controlador;

import com.uniajc.dao.EstudianteDAO;
import com.uniajc.dao.InscripcionDAO;
import com.uniajc.modelo.Estudiante;
import com.uniajc.servicios.EstudianteService;
import java.util.List;
import java.util.Optional;

/**
 * Controlador delgado para coordinar las acciones entre la vista y EstudianteService.
 */
public class ControladorEstudiante {

    private final EstudianteService estudianteService;

    public ControladorEstudiante() {
        this(new EstudianteService(new EstudianteDAO(), new InscripcionDAO()));
    }

    public ControladorEstudiante(EstudianteService estudianteService) {
        this.estudianteService = estudianteService;
    }

    public void registrarEstudiante(String nombre, String programa, String email) {
        Estudiante estudiante = new Estudiante(nombre, programa, email);
        estudianteService.registrarEstudiante(estudiante);
    }

    public void registrarEstudiante(Estudiante estudiante) {
        estudianteService.registrarEstudiante(estudiante);
    }

    public List<Estudiante> obtenerTodosLosEstudiantes() {
        return estudianteService.obtenerTodosLosEstudiantes();
    }

    public Optional<Estudiante> buscarEstudiantePorId(int id) {
        return estudianteService.buscarEstudiantePorId(id);
    }

    public void actualizarEstudiante(int id, String nombre, String programa, String email) {
        Estudiante estudiante = new Estudiante(nombre, programa, email);
        estudiante.setId(id);
        estudianteService.actualizarEstudiante(estudiante);
    }

    public void actualizarEstudiante(Estudiante estudiante) {
        estudianteService.actualizarEstudiante(estudiante);
    }

    public void eliminarEstudiante(int id) {
        estudianteService.eliminarEstudiante(id);
    }
}
