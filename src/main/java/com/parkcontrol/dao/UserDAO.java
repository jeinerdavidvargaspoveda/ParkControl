package com.parkcontrol.dao;

import com.parkcontrol.config.DBConnection;
import com.parkcontrol.util.PasswordUtil;
import java.sql.*;
import java.util.*;

public class UserDAO {
    public List<Object[]> listar() throws Exception {
        List<Object[]> data = new ArrayList<>();
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement("SELECT id_usuario,nombre_usuario,nombre_completo,rol FROM usuarios ORDER BY id_usuario");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) data.add(new Object[]{rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4)});
        }
        return data;
    }
    public void crear(String usuario, String clave, String nombre, String rol) throws Exception {
        String sql = "INSERT INTO usuarios(nombre_usuario,password_hash,nombre_completo,rol) VALUES(?,?,?,?)";
        try (Connection cn = DBConnection.getConnection(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, usuario); ps.setString(2, PasswordUtil.sha256(clave)); ps.setString(3, nombre); ps.setString(4, rol);
            ps.executeUpdate();
        }
    }
    public void actualizar(int id, String usuario, String nombre, String rol, String clave) throws Exception {
        String sql = clave.isBlank()
                ? "UPDATE usuarios SET nombre_usuario=?,nombre_completo=?,rol=? WHERE id_usuario=?"
                : "UPDATE usuarios SET nombre_usuario=?,nombre_completo=?,rol=?,password_hash=? WHERE id_usuario=?";
        try (Connection cn = DBConnection.getConnection(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, usuario); ps.setString(2, nombre); ps.setString(3, rol);
            if (clave.isBlank()) ps.setInt(4, id);
            else { ps.setString(4, PasswordUtil.sha256(clave)); ps.setInt(5, id); }
            if (ps.executeUpdate() == 0) throw new Exception("No se encontró el usuario.");
        }
    }
    public void eliminar(int id) throws Exception {
        try (Connection cn = DBConnection.getConnection(); PreparedStatement ps = cn.prepareStatement("DELETE FROM usuarios WHERE id_usuario=?")) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) throw new Exception("No se encontró el usuario.");
        }
    }
}
