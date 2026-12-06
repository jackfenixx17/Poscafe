package com.poscafe.vista;

import com.poscafe.modelo.DetalleVenta;
import com.poscafe.modelo.MetodoPago;
import com.poscafe.modelo.Producto;
import com.poscafe.modelo.Usuario;
import com.poscafe.modelo.Venta;
import com.poscafe.servicio.VentaService;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionListener;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/**
 * Panel grafico para registrar ventas en mostrador y consultar el historial de ventas (RF-06, RF-07).
 */
public class PanelPuntoVenta extends JPanel {
    private static final int MARGEN_PANEL = 10;
    private static final int ESPACIO_LAYOUT = 10;
    private static final int ESPACIO_SECCION = 8;
    private static final int ESPACIO_VERTICAL_SELECCION = 4;
    private static final int ANCHO_CAMPO_CANTIDAD = 5;
    private static final int ESCALA_MONETARIA = 2;
    private static final float TAMANO_FUENTE_TOTAL = 14f;
    private static final String CANTIDAD_PREDETERMINADA = "1";
    private static final String TITULO_PUNTO_VENTA = "Punto de venta";
    private static final String TITULO_HISTORIAL = "Historial de ventas";
    private static final DateTimeFormatter FORMATO_FECHA_HORA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final String[] COLUMNAS_CARRITO = {
        "Producto", "Cantidad", "Precio unitario ($)", "Subtotal ($)"
    };
    private static final String[] COLUMNAS_HISTORIAL = {
        "ID", "Fecha y hora", "Cajero", "Metodo de pago", "Productos vendidos", "Total ($)"
    };

    private final Usuario usuarioActual;
    private final VentaService ventaService;
    private final List<Producto> productosDisponibles;
    private final List<DetalleVenta> carrito;

    private final JComboBox<String> selectorProducto;
    private final JTextField campoCantidad;
    private final DefaultTableModel modeloCarrito;
    private final JTable tablaCarrito;
    private final JComboBox<MetodoPago> selectorMetodoPago;
    private final JLabel etiquetaTotal;

    private final DefaultTableModel modeloHistorial;
    private final JTable tablaHistorial;

    /**
     * Crea el panel de punto de venta e historial para el usuario autenticado.
     *
     * @param usuarioActual empleado que opera el punto de venta
     * @param ventaService servicio de punto de venta e historial
     * @throws IllegalArgumentException si alguna dependencia es nula
     */
    public PanelPuntoVenta(Usuario usuarioActual, VentaService ventaService) {
        if (usuarioActual == null || ventaService == null) {
            throw new IllegalArgumentException("El usuario autenticado y el servicio de ventas son obligatorios.");
        }
        this.usuarioActual = usuarioActual;
        this.ventaService = ventaService;
        this.productosDisponibles = new ArrayList<>();
        this.carrito = new ArrayList<>();

        this.selectorProducto = new JComboBox<>();
        this.campoCantidad = new JTextField(CANTIDAD_PREDETERMINADA, ANCHO_CAMPO_CANTIDAD);
        this.modeloCarrito = crearModeloSoloLectura(COLUMNAS_CARRITO);
        this.tablaCarrito = new JTable(modeloCarrito);
        this.selectorMetodoPago = new JComboBox<>(MetodoPago.values());
        this.etiquetaTotal = new JLabel("Total: $0.00");

        this.modeloHistorial = crearModeloSoloLectura(COLUMNAS_HISTORIAL);
        this.tablaHistorial = new JTable(modeloHistorial);

        inicializarComponentes();
        recargarDatos();
    }

    /**
     * Recarga los productos activos con stock disponible y el historial de ventas desde MySQL.
     */
    public void recargarDatos() {
        cargarProductosDisponibles();
        cargarHistorialVentas();
    }

    private void inicializarComponentes() {
        setLayout(new BorderLayout(ESPACIO_LAYOUT, ESPACIO_LAYOUT));
        setBorder(BorderFactory.createEmptyBorder(MARGEN_PANEL, MARGEN_PANEL, MARGEN_PANEL, MARGEN_PANEL));

        JTabbedPane subPestanas = new JTabbedPane();
        subPestanas.addTab("Nueva venta", crearPanelNuevaVenta());
        subPestanas.addTab("Historial de ventas", crearPanelHistorial());
        add(subPestanas, BorderLayout.CENTER);
    }

    private DefaultTableModel crearModeloSoloLectura(String[] columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
    }

    private JPanel crearPanelNuevaVenta() {
        JPanel panelNuevaVenta = new JPanel(new BorderLayout(ESPACIO_LAYOUT, ESPACIO_LAYOUT));
        panelNuevaVenta.setBorder(BorderFactory.createEmptyBorder(
                MARGEN_PANEL, MARGEN_PANEL, MARGEN_PANEL, MARGEN_PANEL));

        tablaCarrito.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        panelNuevaVenta.add(crearPanelSeleccion(), BorderLayout.NORTH);
        panelNuevaVenta.add(new JScrollPane(tablaCarrito), BorderLayout.CENTER);
        panelNuevaVenta.add(crearPanelCobro(), BorderLayout.SOUTH);
        return panelNuevaVenta;
    }

