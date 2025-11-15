/*
 * 
 */
package Service;

import Dao.GenericDao;
import Entities.Vehiculo;
import java.util.List;

/**
 *
 **/
public class VehiculoServiceImpl implements GenericService<Vehiculo>{
    
    private final GenericDao<Vehiculo> vehiculoDAO;

    public VehiculoServiceImpl(GenericDao<Vehiculo> vehiculoDAO) {
        this.vehiculoDAO = vehiculoDAO;
    }

    @Override
    public void insertar(Vehiculo vehiculo) throws Exception {
       // Validaciones
        if (vehiculo.getDominio() == null || vehiculo.getDominio().trim().isEmpty()) {
            throw new IllegalArgumentException("El dominio no puede estar vacío");
        }
                
        vehiculoDAO.insertar(vehiculo);
    }

    @Override
    public void actualizar(Vehiculo entidad) throws Exception {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public void eliminar(int id) throws Exception {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public Vehiculo getById(int id) throws Exception {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public List<Vehiculo> getAll() throws Exception {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
    
}
