package com.uniajc.controlador;

import com.uniajc.dao.GrupoDAO;
import com.uniajc.dao.MateriaDAO;
import com.uniajc.modelo.Materia;
import com.uniajc.servicios.MateriaService;
import java.util.List;
import java.util.Optional;

/**
 * Controlador delgado para coordinar las acciones entre la vista y MateriaService.
 */
public class ControladorMateria {

    private final MateriaService materiaService;

    public ControladorMateria() {
        this(new MateriaService(new MateriaDAO(), new GrupoDAO()));
    }

    public ControladorMateria(MateriaService materiaService) {
        this.materiaService = materiaService;
    }

    public void registrarMateria(String nombre, int creditos) {
        materiaService.registrarMateria(new Materia(nombre, creditos));
    }

    public void registrarMateria(Materia materia) {
        materiaService.registrarMateria(materia);
    }

    public List<Materia> obtenerTodasLasMaterias() {
        return materiaService.obtenerTodasLasMaterias();
    }

    public Optional<Materia> buscarMateriaPorId(int id) {
        return materiaService.buscarMateriaPorId(id);
    }

    public void actualizarMateria(int id, String nombre, int creditos) {
        Materia materia = new Materia(nombre, creditos);
        materia.setId(id);
        materiaService.actualizarMateria(materia);
    }

    public void actualizarMateria(Materia materia) {
        materiaService.actualizarMateria(materia);
    }

    public void eliminarMateria(int id) {
        materiaService.eliminarMateria(id);
    }
}