    private JPanel crearPanelSeleccion() {
        JPanel panelSeleccion = new JPanel(new FlowLayout(FlowLayout.LEFT, ESPACIO_SECCION, ESPACIO_VERTICAL_SELECCION));
        panelSeleccion.setBorder(BorderFactory.createTitledBorder("Agregar producto a la orden"));
        panelSeleccion.add(new JLabel("Producto:"));
        panelSeleccion.add(selectorProducto);
        panelSeleccion.add(new JLabel("Cantidad:"));
        panelSeleccion.add(campoCantidad);
        panelSeleccion.add(crearBoton("Agregar", evento -> agregarProductoAOrden()));
        panelSeleccion.add(crearBoton("Actualizar catalogo", evento -> cargarProductosDisponibles()));
        return panelSeleccion;
    }

    private JPanel crearPanelCobro() {
        JPanel panelCobro = new JPanel(new BorderLayout(ESPACIO_LAYOUT, ESPACIO_SECCION));

        JPanel panelAccionesCarrito = new JPanel(new FlowLayout(FlowLayout.LEFT, ESPACIO_SECCION, 0));
        panelAccionesCarrito.add(crearBoton("Quitar seleccionado", evento -> quitarProductoDeOrden()));
        panelAccionesCarrito.add(crearBoton("Vaciar orden", evento -> vaciarOrden()));

        JPanel panelConfirmar = new JPanel(new FlowLayout(FlowLayout.RIGHT, ESPACIO_LAYOUT, 0));
        etiquetaTotal.setFont(etiquetaTotal.getFont().deriveFont(Font.BOLD, TAMANO_FUENTE_TOTAL));
        panelConfirmar.add(new JLabel("Metodo de pago:"));
        panelConfirmar.add(selectorMetodoPago);
        panelConfirmar.add(etiquetaTotal);
        panelConfirmar.add(crearBoton("Confirmar venta", evento -> confirmarVenta()));

        panelCobro.add(panelAccionesCarrito, BorderLayout.WEST);
        panelCobro.add(panelConfirmar, BorderLayout.EAST);
        return panelCobro;
    }

    private JPanel crearPanelHistorial() {
        JPanel panelHistorial = new JPanel(new BorderLayout(ESPACIO_LAYOUT, ESPACIO_LAYOUT));
        panelHistorial.setBorder(BorderFactory.createEmptyBorder(
                MARGEN_PANEL, MARGEN_PANEL, MARGEN_PANEL, MARGEN_PANEL));

        JPanel barraHistorial = new JPanel(new FlowLayout(FlowLayout.LEFT, ESPACIO_SECCION, 0));
        barraHistorial.add(crearBoton("Actualizar historial", evento -> cargarHistorialVentas()));

        tablaHistorial.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        panelHistorial.add(barraHistorial, BorderLayout.NORTH);
        panelHistorial.add(new JScrollPane(tablaHistorial), BorderLayout.CENTER);
        return panelHistorial;
    }

    private JButton crearBoton(String texto, ActionListener accion) {
        JButton boton = new JButton(texto);
        boton.addActionListener(accion);
        return boton;
    }

    private void cargarProductosDisponibles() {
        try {
            List<Producto> disponibles = ventaService.listarProductosDisponibles(usuarioActual);
            productosDisponibles.clear();
            productosDisponibles.addAll(disponibles);
            selectorProducto.removeAllItems();

            for (Producto producto : productosDisponibles) {
                selectorProducto.addItem(formatearOpcionProducto(producto));
            }
        } catch (SecurityException excepcion) {
            mostrarMensajeError(TITULO_PUNTO_VENTA, excepcion.getMessage());
        } catch (SQLException excepcion) {
            mostrarMensajeError(
                    TITULO_PUNTO_VENTA,
                    "No fue posible cargar los productos disponibles desde la base de datos.");
        }
    }

    private String formatearOpcionProducto(Producto producto) {
        return producto.getNombre()
                + " - $" + producto.getPrecio().toPlainString()
                + " (Disp: " + producto.getExistencias() + ")";
    }

    private void cargarHistorialVentas() {
        try {
            List<Venta> ventas = ventaService.listarHistorialVentas(usuarioActual);
            actualizarTablaHistorial(ventas);
        } catch (SecurityException excepcion) {
            mostrarMensajeError(TITULO_HISTORIAL, excepcion.getMessage());
        } catch (SQLException excepcion) {
            mostrarMensajeError(
                    TITULO_HISTORIAL,
                    "No fue posible consultar el historial de ventas en la base de datos.");
        }
    }

    private void actualizarTablaHistorial(List<Venta> ventas) {
        modeloHistorial.setRowCount(0);
        for (Venta venta : ventas) {
            modeloHistorial.addRow(new Object[]{
                venta.getIdVenta(),
                venta.getFechaHora().format(FORMATO_FECHA_HORA),
                venta.getNombreUsuario(),
                venta.getMetodoPago().getNombreBD(),
                venta.obtenerResumenProductos(),
                "$" + venta.getTotal().toPlainString()
            });
        }
    }

