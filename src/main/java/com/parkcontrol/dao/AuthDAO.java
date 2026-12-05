package com.parkcontrol.dao;

import com.parkcontrol.config.DBConnection;
import com.parkcontrol.util.PasswordUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class AuthDAO {
    public boolean validarUsuario(String usuario, String password) throws Exception {
        String sql = "SELECT 1 FROM usuarios WHERE nombre_usuario = ? AND password_hash = ?";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, usuario);
            ps.setString(2, PasswordUtil.sha256(password));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}
