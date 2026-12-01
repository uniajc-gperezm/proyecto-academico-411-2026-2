package com.uniajc.servicios;

import com.uniajc.dao.DocenteDAO;
import com.uniajc.dao.GrupoDAO;
import com.uniajc.modelo.Docente;
import com.uniajc.modelo.Grupo;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Servicio con la lógica de negocio y validaciones para la entidad Docente.
 * No imprime en consola ni interactúa directamente con el usuario.
 */
public class DocenteService {

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );

    private final DocenteDAO docenteDAO;
    private final GrupoDAO grupoDAO;

    public DocenteService(DocenteDAO docenteDAO) {
        this(docenteDAO, null);
    }

    public DocenteService(DocenteDAO docenteDAO, GrupoDAO grupoDAO) {
        if (docenteDAO == null) {
            throw new IllegalArgumentException("El DAO de docente no puede ser nulo.");
        }
        this.docenteDAO = docenteDAO;
        this.grupoDAO = grupoDAO;
    }

    public void registrarDocente(Docente docente) {
        validarDatosDocente(docente);
        validarEmailUnico(docente.getEmail(), 0);

        boolean insertado = docenteDAO.insertar(docente);
        if (!insertado) {
            throw new IllegalArgumentException("No se pudo guardar el docente. Revisa la conexión o los datos repetidos.");
        }
    }

    public List<Docente> obtenerTodosLosDocentes() {
        return docenteDAO.obtenerTodos();
    }

    public List<Docente> obtenerTodasLasDocentes() {
        return obtenerTodosLosDocentes();
    }

    public Optional<Docente> buscarDocentePorId(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("El ID del docente debe ser mayor que cero.");
        }
        return docenteDAO.buscarPorId(id);
    }

    public void actualizarDocente(Docente docente) {
        if (docente == null || docente.getId() <= 0) {
            throw new IllegalArgumentException("El ID del docente es inválido.");
        }

        Optional<Docente> existente = docenteDAO.buscarPorId(docente.getId());
        if (existente.isEmpty()) {
            throw new IllegalArgumentException("No se encontró el docente con ID " + docente.getId() + ".");
        }

        validarDatosDocente(docente);
        validarEmailUnico(docente.getEmail(), docente.getId());

        boolean actualizado = docenteDAO.actualizar(docente);
        if (!actualizado) {
            throw new IllegalArgumentException("No se pudo actualizar el docente. Revisa la conexión o los datos repetidos.");
        }
    }

    public void eliminarDocente(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("El ID del docente debe ser mayor que cero.");
        }

        Optional<Docente> existente = docenteDAO.buscarPorId(id);
        if (existente.isEmpty()) {
            throw new IllegalArgumentException("No se encontró el docente con ID " + id + ".");
        }

        if (grupoDAO != null) {
            List<Grupo> grupos = grupoDAO.obtenerTodos();
            boolean enUso = grupos.stream().anyMatch(g -> g.getIdDocente() == id);
            if (enUso) {
                throw new IllegalArgumentException("No se puede eliminar el docente porque tiene grupos asignados.");
            }
        }

        boolean eliminado = docenteDAO.eliminar(id);
        if (!eliminado) {
            throw new IllegalArgumentException("No se puede eliminar el docente porque tiene grupos asignados o está en uso.");
        }
    }

    private void validarDatosDocente(Docente docente) {
        if (docente == null) {
            throw new IllegalArgumentException("Los datos del docente son obligatorios.");
        }

        String nombre = docente.getName() != null ? docente.getName().trim() : "";
        if (nombre.isEmpty()) {
            throw new IllegalArgumentException("El nombre del docente es obligatorio.");
        }
        if (nombre.length() > 100) {
            throw new IllegalArgumentException("El nombre del docente no puede superar los 100 caracteres.");
        }

        String especialidad = docente.getSpecialty() != null ? docente.getSpecialty().trim() : "";
        if (especialidad.isEmpty()) {
            throw new IllegalArgumentException("La especialidad del docente es obligatoria.");
        }
        if (especialidad.length() > 100) {
            throw new IllegalArgumentException("La especialidad no puede superar los 100 caracteres.");
        }

        String email = docente.getEmail() != null ? docente.getEmail().trim() : "";
        if (email.isEmpty()) {
            throw new IllegalArgumentException("El correo electrónico del docente es obligatorio.");
        }
        if (email.length() > 100 || !EMAIL_PATTERN.matcher(email).matches()) {
            throw new IllegalArgumentException("El formato del correo electrónico no es válido.");
        }

        docente.setName(nombre);
        docente.setSpecialty(especialidad);
        docente.setEmail(email);
    }

    private void validarEmailUnico(String email, int idActual) {
        List<Docente> existentes = docenteDAO.obtenerTodos();
        if (existentes == null) {
            return;
        }
        for (Docente otro : existentes) {
            if (otro.getId() != idActual && otro.getEmail() != null
                    && otro.getEmail().trim().equalsIgnoreCase(email.trim())) {
                throw new IllegalArgumentException("Ya existe un docente registrado con el correo: " + email);
            }
        }
    }
}
