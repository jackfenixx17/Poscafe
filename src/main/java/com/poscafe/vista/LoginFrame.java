package com.poscafe.vista;

import com.poscafe.modelo.Usuario;
import com.poscafe.servicio.AuthService;
import com.poscafe.servicio.ReporteService;
import com.poscafe.servicio.UsuarioService;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.Optional;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/**
 * Ventana de inicio de sesion para autenticar trabajadores de PosCafe (RF-01).
 */
public class LoginFrame extends JFrame {
    private final AuthService authService;
    private final UsuarioService usuarioService;
    private final ReporteService reporteService;

    private final JTextField campoCorreo;
    private final JPasswordField campoContrasena;

    public LoginFrame(AuthService authService, UsuarioService usuarioService, ReporteService reporteService) {
        if (authService == null || usuarioService == null || reporteService == null) {
            throw new IllegalArgumentException("Todos los servicios son obligatorios para iniciar sesion.");
        }
        this.authService = authService;
        this.usuarioService = usuarioService;
        this.reporteService = reporteService;
        this.campoCorreo = new JTextField();
        this.campoContrasena = new JPasswordField();

        setTitle("PosCafe - Inicio de sesion");
        setSize(380, 190);
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel contenedor = new JPanel(new BorderLayout(8, 12));
        contenedor.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JPanel panelCampos = new JPanel(new GridLayout(2, 2, 8, 8));
        panelCampos.add(new JLabel("Correo electronico:"));
        panelCampos.add(campoCorreo);
        panelCampos.add(new JLabel("Contrasena:"));
        panelCampos.add(campoContrasena);

        JButton botonIngresar = new JButton("Iniciar sesion");
        botonIngresar.addActionListener(evento -> autenticar());

        JPanel panelBoton = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        panelBoton.add(botonIngresar);

        contenedor.add(panelCampos, BorderLayout.CENTER);
        contenedor.add(panelBoton, BorderLayout.SOUTH);
        setContentPane(contenedor);
        getRootPane().setDefaultButton(botonIngresar);
    }

    private void autenticar() {
        char[] caracteres = campoContrasena.getPassword();
        try {
            Optional<Usuario> usuario = authService.iniciarSesion(campoCorreo.getText(), new String(caracteres));
            if (usuario.isPresent()) {
                MenuPrincipalFrame menuPrincipal = new MenuPrincipalFrame(
                        usuario.get(), authService, usuarioService, reporteService);
                menuPrincipal.setVisible(true);
                dispose();
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Credenciales incorrectas o cuenta inactiva.",
                        "Acceso denegado",
                        JOptionPane.WARNING_MESSAGE);
                campoContrasena.setText("");
            }
        } catch (SQLException excepcion) {
            JOptionPane.showMessageDialog(
                    this,
                    "No fue posible conectar con la base de datos. Verifique que MySQL este activo.",
                    "Error de conexion",
                    JOptionPane.ERROR_MESSAGE);
        } finally {
            Arrays.fill(caracteres, '\0');
        }
    }
}