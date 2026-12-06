package com.poscafe;

import com.poscafe.config.ConexionBD;
import com.poscafe.config.ConfiguracionBD;
import com.poscafe.dao.CategoriaDAO;
import com.poscafe.dao.CategoriaDAOJdbc;
import com.poscafe.dao.ProductoDAO;
import com.poscafe.dao.ProductoDAOJdbc;
import com.poscafe.dao.ReporteDAO;
import com.poscafe.dao.ReporteDAOJdbc;
import com.poscafe.dao.UsuarioDAO;
import com.poscafe.dao.UsuarioDAOJdbc;
import com.poscafe.dao.VentaDAO;
import com.poscafe.dao.VentaDAOJdbc;
import com.poscafe.seguridad.PasswordHasher;
import com.poscafe.servicio.AuthService;
import com.poscafe.servicio.CategoriaService;
import com.poscafe.servicio.ProductoService;
import com.poscafe.servicio.ReporteService;
import com.poscafe.servicio.UsuarioService;
import com.poscafe.servicio.VentaService;
import com.poscafe.vista.LoginFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Punto de entrada de la aplicacion de escritorio PosCafe.
 */
public final class App {

    private App() {
    }

    /**
     * Configura la base de datos, inicializa los servicios y abre la ventana de acceso.
     *
     * @param args argumentos de linea de comandos
     */
    public static void main(String[] args) {
        configurarAparienciaSistema();

        SwingUtilities.invokeLater(() -> {
            try {
                ConfiguracionBD configuracion = ConfiguracionBD.cargarPorDefecto();
                ConexionBD conexionBD = new ConexionBD(configuracion);
                PasswordHasher passwordHasher = new PasswordHasher();

                UsuarioDAO usuarioDAO = new UsuarioDAOJdbc(conexionBD);
                ReporteDAO reporteDAO = new ReporteDAOJdbc(conexionBD);
                CategoriaDAO categoriaDAO = new CategoriaDAOJdbc(conexionBD);
                ProductoDAO productoDAO = new ProductoDAOJdbc(conexionBD);
                VentaDAO ventaDAO = new VentaDAOJdbc(conexionBD);

                AuthService authService = new AuthService(usuarioDAO, passwordHasher);
                UsuarioService usuarioService = new UsuarioService(usuarioDAO, passwordHasher);
                ReporteService reporteService = new ReporteService(reporteDAO);
                CategoriaService categoriaService = new CategoriaService(categoriaDAO);
                ProductoService productoService = new ProductoService(productoDAO, categoriaDAO);
                VentaService ventaService = new VentaService(ventaDAO, productoDAO);

                LoginFrame ventanaLogin = new LoginFrame(
                        authService,
                        usuarioService,
                        reporteService,
                        categoriaService,
                        productoService,
                        ventaService);
                ventanaLogin.setVisible(true);
            } catch (IllegalStateException | IllegalArgumentException excepcion) {
                JOptionPane.showMessageDialog(
                        null,
                        "No fue posible iniciar PosCafe: " + excepcion.getMessage(),
                        "Error de configuracion",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    private static void configurarAparienciaSistema() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception excepcion) {
            // Si el tema nativo no esta disponible, Swing usa el aspecto predeterminado sin interrumpir el arranque.
        }
    }
}