package com.uniajc.servicios;

import com.uniajc.dao.GrupoDAO;
import com.uniajc.dao.MateriaDAO;
import com.uniajc.modelo.Grupo;
import com.uniajc.modelo.Materia;
import java.util.List;
import java.util.Optional;

/**
 * Servicio con la lógica de negocio y validaciones para la entidad Materia.
 * No imprime en consola ni interactúa directamente con el usuario.
 */
public class MateriaService {

    private final MateriaDAO materiaDAO;
    private final GrupoDAO grupoDAO;

    public MateriaService(MateriaDAO materiaDAO) {
        this(materiaDAO, null);
    }

    public MateriaService(MateriaDAO materiaDAO, GrupoDAO grupoDAO) {
        if (materiaDAO == null) {
            throw new IllegalArgumentException("El DAO de materia no puede ser nulo.");
        }
        this.materiaDAO = materiaDAO;
        this.grupoDAO = grupoDAO;
    }

    public void registrarMateria(Materia materia) {
        validarDatosMateria(materia);

        boolean insertada = materiaDAO.insertar(materia);
        if (!insertada) {
            throw new IllegalArgumentException("No se pudo guardar la materia. Revisa la conexión o los datos ingresados.");
        }
    }

    public List<Materia> obtenerTodasLasMaterias() {
        return materiaDAO.obtenerTodas();
    }

    public Optional<Materia> buscarMateriaPorId(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("El ID de la materia debe ser mayor que cero.");
        }
        return materiaDAO.buscarPorId(id);
    }

    public void actualizarMateria(Materia materia) {
        if (materia == null || materia.getId() <= 0) {
            throw new IllegalArgumentException("El ID de la materia es inválido.");
        }

        Optional<Materia> existente = materiaDAO.buscarPorId(materia.getId());
        if (existente.isEmpty()) {
            throw new IllegalArgumentException("No se encontró la materia con ID " + materia.getId() + ".");
        }

        validarDatosMateria(materia);

        boolean actualizada = materiaDAO.actualizar(materia);
        if (!actualizada) {
            throw new IllegalArgumentException("No se pudo actualizar la materia. Revisa la conexión o los datos.");
        }
    }

    public void eliminarMateria(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("El ID de la materia debe ser mayor que cero.");
        }

        Optional<Materia> existente = materiaDAO.buscarPorId(id);
        if (existente.isEmpty()) {
            throw new IllegalArgumentException("No se encontró la materia con ID " + id + ".");
        }

        if (grupoDAO != null) {
            List<Grupo> grupos = grupoDAO.obtenerTodos();
            boolean enUso = grupos.stream().anyMatch(g -> g.getIdMateria() == id);
            if (enUso) {
                throw new IllegalArgumentException("No se puede eliminar la materia porque tiene grupos asociados.");
            }
        }

        boolean eliminada = materiaDAO.eliminar(id);
        if (!eliminada) {
            throw new IllegalArgumentException("No se puede eliminar la materia porque tiene grupos asociados o está en uso.");
        }
    }

    private void validarDatosMateria(Materia materia) {
        if (materia == null) {
            throw new IllegalArgumentException("Los datos de la materia son obligatorios.");
        }

        String nombre = materia.getName() != null ? materia.getName().trim() : "";
        if (nombre.isEmpty()) {
            throw new IllegalArgumentException("El nombre de la materia es obligatorio.");
        }
        if (nombre.length() > 100) {
            throw new IllegalArgumentException("El nombre de la materia no puede superar los 100 caracteres.");
        }

        int creditos = materia.getCredits();
        if (creditos < 1 || creditos > 10) {
            throw new IllegalArgumentException("Los créditos de la materia deben ser un entero entre 1 y 10.");
        }

        materia.setName(nombre);
    }
}
