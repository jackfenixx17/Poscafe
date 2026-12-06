package com.poscafe.vista;

import com.poscafe.modelo.Categoria;
import com.poscafe.modelo.Producto;
import com.poscafe.modelo.TipoMovimiento;
import com.poscafe.modelo.Usuario;
import com.poscafe.servicio.CategoriaService;
import com.poscafe.servicio.ProductoService;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/**
 * Ventana para administrar productos del catalogo y controlar existencias de inventario (corresponde a RF-04, RF-05).
 */
public class PanelProductosInventario extends JPanel {
    private static final int MARGEN_PANEL = 12;
    private static final int ESPACIO_LAYOUT = 10;
    private static final int ESPACIO_SECCION = 8;
    private static final int ESPACIO_VERTICAL_CAMPOS = 6;
    private static final int ESPACIO_VERTICAL_MOVIMIENTO = 4;
    private static final int ANCHO_CAMPO_BUSQUEDA = 22;
    private static final int ANCHO_CAMPO_CANTIDAD = 6;
    private static final int ANCHO_CAMPO_MOTIVO = 18;
    private static final int FILAS_FORMULARIO = 3;
    private static final int COLUMNAS_FORMULARIO = 4;
    private static final String STOCK_MINIMO_PREDETERMINADO = "5";
    private static final String TITULO_DIALOGO = "Inventario";
    private static final String[] COLUMNAS_TABLA = {
        "ID", "Nombre", "Categoria", "Precio ($)", "Existencias", "Minimo", "Estado", "Stock"
    };

    private final Usuario usuarioActual;
    private final ProductoService productoService;
    private final CategoriaService categoriaService;
    private final List<Producto> productosMostrados;

    private final JTextField campoBusqueda;
    private final DefaultTableModel modeloTabla;
    private final JTable tablaProductos;

    private final JTextField campoNombre;
    private final JTextField campoDescripcion;
    private final JTextField campoPrecio;
    private final JTextField campoExistencias;
    private final JTextField campoMinimo;
    private final JComboBox<Categoria> selectorCategoria;

    private final JComboBox<TipoMovimiento> selectorTipoMovimiento;
    private final JTextField campoCantidadMovimiento;
    private final JTextField campoMotivoMovimiento;

    private Producto productoSeleccionado;

    public PanelProductosInventario(
            Usuario usuarioActual,
            ProductoService productoService,
            CategoriaService categoriaService) {
        if (usuarioActual == null || productoService == null || categoriaService == null) {
            throw new IllegalArgumentException("El usuario autenticado y los servicios son obligatorios.");
        }
        this.usuarioActual = usuarioActual;
        this.productoService = productoService;
        this.categoriaService = categoriaService;
        this.productosMostrados = new ArrayList<>();

        this.campoBusqueda = new JTextField(ANCHO_CAMPO_BUSQUEDA);
        this.modeloTabla = crearModeloSoloLectura();
        this.tablaProductos = new JTable(modeloTabla);

        this.campoNombre = new JTextField();
        this.campoDescripcion = new JTextField();
        this.campoPrecio = new JTextField();
        this.campoExistencias = new JTextField();
        this.campoMinimo = new JTextField(STOCK_MINIMO_PREDETERMINADO);
        this.selectorCategoria = new JComboBox<>();

        this.selectorTipoMovimiento = new JComboBox<>(TipoMovimiento.values());
        this.campoCantidadMovimiento = new JTextField(ANCHO_CAMPO_CANTIDAD);
        this.campoMotivoMovimiento = new JTextField(ANCHO_CAMPO_MOTIVO);

        inicializarComponentes();
        recargarCatalogo();
    }

    /**
     * Recarga el catalogo de categorias y la tabla de productos desde la base de datos.
     */
    public void recargarCatalogo() {
        cargarCategorias();
        cargarProductos(campoBusqueda.getText());
    }

    private void inicializarComponentes() {
        setLayout(new BorderLayout(ESPACIO_LAYOUT, ESPACIO_LAYOUT));
        setBorder(BorderFactory.createEmptyBorder(MARGEN_PANEL, MARGEN_PANEL, MARGEN_PANEL, MARGEN_PANEL));

        add(crearPanelBusqueda(), BorderLayout.NORTH);
        add(crearPanelTabla(), BorderLayout.CENTER);

        // Los cajeros solo consultan existencias; la edicion y ajustes son exclusivos del administrador.
        if (usuarioActual.esAdministrador()) {
            add(crearPanelAdministracion(), BorderLayout.SOUTH);
        }
    }

