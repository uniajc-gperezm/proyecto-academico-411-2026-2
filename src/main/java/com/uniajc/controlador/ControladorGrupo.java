package com.uniajc.controlador;

import com.uniajc.dao.DocenteDAO;
import com.uniajc.dao.GrupoDAO;
import com.uniajc.dao.InscripcionDAO;
import com.uniajc.dao.MateriaDAO;
import com.uniajc.modelo.Docente;
import com.uniajc.modelo.Grupo;
import com.uniajc.modelo.Materia;
import com.uniajc.servicios.DocenteService;
import com.uniajc.servicios.GrupoService;
import com.uniajc.servicios.MateriaService;
import java.util.List;
import java.util.Optional;

/**
 * Controlador delgado para coordinar las acciones entre la vista y GrupoService.
 */
public class ControladorGrupo {

    private final GrupoService grupoService;
    private final MateriaService materiaService;
    private final DocenteService docenteService;

    public ControladorGrupo() {
        MateriaDAO materiaDAO = new MateriaDAO();
        DocenteDAO docenteDAO = new DocenteDAO();
        GrupoDAO grupoDAO = new GrupoDAO();
        InscripcionDAO inscripcionDAO = new InscripcionDAO();
        this.grupoService = new GrupoService(grupoDAO, materiaDAO, docenteDAO, inscripcionDAO);
        this.materiaService = new MateriaService(materiaDAO, grupoDAO);
        this.docenteService = new DocenteService(docenteDAO, grupoDAO);
    }

    public ControladorGrupo(GrupoService grupoService, MateriaService materiaService, DocenteService docenteService) {
        this.grupoService = grupoService;
        this.materiaService = materiaService;
        this.docenteService = docenteService;
    }

    public void registrarGrupo(int idMateria, int idDocente, String aula, String horario) {
        grupoService.registrarGrupo(new Grupo(idMateria, idDocente, aula, horario));
    }

    public void registrarGrupo(Grupo grupo) {
        grupoService.registrarGrupo(grupo);
    }

    public List<Grupo> obtenerTodosLosGrupos() {
        return grupoService.obtenerTodosLosGrupos();
    }

    public Optional<Grupo> buscarGrupoPorId(int id) {
        return grupoService.buscarGrupoPorId(id);
    }

    public void actualizarGrupo(int id, int idMateria, int idDocente, String aula, String horario) {
        Grupo grupo = new Grupo(idMateria, idDocente, aula, horario);
        grupo.setId(id);
        grupoService.actualizarGrupo(grupo);
    }

    public void actualizarGrupo(Grupo grupo) {
        grupoService.actualizarGrupo(grupo);
    }

    public void eliminarGrupo(int id) {
        grupoService.eliminarGrupo(id);
    }

    public List<Materia> obtenerMateriasDisponibles() {
        return materiaService.obtenerTodasLasMaterias();
    }

    public List<Docente> obtenerDocentesDisponibles() {
        return docenteService.obtenerTodosLosDocentes();
    }
}
