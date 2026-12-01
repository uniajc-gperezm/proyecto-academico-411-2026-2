package com.uniajc.controlador;

import com.uniajc.dao.DocenteDAO;
import com.uniajc.dao.EstudianteDAO;
import com.uniajc.dao.GrupoDAO;
import com.uniajc.dao.InscripcionDAO;
import com.uniajc.dao.MateriaDAO;
import com.uniajc.modelo.Docente;
import com.uniajc.modelo.Estudiante;
import com.uniajc.modelo.Grupo;
import com.uniajc.modelo.Inscripcion;
import com.uniajc.modelo.Materia;
import com.uniajc.servicios.DocenteService;
import com.uniajc.servicios.EstudianteService;
import com.uniajc.servicios.GrupoService;
import com.uniajc.servicios.InscripcionService;
import com.uniajc.servicios.MateriaService;
import java.util.List;
import java.util.Optional;

/**
 * Controlador delgado para coordinar las acciones entre la vista y InscripcionService.
 */
public class ControladorInscripcion {

    private final InscripcionService inscripcionService;
    private final EstudianteService estudianteService;
    private final GrupoService grupoService;
    private final MateriaService materiaService;
    private final DocenteService docenteService;

    public ControladorInscripcion() {
        EstudianteDAO estudianteDAO = new EstudianteDAO();
        MateriaDAO materiaDAO = new MateriaDAO();
        DocenteDAO docenteDAO = new DocenteDAO();
        GrupoDAO grupoDAO = new GrupoDAO();
        InscripcionDAO inscripcionDAO = new InscripcionDAO();
        this.inscripcionService = new InscripcionService(inscripcionDAO, estudianteDAO, grupoDAO);
        this.estudianteService = new EstudianteService(estudianteDAO, inscripcionDAO);
        this.grupoService = new GrupoService(grupoDAO, materiaDAO, docenteDAO, inscripcionDAO);
        this.materiaService = new MateriaService(materiaDAO, grupoDAO);
        this.docenteService = new DocenteService(docenteDAO, grupoDAO);
    }

    public ControladorInscripcion(
            InscripcionService inscripcionService,
            EstudianteService estudianteService,
            GrupoService grupoService,
            MateriaService materiaService,
            DocenteService docenteService) {
        this.inscripcionService = inscripcionService;
        this.estudianteService = estudianteService;
        this.grupoService = grupoService;
        this.materiaService = materiaService;
        this.docenteService = docenteService;
    }

    public void registrarInscripcion(int idEstudiante, int idGrupo, double notaFinal, String estado) {
        inscripcionService.registrarInscripcion(new Inscripcion(idEstudiante, idGrupo, notaFinal, estado));
    }

    public void registrarInscripcion(Inscripcion inscripcion) {
        inscripcionService.registrarInscripcion(inscripcion);
    }

    public List<Inscripcion> obtenerTodasLasInscripciones() {
        return inscripcionService.obtenerTodasLasInscripciones();
    }

    public Optional<Inscripcion> buscarInscripcionPorId(int id) {
        return inscripcionService.buscarInscripcionPorId(id);
    }

    public void actualizarInscripcion(int id, int idEstudiante, int idGrupo, double notaFinal, String estado) {
        Inscripcion inscripcion = new Inscripcion(idEstudiante, idGrupo, notaFinal, estado);
        inscripcion.setId(id);
        inscripcionService.actualizarInscripcion(inscripcion);
    }

    public void actualizarInscripcion(Inscripcion inscripcion) {
        inscripcionService.actualizarInscripcion(inscripcion);
    }

    public void eliminarInscripcion(int id) {
        inscripcionService.eliminarInscripcion(id);
    }

    public double obtenerPromedioEstudiante(int id) {
        return inscripcionService.obtenerPromedioEstudiante(id);
    }

    public List<Estudiante> obtenerEstudiantesDisponibles() {
        return estudianteService.obtenerTodosLosEstudiantes();
    }

    public List<Grupo> obtenerGruposDisponibles() {
        return grupoService.obtenerTodosLosGrupos();
    }

    public List<Materia> obtenerMateriasDisponibles() {
        return materiaService.obtenerTodasLasMaterias();
    }

    public List<Docente> obtenerDocentesDisponibles() {
        return docenteService.obtenerTodosLosDocentes();
    }
}
