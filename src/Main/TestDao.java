/*
 * 
 */
package Main;

import Dao.SeguroVehicularDaoImpl;
import Dao.VehiculoDaoImpl;
import Entities.Cobertura;
import Entities.SeguroVehicular;
import Entities.Vehiculo;
import java.time.LocalDate;
import java.util.List;
import java.sql.*;

/**
 *
 */
public class TestDao {
     public static void main(String[] args) {
        try {
            // Crear DAOs
            SeguroVehicularDaoImpl seguroDAO = new SeguroVehicularDaoImpl();
            VehiculoDaoImpl vehiculoDAO = new VehiculoDaoImpl();
            
            // 1. CREAR SEGURO
            SeguroVehicular seguro = new SeguroVehicular();
            seguro.setAseguradora("Mapfre");
            seguro.setNroPoliza("POL-12345");
            seguro.setCobertura(Cobertura.TODO_RIESGO);
            seguro.setVencimiento(LocalDate.now().plusYears(1));
            
            long seguroId = seguroDAO.insertar(seguro);
            System.out.println("Seguro creado con ID: " + seguroId);
//            
//            
//            // 2. CREAR VEHÍCULO
//            Vehiculo vehiculo = new Vehiculo();
//            vehiculo.setDominio("ABC123");
//            vehiculo.setMarca("Toyota");
//            vehiculo.setModelo("Corolla");
//            vehiculo.setAnio(2023);
//            vehiculo.setNroChasis("CHS-789456");
//            vehiculo.setSeguro(seguro); // Asignar el seguro creado
//            
//           vehiculoDAO.insertar(vehiculo);
//           
//            
//            // 3. LEER VEHÍCULO
//            Vehiculo vehiculoEncontrado = vehiculoDAO.getById(1);
//            System.out.println("Vehículo encontrado: " + vehiculoEncontrado.getMarca() + " " + vehiculoEncontrado.getModelo());
//            
//            // 4. ACTUALIZAR VEHÍCULO
//            vehiculoEncontrado.setModelo("Corolla XLI");
//            boolean actualizado = vehiculoDAO.actualizar(vehiculoEncontrado);
//            System.out.println("Vehículo actualizado: " + actualizado);
//            
//            // 5. LISTAR TODOS LOS VEHÍCULOS
//            List<Vehiculo> vehiculos = vehiculoDAO.getAll();
//            System.out.println("Total de vehículos: " + vehiculos.size());
//            
//            // 6. ELIMINAR (lógico)
//            boolean eliminado = vehiculoDAO.eliminar(1);
//            System.out.println("Vehículo eliminado: " + eliminado);
//            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}

