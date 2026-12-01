package com.uniajc.servicios;

import com.uniajc.dao.DocenteDAO;
import com.uniajc.dao.GrupoDAO;
import com.uniajc.dao.InscripcionDAO;
import com.uniajc.dao.MateriaDAO;
import com.uniajc.modelo.Grupo;
import com.uniajc.modelo.Inscripcion;
import java.util.List;
import java.util.Optional;

/**
 * Servicio con la lógica de negocio y validaciones para la entidad Grupo.
 * Verifica la existencia de Materia y Docente antes de persistir.
 */
public class GrupoService {

    private final GrupoDAO grupoDAO;
    private final MateriaDAO materiaDAO;
    private final DocenteDAO docenteDAO;
    private final InscripcionDAO inscripcionDAO;

    public GrupoService(GrupoDAO grupoDAO, MateriaDAO materiaDAO, DocenteDAO docenteDAO) {
        this(grupoDAO, materiaDAO, docenteDAO, null);
    }

    public GrupoService(GrupoDAO grupoDAO, MateriaDAO materiaDAO, DocenteDAO docenteDAO, InscripcionDAO inscripcionDAO) {
        if (grupoDAO == null || materiaDAO == null || docenteDAO == null) {
            throw new IllegalArgumentException("Los DAOs de grupo, materia y docente son obligatorios.");
        }
        this.grupoDAO = grupoDAO;
        this.materiaDAO = materiaDAO;
        this.docenteDAO = docenteDAO;
        this.inscripcionDAO = inscripcionDAO;
    }

    public void registrarGrupo(Grupo grupo) {
        validarDatosGrupo(grupo);

        boolean insertado = grupoDAO.insertar(grupo);
        if (!insertado) {
            throw new IllegalArgumentException("No se pudo guardar el grupo. Revisa la conexión o los datos ingresados.");
        }
    }

    public List<Grupo> obtenerTodosLosGrupos() {
        return grupoDAO.obtenerTodos();
    }

    public List<Grupo> obtenerTodasLasGrupos() {
        return obtenerTodosLosGrupos();
    }

    public Optional<Grupo> buscarGrupoPorId(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("El ID del grupo debe ser mayor que cero.");
        }
        return grupoDAO.buscarPorId(id);
    }

    public void actualizarGrupo(Grupo grupo) {
        if (grupo == null || grupo.getId() <= 0) {
            throw new IllegalArgumentException("El ID del grupo es inválido.");
        }

        Optional<Grupo> existente = grupoDAO.buscarPorId(grupo.getId());
        if (existente.isEmpty()) {
            throw new IllegalArgumentException("No se encontró el grupo con ID " + grupo.getId() + ".");
        }

        validarDatosGrupo(grupo);

        boolean actualizado = grupoDAO.actualizar(grupo);
        if (!actualizado) {
            throw new IllegalArgumentException("No se pudo actualizar el grupo. Revisa la conexión o los datos.");
        }
    }

    public void eliminarGrupo(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("El ID del grupo debe ser mayor que cero.");
        }

        Optional<Grupo> existente = grupoDAO.buscarPorId(id);
        if (existente.isEmpty()) {
            throw new IllegalArgumentException("No se encontró el grupo con ID " + id + ".");
        }

        if (inscripcionDAO != null) {
            List<Inscripcion> inscripciones = inscripcionDAO.obtenerTodas();
            boolean enUso = inscripciones.stream().anyMatch(i -> i.getIdGrupo() == id);
            if (enUso) {
                throw new IllegalArgumentException("No se puede eliminar el grupo porque tiene inscripciones registradas.");
            }
        }

        boolean eliminado = grupoDAO.eliminar(id);
        if (!eliminado) {
            throw new IllegalArgumentException("No se puede eliminar el grupo porque tiene inscripciones registradas o está en uso.");
        }
    }

    private void validarDatosGrupo(Grupo grupo) {
        if (grupo == null) {
            throw new IllegalArgumentException("Los datos del grupo son obligatorios.");
        }

        if (grupo.getIdMateria() <= 0 || materiaDAO.buscarPorId(grupo.getIdMateria()).isEmpty()) {
            throw new IllegalArgumentException("La materia seleccionada no existe.");
        }

        if (grupo.getIdDocente() <= 0 || docenteDAO.buscarPorId(grupo.getIdDocente()).isEmpty()) {
            throw new IllegalArgumentException("El docente seleccionado no existe.");
        }

        String aula = grupo.getClassroom() != null ? grupo.getClassroom().trim() : "";
        if (aula.isEmpty()) {
            throw new IllegalArgumentException("El aula del grupo es obligatoria.");
        }
        if (aula.length() > 50) {
            throw new IllegalArgumentException("El aula no puede superar los 50 caracteres.");
        }

        String horario = grupo.getSchedule() != null ? grupo.getSchedule().trim() : "";
        if (horario.isEmpty()) {
            throw new IllegalArgumentException("El horario del grupo es obligatorio.");
        }
        if (horario.length() > 100) {
            throw new IllegalArgumentException("El horario no puede superar los 100 caracteres.");
        }

        grupo.setClassroom(aula);
        grupo.setSchedule(horario);
    }
}
