package com.parkcontrol.ui;

import com.parkcontrol.dao.ParkingDAO;
import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;

public class MainFrame extends JFrame {
    private final ParkingDAO dao = new ParkingDAO();

    public MainFrame() {
        setTitle("ParkControl - Sistema de parqueadero");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(620, 390);
        setLocationRelativeTo(null);

        JLabel titulo = new JLabel("SISTEMA DE GESTIÓN DE PARQUEADERO", SwingConstants.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 20));
        JLabel subtitulo = new JLabel("Bienvenido al módulo de administración", SwingConstants.CENTER);

        JButton entrada = new JButton("Registrar entrada");
        JButton salida = new JButton("Registrar salida y pago");
        JButton consultar = new JButton("Vehículos en parqueadero");
        JButton tarifa = new JButton("CRUD de tarifas");
        JButton vehiculos = new JButton("CRUD de vehículos");
        JButton usuarios = new JButton("CRUD de usuarios");
        JButton cerrar = new JButton("Cerrar sesión");

        entrada.addActionListener(e -> registrarEntrada());
        salida.addActionListener(e -> registrarSalida());
        consultar.addActionListener(e -> new VehiclesDialog(this).setVisible(true));
        tarifa.addActionListener(e -> new TariffsCrudFrame().setVisible(true));
        vehiculos.addActionListener(e -> new VehiclesCrudFrame().setVisible(true));
        usuarios.addActionListener(e -> new UsersCrudFrame().setVisible(true));
        cerrar.addActionListener(e -> { new LoginFrame().setVisible(true); dispose(); });

        JPanel botones = new JPanel(new GridLayout(8, 1, 8, 8));
        botones.add(entrada); botones.add(salida); botones.add(consultar);
        botones.add(tarifa); botones.add(vehiculos); botones.add(usuarios); botones.add(cerrar);

        JPanel centro = new JPanel(new BorderLayout(10, 10));
        centro.setBorder(BorderFactory.createEmptyBorder(25, 100, 25, 100));
        centro.add(titulo, BorderLayout.NORTH);
        centro.add(botones, BorderLayout.CENTER);
        centro.add(subtitulo, BorderLayout.SOUTH);
        add(centro);
    }

    private void registrarEntrada() {
        JTextField placa = new JTextField();
        JComboBox<String> tipo = new JComboBox<>(new String[]{"Carro", "Motocicleta", "Bicicleta"});
        Object[] campos = {"Placa:", placa, "Tipo de vehículo:", tipo};
        int opcion = JOptionPane.showConfirmDialog(this, campos, "Registrar entrada",
                JOptionPane.OK_CANCEL_OPTION);
        if (opcion == JOptionPane.OK_OPTION) {
            String p = placa.getText().trim().toUpperCase();
            if (p.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Ingresa la placa.");
                return;
            }
            try {
                dao.registrarEntrada(p, tipo.getSelectedItem().toString());
                JOptionPane.showMessageDialog(this, "Entrada registrada correctamente.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "No se pudo registrar",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void registrarSalida() {
        String placa = JOptionPane.showInputDialog(this, "Ingresa la placa del vehículo:");
        if (placa == null || placa.trim().isEmpty()) return;
        try {
            BigDecimal total = dao.registrarSalida(placa.trim());
            JOptionPane.showMessageDialog(this, "Salida registrada. Total a pagar: $" +
                    total.toPlainString(), "Pago", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "No se pudo registrar",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actualizarTarifa() {
        try {
            BigDecimal actual = dao.obtenerTarifa();
            String valor = JOptionPane.showInputDialog(this,
                    "Tarifa actual por hora: $" + actual + "\nNueva tarifa por hora:", actual.toString());
            if (valor == null) return;
            BigDecimal nueva = new BigDecimal(valor.trim());
            if (nueva.compareTo(BigDecimal.ZERO) < 0) throw new NumberFormatException();
            dao.actualizarTarifa(nueva);
            JOptionPane.showMessageDialog(this, "Tarifa actualizada.");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Ingresa un valor numérico válido y no negativo.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
