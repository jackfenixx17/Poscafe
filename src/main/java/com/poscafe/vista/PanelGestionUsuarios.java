package com.poscafe.vista;

import com.poscafe.modelo.RolUsuario;
import com.poscafe.modelo.Usuario;
import com.poscafe.servicio.UsuarioService;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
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
        this.modeloTabla = crearModeloSoloLectura();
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

        add(crearPanelBusqueda(), BorderLayout.NORTH);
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

    private JPanel crearPanelBusqueda() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, ESPACIO_LAYOUT, 0));
        panel.add(new JLabel("Buscar por nombre o correo:"));
        panel.add(campoBusqueda);
        panel.add(crearBoton("Buscar", evento -> cargarUsuarios(campoBusqueda.getText())));
        panel.add(crearBoton("Mostrar todos", evento -> {
            campoBusqueda.setText("");
            cargarUsuarios("");
        }));
        return panel;
    }

    private JScrollPane crearPanelTabla() {
        tablaUsuarios.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaUsuarios.getSelectionModel().addListSelectionListener(evento -> {
            if (!evento.getValueIsAdjusting()) {
                cargarUsuarioSeleccionado();
            }
        });
        return new JScrollPane(tablaUsuarios);
    }

    private JPanel crearPanelFormulario() {
        JPanel contenedor = new JPanel(new BorderLayout(ESPACIO_LAYOUT, ESPACIO_LAYOUT));
        contenedor.setBorder(BorderFactory.createTitledBorder("Datos del usuario"));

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

        contenedor.add(campos, BorderLayout.CENTER);
        contenedor.add(crearPanelBotones(), BorderLayout.SOUTH);
        return contenedor;
    }

    private JPanel crearPanelBotones() {
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, ESPACIO_BOTONES, 0));
        botones.add(crearBoton("Registrar", evento -> registrarUsuario()));
        botones.add(crearBoton("Guardar cambios", evento -> actualizarUsuario()));
        botones.add(crearBoton("Cambiar contrasena", evento -> cambiarContrasena()));
        botones.add(crearBoton("Desactivar", evento -> desactivarUsuario()));
        botones.add(crearBoton("Activar", evento -> activarUsuario()));
        botones.add(crearBoton("Limpiar", evento -> limpiarFormulario()));
        return botones;
    }

    private JButton crearBoton(String texto, ActionListener accion) {
        JButton boton = new JButton(texto);
        boton.addActionListener(accion);
        return boton;
    }

    private void cargarUsuarios(String criterio) {
        try {
            List<Usuario> resultado = criterio == null || criterio.isBlank()
                    ? usuarioService.listarUsuarios(usuarioActual)
                    : usuarioService.buscarUsuarios(usuarioActual, criterio);
            actualizarTabla(resultado);
        } catch (SecurityException excepcion) {
            mostrarMensajeError(excepcion.getMessage());
        } catch (SQLException excepcion) {
            mostrarMensajeError("No fue posible consultar los usuarios en la base de datos.");
        }
    }

    private void actualizarTabla(List<Usuario> usuarios) {
        usuariosMostrados.clear();
        usuariosMostrados.addAll(usuarios);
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
    }

    private void cargarUsuarioSeleccionado() {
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
            completarOperacionExitosa("Usuario registrado correctamente.");
        } catch (IllegalArgumentException | SecurityException excepcion) {
            mostrarMensajeError(excepcion.getMessage());
        } catch (SQLException excepcion) {
            mostrarMensajeError("No fue posible registrar el usuario en la base de datos.");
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
                completarOperacionExitosa("Datos del usuario actualizados correctamente.");
            } catch (IllegalArgumentException | SecurityException excepcion) {
                mostrarMensajeError(excepcion.getMessage());
            } catch (SQLException excepcion) {
                mostrarMensajeError("No fue posible actualizar los datos del usuario.");
            }
        } else {
            mostrarMensajeError("Seleccione un usuario de la tabla para modificarlo.");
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
                mostrarMensajeInfo("Contrasena actualizada correctamente.");
                campoContrasena.setText("");
            } catch (IllegalArgumentException | SecurityException excepcion) {
                mostrarMensajeError(excepcion.getMessage());
            } catch (SQLException excepcion) {
                mostrarMensajeError("No fue posible actualizar la contrasena del usuario.");
            } finally {
                Arrays.fill(caracteres, '\0');
            }
        } else {
            mostrarMensajeError("Seleccione un usuario de la tabla para cambiar su contrasena.");
        }
    }

    private void desactivarUsuario() {
        if (usuarioSeleccionado != null) {
            try {
                usuarioService.desactivarUsuario(usuarioActual, usuarioSeleccionado.getIdUsuario());
                completarOperacionExitosa("Usuario desactivado correctamente.");
            } catch (IllegalArgumentException | SecurityException excepcion) {
                mostrarMensajeError(excepcion.getMessage());
            } catch (SQLException excepcion) {
                mostrarMensajeError("No fue posible desactivar la cuenta del usuario.");
            }
        } else {
            mostrarMensajeError("Seleccione un usuario de la tabla para desactivarlo.");
        }
    }

    private void activarUsuario() {
        if (usuarioSeleccionado != null) {
            try {
                usuarioService.activarUsuario(usuarioActual, usuarioSeleccionado.getIdUsuario());
                completarOperacionExitosa("Usuario reactivado correctamente.");
            } catch (IllegalArgumentException | SecurityException excepcion) {
                mostrarMensajeError(excepcion.getMessage());
            } catch (SQLException excepcion) {
                mostrarMensajeError("No fue posible reactivar la cuenta del usuario.");
            }
        } else {
            mostrarMensajeError("Seleccione un usuario de la tabla para activarlo.");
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

    private void completarOperacionExitosa(String mensaje) {
        mostrarMensajeInfo(mensaje);
        limpiarFormulario();
        cargarUsuarios(campoBusqueda.getText());
    }

    private void mostrarMensajeInfo(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Gestion de usuarios", JOptionPane.INFORMATION_MESSAGE);
    }

    private void mostrarMensajeError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Gestion de usuarios", JOptionPane.ERROR_MESSAGE);
    }
}