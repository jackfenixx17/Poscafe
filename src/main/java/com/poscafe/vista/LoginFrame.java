package com.poscafe.vista;

import com.poscafe.modelo.Usuario;
import com.poscafe.servicio.AuthService;
import com.poscafe.servicio.CategoriaService;
import com.poscafe.servicio.ProductoService;
import com.poscafe.servicio.ReporteService;
import com.poscafe.servicio.UsuarioService;
import com.poscafe.servicio.VentaService;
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
    private static final int ANCHO_VENTANA = 380;
    private static final int ALTO_VENTANA = 190;
    private static final int MARGEN_INTERNO = 16;
    private static final int ESPACIO_CAMPOS = 8;
    private static final int ESPACIO_VERTICAL = 12;
    private static final int FILAS_CAMPOS = 2;
    private static final int COLUMNAS_CAMPOS = 2;

    private final AuthService authService;
    private final UsuarioService usuarioService;
    private final ReporteService reporteService;
    private final CategoriaService categoriaService;
    private final ProductoService productoService;
    private final VentaService ventaService;

    private final JTextField campoCorreo;
    private final JPasswordField campoContrasena;

    /**
     * Crea la ventana de inicio de sesion con los servicios necesarios.
     *
     * @param authService servicio para autenticar usuarios
     * @param usuarioService servicio de gestion de usuarios
     * @param reporteService servicio de reportes
     * @param categoriaService servicio de gestion de categorias
     * @param productoService servicio de productos e inventario
     * @param ventaService servicio de punto de venta e historial
     */
    public LoginFrame(
            AuthService authService,
            UsuarioService usuarioService,
            ReporteService reporteService,
            CategoriaService categoriaService,
            ProductoService productoService,
            VentaService ventaService) {
        if (authService == null
                || usuarioService == null
                || reporteService == null
                || categoriaService == null
                || productoService == null
                || ventaService == null) {
            throw new IllegalArgumentException("Todos los servicios son obligatorios para iniciar sesion.");
        }
        this.authService = authService;
        this.usuarioService = usuarioService;
        this.reporteService = reporteService;
        this.categoriaService = categoriaService;
        this.productoService = productoService;
        this.ventaService = ventaService;
        this.campoCorreo = new JTextField();
        this.campoContrasena = new JPasswordField();

        configurarVentana();
        inicializarComponentes();
    }

    private void configurarVentana() {
        setTitle("PosCafe - Inicio de sesion");
        setSize(ANCHO_VENTANA, ALTO_VENTANA);
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
    }

    private void inicializarComponentes() {
        JPanel contenedor = new JPanel(new BorderLayout(ESPACIO_CAMPOS, ESPACIO_VERTICAL));
        contenedor.setBorder(BorderFactory.createEmptyBorder(
                MARGEN_INTERNO, MARGEN_INTERNO, MARGEN_INTERNO, MARGEN_INTERNO));

        JPanel panelCampos = new JPanel(new GridLayout(FILAS_CAMPOS, COLUMNAS_CAMPOS, ESPACIO_CAMPOS, ESPACIO_CAMPOS));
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
            if (usuario.isEmpty()) {
                JOptionPane.showMessageDialog(
                        this,
                        "Credenciales incorrectas o cuenta inactiva.",
                        "Acceso denegado",
                        JOptionPane.WARNING_MESSAGE);
                campoContrasena.setText("");
                return;
            }
            abrirMenuPrincipal(usuario.get());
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

    private void abrirMenuPrincipal(Usuario usuarioAutenticado) {
        MenuPrincipalFrame menuPrincipal = new MenuPrincipalFrame(
                usuarioAutenticado,
                authService,
                usuarioService,
                reporteService,
                categoriaService,
                productoService,
                ventaService);
        menuPrincipal.setVisible(true);
        dispose();
    }
}