    private DefaultTableModel crearModeloSoloLectura() {
        return new DefaultTableModel(COLUMNAS_TABLA, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
    }

    private JPanel crearPanelBusqueda() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, ESPACIO_LAYOUT, 0));
        panel.add(new JLabel("Buscar por producto o categoria:"));
        panel.add(campoBusqueda);
        panel.add(crearBoton("Buscar", evento -> cargarProductos(campoBusqueda.getText())));
        panel.add(crearBoton("Mostrar todos", evento -> {
            campoBusqueda.setText("");
            cargarProductos("");
        }));
        return panel;
    }

    private JScrollPane crearPanelTabla() {
        tablaProductos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaProductos.getSelectionModel().addListSelectionListener(evento -> {
            if (!evento.getValueIsAdjusting()) {
                cargarProductoSeleccionado();
            }
        });
        return new JScrollPane(tablaProductos);
    }

    private JPanel crearPanelAdministracion() {
        JPanel panelInferior = new JPanel(new BorderLayout(0, ESPACIO_SECCION));
        panelInferior.add(crearPanelFormularioProducto(), BorderLayout.CENTER);
        panelInferior.add(crearPanelMovimiento(), BorderLayout.SOUTH);
        return panelInferior;
    }

    private JPanel crearPanelFormularioProducto() {
        JPanel contenedor = new JPanel(new BorderLayout(ESPACIO_SECCION, ESPACIO_SECCION));
        contenedor.setBorder(BorderFactory.createTitledBorder("Datos del producto"));

        JPanel campos = new JPanel(new GridLayout(
                FILAS_FORMULARIO, COLUMNAS_FORMULARIO, ESPACIO_SECCION, ESPACIO_VERTICAL_CAMPOS));
        campos.add(new JLabel("Nombre:"));
        campos.add(campoNombre);
        campos.add(new JLabel("Categoria:"));
        campos.add(selectorCategoria);
        campos.add(new JLabel("Precio ($):"));
        campos.add(campoPrecio);
        campos.add(new JLabel("Existencias iniciales:"));
        campos.add(campoExistencias);
        campos.add(new JLabel("Stock minimo:"));
        campos.add(campoMinimo);
        campos.add(new JLabel("Descripcion:"));
        campos.add(campoDescripcion);

        contenedor.add(campos, BorderLayout.CENTER);
        contenedor.add(crearPanelBotones(), BorderLayout.SOUTH);
        return contenedor;
    }

    private JPanel crearPanelBotones() {
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, ESPACIO_SECCION, 0));
        botones.add(crearBoton("Registrar", evento -> registrarProducto()));
        botones.add(crearBoton("Guardar cambios", evento -> actualizarProducto()));
        botones.add(crearBoton("Desactivar", evento -> desactivarProducto()));
        botones.add(crearBoton("Activar", evento -> activarProducto()));
        botones.add(crearBoton("Limpiar", evento -> limpiarFormulario()));
        return botones;
    }

    private JPanel crearPanelMovimiento() {
        JPanel panelMovimiento = new JPanel(new FlowLayout(FlowLayout.LEFT, ESPACIO_SECCION, ESPACIO_VERTICAL_MOVIMIENTO));
        panelMovimiento.setBorder(BorderFactory.createTitledBorder("Movimiento de inventario (producto seleccionado)"));
        panelMovimiento.add(new JLabel("Tipo:"));
        panelMovimiento.add(selectorTipoMovimiento);
        panelMovimiento.add(new JLabel("Cantidad:"));
        panelMovimiento.add(campoCantidadMovimiento);
        panelMovimiento.add(new JLabel("Motivo:"));
        panelMovimiento.add(campoMotivoMovimiento);
        panelMovimiento.add(crearBoton("Aplicar movimiento", evento -> registrarMovimiento()));
        return panelMovimiento;
    }

    private JButton crearBoton(String texto, ActionListener accion) {
        JButton boton = new JButton(texto);
        boton.addActionListener(accion);
        return boton;
    }

    private void cargarCategorias() {
        try {
            List<Categoria> categorias = categoriaService.listarCategorias(usuarioActual);
            selectorCategoria.removeAllItems();
            for (Categoria categoria : categorias) {
                selectorCategoria.addItem(categoria);
            }
        } catch (SecurityException | SQLException excepcion) {
            mostrarMensajeError("No fue posible cargar la lista de categorias.");
        }
    }

    private void cargarProductos(String criterio) {
        try {
            List<Producto> resultado = (criterio == null || criterio.isBlank())
                    ? productoService.listarProductos(usuarioActual)
                    : productoService.buscarProductos(usuarioActual, criterio);
            actualizarTabla(resultado);
        } catch (SecurityException excepcion) {
            mostrarMensajeError(excepcion.getMessage());
        } catch (SQLException excepcion) {
            mostrarMensajeError("No fue posible consultar los productos en la base de datos.");
        }
    }

    private void actualizarTabla(List<Producto> productos) {
        productosMostrados.clear();
        productosMostrados.addAll(productos);
        modeloTabla.setRowCount(0);

        for (Producto producto : productosMostrados) {
            String estado = producto.isActivo() ? "Activo" : "Inactivo";
            String alertaStock = producto.tieneStockBajo() ? "Bajo" : "OK";
            modeloTabla.addRow(new Object[]{
                producto.getIdProducto(),
                producto.getNombre(),
                producto.getNombreCategoria(),
                "$" + producto.getPrecio().toPlainString(),
                producto.getExistencias(),
                producto.getExistenciasMinimas(),
                estado,
                alertaStock
            });
        }
    }

    private void cargarProductoSeleccionado() {
        int fila = tablaProductos.getSelectedRow();
        if (fila >= 0 && fila < productosMostrados.size()) {
            productoSeleccionado = productosMostrados.get(fila);
            campoNombre.setText(productoSeleccionado.getNombre());
            campoDescripcion.setText(productoSeleccionado.getDescripcion());
            campoPrecio.setText(productoSeleccionado.getPrecio().toPlainString());
            campoExistencias.setText(String.valueOf(productoSeleccionado.getExistencias()));
            campoMinimo.setText(String.valueOf(productoSeleccionado.getExistenciasMinimas()));
            seleccionarCategoriaPorId(productoSeleccionado.getIdCategoria());
        } else {
            productoSeleccionado = null;
        }
    }

    private void registrarProducto() {
        Categoria categoria = (Categoria) selectorCategoria.getSelectedItem();
        if (categoria != null) {
            try {
                BigDecimal precio = new BigDecimal(campoPrecio.getText().trim());
                int existencias = Integer.parseInt(campoExistencias.getText().trim());
                int minimo = Integer.parseInt(campoMinimo.getText().trim());

                productoService.registrarProducto(
                        usuarioActual,
                        campoNombre.getText(),
                        campoDescripcion.getText(),
                        precio,
                        existencias,
                        minimo,
                        categoria.getIdCategoria());
                completarOperacionExitosa("Producto registrado correctamente.");
            } catch (NumberFormatException excepcion) {
                mostrarMensajeError("Ingrese valores numericos validos en precio, existencias y stock minimo.");
            } catch (IllegalArgumentException | SecurityException excepcion) {
                mostrarMensajeError(excepcion.getMessage());
            } catch (SQLException excepcion) {
                mostrarMensajeError("No fue posible registrar el producto en la base de datos.");
            }
        } else {
            mostrarMensajeError("Debe registrar y seleccionar una categoria antes de crear un producto.");
        }
    }

    private void actualizarProducto() {
        if (productoSeleccionado != null) {
            Categoria categoria = (Categoria) selectorCategoria.getSelectedItem();
            if (categoria != null) {
                try {
                    BigDecimal precio = new BigDecimal(campoPrecio.getText().trim());
                    int minimo = Integer.parseInt(campoMinimo.getText().trim());

                    productoService.actualizarDatosProducto(
                            usuarioActual,
                            productoSeleccionado.getIdProducto(),
                            campoNombre.getText(),
                            campoDescripcion.getText(),
                            precio,
                            minimo,
                            categoria.getIdCategoria());
                    completarOperacionExitosa("Producto actualizado correctamente.");
                } catch (NumberFormatException excepcion) {
                    mostrarMensajeError("Ingrese valores numericos validos en precio y stock minimo.");
                } catch (IllegalArgumentException | SecurityException excepcion) {
                    mostrarMensajeError(excepcion.getMessage());
                } catch (SQLException excepcion) {
                    mostrarMensajeError("No fue posible actualizar los datos del producto.");
                }
            } else {
                mostrarMensajeError("Seleccione una categoria valida.");
            }
        } else {
            mostrarMensajeError("Seleccione un producto de la tabla para modificarlo.");
        }
    }

    private void desactivarProducto() {
        if (productoSeleccionado != null) {
            try {
                productoService.desactivarProducto(usuarioActual, productoSeleccionado.getIdProducto());
                completarOperacionExitosa("Producto desactivado correctamente.");
            } catch (IllegalArgumentException | SecurityException excepcion) {
                mostrarMensajeError(excepcion.getMessage());
            } catch (SQLException excepcion) {
                mostrarMensajeError("No fue posible desactivar el producto.");
            }
        } else {
            mostrarMensajeError("Seleccione un producto de la tabla para desactivarlo.");
        }
    }

    private void activarProducto() {
        if (productoSeleccionado != null) {
            try {
                productoService.activarProducto(usuarioActual, productoSeleccionado.getIdProducto());
                completarOperacionExitosa("Producto reactivado correctamente.");
            } catch (IllegalArgumentException | SecurityException excepcion) {
                mostrarMensajeError(excepcion.getMessage());
            } catch (SQLException excepcion) {
                mostrarMensajeError("No fue posible reactivar el producto.");
            }
        } else {
            mostrarMensajeError("Seleccione un producto de la tabla para activarlo.");
        }
    }

    private void registrarMovimiento() {
        if (productoSeleccionado != null) {
            try {
                TipoMovimiento tipo = (TipoMovimiento) selectorTipoMovimiento.getSelectedItem();
                int cantidad = Integer.parseInt(campoCantidadMovimiento.getText().trim());
                productoService.registrarMovimientoInventario(
                        usuarioActual,
                        productoSeleccionado.getIdProducto(),
                        tipo,
                        cantidad,
                        campoMotivoMovimiento.getText());
                campoCantidadMovimiento.setText("");
                campoMotivoMovimiento.setText("");
                completarOperacionExitosa("Movimiento de inventario registrado correctamente.");
            } catch (NumberFormatException excepcion) {
                mostrarMensajeError("Ingrese una cantidad entera valida para el movimiento.");
            } catch (IllegalArgumentException | SecurityException excepcion) {
                mostrarMensajeError(excepcion.getMessage());
            } catch (SQLException excepcion) {
                mostrarMensajeError("No fue posible registrar el movimiento de inventario.");
            }
        } else {
            mostrarMensajeError("Seleccione un producto de la tabla para ajustar su inventario.");
        }
    }

    private void seleccionarCategoriaPorId(int idCategoria) {
        for (int i = 0; i < selectorCategoria.getItemCount(); i++) {
            Categoria opcion = selectorCategoria.getItemAt(i);
            if (opcion.getIdCategoria() == idCategoria) {
                selectorCategoria.setSelectedIndex(i);
                return;
            }
        }
    }

    private void limpiarFormulario() {
        productoSeleccionado = null;
        tablaProductos.clearSelection();
        campoNombre.setText("");
        campoDescripcion.setText("");
        campoPrecio.setText("");
        campoExistencias.setText("");
        campoMinimo.setText(STOCK_MINIMO_PREDETERMINADO);
        if (selectorCategoria.getItemCount() > 0) {
            selectorCategoria.setSelectedIndex(0);
        }
    }

    private void completarOperacionExitosa(String mensaje) {
        mostrarMensajeInfo(mensaje);
        limpiarFormulario();
        cargarProductos(campoBusqueda.getText());
    }

    private void mostrarMensajeInfo(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, TITULO_DIALOGO, JOptionPane.INFORMATION_MESSAGE);
    }

    private void mostrarMensajeError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, TITULO_DIALOGO, JOptionPane.ERROR_MESSAGE);
    }
}