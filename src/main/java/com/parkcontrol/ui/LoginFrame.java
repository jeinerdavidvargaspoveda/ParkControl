package com.parkcontrol.ui;

import com.parkcontrol.dao.AuthDAO;
import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {
    private final JTextField txtUsuario = new JTextField(18);
    private final JPasswordField txtPassword = new JPasswordField(18);

    public LoginFrame() {
        setTitle("ParkControl - Inicio de sesión");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(380, 250);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(7, 7, 7, 7);
        c.fill = GridBagConstraints.HORIZONTAL;

        JLabel titulo = new JLabel("PARKCONTROL", SwingConstants.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 22));
        c.gridx=0; c.gridy=0; c.gridwidth=2; panel.add(titulo,c);
        c.gridwidth=1;
        c.gridx=0; c.gridy=1; panel.add(new JLabel("Usuario:"),c);
        c.gridx=1; panel.add(txtUsuario,c);
        c.gridx=0; c.gridy=2; panel.add(new JLabel("Contraseña:"),c);
        c.gridx=1; panel.add(txtPassword,c);

        JButton btn = new JButton("Ingresar");
        c.gridx=0; c.gridy=3; c.gridwidth=2; panel.add(btn,c);
        btn.addActionListener(e -> ingresar());
        getRootPane().setDefaultButton(btn);
        add(panel);
    }

    private void ingresar() {
        try {
            boolean valido = new AuthDAO().validarUsuario(
                    txtUsuario.getText().trim(), new String(txtPassword.getPassword()));
            if (valido) {
                new MainFrame().setVisible(true);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Usuario o contraseña incorrectos.");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "No fue posible conectar o validar el usuario. Revisa PostgreSQL y DBConnection.java.\n" +
                    ex.getMessage(), "Error de conexión", JOptionPane.ERROR_MESSAGE);
        }
    }
}
