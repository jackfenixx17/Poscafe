package com.poscafe.vista;

import com.poscafe.modelo.RolUsuario;
import com.poscafe.modelo.Usuario;
import com.poscafe.servicio.UsuarioService;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/**
 * Panel grafico para registrar, consultar, modificar y desactivar usuarios (RF-02).
 */
public class PanelGestionUsuarios extends JPanel {
    private static final int MARGEN_PANEL = 12;
    private static final int ESPACIO_LAYOUT = 10;
    private static final int ESPACIO_VERTICAL_CAMPOS = 6;
    private static final int ESPACIO_BOTONES = 8;
    private static final int ANCHO_CAMPO_BUSQUEDA = 22;
    private static final int FILAS_FORMULARIO = 4;
    private static final int COLUMNAS_FORMULARIO = 2;
    private static final String[] COLUMNAS_TABLA = {"ID", "Nombre", "Correo", "Rol", "Estado"};

    private final Usuario usuarioActual;
    private final UsuarioService usuarioService;
    private final List<Usuario> usuariosMostrados;

    private final JTextField campoBusqueda;
    private final DefaultTableModel modeloTabla;
    private final JTable tablaUsuarios;
    private final JTextField campoNombre;
    private final JTextField campoCorreo;
    private final JPasswordField campoContrasena;
    private final JComboBox<RolUsuario> selectorRol;

    private Usuario usuarioSeleccionado;

    public PanelGestionUsuarios(Usuario usuarioActual, UsuarioService usuarioService) {
        if (usuarioActual == null || usuarioService == null) {
            throw new IllegalArgumentException("El usuario autenticado y el servicio son obligatorios.");
        }
        this.usuarioActual = usuarioActual;
        this.usuarioService = usuarioService;
        this.usuariosMostrados = new ArrayList<>();

        this.campoBusqueda = new JTextField(ANCHO_CAMPO_BUSQUEDA);
        this.modeloTabla = new DefaultTableModel(COLUMNAS_TABLA, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        this.tablaUsuarios = new JTable(modeloTabla);
        this.campoNombre = new JTextField();
        this.campoCorreo = new JTextField();
        this.campoContrasena = new JPasswordField();
        this.selectorRol = new JComboBox<>(RolUsuario.values());

        inicializarComponentes();
        cargarUsuarios("");
    }

    private void inicializarComponentes() {
        setLayout(new BorderLayout(ESPACIO_LAYOUT, ESPACIO_LAYOUT));
        setBorder(BorderFactory.createEmptyBorder(MARGEN_PANEL, MARGEN_PANEL, MARGEN_PANEL, MARGEN_PANEL));

        // Panel de busqueda
        JPanel panelBusqueda = new JPanel(new FlowLayout(FlowLayout.LEFT, ESPACIO_LAYOUT, 0));
        JButton botonBuscar = new JButton("Buscar");
        JButton botonTodos = new JButton("Mostrar todos");
        botonBuscar.addActionListener(evento -> cargarUsuarios(campoBusqueda.getText()));
        botonTodos.addActionListener(evento -> {
            campoBusqueda.setText("");
            cargarUsuarios("");
        });
        panelBusqueda.add(new JLabel("Buscar por nombre o correo:"));
        panelBusqueda.add(campoBusqueda);
        panelBusqueda.add(botonBuscar);
        panelBusqueda.add(botonTodos);

        // Tabla de usuarios
        tablaUsuarios.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaUsuarios.getSelectionModel().addListSelectionListener(evento -> {
            if (!evento.getValueIsAdjusting()) {
                int fila = tablaUsuarios.getSelectedRow();
                if (fila >= 0 && fila < usuariosMostrados.size()) {
                    usuarioSeleccionado = usuariosMostrados.get(fila);
                    campoNombre.setText(usuarioSeleccionado.getNombre());
                    campoCorreo.setText(usuarioSeleccionado.getCorreoTexto());
                    selectorRol.setSelectedItem(usuarioSeleccionado.getRol());
                    campoContrasena.setText("");
                } else {
                    usuarioSeleccionado = null;
                }
            }
        });
        JScrollPane panelTabla = new JScrollPane(tablaUsuarios);

        // Formulario y botones
        JPanel contenedorFormulario = new JPanel(new BorderLayout(ESPACIO_LAYOUT, ESPACIO_LAYOUT));
        contenedorFormulario.setBorder(BorderFactory.createTitledBorder("Datos del usuario"));

        JPanel campos = new JPanel(new GridLayout(
                FILAS_FORMULARIO, COLUMNAS_FORMULARIO, ESPACIO_LAYOUT, ESPACIO_VERTICAL_CAMPOS));
        campos.add(new JLabel("Nombre completo:"));
        campos.add(campoNombre);
        campos.add(new JLabel("Correo electronico:"));
        campos.add(campoCorreo);
        campos.add(new JLabel("Contrasena (alta o cambio):"));
        campos.add(campoContrasena);
        campos.add(new JLabel("Rol:"));
        campos.add(selectorRol);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, ESPACIO_BOTONES, 0));
        JButton botonRegistrar = new JButton("Registrar");
        JButton botonGuardar = new JButton("Guardar cambios");
        JButton botonContrasena = new JButton("Cambiar contrasena");
        JButton botonDesactivar = new JButton("Desactivar");
        JButton botonActivar = new JButton("Activar");
        JButton botonLimpiar = new JButton("Limpiar");

