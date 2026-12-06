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
import java.math.BigDecimal;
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
        this.campoCantidad = new JTextField("1", 5);
        this.modeloCarrito = new DefaultTableModel(
                new String[]{"Producto", "Cantidad", "Precio unitario ($)", "Subtotal ($)"}, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        this.tablaCarrito = new JTable(modeloCarrito);
        this.selectorMetodoPago = new JComboBox<>(MetodoPago.values());
        this.etiquetaTotal = new JLabel("Total: $0.00");

        this.modeloHistorial = new DefaultTableModel(
                new String[]{"ID", "Fecha y hora", "Cajero", "Metodo de pago", "Productos vendidos", "Total ($)"}, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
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
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTabbedPane subPestanas = new JTabbedPane();

        // Subpestana 1: Nueva venta (corresponde a RF-06)
        JPanel panelNuevaVenta = new JPanel(new BorderLayout(10, 10));
        panelNuevaVenta.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel panelSeleccion = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        panelSeleccion.setBorder(BorderFactory.createTitledBorder("Agregar producto a la orden"));
        JButton botonAgregar = new JButton("Agregar");
        JButton botonRecargar = new JButton("Actualizar catalogo");
        botonAgregar.addActionListener(evento -> agregarProductoAOrden());
        botonRecargar.addActionListener(evento -> cargarProductosDisponibles());
        panelSeleccion.add(new JLabel("Producto:"));
        panelSeleccion.add(selectorProducto);
        panelSeleccion.add(new JLabel("Cantidad:"));
        panelSeleccion.add(campoCantidad);
        panelSeleccion.add(botonAgregar);
        panelSeleccion.add(botonRecargar);

        tablaCarrito.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollCarrito = new JScrollPane(tablaCarrito);

        JPanel panelCobro = new JPanel(new BorderLayout(10, 8));
        JPanel panelAccionesCarrito = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton botonQuitar = new JButton("Quitar seleccionado");
        JButton botonVaciar = new JButton("Vaciar orden");
        botonQuitar.addActionListener(evento -> quitarProductoDeOrden());
        botonVaciar.addActionListener(evento -> vaciarOrden());
        panelAccionesCarrito.add(botonQuitar);
        panelAccionesCarrito.add(botonVaciar);

        JPanel panelConfirmar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        etiquetaTotal.setFont(etiquetaTotal.getFont().deriveFont(Font.BOLD, 14f));
        JButton botonConfirmar = new JButton("Confirmar venta");
        botonConfirmar.addActionListener(evento -> confirmarVenta());
        panelConfirmar.add(new JLabel("Metodo de pago:"));
        panelConfirmar.add(selectorMetodoPago);
        panelConfirmar.add(etiquetaTotal);
        panelConfirmar.add(botonConfirmar);

        panelCobro.add(panelAccionesCarrito, BorderLayout.WEST);
        panelCobro.add(panelConfirmar, BorderLayout.EAST);

        panelNuevaVenta.add(panelSeleccion, BorderLayout.NORTH);
        panelNuevaVenta.add(scrollCarrito, BorderLayout.CENTER);
        panelNuevaVenta.add(panelCobro, BorderLayout.SOUTH);

        // Subpestana 2: Historial de ventas (RF-07)
        JPanel panelHistorial = new JPanel(new BorderLayout(10, 10));
        panelHistorial.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel barraHistorial = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton botonActualizarHistorial = new JButton("Actualizar historial");
        botonActualizarHistorial.addActionListener(evento -> cargarHistorialVentas());
        barraHistorial.add(botonActualizarHistorial);

        tablaHistorial.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollHistorial = new JScrollPane(tablaHistorial);

        panelHistorial.add(barraHistorial, BorderLayout.NORTH);
        panelHistorial.add(scrollHistorial, BorderLayout.CENTER);

        subPestanas.addTab("Nueva venta", panelNuevaVenta);
        subPestanas.addTab("Historial de ventas", panelHistorial);
        add(subPestanas, BorderLayout.CENTER);
    }

    private void cargarProductosDisponibles() {
        try {
            List<Producto> disponibles = ventaService.listarProductosDisponibles(usuarioActual);
            productosDisponibles.clear();
            productosDisponibles.addAll(disponibles);
            selectorProducto.removeAllItems();

            for (Producto producto : productosDisponibles) {
                String texto = producto.getNombre()
                        + " - $" + producto.getPrecio().toPlainString()
                        + " (Disp: " + producto.getExistencias() + ")";
                selectorProducto.addItem(texto);
            }
        } catch (SecurityException excepcion) {
            JOptionPane.showMessageDialog(this, excepcion.getMessage(), "Punto de venta", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException excepcion) {
            JOptionPane.showMessageDialog(
                    this,
                    "No fue posible cargar los productos disponibles desde la base de datos.",
                    "Punto de venta",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cargarHistorialVentas() {
        try {
            List<Venta> ventas = ventaService.listarHistorialVentas(usuarioActual);
            modeloHistorial.setRowCount(0);
            DateTimeFormatter formatoFecha = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

            for (Venta venta : ventas) {
                modeloHistorial.addRow(new Object[]{
                    venta.getIdVenta(),
                    venta.getFechaHora().format(formatoFecha),
                    venta.getNombreUsuario(),
                    venta.getMetodoPago().getNombreBD(),
                    venta.obtenerResumenProductos(),
                    "$" + venta.getTotal().toPlainString()
                });
            }
        } catch (SecurityException excepcion) {
            JOptionPane.showMessageDialog(this, excepcion.getMessage(), "Historial de ventas", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException excepcion) {
            JOptionPane.showMessageDialog(
                    this,
                    "No fue posible consultar el historial de ventas en la base de datos.",
                    "Historial de ventas",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void agregarProductoAOrden() {
        int indice = selectorProducto.getSelectedIndex();
        if (indice >= 0 && indice < productosDisponibles.size()) {
            try {
                int cantidad = Integer.parseInt(campoCantidad.getText().trim());
                if (cantidad <= 0) {
                    JOptionPane.showMessageDialog(this, "La cantidad debe ser mayor que cero.", "Punto de venta", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                Producto producto = productosDisponibles.get(indice);
                int indiceExistente = buscarEnCarrito(producto.getIdProducto());
                int cantidadTotal = cantidad;
                if (indiceExistente >= 0) {
                    cantidadTotal = carrito.get(indiceExistente).getCantidad() + cantidad;
                }

                if (cantidadTotal > producto.getExistencias()) {
                    JOptionPane.showMessageDialog(
                            this,
                            "Existencias insuficientes para '" + producto.getNombre()
                                    + "'. Disponibles: " + producto.getExistencias() + ".",
                            "Punto de venta",
                            JOptionPane.ERROR_MESSAGE);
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

                campoCantidad.setText("1");
                actualizarTablaCarrito();
            } catch (NumberFormatException excepcion) {
                JOptionPane.showMessageDialog(this, "Ingrese una cantidad entera valida.", "Punto de venta", JOptionPane.ERROR_MESSAGE);
            } catch (IllegalArgumentException excepcion) {
                JOptionPane.showMessageDialog(this, excepcion.getMessage(), "Punto de venta", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(this, "No hay productos disponibles seleccionados.", "Punto de venta", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void quitarProductoDeOrden() {
        int fila = tablaCarrito.getSelectedRow();
        if (fila >= 0 && fila < carrito.size()) {
            carrito.remove(fila);
            actualizarTablaCarrito();
        } else {
            JOptionPane.showMessageDialog(this, "Seleccione un producto de la orden para quitarlo.", "Punto de venta", JOptionPane.ERROR_MESSAGE);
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
                JOptionPane.showMessageDialog(
                        this,
                        "Venta #" + registrada.getIdVenta() + " registrada correctamente.\n"
                                + "Metodo de pago: " + registrada.getMetodoPago().getNombreBD() + "\n"
                                + "Total cobrado: $" + registrada.getTotal().toPlainString(),
                        "Punto de venta",
                        JOptionPane.INFORMATION_MESSAGE);
                carrito.clear();
                actualizarTablaCarrito();
                recargarDatos();
            } catch (IllegalArgumentException | IllegalStateException | SecurityException excepcion) {
                JOptionPane.showMessageDialog(this, excepcion.getMessage(), "Punto de venta", JOptionPane.ERROR_MESSAGE);
                cargarProductosDisponibles();
            } catch (SQLException excepcion) {
                JOptionPane.showMessageDialog(
                        this,
                        "No fue posible registrar la venta en la base de datos.",
                        "Punto de venta",
                        JOptionPane.ERROR_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(this, "Agregue al menos un producto antes de confirmar la venta.", "Punto de venta", JOptionPane.ERROR_MESSAGE);
        }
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
        etiquetaTotal.setText("Total: $" + total.setScale(2).toPlainString());
    }
}