package com.poscafe.vista;

import com.poscafe.modelo.Categoria;
import com.poscafe.modelo.Usuario;
import com.poscafe.servicio.CategoriaService;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/**
 * Panel grafico para crear, consultar, modificar y eliminar categorias de productos (RF-03).
 */
public class PanelCategorias extends JPanel {
    private static final int MARGEN_PANEL = 12;
    private static final int ESPACIO_LAYOUT = 10;
    private static final int ESPACIO_VERTICAL_CAMPOS = 6;
    private static final int ESPACIO_BOTONES = 8;
    private static final int FILAS_FORMULARIO = 2;
    private static final int COLUMNAS_FORMULARIO = 2;
    private static final String TITULO_DIALOGO = "Gestion de categorias";
    private static final String[] COLUMNAS_TABLA = {"ID", "Nombre", "Descripcion"};

    private final Usuario usuarioActual;
    private final CategoriaService categoriaService;
    private final List<Categoria> categoriasMostradas;

    private final DefaultTableModel modeloTabla;
    private final JTable tablaCategorias;
    private final JTextField campoNombre;
    private final JTextField campoDescripcion;

    private Categoria categoriaSeleccionada;

    /**
     * Crea el panel de categorias y carga las categorias registradas.
     *
     * @param usuarioActual usuario que utiliza el panel
     * @param categoriaService servicio para gestionar las categorias
     * @throws IllegalArgumentException si el usuario o el servicio son nulos
     */
    public PanelCategorias(Usuario usuarioActual, CategoriaService categoriaService) {
        if (usuarioActual == null || categoriaService == null) {
            throw new IllegalArgumentException("El usuario autenticado y el servicio son obligatorios.");
        }
        this.usuarioActual = usuarioActual;
        this.categoriaService = categoriaService;
        this.categoriasMostradas = new ArrayList<>();

        this.modeloTabla = crearModeloSoloLectura();
        this.tablaCategorias = new JTable(modeloTabla);
        this.campoNombre = new JTextField();
        this.campoDescripcion = new JTextField();

        inicializarComponentes();
        cargarCategorias();
    }

    private void inicializarComponentes() {
        setLayout(new BorderLayout(ESPACIO_LAYOUT, ESPACIO_LAYOUT));
        setBorder(BorderFactory.createEmptyBorder(MARGEN_PANEL, MARGEN_PANEL, MARGEN_PANEL, MARGEN_PANEL));

        add(crearPanelTabla(), BorderLayout.CENTER);
        add(crearPanelFormulario(), BorderLayout.SOUTH);
    }

