package com.poscafe.vista;

import com.poscafe.modelo.Categoria;
import com.poscafe.modelo.Usuario;
import com.poscafe.servicio.CategoriaService;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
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

        this.modeloTabla = new DefaultTableModel(new String[]{"ID", "Nombre", "Descripcion"}, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        this.tablaCategorias = new JTable(modeloTabla);
        this.campoNombre = new JTextField();
        this.campoDescripcion = new JTextField();

        inicializarComponentes();
        cargarCategorias();
    }

    private void inicializarComponentes() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        tablaCategorias.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaCategorias.getSelectionModel().addListSelectionListener(evento -> {
            if (!evento.getValueIsAdjusting()) {
                int fila = tablaCategorias.getSelectedRow();
                if (fila >= 0 && fila < categoriasMostradas.size()) {
                    categoriaSeleccionada = categoriasMostradas.get(fila);
                    campoNombre.setText(categoriaSeleccionada.getNombre());
                    campoDescripcion.setText(categoriaSeleccionada.getDescripcion());
                } else {
                    categoriaSeleccionada = null;
                }
            }
        });
        JScrollPane panelTabla = new JScrollPane(tablaCategorias);

        JPanel contenedorFormulario = new JPanel(new BorderLayout(10, 10));
        contenedorFormulario.setBorder(BorderFactory.createTitledBorder("Datos de la categoria"));

        JPanel campos = new JPanel(new GridLayout(2, 2, 10, 6));
        campos.add(new JLabel("Nombre:"));
        campos.add(campoNombre);
        campos.add(new JLabel("Descripcion (opcional):"));
        campos.add(campoDescripcion);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton botonRegistrar = new JButton("Registrar");
        JButton botonGuardar = new JButton("Guardar cambios");
        JButton botonEliminar = new JButton("Eliminar");
        JButton botonLimpiar = new JButton("Limpiar");

        botonRegistrar.addActionListener(evento -> registrarCategoria());
        botonGuardar.addActionListener(evento -> actualizarCategoria());
        botonEliminar.addActionListener(evento -> eliminarCategoria());
        botonLimpiar.addActionListener(evento -> limpiarFormulario());

        botones.add(botonRegistrar);
        botones.add(botonGuardar);
        botones.add(botonEliminar);
        botones.add(botonLimpiar);

        contenedorFormulario.add(campos, BorderLayout.CENTER);
        contenedorFormulario.add(botones, BorderLayout.SOUTH);

        add(panelTabla, BorderLayout.CENTER);
        add(contenedorFormulario, BorderLayout.SOUTH);
    }

    private void cargarCategorias() {
        try {
            List<Categoria> resultado = categoriaService.listarCategorias(usuarioActual);
            categoriasMostradas.clear();
            categoriasMostradas.addAll(resultado);
            modeloTabla.setRowCount(0);

            for (Categoria categoria : categoriasMostradas) {
                modeloTabla.addRow(new Object[]{
                    categoria.getIdCategoria(),
                    categoria.getNombre(),
                    categoria.getDescripcion()
                });
            }
        } catch (SecurityException excepcion) {
            JOptionPane.showMessageDialog(this, excepcion.getMessage(), "Gestion de categorias", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException excepcion) {
            JOptionPane.showMessageDialog(
                    this,
                    "No fue posible consultar las categorias en la base de datos.",
                    "Gestion de categorias",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void registrarCategoria() {
        try {
            categoriaService.registrarCategoria(
                    usuarioActual,
                    campoNombre.getText(),
                    campoDescripcion.getText());
            JOptionPane.showMessageDialog(this, "Categoria registrada correctamente.", "Gestion de categorias", JOptionPane.INFORMATION_MESSAGE);
            limpiarFormulario();
            cargarCategorias();
        } catch (IllegalArgumentException | SecurityException excepcion) {
            JOptionPane.showMessageDialog(this, excepcion.getMessage(), "Gestion de categorias", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException excepcion) {
            JOptionPane.showMessageDialog(
                    this,
                    "No fue posible registrar la categoria en la base de datos.",
                    "Gestion de categorias",
                    JOptionPane.ERROR_MESSAGE);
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
                JOptionPane.showMessageDialog(this, "Categoria actualizada correctamente.", "Gestion de categorias", JOptionPane.INFORMATION_MESSAGE);
                limpiarFormulario();
                cargarCategorias();
            } catch (IllegalArgumentException | SecurityException excepcion) {
                JOptionPane.showMessageDialog(this, excepcion.getMessage(), "Gestion de categorias", JOptionPane.ERROR_MESSAGE);
            } catch (SQLException excepcion) {
                JOptionPane.showMessageDialog(
                        this,
                        "No fue posible actualizar la categoria.",
                        "Gestion de categorias",
                        JOptionPane.ERROR_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(this, "Seleccione una categoria de la tabla para modificarla.", "Gestion de categorias", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eliminarCategoria() {
        if (categoriaSeleccionada != null) {
            try {
                categoriaService.eliminarCategoria(usuarioActual, categoriaSeleccionada.getIdCategoria());
                JOptionPane.showMessageDialog(this, "Categoria eliminada correctamente.", "Gestion de categorias", JOptionPane.INFORMATION_MESSAGE);
                limpiarFormulario();
                cargarCategorias();
            } catch (IllegalArgumentException | SecurityException excepcion) {
                JOptionPane.showMessageDialog(this, excepcion.getMessage(), "Gestion de categorias", JOptionPane.ERROR_MESSAGE);
            } catch (SQLException excepcion) {
                JOptionPane.showMessageDialog(
                        this,
                        "No fue posible eliminar la categoria.",
                        "Gestion de categorias",
                        JOptionPane.ERROR_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(this, "Seleccione una categoria de la tabla para eliminarla.", "Gestion de categorias", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void limpiarFormulario() {
        categoriaSeleccionada = null;
        tablaCategorias.clearSelection();
        campoNombre.setText("");
        campoDescripcion.setText("");
    }
}