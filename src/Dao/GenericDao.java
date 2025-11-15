/*
 * 
 */
package Dao;

import java.sql.Connection;
import java.util.List;

/**
 *
 * @param <T> */
public interface GenericDao<T> {
    // Interfaz genérica que define métodos comunes para trabajar con cualquier entidad.

    long insertar(T entidad) throws Exception;

    boolean actualizar(T entidad) throws Exception;

    boolean eliminar(int id) throws Exception;

    T getById(int id) throws Exception;

    List<T> getAll() throws Exception;

   // void insertTx(T entidad, Connection conn) throws Exception;

}
