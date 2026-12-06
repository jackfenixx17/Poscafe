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

        this.campoBusqueda = new JTextField(22);
        this.modeloTabla = new DefaultTableModel(
                new String[]{"ID", "Nombre", "Categoria", "Precio ($)", "Existencias", "Minimo", "Estado", "Stock"}, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        this.tablaProductos = new JTable(modeloTabla);

        this.campoNombre = new JTextField();
        this.campoDescripcion = new JTextField();
        this.campoPrecio = new JTextField();
        this.campoExistencias = new JTextField();
        this.campoMinimo = new JTextField("5");
        this.selectorCategoria = new JComboBox<>();

        this.selectorTipoMovimiento = new JComboBox<>(TipoMovimiento.values());
        this.campoCantidadMovimiento = new JTextField(6);
        this.campoMotivoMovimiento = new JTextField(18);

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
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel panelBusqueda = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        JButton botonBuscar = new JButton("Buscar");
        JButton botonTodos = new JButton("Mostrar todos");
        botonBuscar.addActionListener(evento -> cargarProductos(campoBusqueda.getText()));
        botonTodos.addActionListener(evento -> {
            campoBusqueda.setText("");
            cargarProductos("");
        });
        panelBusqueda.add(new JLabel("Buscar por producto o categoria:"));
        panelBusqueda.add(campoBusqueda);
        panelBusqueda.add(botonBuscar);
        panelBusqueda.add(botonTodos);

        tablaProductos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaProductos.getSelectionModel().addListSelectionListener(evento -> {
            if (!evento.getValueIsAdjusting()) {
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
        });
        JScrollPane panelTabla = new JScrollPane(tablaProductos);

        add(panelBusqueda, BorderLayout.NORTH);
        add(panelTabla, BorderLayout.CENTER);

        // Los cajeros solo consultan existencias; la edicion y ajustes son exclusivos del administrador.
        if (usuarioActual.esAdministrador()) {
            JPanel panelInferior = new JPanel(new BorderLayout(0, 8));

            JPanel contenedorProducto = new JPanel(new BorderLayout(8, 8));
            contenedorProducto.setBorder(BorderFactory.createTitledBorder("Datos del producto"));

            JPanel campos = new JPanel(new GridLayout(3, 4, 8, 6));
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

            JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            JButton botonRegistrar = new JButton("Registrar");
            JButton botonGuardar = new JButton("Guardar cambios");
            JButton botonDesactivar = new JButton("Desactivar");
            JButton botonActivar = new JButton("Activar");
            JButton botonLimpiar = new JButton("Limpiar");

            botonRegistrar.addActionListener(evento -> registrarProducto());
            botonGuardar.addActionListener(evento -> actualizarProducto());
            botonDesactivar.addActionListener(evento -> desactivarProducto());
            botonActivar.addActionListener(evento -> activarProducto());
            botonLimpiar.addActionListener(evento -> limpiarFormulario());

            botones.add(botonRegistrar);
            botones.add(botonGuardar);
            botones.add(botonDesactivar);
            botones.add(botonActivar);
            botones.add(botonLimpiar);

            contenedorProducto.add(campos, BorderLayout.CENTER);
            contenedorProducto.add(botones, BorderLayout.SOUTH);

            JPanel panelMovimiento = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
            panelMovimiento.setBorder(BorderFactory.createTitledBorder("Movimiento de inventario (producto seleccionado)"));
            JButton botonAplicar = new JButton("Aplicar movimiento");
            botonAplicar.addActionListener(evento -> registrarMovimiento());
            panelMovimiento.add(new JLabel("Tipo:"));
            panelMovimiento.add(selectorTipoMovimiento);
            panelMovimiento.add(new JLabel("Cantidad:"));
            panelMovimiento.add(campoCantidadMovimiento);
            panelMovimiento.add(new JLabel("Motivo:"));
            panelMovimiento.add(campoMotivoMovimiento);
            panelMovimiento.add(botonAplicar);

            panelInferior.add(contenedorProducto, BorderLayout.CENTER);
            panelInferior.add(panelMovimiento, BorderLayout.SOUTH);
            add(panelInferior, BorderLayout.SOUTH);
        }
    }

    private void cargarCategorias() {
        try {
            List<Categoria> categorias = categoriaService.listarCategorias(usuarioActual);
            selectorCategoria.removeAllItems();
            for (Categoria categoria : categorias) {
                selectorCategoria.addItem(categoria);
            }
        } catch (SecurityException | SQLException excepcion) {
            JOptionPane.showMessageDialog(
                    this,
                    "No fue posible cargar la lista de categorias.",
                    "Inventario",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cargarProductos(String criterio) {
        try {
            List<Producto> resultado;
            if (criterio == null || criterio.isBlank()) {
                resultado = productoService.listarProductos(usuarioActual);
            } else {
                resultado = productoService.buscarProductos(usuarioActual, criterio);
            }
            productosMostrados.clear();
            productosMostrados.addAll(resultado);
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
        } catch (SecurityException excepcion) {
            JOptionPane.showMessageDialog(this, excepcion.getMessage(), "Inventario", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException excepcion) {
            JOptionPane.showMessageDialog(
                    this,
                    "No fue posible consultar los productos en la base de datos.",
                    "Inventario",
                    JOptionPane.ERROR_MESSAGE);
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
                JOptionPane.showMessageDialog(this, "Producto registrado correctamente.", "Inventario", JOptionPane.INFORMATION_MESSAGE);
                limpiarFormulario();
                cargarProductos(campoBusqueda.getText());
            } catch (NumberFormatException excepcion) {
                JOptionPane.showMessageDialog(this, "Ingrese valores numericos validos en precio, existencias y stock minimo.", "Inventario", JOptionPane.ERROR_MESSAGE);
            } catch (IllegalArgumentException | SecurityException excepcion) {
                JOptionPane.showMessageDialog(this, excepcion.getMessage(), "Inventario", JOptionPane.ERROR_MESSAGE);
            } catch (SQLException excepcion) {
                JOptionPane.showMessageDialog(this, "No fue posible registrar el producto en la base de datos.", "Inventario", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(this, "Debe registrar y seleccionar una categoria antes de crear un producto.", "Inventario", JOptionPane.ERROR_MESSAGE);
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
                    JOptionPane.showMessageDialog(this, "Producto actualizado correctamente.", "Inventario", JOptionPane.INFORMATION_MESSAGE);
                    limpiarFormulario();
                    cargarProductos(campoBusqueda.getText());
                } catch (NumberFormatException excepcion) {
                    JOptionPane.showMessageDialog(this, "Ingrese valores numericos validos en precio y stock minimo.", "Inventario", JOptionPane.ERROR_MESSAGE);
                } catch (IllegalArgumentException | SecurityException excepcion) {
                    JOptionPane.showMessageDialog(this, excepcion.getMessage(), "Inventario", JOptionPane.ERROR_MESSAGE);
                } catch (SQLException excepcion) {
                    JOptionPane.showMessageDialog(this, "No fue posible actualizar los datos del producto.", "Inventario", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(this, "Seleccione una categoria valida.", "Inventario", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(this, "Seleccione un producto de la tabla para modificarlo.", "Inventario", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void desactivarProducto() {
        if (productoSeleccionado != null) {
            try {
                productoService.desactivarProducto(usuarioActual, productoSeleccionado.getIdProducto());
                JOptionPane.showMessageDialog(this, "Producto desactivado correctamente.", "Inventario", JOptionPane.INFORMATION_MESSAGE);
                limpiarFormulario();
                cargarProductos(campoBusqueda.getText());
            } catch (IllegalArgumentException | SecurityException excepcion) {
                JOptionPane.showMessageDialog(this, excepcion.getMessage(), "Inventario", JOptionPane.ERROR_MESSAGE);
            } catch (SQLException excepcion) {
                JOptionPane.showMessageDialog(this, "No fue posible desactivar el producto.", "Inventario", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(this, "Seleccione un producto de la tabla para desactivarlo.", "Inventario", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void activarProducto() {
        if (productoSeleccionado != null) {
            try {
                productoService.activarProducto(usuarioActual, productoSeleccionado.getIdProducto());
                JOptionPane.showMessageDialog(this, "Producto reactivado correctamente.", "Inventario", JOptionPane.INFORMATION_MESSAGE);
                limpiarFormulario();
                cargarProductos(campoBusqueda.getText());
            } catch (IllegalArgumentException | SecurityException excepcion) {
                JOptionPane.showMessageDialog(this, excepcion.getMessage(), "Inventario", JOptionPane.ERROR_MESSAGE);
            } catch (SQLException excepcion) {
                JOptionPane.showMessageDialog(this, "No fue posible reactivar el producto.", "Inventario", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(this, "Seleccione un producto de la tabla para activarlo.", "Inventario", JOptionPane.ERROR_MESSAGE);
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
                JOptionPane.showMessageDialog(this, "Movimiento de inventario registrado correctamente.", "Inventario", JOptionPane.INFORMATION_MESSAGE);
                campoCantidadMovimiento.setText("");
                campoMotivoMovimiento.setText("");
                limpiarFormulario();
                cargarProductos(campoBusqueda.getText());
            } catch (NumberFormatException excepcion) {
                JOptionPane.showMessageDialog(this, "Ingrese una cantidad entera valida para el movimiento.", "Inventario", JOptionPane.ERROR_MESSAGE);
            } catch (IllegalArgumentException | SecurityException excepcion) {
                JOptionPane.showMessageDialog(this, excepcion.getMessage(), "Inventario", JOptionPane.ERROR_MESSAGE);
            } catch (SQLException excepcion) {
                JOptionPane.showMessageDialog(this, "No fue posible registrar el movimiento de inventario.", "Inventario", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(this, "Seleccione un producto de la tabla para ajustar su inventario.", "Inventario", JOptionPane.ERROR_MESSAGE);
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
        campoMinimo.setText("5");
        if (selectorCategoria.getItemCount() > 0) {
            selectorCategoria.setSelectedIndex(0);
        }
    }
}