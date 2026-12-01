package com.uniajc.servicios;

import com.uniajc.dao.EstudianteDAO;
import com.uniajc.dao.GrupoDAO;
import com.uniajc.dao.InscripcionDAO;
import com.uniajc.modelo.Inscripcion;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Servicio con la lógica de negocio y validaciones para la entidad Inscripcion.
 * No imprime en consola ni interactúa directamente con el usuario.
 */
public class InscripcionService {

    public static final Set<String> ESTADOS_VALIDOS = Set.of(
        "ACTIVO", "APROBADO", "REPROBADO", "CANCELADO"
    );

    private final InscripcionDAO inscripcionDAO;
    private final EstudianteDAO estudianteDAO;
    private final GrupoDAO grupoDAO;

    public InscripcionService(InscripcionDAO inscripcionDAO, EstudianteDAO estudianteDAO, GrupoDAO grupoDAO) {
        if (inscripcionDAO == null || estudianteDAO == null || grupoDAO == null) {
            throw new IllegalArgumentException("Los DAOs de inscripción, estudiante y grupo son obligatorios.");
        }
        this.inscripcionDAO = inscripcionDAO;
        this.estudianteDAO = estudianteDAO;
        this.grupoDAO = grupoDAO;
    }

    public void registrarInscripcion(Inscripcion inscripcion) {
        validarDatosInscripcion(inscripcion);
        validarNoDuplicada(inscripcion.getIdEstudiante(), inscripcion.getIdGrupo(), 0);

        boolean insertada = inscripcionDAO.insertar(inscripcion);
        if (!insertada) {
            throw new IllegalArgumentException("No se pudo guardar la inscripción. Revisa la conexión o si ya existe.");
        }
    }

    public List<Inscripcion> obtenerTodasLasInscripciones() {
        return inscripcionDAO.obtenerTodas();
    }

    public Optional<Inscripcion> buscarInscripcionPorId(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("El ID de la inscripción debe ser mayor que cero.");
        }
        return inscripcionDAO.buscarPorId(id);
    }

    public void actualizarInscripcion(Inscripcion inscripcion) {
        if (inscripcion == null || inscripcion.getId() <= 0) {
            throw new IllegalArgumentException("El ID de la inscripción es inválido.");
        }

        Optional<Inscripcion> existente = inscripcionDAO.buscarPorId(inscripcion.getId());
        if (existente.isEmpty()) {
            throw new IllegalArgumentException("No se encontró la inscripción con ID " + inscripcion.getId() + ".");
        }

        validarDatosInscripcion(inscripcion);
        validarNoDuplicada(inscripcion.getIdEstudiante(), inscripcion.getIdGrupo(), inscripcion.getId());

        boolean actualizada = inscripcionDAO.actualizar(inscripcion);
        if (!actualizada) {
            throw new IllegalArgumentException("No se pudo actualizar la inscripción. Revisa la conexión o los datos repetidos.");
        }
    }

    public void eliminarInscripcion(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("El ID de la inscripción debe ser mayor que cero.");
        }

        Optional<Inscripcion> existente = inscripcionDAO.buscarPorId(id);
        if (existente.isEmpty()) {
            throw new IllegalArgumentException("No se encontró la inscripción con ID " + id + ".");
        }

        boolean eliminada = inscripcionDAO.eliminar(id);
        if (!eliminada) {
            throw new IllegalArgumentException("No se pudo eliminar la inscripción. Revisa la conexión o intenta de nuevo.");
        }
    }

    // Calcula el promedio del estudiante invocando la función almacenada en PostgreSQL
    public double obtenerPromedioEstudiante(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("El ID del estudiante debe ser mayor que cero.");
        }
        return inscripcionDAO.obtenerPromedioEstudiante(id);
    }

    private void validarDatosInscripcion(Inscripcion inscripcion) {
        if (inscripcion == null) {
            throw new IllegalArgumentException("Los datos de la inscripción son obligatorios.");
        }

        if (inscripcion.getIdEstudiante() <= 0
                || estudianteDAO.buscarPorId(inscripcion.getIdEstudiante()).isEmpty()) {
            throw new IllegalArgumentException("El estudiante seleccionado no existe.");
        }

        if (inscripcion.getIdGrupo() <= 0
                || grupoDAO.buscarPorId(inscripcion.getIdGrupo()).isEmpty()) {
            throw new IllegalArgumentException("El grupo seleccionado no existe.");
        }

        double nota = inscripcion.getFinalGrade();
        if (Double.isNaN(nota) || Double.isInfinite(nota) || nota < 0.0 || nota > 5.0) {
            throw new IllegalArgumentException("La nota final debe estar entre 0 y 5.");
        }

        String estado = inscripcion.getStatus();
        if (estado == null || estado.trim().isEmpty()) {
            estado = "ACTIVO";
        } else {
            estado = estado.trim().toUpperCase();
        }

        if (!ESTADOS_VALIDOS.contains(estado)) {
            throw new IllegalArgumentException("El estado debe ser ACTIVO, APROBADO, REPROBADO o CANCELADO.");
        }

        inscripcion.setStatus(estado);
    }

    private void validarNoDuplicada(int idEstudiante, int idGrupo, int idActual) {
        List<Inscripcion> existentes = inscripcionDAO.obtenerTodas();
        if (existentes == null) {
            return;
        }
        for (Inscripcion otra : existentes) {
            if (otra.getId() != idActual
                    && otra.getIdEstudiante() == idEstudiante
                    && otra.getIdGrupo() == idGrupo) {
                throw new IllegalArgumentException("El estudiante ya se encuentra inscrito en este grupo.");
            }
        }
    }
}
