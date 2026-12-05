package com.parkcontrol.ui;

import com.parkcontrol.dao.VehicleDAO;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class VehiclesCrudFrame extends JFrame {
    private final VehicleDAO dao = new VehicleDAO();
    private final DefaultTableModel model = new DefaultTableModel(new String[]{"Placa","Tipo","Propietario","Teléfono"},0) {
        public boolean isCellEditable(int r,int c){ return false; }
    };
    private final JTable table = new JTable(model);
    public VehiclesCrudFrame() {
        setTitle("ParkControl - CRUD de vehículos"); setSize(750,420); setLocationRelativeTo(null);
        add(new JScrollPane(table),BorderLayout.CENTER);
        JPanel p=new JPanel();
        JButton add=new JButton("Crear"), edit=new JButton("Actualizar"), del=new JButton("Eliminar"), refresh=new JButton("Consultar");
        p.add(add);p.add(edit);p.add(del);p.add(refresh);add(p,BorderLayout.SOUTH);
        add.addActionListener(e->crear()); edit.addActionListener(e->actualizar()); del.addActionListener(e->eliminar()); refresh.addActionListener(e->cargar());
        cargar();
    }
    private void cargar(){ model.setRowCount(0); try { for(Object[] r:dao.listar()) model.addRow(r); } catch(Exception e){ error(e); } }
    private void crear(){
        JTextField placa=new JTextField(), propietario=new JTextField(), telefono=new JTextField();
        JComboBox<String> tipo=new JComboBox<>(new String[]{"Carro","Motocicleta","Bicicleta"});
        Object[] f={"Placa:",placa,"Tipo:",tipo,"Propietario:",propietario,"Teléfono:",telefono};
        if(JOptionPane.showConfirmDialog(this,f,"Nuevo vehículo",JOptionPane.OK_CANCEL_OPTION)==JOptionPane.OK_OPTION){
            if(placa.getText().isBlank()||propietario.getText().isBlank()){JOptionPane.showMessageDialog(this,"Placa y propietario son obligatorios.");return;}
            try{dao.crear(placa.getText().trim(),tipo.getSelectedItem().toString(),propietario.getText().trim(),telefono.getText().trim());cargar();}
            catch(Exception e){error(e);}
        }
    }
    private void actualizar(){
        int r=table.getSelectedRow(); if(r<0){JOptionPane.showMessageDialog(this,"Selecciona un vehículo.");return;}
        String placa=model.getValueAt(r,0).toString();
        JTextField propietario=new JTextField(model.getValueAt(r,2).toString()), telefono=new JTextField(model.getValueAt(r,3).toString());
        JComboBox<String> tipo=new JComboBox<>(new String[]{"Carro","Motocicleta","Bicicleta"}); tipo.setSelectedItem(model.getValueAt(r,1).toString());
        Object[] f={"Placa (no editable):",placa,"Tipo:",tipo,"Propietario:",propietario,"Teléfono:",telefono};
        if(JOptionPane.showConfirmDialog(this,f,"Actualizar vehículo",JOptionPane.OK_CANCEL_OPTION)==JOptionPane.OK_OPTION){
            try{dao.actualizar(placa,tipo.getSelectedItem().toString(),propietario.getText().trim(),telefono.getText().trim());cargar();}
            catch(Exception e){error(e);}
        }
    }
    private void eliminar(){
        int r=table.getSelectedRow(); if(r<0){JOptionPane.showMessageDialog(this,"Selecciona un vehículo.");return;}
        String placa=model.getValueAt(r,0).toString();
        if(JOptionPane.showConfirmDialog(this,"¿Eliminar el vehículo "+placa+"?","Confirmar",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION){
            try{dao.eliminar(placa);cargar();}catch(Exception e){error(e);}
        }
    }
    private void error(Exception e){JOptionPane.showMessageDialog(this,e.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);}
}