    private void agregarProductoAOrden() {
        int indice = selectorProducto.getSelectedIndex();
        if (indice >= 0 && indice < productosDisponibles.size()) {
            try {
                int cantidad = Integer.parseInt(campoCantidad.getText().trim());
                if (cantidad <= 0) {
                    mostrarMensajeError(TITULO_PUNTO_VENTA, "La cantidad debe ser mayor que cero.");
                    return;
                }

                Producto producto = productosDisponibles.get(indice);
                int indiceExistente = buscarEnCarrito(producto.getIdProducto());
                int cantidadTotal = (indiceExistente >= 0)
                        ? carrito.get(indiceExistente).getCantidad() + cantidad
                        : cantidad;

                if (cantidadTotal > producto.getExistencias()) {
                    mostrarMensajeError(
                            TITULO_PUNTO_VENTA,
                            "Existencias insuficientes para '" + producto.getNombre()
                                    + "'. Disponibles: " + producto.getExistencias() + ".");
                    return;
                }

                DetalleVenta renglon = new DetalleVenta(
                        producto.getIdProducto(),
                        producto.getNombre(),
                        cantidadTotal,
                        producto.getPrecio());

                if (indiceExistente >= 0) {
                    carrito.set(indiceExistente, renglon);
                } else {
                    carrito.add(renglon);
                }

                campoCantidad.setText(CANTIDAD_PREDETERMINADA);
                actualizarTablaCarrito();
            } catch (NumberFormatException excepcion) {
                mostrarMensajeError(TITULO_PUNTO_VENTA, "Ingrese una cantidad entera valida.");
            } catch (IllegalArgumentException excepcion) {
                mostrarMensajeError(TITULO_PUNTO_VENTA, excepcion.getMessage());
            }
        } else {
            mostrarMensajeError(TITULO_PUNTO_VENTA, "No hay productos disponibles seleccionados.");
        }
    }

    private void quitarProductoDeOrden() {
        int fila = tablaCarrito.getSelectedRow();
        if (fila >= 0 && fila < carrito.size()) {
            carrito.remove(fila);
            actualizarTablaCarrito();
        } else {
            mostrarMensajeError(TITULO_PUNTO_VENTA, "Seleccione un producto de la orden para quitarlo.");
        }
    }

    private void vaciarOrden() {
        carrito.clear();
        actualizarTablaCarrito();
    }

    private void confirmarVenta() {
        if (!carrito.isEmpty()) {
            try {
                MetodoPago metodoPago = (MetodoPago) selectorMetodoPago.getSelectedItem();
                Venta registrada = ventaService.registrarVenta(usuarioActual, metodoPago, carrito);
                mostrarMensajeInfo(TITULO_PUNTO_VENTA, construirMensajeVentaRegistrada(registrada));
                carrito.clear();
                actualizarTablaCarrito();
                recargarDatos();
            } catch (IllegalArgumentException | IllegalStateException | SecurityException excepcion) {
                mostrarMensajeError(TITULO_PUNTO_VENTA, excepcion.getMessage());
                cargarProductosDisponibles();
            } catch (SQLException excepcion) {
                mostrarMensajeError(
                        TITULO_PUNTO_VENTA,
                        "No fue posible registrar la venta en la base de datos.");
            }
        } else {
            mostrarMensajeError(TITULO_PUNTO_VENTA, "Agregue al menos un producto antes de confirmar la venta.");
        }
    }

    private String construirMensajeVentaRegistrada(Venta registrada) {
        return "Venta #" + registrada.getIdVenta() + " registrada correctamente.\n"
                + "Metodo de pago: " + registrada.getMetodoPago().getNombreBD() + "\n"
                + "Total cobrado: $" + registrada.getTotal().toPlainString();
    }

    private int buscarEnCarrito(int idProducto) {
        for (int i = 0; i < carrito.size(); i++) {
            if (carrito.get(i).getIdProducto() == idProducto) {
                return i;
            }
        }
        return -1;
    }

    private void actualizarTablaCarrito() {
        modeloCarrito.setRowCount(0);
        BigDecimal total = BigDecimal.ZERO;

        for (DetalleVenta detalle : carrito) {
            modeloCarrito.addRow(new Object[]{
                detalle.getNombreProducto(),
                detalle.getCantidad(),
                "$" + detalle.getPrecioUnitario().toPlainString(),
                "$" + detalle.getSubtotal().toPlainString()
            });
            total = total.add(detalle.getSubtotal());
        }
        etiquetaTotal.setText("Total: $" + total.setScale(ESCALA_MONETARIA, RoundingMode.HALF_UP).toPlainString());
    }

    private void mostrarMensajeInfo(String titulo, String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, titulo, JOptionPane.INFORMATION_MESSAGE);
    }

    private void mostrarMensajeError(String titulo, String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, titulo, JOptionPane.ERROR_MESSAGE);
    }
}