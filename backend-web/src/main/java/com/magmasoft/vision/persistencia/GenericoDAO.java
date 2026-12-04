package com.magmasoft.vision.persistencia;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Contrato generico de acceso a datos.
 *
 * Patron de diseño aplicado: DAO (Data Access Object). Define las operaciones
 * CRUD comunes, desacoplando la capa de servicio de los detalles de JDBC.
 * Cada implementacion concreta resuelve el mapeo de una entidad especifica.
 *
 * Capa: Persistencia.
 * MagmaSoft VISION — Evidencia GA8-220501096-AA1-EV01
 *
 * @param <T> tipo de la entidad gestionada
 */
public interface GenericoDAO<T> {

    /** Inserta una entidad y retorna el identificador generado. */
    int insertar(T entidad) throws SQLException;

    /** Retorna todas las entidades registradas. */
    List<T> listarTodos() throws SQLException;

    /** Busca una entidad por su identificador. */
    Optional<T> buscarPorId(int id) throws SQLException;

    /** Actualiza una entidad existente; retorna true si se modifico algun registro. */
    boolean actualizar(T entidad) throws SQLException;

    /** Elimina una entidad por su identificador; retorna true si se elimino. */
    boolean eliminar(int id) throws SQLException;
}
