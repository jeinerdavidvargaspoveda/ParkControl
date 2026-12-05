package com.parkcontrol.dao;

import com.parkcontrol.config.DBConnection;
import java.math.BigDecimal;
import java.sql.*;
import java.util.*;

public class TariffDAO {
    public List<Object[]> listar() throws Exception {
        List<Object[]> data = new ArrayList<>();
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement("SELECT id_tarifa,valor_hora,activa,fecha_actualizacion FROM tarifas ORDER BY id_tarifa DESC");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) data.add(new Object[]{rs.getInt(1), rs.getBigDecimal(2), rs.getBoolean(3), rs.getTimestamp(4)});
        }
        return data;
    }
    public void crear(BigDecimal valor) throws Exception {
        try (Connection cn = DBConnection.getConnection()) {
            cn.setAutoCommit(false);
            try (PreparedStatement off = cn.prepareStatement("UPDATE tarifas SET activa=FALSE WHERE activa=TRUE")) {
                off.executeUpdate();
                try (PreparedStatement ps = cn.prepareStatement("INSERT INTO tarifas(valor_hora,activa) VALUES(?,TRUE)")) {
                    ps.setBigDecimal(1, valor); ps.executeUpdate();
                }
                cn.commit();
            } catch (Exception ex) { cn.rollback(); throw ex; }
        }
    }
    public void actualizar(int id, BigDecimal valor, boolean activa) throws Exception {
        try (Connection cn = DBConnection.getConnection()) {
            cn.setAutoCommit(false);
            try {
                if (activa) try (PreparedStatement off = cn.prepareStatement("UPDATE tarifas SET activa=FALSE WHERE activa=TRUE")) { off.executeUpdate(); }
                try (PreparedStatement ps = cn.prepareStatement("UPDATE tarifas SET valor_hora=?,activa=?,fecha_actualizacion=CURRENT_TIMESTAMP WHERE id_tarifa=?")) {
                    ps.setBigDecimal(1, valor); ps.setBoolean(2, activa); ps.setInt(3, id);
                    if (ps.executeUpdate() == 0) throw new Exception("No se encontró la tarifa.");
                }
                cn.commit();
            } catch (Exception ex) { cn.rollback(); throw ex; }
        }
    }
    public void eliminar(int id) throws Exception {
        try (Connection cn = DBConnection.getConnection(); PreparedStatement ps = cn.prepareStatement("DELETE FROM tarifas WHERE id_tarifa=? AND activa=FALSE")) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) throw new Exception("No se puede eliminar la tarifa activa o no existe.");
        }
    }
}
