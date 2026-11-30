package com.uniajc.servicios;

import com.uniajc.dao.EstudianteDAO;
import com.uniajc.dao.InscripcionDAO;
import com.uniajc.modelo.Estudiante;
import com.uniajc.modelo.Inscripcion;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Servicio con la lógica de negocio y validaciones para la entidad Estudiante.
 * No realiza impresiones por consola ni interactúa directamente con el usuario.
 */
public class EstudianteService {

    // Patrón para validar el formato de correo electrónico
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );

    private final EstudianteDAO estudianteDAO;
    private final InscripcionDAO inscripcionDAO;

    // Constructor principal con inyección del DAO
    public EstudianteService(EstudianteDAO estudianteDAO) {
        this(estudianteDAO, null);
    }

    // Constructor con inyección de EstudianteDAO e InscripcionDAO para verificar integridad al eliminar
    public EstudianteService(EstudianteDAO estudianteDAO, InscripcionDAO inscripcionDAO) {
        if (estudianteDAO == null) {
            throw new IllegalArgumentException("El DAO de estudiante no puede ser nulo.");
        }
        this.estudianteDAO = estudianteDAO;
        this.inscripcionDAO = inscripcionDAO;
    }

    // Registra un nuevo estudiante aplicando las reglas de negocio
    public void registrarEstudiante(Estudiante estudiante) {
        validarDatosEstudiante(estudiante);
        validarEmailUnico(estudiante.getEmail(), 0);

        boolean insertado = estudianteDAO.insertar(estudiante);
        if (!insertado) {
            throw new IllegalArgumentException("No se pudo guardar el estudiante. Revisa la conexión o los datos repetidos.");
        }
    }

    // Obtiene la lista completa de estudiantes
    public List<Estudiante> obtenerTodosLosEstudiantes() {
        return estudianteDAO.obtenerTodos();
    }

    // Alias compatible con la plantilla general de la guía
    public List<Estudiante> obtenerTodasLasEstudiantes() {
        return obtenerTodosLosEstudiantes();
    }

    // Busca un estudiante por su ID
    public Optional<Estudiante> buscarEstudiantePorId(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("El ID del estudiante debe ser mayor que cero.");
        }
        return estudianteDAO.buscarPorId(id);
    }

    // Actualiza un estudiante existente verificando que exista y que sus datos sean válidos
    public void actualizarEstudiante(Estudiante estudiante) {
        if (estudiante == null || estudiante.getId() <= 0) {
            throw new IllegalArgumentException("El ID del estudiante es inválido.");
        }

        Optional<Estudiante> existente = estudianteDAO.buscarPorId(estudiante.getId());
        if (existente.isEmpty()) {
            throw new IllegalArgumentException("No se encontró el estudiante con ID " + estudiante.getId() + ".");
        }

        validarDatosEstudiante(estudiante);
        validarEmailUnico(estudiante.getEmail(), estudiante.getId());

        boolean actualizado = estudianteDAO.actualizar(estudiante);
        if (!actualizado) {
            throw new IllegalArgumentException("No se pudo actualizar el estudiante. Revisa la conexión o los datos repetidos.");
        }
    }

    // Elimina un estudiante por ID verificando que exista y que no esté en uso
    public void eliminarEstudiante(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("El ID del estudiante debe ser mayor que cero.");
        }

        Optional<Estudiante> existente = estudianteDAO.buscarPorId(id);
        if (existente.isEmpty()) {
            throw new IllegalArgumentException("No se encontró el estudiante con ID " + id + ".");
        }

        if (inscripcionDAO != null) {
            List<Inscripcion> inscripciones = inscripcionDAO.obtenerTodas();
            boolean enUso = inscripciones.stream().anyMatch(i -> i.getIdEstudiante() == id);
            if (enUso) {
                throw new IllegalArgumentException("No se puede eliminar el estudiante porque tiene inscripciones registradas.");
            }
        }

        boolean eliminado = estudianteDAO.eliminar(id);
        if (!eliminado) {
            throw new IllegalArgumentException("No se puede eliminar el estudiante porque tiene inscripciones registradas o está en uso.");
        }
    }

    // Valida los campos obligatorios y longitudes del estudiante
    private void validarDatosEstudiante(Estudiante estudiante) {
        if (estudiante == null) {
            throw new IllegalArgumentException("Los datos del estudiante son obligatorios.");
        }

        String nombre = estudiante.getName() != null ? estudiante.getName().trim() : "";
        if (nombre.isEmpty()) {
            throw new IllegalArgumentException("El nombre del estudiante es obligatorio.");
        }
        if (nombre.length() < 3 || nombre.length() > 100) {
            throw new IllegalArgumentException("El nombre del estudiante debe tener entre 3 y 100 caracteres.");
        }

        String programa = estudiante.getProgram() != null ? estudiante.getProgram().trim() : "";
        if (programa.isEmpty()) {
            throw new IllegalArgumentException("El programa académico es obligatorio.");
        }
        if (programa.length() > 100) {
            throw new IllegalArgumentException("El programa académico no puede superar los 100 caracteres.");
        }

        String email = estudiante.getEmail() != null ? estudiante.getEmail().trim() : "";
        if (email.isEmpty()) {
            throw new IllegalArgumentException("El correo electrónico es obligatorio.");
        }
        if (email.length() > 100 || !EMAIL_PATTERN.matcher(email).matches()) {
            throw new IllegalArgumentException("El formato del correo electrónico no es válido.");
        }

        estudiante.setName(nombre);
        estudiante.setProgram(programa);
        estudiante.setEmail(email);
    }

    // Verifica que el correo electrónico no esté registrado por otro estudiante
    private void validarEmailUnico(String email, int idActual) {
        List<Estudiante> existentes = estudianteDAO.obtenerTodos();
        if (existentes == null) {
            return;
        }
        for (Estudiante otro : existentes) {
            if (otro.getId() != idActual && otro.getEmail() != null
                    && otro.getEmail().trim().equalsIgnoreCase(email.trim())) {
                throw new IllegalArgumentException("Ya existe un estudiante registrado con el correo: " + email);
            }
        }
    }
}
