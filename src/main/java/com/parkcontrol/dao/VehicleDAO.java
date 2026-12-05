package com.parkcontrol.dao;

import com.parkcontrol.config.DBConnection;
import java.sql.*;
import java.util.*;

public class VehicleDAO {
    public List<Object[]> listar() throws Exception {
        List<Object[]> data = new ArrayList<>();
        String sql = "SELECT placa, tipo_vehiculo, propietario, COALESCE(telefono,'') FROM vehiculos ORDER BY placa";
        try (Connection cn = DBConnection.getConnection(); PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) data.add(new Object[]{rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4)});
        }
        return data;
    }
    public void crear(String placa, String tipo, String propietario, String telefono) throws Exception {
        String sql = "INSERT INTO vehiculos(placa,tipo_vehiculo,propietario,telefono) VALUES(?,?,?,?)";
        try (Connection cn = DBConnection.getConnection(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, placa.toUpperCase()); ps.setString(2, tipo); ps.setString(3, propietario); ps.setString(4, telefono);
            ps.executeUpdate();
        }
    }
    public void actualizar(String placa, String tipo, String propietario, String telefono) throws Exception {
        String sql = "UPDATE vehiculos SET tipo_vehiculo=?, propietario=?, telefono=? WHERE placa=?";
        try (Connection cn = DBConnection.getConnection(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, tipo); ps.setString(2, propietario); ps.setString(3, telefono); ps.setString(4, placa.toUpperCase());
            if (ps.executeUpdate() == 0) throw new Exception("No se encontró la placa.");
        }
    }
    public void eliminar(String placa) throws Exception {
        try (Connection cn = DBConnection.getConnection(); PreparedStatement ps = cn.prepareStatement("DELETE FROM vehiculos WHERE placa=?")) {
            ps.setString(1, placa.toUpperCase());
            if (ps.executeUpdate() == 0) throw new Exception("No se encontró la placa.");
        }
    }
}
