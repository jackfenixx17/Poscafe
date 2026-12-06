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
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

/**
 * Ventana principal de PosCafe que habilita las pestanas segun el rol del usuario.
 */
public class MenuPrincipalFrame extends JFrame {
    private static final int ANCHO_VENTANA = 960;
    private static final int ALTO_VENTANA = 660;
    private static final int MARGEN_BARRA = 8;

    private final Usuario usuarioActual;
    private final AuthService authService;
    private final UsuarioService usuarioService;
    private final ReporteService reporteService;
    private final CategoriaService categoriaService;
    private final ProductoService productoService;
    private final VentaService ventaService;

    /**
     * Crea el menu principal para el usuario que inicio sesion.
     *
     * @param usuarioActual empleado que inició sesión
     * @param authService servicio de autenticacion para reabrir el acceso al cerrar sesion
     * @param usuarioService servicio de gestion de usuarios
     * @param reporteService servicio de generacion de reportes
     * @param categoriaService servicio de gestion de categorias
     * @param productoService servicio de productos e inventario
     * @param ventaService servicio de punto de venta e historial
     * @throws IllegalArgumentException si alguna dependencia es nula
     */
    public MenuPrincipalFrame(
            Usuario usuarioActual,
            AuthService authService,
            UsuarioService usuarioService,
            ReporteService reporteService,
            CategoriaService categoriaService,
            ProductoService productoService,
            VentaService ventaService) {
        if (usuarioActual == null
                || authService == null
                || usuarioService == null
                || reporteService == null
                || categoriaService == null
                || productoService == null
                || ventaService == null) {
            throw new IllegalArgumentException("Todas las dependencias del menu principal son obligatorias.");
        }
        this.usuarioActual = usuarioActual;
        this.authService = authService;
        this.usuarioService = usuarioService;
        this.reporteService = reporteService;
        this.categoriaService = categoriaService;
        this.productoService = productoService;
        this.ventaService = ventaService;

        configurarVentana();
        inicializarComponentes();
    }

    private void configurarVentana() {
        setTitle("PosCafe - Menu principal");
        setSize(ANCHO_VENTANA, ALTO_VENTANA);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
    }

    private void inicializarComponentes() {
        add(crearBarraSuperior(), BorderLayout.NORTH);
        add(crearPanelPestanas(), BorderLayout.CENTER);
    }

    private JPanel crearBarraSuperior() {
        JPanel barra = new JPanel(new BorderLayout());
        barra.setBorder(BorderFactory.createEmptyBorder(MARGEN_BARRA, MARGEN_BARRA, MARGEN_BARRA, MARGEN_BARRA));

        String textoSesion = "Sesion: " + usuarioActual.getNombre() + " (" + usuarioActual.getRol().getNombreBD() + ")";
        JLabel etiquetaUsuario = new JLabel(textoSesion);

        JPanel panelCerrar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        JButton botonCerrarSesion = new JButton("Cerrar sesion");
        botonCerrarSesion.addActionListener(evento -> cerrarSesion());
        panelCerrar.add(botonCerrarSesion);

        barra.add(etiquetaUsuario, BorderLayout.WEST);
        barra.add(panelCerrar, BorderLayout.EAST);
        return barra;
    }

    private JTabbedPane crearPanelPestanas() {
        JTabbedPane pestanas = new JTabbedPane();
        PanelPuntoVenta panelPuntoVenta = new PanelPuntoVenta(usuarioActual, ventaService);
        PanelProductosInventario panelInventario = new PanelProductosInventario(
                usuarioActual, productoService, categoriaService);

        // Las pestañas administrativas solo están disponibles para administradores (RNF-04).
        if (usuarioActual.esAdministrador()) {
            pestanas.addTab("Usuarios", new PanelGestionUsuarios(usuarioActual, usuarioService));
            pestanas.addTab("Reportes", new PanelReportesVentas(usuarioActual, reporteService));
            pestanas.addTab("Categorias", new PanelCategorias(usuarioActual, categoriaService));
        }

        pestanas.addTab("Punto de venta", panelPuntoVenta);
        pestanas.addTab("Inventario", panelInventario);

        // Sincroniza existencias y catalogo al cambiar entre Punto de venta e Inventario.
        pestanas.addChangeListener(evento -> {
            if (pestanas.getSelectedComponent() == panelInventario) {
                panelInventario.recargarCatalogo();
            } else if (pestanas.getSelectedComponent() == panelPuntoVenta) {
                panelPuntoVenta.recargarDatos();
            }
        });
        return pestanas;
    }

    private void cerrarSesion() {
        LoginFrame ventanaLogin = new LoginFrame(
                authService, usuarioService, reporteService, categoriaService, productoService, ventaService);
        ventanaLogin.setVisible(true);
        dispose();
    }
}