    private DefaultTableModel crearModeloSoloLectura() {
        return new DefaultTableModel(COLUMNAS_TABLA, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
    }

    private JScrollPane crearPanelTabla() {
        tablaCategorias.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaCategorias.getSelectionModel().addListSelectionListener(evento -> {
            if (!evento.getValueIsAdjusting()) {
                cargarCategoriaSeleccionada();
            }
        });
        return new JScrollPane(tablaCategorias);
    }

    private JPanel crearPanelFormulario() {
        JPanel contenedor = new JPanel(new BorderLayout(ESPACIO_LAYOUT, ESPACIO_LAYOUT));
        contenedor.setBorder(BorderFactory.createTitledBorder("Datos de la categoria"));

        JPanel campos = new JPanel(new GridLayout(
                FILAS_FORMULARIO, COLUMNAS_FORMULARIO, ESPACIO_LAYOUT, ESPACIO_VERTICAL_CAMPOS));
        campos.add(new JLabel("Nombre:"));
        campos.add(campoNombre);
        campos.add(new JLabel("Descripcion (opcional):"));
        campos.add(campoDescripcion);

        contenedor.add(campos, BorderLayout.CENTER);
        contenedor.add(crearPanelBotones(), BorderLayout.SOUTH);
        return contenedor;
    }

    private JPanel crearPanelBotones() {
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, ESPACIO_BOTONES, 0));
        botones.add(crearBoton("Registrar", evento -> registrarCategoria()));
        botones.add(crearBoton("Guardar cambios", evento -> actualizarCategoria()));
        botones.add(crearBoton("Eliminar", evento -> eliminarCategoria()));
        botones.add(crearBoton("Limpiar", evento -> limpiarFormulario()));
        return botones;
    }

    private JButton crearBoton(String texto, ActionListener accion) {
        JButton boton = new JButton(texto);
        boton.addActionListener(accion);
        return boton;
    }

    private void cargarCategorias() {
        try {
            List<Categoria> resultado = categoriaService.listarCategorias(usuarioActual);
            actualizarTabla(resultado);
        } catch (SecurityException excepcion) {
            mostrarMensajeError(excepcion.getMessage());
        } catch (SQLException excepcion) {
            mostrarMensajeError("No fue posible consultar las categorias en la base de datos.");
        }
    }

    private void actualizarTabla(List<Categoria> categorias) {
        categoriasMostradas.clear();
        categoriasMostradas.addAll(categorias);
        modeloTabla.setRowCount(0);

        for (Categoria categoria : categoriasMostradas) {
            modeloTabla.addRow(new Object[]{
                categoria.getIdCategoria(),
                categoria.getNombre(),
                categoria.getDescripcion()
            });
        }
    }

    private void cargarCategoriaSeleccionada() {
        int fila = tablaCategorias.getSelectedRow();
        if (fila >= 0 && fila < categoriasMostradas.size()) {
            categoriaSeleccionada = categoriasMostradas.get(fila);
            campoNombre.setText(categoriaSeleccionada.getNombre());
            campoDescripcion.setText(categoriaSeleccionada.getDescripcion());
        } else {
            categoriaSeleccionada = null;
        }
    }

    private void registrarCategoria() {
        try {
            categoriaService.registrarCategoria(
                    usuarioActual,
                    campoNombre.getText(),
                    campoDescripcion.getText());
            completarOperacionExitosa("Categoria registrada correctamente.");
        } catch (IllegalArgumentException | SecurityException excepcion) {
            mostrarMensajeError(excepcion.getMessage());
        } catch (SQLException excepcion) {
            mostrarMensajeError("No fue posible registrar la categoria en la base de datos.");
        }
    }

    private void actualizarCategoria() {
        if (categoriaSeleccionada != null) {
            try {
                categoriaService.actualizarCategoria(
                        usuarioActual,
                        categoriaSeleccionada.getIdCategoria(),
                        campoNombre.getText(),
                        campoDescripcion.getText());
                completarOperacionExitosa("Categoria actualizada correctamente.");
            } catch (IllegalArgumentException | SecurityException excepcion) {
                mostrarMensajeError(excepcion.getMessage());
            } catch (SQLException excepcion) {
                mostrarMensajeError("No fue posible actualizar la categoria.");
            }
        } else {
            mostrarMensajeError("Seleccione una categoria de la tabla para modificarla.");
        }
    }

    private void eliminarCategoria() {
        if (categoriaSeleccionada != null) {
            try {
                categoriaService.eliminarCategoria(usuarioActual, categoriaSeleccionada.getIdCategoria());
                completarOperacionExitosa("Categoria eliminada correctamente.");
            } catch (IllegalArgumentException | SecurityException excepcion) {
                mostrarMensajeError(excepcion.getMessage());
            } catch (SQLException excepcion) {
                mostrarMensajeError("No fue posible eliminar la categoria.");
            }
        } else {
            mostrarMensajeError("Seleccione una categoria de la tabla para eliminarla.");
        }
    }

    private void limpiarFormulario() {
        categoriaSeleccionada = null;
        tablaCategorias.clearSelection();
        campoNombre.setText("");
        campoDescripcion.setText("");
    }

    private void completarOperacionExitosa(String mensaje) {
        mostrarMensajeInfo(mensaje);
        limpiarFormulario();
        cargarCategorias();
    }

    private void mostrarMensajeInfo(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, TITULO_DIALOGO, JOptionPane.INFORMATION_MESSAGE);
    }

    private void mostrarMensajeError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, TITULO_DIALOGO, JOptionPane.ERROR_MESSAGE);
    }
}