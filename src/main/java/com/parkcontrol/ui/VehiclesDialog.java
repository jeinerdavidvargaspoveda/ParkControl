package com.parkcontrol.ui;

import com.parkcontrol.dao.ParkingDAO;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.List;

public class VehiclesDialog extends JDialog {
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"Placa", "Tipo", "Fecha de entrada"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };

    public VehiclesDialog(Frame owner) {
        super(owner, "Vehículos actualmente en el parqueadero", true);
        setSize(600, 350);
        setLocationRelativeTo(owner);
        JTable tabla = new JTable(model);
        JButton actualizar = new JButton("Actualizar");
        actualizar.addActionListener(e -> cargar());
        add(new JScrollPane(tabla), BorderLayout.CENTER);
        JPanel abajo = new JPanel();
        abajo.add(actualizar);
        add(abajo, BorderLayout.SOUTH);
        cargar();
    }

    private void cargar() {
        model.setRowCount(0);
        try {
            List<Object[]> filas = new ParkingDAO().listarActivos();
            SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy HH:mm");
            for (Object[] fila : filas) {
                model.addRow(new Object[]{fila[0], fila[1], formato.format(fila[2])});
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error al consultar",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
