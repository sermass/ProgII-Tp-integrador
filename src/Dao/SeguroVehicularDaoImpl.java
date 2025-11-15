/*
 *
 */
package Dao;

import Config.DatabaseConnection;
import Entities.Cobertura;
import Entities.SeguroVehicular;
import java.util.List;
import java.sql.*;
import java.util.ArrayList;
/**
 *
 */
public class SeguroVehicularDaoImpl implements GenericDao<SeguroVehicular> {

    @Override
    public long insertar(SeguroVehicular seguro) throws SQLException {
        // CREATE - Insertar nuevo seguro

        String sql = "INSERT INTO segurovehicular (eliminado, aseguradora, nroPoliza, cobertura, vencimiento) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setBoolean(1, seguro.isEliminado());
            stmt.setString(2, seguro.getAseguradora());
            stmt.setString(3, seguro.getNroPoliza());
            stmt.setString(4, seguro.getCobertura().name());
            stmt.setDate(5, java.sql.Date.valueOf(seguro.getVencimiento()));

            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("No se pudo insertar el seguro");
            }

            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    long id = generatedKeys.getLong(1);
                    seguro.setId(id);
                    System.out.println("Seguro agregado con id: " + id);                    
                    return id;
                    
                } else {
                    throw new SQLException("No se pudo obtener el ID generado");
                }
            }
        }
    }

    @Override
    //Actualizar seguro
    public boolean actualizar(SeguroVehicular seguro) throws SQLException {

        String sql = "UPDATE segurovehicular SET aseguradora = ?, nroPoliza = ?, cobertura = ?, vencimiento = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, seguro.getAseguradora());
            stmt.setString(2, seguro.getNroPoliza());
            stmt.setString(3, seguro.getCobertura().name());
            stmt.setDate(4, java.sql.Date.valueOf(seguro.getVencimiento()));
            stmt.setLong(5, seguro.getId());

            return stmt.executeUpdate() > 0;
        }
    }

    @Override
    //Eliminado lógico
    public boolean eliminar(int id) throws SQLException {

        String sql = "UPDATE segurovehicular SET eliminado = true WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);
            return stmt.executeUpdate() > 0;
        }
    }

    @Override
    // Obtener seguro por ID
    public SeguroVehicular getById(int id) throws SQLException {

        String sql = "SELECT * FROM segurovehicular WHERE id = ? AND eliminado = false";

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToSeguro(rs);
                }
                return null;
            }
        }
    }

    @Override
    // Obtener todos los seguros
    public List<SeguroVehicular> getAll() throws SQLException {

        String sql = "SELECT * FROM seguros_vehiculares WHERE eliminado = false";
        List<SeguroVehicular> seguros = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                seguros.add(mapResultSetToSeguro(rs));
            }
        }
        return seguros;
    }

    // Método auxiliar para mapear ResultSet a objeto SeguroVehicular
    private SeguroVehicular mapResultSetToSeguro(ResultSet rs) throws SQLException {
        SeguroVehicular seguro = new SeguroVehicular();
        seguro.setId(rs.getLong("id"));
        seguro.setEliminado(rs.getBoolean("eliminado"));
        seguro.setAseguradora(rs.getString("aseguradora"));
        seguro.setNroPoliza(rs.getString("nroPoliza"));
        seguro.setCobertura(Cobertura.valueOf(rs.getString("cobertura")));
        seguro.setVencimiento(rs.getDate("vencimiento").toLocalDate());
        return seguro;
    }
}
