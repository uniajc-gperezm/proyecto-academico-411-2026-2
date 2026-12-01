package com.uniajc.dao;

import java.util.List;
import java.util.Optional;

/**
 * Interfaz común CRUD para los objetos de acceso a datos (DAO).
 * Permite aplicar polimorfismo en la capa de persistencia.
 *
 * @param <T> Tipo de la entidad gestionada por el DAO.
 */
public interface CrudDAO<T> {

    boolean insertar(T entidad);

    List<T> obtenerTodos();

    boolean actualizar(T entidad);

    boolean eliminar(int id);

    Optional<T> buscarPorId(int id);
}
