/*
 * 
 */
package Dao;

import java.sql.*;
import Config.DatabaseConnection;
import Dao.GenericDao;
import Entities.Cobertura;
import Entities.SeguroVehicular;
import Entities.Vehiculo;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object para la entidad Vehiculo.
 * Gestiona todas las operaciones de persistencia de vehiculos en la base de datos.
 *
 * Características:
 * - Implementa GenericDao<Vehiculo> para operaciones CRUD estándar
 * - Usa PreparedStatements en TODAS las consultas (protección contra SQL injection)
 * - Implementa soft delete (eliminado=TRUE, no DELETE físico)
 * - Soporta transacciones mediante insertTx() (recibe Connection externa)
 *
 * Patrón: DAO con try-with-resources para manejo automático de recursos JDBC
 */
    

public class VehiculoDaoImpl implements GenericDao<Vehiculo>{

    @Override
    public long insertar(Vehiculo vehiculo) throws SQLException {
        String INSERT_SQL = "INSERT INTO vehiculos (eliminado, Dominio, Marca, Modelo, Anio, nroChasis, seguro_id) VALUES(?, ?, ?, ?, ?, ?, ?)";
       
       try (Connection conn = DatabaseConnection.getConnection();               
             PreparedStatement pstmt = conn.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {
           
            pstmt.setBoolean(1, vehiculo.isEliminado());
            pstmt.setString(2, vehiculo.getDominio());
            pstmt.setString(3, vehiculo.getMarca());
            pstmt.setString(4, vehiculo.getModelo());
            pstmt.setInt(5, vehiculo.getAnio());
            pstmt.setString(6, vehiculo.getNroChasis());
            
            if (vehiculo.getSeguro() != null) {
                pstmt.setLong(7, vehiculo.getSeguro().getId());
            } else {
                pstmt.setNull(7, Types.BIGINT);
            }
            
             int affectedRows = pstmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("No se pudo insertar el vehículo");
            }
            
            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    long id = generatedKeys.getLong(1);
                    vehiculo.setId(id);
                    System.out.println("Vehiculo agregado con id: " + id); 
                    return id;
                } else {
                    throw new SQLException("No se pudo obtener el ID generado");
                }
            }
        }
    }
         
    


    @Override
    public boolean actualizar(Vehiculo vehiculo) throws SQLException {
      
        String sql = "UPDATE vehiculos SET dominio = ?, marca = ?, modelo = ?, anio = ?, nro_chasis = ?, seguro_id = ? WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, vehiculo.getDominio());
            stmt.setString(2, vehiculo.getMarca());
            stmt.setString(3, vehiculo.getModelo());
            stmt.setInt(4, vehiculo.getAnio());
            stmt.setString(5, vehiculo.getNroChasis());
            
            if (vehiculo.getSeguro() != null) {
                stmt.setLong(6, vehiculo.getSeguro().getId());
            } else {
                stmt.setNull(6, Types.BIGINT);
            }
            
            stmt.setLong(7, vehiculo.getId());
            
            return stmt.executeUpdate() > 0;
        }
    }
    

    @Override
    public boolean eliminar(int id) throws SQLException {
        // DELETE - Eliminado lógico
    //public boolean delete(long id) throws SQLException {
        String sql = "UPDATE vehiculos SET eliminado = true WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            return stmt.executeUpdate() > 0;
        }
    }
    

    @Override
  
        //Obtener vehículo por ID
    public Vehiculo getById(int id) throws SQLException {
        String sql = "SELECT v.*, s.* FROM vehiculos v " +
                    "LEFT JOIN seguros_vehiculares s ON v.seguro_id = s.id " +
                    "WHERE v.id = ? AND v.eliminado = false";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToVehiculo(rs);
                }
                return null;
            }
        }
    }
    
    // Método auxiliar para mapear ResultSet a objeto Vehiculo
    private Vehiculo mapResultSetToVehiculo(ResultSet rs) throws SQLException {
        Vehiculo vehiculo = new Vehiculo();
        vehiculo.setId(rs.getLong("v.id"));
        vehiculo.setEliminado(rs.getBoolean("v.eliminado"));
        vehiculo.setDominio(rs.getString("v.dominio"));
        vehiculo.setMarca(rs.getString("v.marca"));
        vehiculo.setModelo(rs.getString("v.modelo"));
        vehiculo.setAnio(rs.getInt("v.anio"));
        vehiculo.setNroChasis(rs.getString("v.nro_chasis"));
        
        // Si hay seguro asociado, crearlo
        if (rs.getLong("s.id") != 0) {
            SeguroVehicular seguro = new SeguroVehicular();
            seguro.setId(rs.getLong("s.id"));
            seguro.setEliminado(rs.getBoolean("s.eliminado"));
            seguro.setAseguradora(rs.getString("s.aseguradora"));
            seguro.setNroPoliza(rs.getString("s.nro_poliza"));
            seguro.setCobertura(Cobertura.valueOf(rs.getString("s.cobertura")));
            seguro.setVencimiento(rs.getDate("s.vencimiento").toLocalDate());
            vehiculo.setSeguro(seguro);
        }
        
        return vehiculo;
    }

    @Override
    // Obtener todos los vehículos
    public List<Vehiculo> getAll() throws SQLException {
       
        String sql = "SELECT v.*, s.* FROM vehiculos v " +
                    "LEFT JOIN seguros_vehiculares s ON v.seguro_id = s.id " +
                    "WHERE v.eliminado = false";
        List<Vehiculo> vehiculos = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                vehiculos.add(mapResultSetToVehiculo(rs));
            }
        }
        return vehiculos;
    }
    
    
    // Asignar seguro a vehículo
    public boolean asignarSeguro(long vehiculoId, long seguroId) throws SQLException {
        String sql = "UPDATE vehiculos SET seguro_id = ? WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, seguroId);
            stmt.setLong(2, vehiculoId);
            
            return stmt.executeUpdate() > 0;
        }
    }

}
//    @Override
//    public void insertTx(Vehiculo entidad, Connection conn) throws Exception {
//        
//    }
    
    