        botonRegistrar.addActionListener(evento -> registrarUsuario());
        botonGuardar.addActionListener(evento -> actualizarUsuario());
        botonContrasena.addActionListener(evento -> cambiarContrasena());
        botonDesactivar.addActionListener(evento -> desactivarUsuario());
        botonActivar.addActionListener(evento -> activarUsuario());
        botonLimpiar.addActionListener(evento -> limpiarFormulario());

        botones.add(botonRegistrar);
        botones.add(botonGuardar);
        botones.add(botonContrasena);
        botones.add(botonDesactivar);
        botones.add(botonActivar);
        botones.add(botonLimpiar);

        contenedorFormulario.add(campos, BorderLayout.CENTER);
        contenedorFormulario.add(botones, BorderLayout.SOUTH);

        add(panelBusqueda, BorderLayout.NORTH);
        add(panelTabla, BorderLayout.CENTER);
        add(contenedorFormulario, BorderLayout.SOUTH);
    }

    private void cargarUsuarios(String criterio) {
        try {
            List<Usuario> resultado;
            if (criterio == null || criterio.isBlank()) {
                resultado = usuarioService.listarUsuarios(usuarioActual);
            } else {
                resultado = usuarioService.buscarUsuarios(usuarioActual, criterio);
            }
            usuariosMostrados.clear();
            usuariosMostrados.addAll(resultado);
            modeloTabla.setRowCount(0);

            for (Usuario usuario : usuariosMostrados) {
                String estado = usuario.isActivo() ? "Activo" : "Inactivo";
                modeloTabla.addRow(new Object[]{
                    usuario.getIdUsuario(),
                    usuario.getNombre(),
                    usuario.getCorreoTexto(),
                    usuario.getRol().getNombreBD(),
                    estado
                });
            }
        } catch (SecurityException excepcion) {
            JOptionPane.showMessageDialog(this, excepcion.getMessage(), "Gestion de usuarios", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException excepcion) {
            JOptionPane.showMessageDialog(
                    this,
                    "No fue posible consultar los usuarios en la base de datos.",
                    "Gestion de usuarios",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void registrarUsuario() {
        char[] caracteres = campoContrasena.getPassword();
        try {
            RolUsuario rol = (RolUsuario) selectorRol.getSelectedItem();
            usuarioService.registrarUsuario(
                    usuarioActual,
                    campoNombre.getText(),
                    campoCorreo.getText(),
                    new String(caracteres),
                    rol);
            JOptionPane.showMessageDialog(this, "Usuario registrado correctamente.", "Gestion de usuarios", JOptionPane.INFORMATION_MESSAGE);
            limpiarFormulario();
            cargarUsuarios(campoBusqueda.getText());
        } catch (IllegalArgumentException | SecurityException excepcion) {
            JOptionPane.showMessageDialog(this, excepcion.getMessage(), "Gestion de usuarios", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException excepcion) {
            JOptionPane.showMessageDialog(
                    this,
                    "No fue posible registrar el usuario en la base de datos.",
                    "Gestion de usuarios",
                    JOptionPane.ERROR_MESSAGE);
        } finally {
            Arrays.fill(caracteres, '\0');
        }
    }

    private void actualizarUsuario() {
        if (usuarioSeleccionado != null) {
            try {
                RolUsuario rol = (RolUsuario) selectorRol.getSelectedItem();
                usuarioService.actualizarDatosUsuario(
                        usuarioActual,
                        usuarioSeleccionado.getIdUsuario(),
                        campoNombre.getText(),
                        campoCorreo.getText(),
                        rol);
                JOptionPane.showMessageDialog(this, "Datos del usuario actualizados correctamente.", "Gestion de usuarios", JOptionPane.INFORMATION_MESSAGE);
                limpiarFormulario();
                cargarUsuarios(campoBusqueda.getText());
            } catch (IllegalArgumentException | SecurityException excepcion) {
                JOptionPane.showMessageDialog(this, excepcion.getMessage(), "Gestion de usuarios", JOptionPane.ERROR_MESSAGE);
            } catch (SQLException excepcion) {
                JOptionPane.showMessageDialog(
                        this,
                        "No fue posible actualizar los datos del usuario.",
                        "Gestion de usuarios",
                        JOptionPane.ERROR_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(this, "Seleccione un usuario de la tabla para modificarlo.", "Gestion de usuarios", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cambiarContrasena() {
        if (usuarioSeleccionado != null) {
            char[] caracteres = campoContrasena.getPassword();
            try {
                usuarioService.cambiarContrasena(
                        usuarioActual,
                        usuarioSeleccionado.getIdUsuario(),
                        new String(caracteres));
                JOptionPane.showMessageDialog(this, "Contrasena actualizada correctamente.", "Gestion de usuarios", JOptionPane.INFORMATION_MESSAGE);
                campoContrasena.setText("");
            } catch (IllegalArgumentException | SecurityException excepcion) {
                JOptionPane.showMessageDialog(this, excepcion.getMessage(), "Gestion de usuarios", JOptionPane.ERROR_MESSAGE);
            } catch (SQLException excepcion) {
                JOptionPane.showMessageDialog(
                        this,
                        "No fue posible actualizar la contrasena del usuario.",
                        "Gestion de usuarios",
                        JOptionPane.ERROR_MESSAGE);
            } finally {
                Arrays.fill(caracteres, '\0');
            }
        } else {
            JOptionPane.showMessageDialog(this, "Seleccione un usuario de la tabla para cambiar su contrasena.", "Gestion de usuarios", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void desactivarUsuario() {
        if (usuarioSeleccionado != null) {
            try {
                usuarioService.desactivarUsuario(usuarioActual, usuarioSeleccionado.getIdUsuario());
                JOptionPane.showMessageDialog(this, "Usuario desactivado correctamente.", "Gestion de usuarios", JOptionPane.INFORMATION_MESSAGE);
                limpiarFormulario();
                cargarUsuarios(campoBusqueda.getText());
            } catch (IllegalArgumentException | SecurityException excepcion) {
                JOptionPane.showMessageDialog(this, excepcion.getMessage(), "Gestion de usuarios", JOptionPane.ERROR_MESSAGE);
            } catch (SQLException excepcion) {
                JOptionPane.showMessageDialog(
                        this,
                        "No fue posible desactivar la cuenta del usuario.",
                        "Gestion de usuarios",
                        JOptionPane.ERROR_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(this, "Seleccione un usuario de la tabla para desactivarlo.", "Gestion de usuarios", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void activarUsuario() {
        if (usuarioSeleccionado != null) {
            try {
                usuarioService.activarUsuario(usuarioActual, usuarioSeleccionado.getIdUsuario());
                JOptionPane.showMessageDialog(this, "Usuario reactivado correctamente.", "Gestion de usuarios", JOptionPane.INFORMATION_MESSAGE);
                limpiarFormulario();
                cargarUsuarios(campoBusqueda.getText());
            } catch (IllegalArgumentException | SecurityException excepcion) {
                JOptionPane.showMessageDialog(this, excepcion.getMessage(), "Gestion de usuarios", JOptionPane.ERROR_MESSAGE);
            } catch (SQLException excepcion) {
                JOptionPane.showMessageDialog(
                        this,
                        "No fue posible reactivar la cuenta del usuario.",
                        "Gestion de usuarios",
                        JOptionPane.ERROR_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(this, "Seleccione un usuario de la tabla para activarlo.", "Gestion de usuarios", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void limpiarFormulario() {
        usuarioSeleccionado = null;
        tablaUsuarios.clearSelection();
        campoNombre.setText("");
        campoCorreo.setText("");
        campoContrasena.setText("");
        selectorRol.setSelectedIndex(0);
    }
}