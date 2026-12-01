package com.uniajc.controlador;

import com.uniajc.dao.DocenteDAO;
import com.uniajc.dao.GrupoDAO;
import com.uniajc.modelo.Docente;
import com.uniajc.servicios.DocenteService;
import java.util.List;
import java.util.Optional;

/**
 * Controlador delgado para coordinar las acciones entre la vista y DocenteService.
 */
public class ControladorDocente {

    private final DocenteService docenteService;

    public ControladorDocente() {
        this(new DocenteService(new DocenteDAO(), new GrupoDAO()));
    }

    public ControladorDocente(DocenteService docenteService) {
        this.docenteService = docenteService;
    }

    public void registrarDocente(String nombre, String especialidad, String email) {
        docenteService.registrarDocente(new Docente(nombre, especialidad, email));
    }

    public void registrarDocente(Docente docente) {
        docenteService.registrarDocente(docente);
    }

    public List<Docente> obtenerTodosLosDocentes() {
        return docenteService.obtenerTodosLosDocentes();
    }

    public Optional<Docente> buscarDocentePorId(int id) {
        return docenteService.buscarDocentePorId(id);
    }

    public void actualizarDocente(int id, String nombre, String especialidad, String email) {
        Docente docente = new Docente(nombre, especialidad, email);
        docente.setId(id);
        docenteService.actualizarDocente(docente);
    }

    public void actualizarDocente(Docente docente) {
        docenteService.actualizarDocente(docente);
    }

    public void eliminarDocente(int id) {
        docenteService.eliminarDocente(id);
    }
}
