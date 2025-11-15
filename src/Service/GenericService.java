/*
 * 
 */
package Service;

import java.util.List;

/**
 *
 */
public interface GenericService<T> {
    // Interfaz genérica que define métodos comunes para trabajar con cualquier entidad.

    void insertar(T entidad) throws Exception;

    void actualizar(T entidad) throws Exception;

    void eliminar(int id) throws Exception;

    T getById(int id) throws Exception;

    List<T> getAll() throws Exception;

   // void insertTx(T entidad, Connection conn) throws Exception;

}
