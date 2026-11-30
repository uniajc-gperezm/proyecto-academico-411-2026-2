package com.uniajc.vista;

import com.uniajc.servicios.UsuarioService;
import java.awt.GridLayout;
import javax.swing.*;

/** Pantalla de login. Ejecuta esta clase como punto de entrada de la aplicación. */
public class VistaLoginSwing extends JFrame {

    private final UsuarioService servicio = new UsuarioService();
    private final JTextField txtUsuario = new JTextField(15);
    private final JPasswordField txtClave = new JPasswordField(15);

    public VistaLoginSwing() {
        super("Login - Sistema Académico");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JButton btnIngresar = new JButton("Ingresar");
        JButton btnRegistrar = new JButton("Registrar");

        JPanel panel = new JPanel(new GridLayout(3, 2, 8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        panel.add(new JLabel("Usuario:"));
        panel.add(txtUsuario);
        panel.add(new JLabel("Contraseña:"));
        panel.add(txtClave);
        panel.add(btnRegistrar);
        panel.add(btnIngresar);
        add(panel);
        pack();
        setLocationRelativeTo(null);

        btnIngresar.addActionListener(e -> ingresar());
        btnRegistrar.addActionListener(e -> registrar());
    }

    private void ingresar() {
        try {
            if (servicio.autenticar(txtUsuario.getText(), new String(txtClave.getPassword()))) {
                dispose();
                new VistaPrincipalSwing().setVisible(true); // ajusta si tu vista principal se abre distinto
            } else {
                JOptionPane.showMessageDialog(this, "Usuario o contraseña incorrectos",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void registrar() {
        try {
            servicio.registrar(txtUsuario.getText(), new String(txtClave.getPassword()), "ADMIN");
            JOptionPane.showMessageDialog(this, "Usuario registrado. Ya puedes ingresar.");
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new VistaLoginSwing().setVisible(true));
    }
}
