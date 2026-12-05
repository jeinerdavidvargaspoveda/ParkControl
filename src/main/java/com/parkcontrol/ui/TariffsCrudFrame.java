package com.parkcontrol.ui;

import com.parkcontrol.dao.TariffDAO;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;

public class TariffsCrudFrame extends JFrame {
    private final TariffDAO dao=new TariffDAO();
    private final DefaultTableModel model=new DefaultTableModel(new String[]{"ID","Valor por hora","Activa","Actualizada"},0){public boolean isCellEditable(int r,int c){return false;}};
    private final JTable table=new JTable(model);
    public TariffsCrudFrame(){
        setTitle("ParkControl - CRUD de tarifas");setSize(700,400);setLocationRelativeTo(null);
        add(new JScrollPane(table),BorderLayout.CENTER);JPanel p=new JPanel();
        JButton a=new JButton("Crear / activar nueva"),u=new JButton("Actualizar"),d=new JButton("Eliminar"),r=new JButton("Consultar");
        p.add(a);p.add(u);p.add(d);p.add(r);add(p,BorderLayout.SOUTH);
        a.addActionListener(e->crear());u.addActionListener(e->actualizar());d.addActionListener(e->eliminar());r.addActionListener(e->cargar());cargar();
    }
    private void cargar(){model.setRowCount(0);try{for(Object[] x:dao.listar())model.addRow(x);}catch(Exception e){error(e);}}
    private BigDecimal pedirValor(String inicial){
        String s=JOptionPane.showInputDialog(this,"Valor por hora:",inicial);if(s==null)return null;
        BigDecimal v=new BigDecimal(s.trim());if(v.compareTo(BigDecimal.ZERO)<0)throw new NumberFormatException();return v;
    }
    private void crear(){try{BigDecimal v=pedirValor("3000");if(v!=null){dao.crear(v);cargar();}}catch(Exception e){error(e);}}
    private void actualizar(){
        int r=table.getSelectedRow();if(r<0){JOptionPane.showMessageDialog(this,"Selecciona una tarifa.");return;}
        try{
            int id=Integer.parseInt(model.getValueAt(r,0).toString());
            BigDecimal v=pedirValor(model.getValueAt(r,1).toString());if(v==null)return;
            boolean activa=JOptionPane.showConfirmDialog(this,"¿Dejar esta tarifa como activa?","Estado",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION;
            dao.actualizar(id,v,activa);cargar();
        }catch(Exception e){error(e);}
    }
    private void eliminar(){
        int r=table.getSelectedRow();if(r<0){JOptionPane.showMessageDialog(this,"Selecciona una tarifa.");return;}
        int id=Integer.parseInt(model.getValueAt(r,0).toString());
        if(JOptionPane.showConfirmDialog(this,"Solo se pueden eliminar tarifas inactivas. ¿Continuar?","Confirmar",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION){
            try{dao.eliminar(id);cargar();}catch(Exception e){error(e);}
        }
    }
    private void error(Exception e){JOptionPane.showMessageDialog(this,"Verifica el valor y las reglas de la tarifa.\n"+e.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);}
}
