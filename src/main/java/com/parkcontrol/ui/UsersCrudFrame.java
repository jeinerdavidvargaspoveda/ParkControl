package com.parkcontrol.ui;

import com.parkcontrol.dao.UserDAO;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class UsersCrudFrame extends JFrame {
    private final UserDAO dao=new UserDAO();
    private final DefaultTableModel model=new DefaultTableModel(new String[]{"ID","Usuario","Nombre completo","Rol"},0){public boolean isCellEditable(int r,int c){return false;}};
    private final JTable table=new JTable(model);
    public UsersCrudFrame(){
        setTitle("ParkControl - CRUD de usuarios");setSize(700,400);setLocationRelativeTo(null);
        add(new JScrollPane(table),BorderLayout.CENTER); JPanel p=new JPanel();
        JButton a=new JButton("Crear"),u=new JButton("Actualizar"),d=new JButton("Eliminar"),r=new JButton("Consultar");
        p.add(a);p.add(u);p.add(d);p.add(r);add(p,BorderLayout.SOUTH);
        a.addActionListener(e->crear());u.addActionListener(e->actualizar());d.addActionListener(e->eliminar());r.addActionListener(e->cargar());cargar();
    }
    private void cargar(){model.setRowCount(0);try{for(Object[] x:dao.listar())model.addRow(x);}catch(Exception e){error(e);}}
    private void crear(){
        JTextField usuario=new JTextField(),nombre=new JTextField();JPasswordField clave=new JPasswordField();JComboBox<String> rol=new JComboBox<>(new String[]{"ADMIN","OPERADOR"});
        Object[] f={"Usuario:",usuario,"Nombre completo:",nombre,"Contraseña:",clave,"Rol:",rol};
        if(JOptionPane.showConfirmDialog(this,f,"Crear usuario",JOptionPane.OK_CANCEL_OPTION)==JOptionPane.OK_OPTION){
            if(usuario.getText().isBlank()||nombre.getText().isBlank()||clave.getPassword().length==0){JOptionPane.showMessageDialog(this,"Completa todos los campos.");return;}
            try{dao.crear(usuario.getText().trim(),new String(clave.getPassword()),nombre.getText().trim(),rol.getSelectedItem().toString());cargar();}catch(Exception e){error(e);}
        }
    }
    private void actualizar(){
        int r=table.getSelectedRow();if(r<0){JOptionPane.showMessageDialog(this,"Selecciona un usuario.");return;}
        int id=Integer.parseInt(model.getValueAt(r,0).toString());
        JTextField usuario=new JTextField(model.getValueAt(r,1).toString()),nombre=new JTextField(model.getValueAt(r,2).toString());
        JPasswordField clave=new JPasswordField();JComboBox<String> rol=new JComboBox<>(new String[]{"ADMIN","OPERADOR"});rol.setSelectedItem(model.getValueAt(r,3).toString());
        Object[] f={"Usuario:",usuario,"Nombre:",nombre,"Nueva contraseña (vacía = conservar):",clave,"Rol:",rol};
        if(JOptionPane.showConfirmDialog(this,f,"Actualizar usuario",JOptionPane.OK_CANCEL_OPTION)==JOptionPane.OK_OPTION){
            try{dao.actualizar(id,usuario.getText().trim(),nombre.getText().trim(),rol.getSelectedItem().toString(),new String(clave.getPassword()));cargar();}catch(Exception e){error(e);}
        }
    }
    private void eliminar(){
        int r=table.getSelectedRow();if(r<0){JOptionPane.showMessageDialog(this,"Selecciona un usuario.");return;}
        int id=Integer.parseInt(model.getValueAt(r,0).toString());
        if("admin".equals(model.getValueAt(r,1).toString())){JOptionPane.showMessageDialog(this,"No se permite eliminar el usuario inicial admin.");return;}
        if(JOptionPane.showConfirmDialog(this,"¿Eliminar el usuario seleccionado?","Confirmar",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION){
            try{dao.eliminar(id);cargar();}catch(Exception e){error(e);}
        }
    }
    private void error(Exception e){JOptionPane.showMessageDialog(this,e.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);}
}
