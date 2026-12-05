package com.parkcontrol.dao;

import com.parkcontrol.config.DBConnection;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ParkingDAO {
    public void registrarEntrada(String placa, String tipo) throws Exception {
        String consulta = "SELECT 1 FROM movimientos WHERE UPPER(placa)=UPPER(?) AND estado='EN PARQUEADERO'";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement check = cn.prepareStatement(consulta)) {
            check.setString(1, placa);
            try (ResultSet rs = check.executeQuery()) {
                if (rs.next()) throw new Exception("Ese vehículo ya se encuentra en el parqueadero.");
            }
            String sql = "INSERT INTO movimientos (placa, tipo_vehiculo) VALUES (?, ?)";
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                ps.setString(1, placa.toUpperCase());
                ps.setString(2, tipo);
                ps.executeUpdate();
            }
        }
    }

    public BigDecimal registrarSalida(String placa) throws Exception {
        String sqlBuscar = "SELECT id_movimiento, fecha_entrada FROM movimientos " +
                "WHERE UPPER(placa)=UPPER(?) AND estado='EN PARQUEADERO' ORDER BY fecha_entrada DESC LIMIT 1";
        try (Connection cn = DBConnection.getConnection()) {
            cn.setAutoCommit(false);
            try {
                Timestamp entrada;
                int id;
                try (PreparedStatement ps = cn.prepareStatement(sqlBuscar)) {
                    ps.setString(1, placa);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) throw new Exception("No hay un ingreso activo para esa placa.");
                        id = rs.getInt("id_movimiento");
                        entrada = rs.getTimestamp("fecha_entrada");
                    }
                }

                BigDecimal tarifa;
                try (PreparedStatement ps = cn.prepareStatement(
                        "SELECT valor_hora FROM tarifas WHERE activa=TRUE ORDER BY id_tarifa DESC LIMIT 1");
                     ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) throw new Exception("No existe una tarifa activa.");
                    tarifa = rs.getBigDecimal("valor_hora");
                }

                long minutos = Math.max(1, (System.currentTimeMillis() - entrada.getTime() + 59999) / 60000);
                long horas = Math.max(1, (minutos + 59) / 60);
                BigDecimal total = tarifa.multiply(BigDecimal.valueOf(horas));

                try (PreparedStatement ps = cn.prepareStatement(
                        "UPDATE movimientos SET fecha_salida=CURRENT_TIMESTAMP, valor_pagado=?, estado='FINALIZADO' WHERE id_movimiento=?")) {
                    ps.setBigDecimal(1, total);
                    ps.setInt(2, id);
                    ps.executeUpdate();
                }
                cn.commit();
                return total;
            } catch (Exception ex) {
                cn.rollback();
                throw ex;
            } finally {
                cn.setAutoCommit(true);
            }
        }
    }

    public List<Object[]> listarActivos() throws Exception {
        List<Object[]> filas = new ArrayList<>();
        String sql = "SELECT placa, tipo_vehiculo, fecha_entrada FROM movimientos " +
                "WHERE estado='EN PARQUEADERO' ORDER BY fecha_entrada DESC";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                filas.add(new Object[]{rs.getString("placa"), rs.getString("tipo_vehiculo"),
                    rs.getTimestamp("fecha_entrada")});
            }
        }
        return filas;
    }

    public BigDecimal obtenerTarifa() throws Exception {
        String sql = "SELECT valor_hora FROM tarifas WHERE activa=TRUE ORDER BY id_tarifa DESC LIMIT 1";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (!rs.next()) throw new Exception("No hay una tarifa activa.");
            return rs.getBigDecimal(1);
        }
    }

    public void actualizarTarifa(BigDecimal valor) throws Exception {
        String sql = "UPDATE tarifas SET activa=FALSE WHERE activa=TRUE";
        try (Connection cn = DBConnection.getConnection()) {
            cn.setAutoCommit(false);
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                ps.executeUpdate();
                try (PreparedStatement insert = cn.prepareStatement(
                        "INSERT INTO tarifas (valor_hora, activa) VALUES (?, TRUE)")) {
                    insert.setBigDecimal(1, valor);
                    insert.executeUpdate();
                }
                cn.commit();
            } catch (Exception ex) {
                cn.rollback();
                throw ex;
            }
        }
    }
}
