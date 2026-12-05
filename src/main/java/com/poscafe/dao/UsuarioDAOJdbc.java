package com.poscafe.dao;

import com.poscafe.config.ConexionBD;
import com.poscafe.modelo.CorreoElectronico;
import com.poscafe.modelo.RolUsuario;
import com.poscafe.modelo.Usuario;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementacion JDBC de {@link UsuarioDAO} para la base de datos MySQL de PosCafe.
 */
public class UsuarioDAOJdbc implements UsuarioDAO {
    private static final int ESTADO_ACTIVO = 1;
    private static final int ESTADO_INACTIVO = 0;

    private static final String SELECT_BASE =
            "SELECT u.id_usuario, u.nombre, u.correo, u.contrasena_hash, "
                    + "r.nombre AS nombre_rol, u.activo, u.fecha_registro "
                    + "FROM usuarios u "
                    + "INNER JOIN roles r ON r.id_rol = u.id_rol ";

    private static final String SQL_BUSCAR_POR_CORREO =
            SELECT_BASE + "WHERE u.correo = ?";

    private static final String SQL_BUSCAR_POR_ID =
            SELECT_BASE + "WHERE u.id_usuario = ?";

    private static final String SQL_LISTAR_TODOS =
            SELECT_BASE + "ORDER BY u.nombre ASC";

    private static final String SQL_BUSCAR_POR_TEXTO =
            SELECT_BASE + "WHERE u.nombre LIKE ? OR u.correo LIKE ? ORDER BY u.nombre ASC";

    private static final String SQL_BUSCAR_ID_ROL =
            "SELECT id_rol FROM roles WHERE nombre = ?";

    private static final String SQL_INSERTAR_USUARIO =
            "INSERT INTO usuarios (nombre, correo, contrasena_hash, id_rol, activo) "
                    + "VALUES (?, ?, ?, ?, ?)";

    private static final String SQL_ACTUALIZAR_DATOS =
            "UPDATE usuarios SET nombre = ?, correo = ?, id_rol = ? WHERE id_usuario = ?";

    private static final String SQL_ACTUALIZAR_CONTRASENA =
            "UPDATE usuarios SET contrasena_hash = ? WHERE id_usuario = ?";

    private static final String SQL_ACTUALIZAR_ESTADO =
            "UPDATE usuarios SET activo = ? WHERE id_usuario = ?";

    private final ConexionBD conexionBD;

    /**
     * Crea el DAO con el proveedor de conexiones indicado.
     *
     * @param conexionBD proveedor de conexiones JDBC hacia MySQL
     * @throws IllegalArgumentException si {@code conexionBD} es nulo
     */
    public UsuarioDAOJdbc(ConexionBD conexionBD) {
        if (conexionBD == null) {
            throw new IllegalArgumentException("La conexion de base de datos es obligatoria.");
        }
        this.conexionBD = conexionBD;
    }

    @Override
    public Optional<Usuario> buscarPorCorreo(CorreoElectronico correo) throws SQLException {
        if (correo == null) {
            throw new IllegalArgumentException("El correo electronico es obligatorio.");
        }

        try (Connection conexion = conexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_BUSCAR_POR_CORREO)) {
            sentencia.setString(1, correo.getValor());
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    return Optional.of(mapearUsuario(resultado));
                }
                return Optional.empty();
            }
        }
    }

    @Override
    public Optional<Usuario> buscarPorId(int idUsuario) throws SQLException {
        if (idUsuario <= 0) {
            throw new IllegalArgumentException("El identificador del usuario debe ser mayor que cero.");
        }

        try (Connection conexion = conexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_BUSCAR_POR_ID)) {
            sentencia.setInt(1, idUsuario);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    return Optional.of(mapearUsuario(resultado));
                }
                return Optional.empty();
            }
        }
    }

    @Override
    public List<Usuario> listarTodos() throws SQLException {
        List<Usuario> usuarios = new ArrayList<>();

        try (Connection conexion = conexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_LISTAR_TODOS);
             ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                usuarios.add(mapearUsuario(resultado));
            }
        }
        return usuarios;
    }

    @Override
    public List<Usuario> buscarPorTexto(String criterio) throws SQLException {
        if (criterio == null || criterio.isBlank()) {
            return listarTodos();
        }

        String patron = "%" + criterio.trim() + "%";
        List<Usuario> usuarios = new ArrayList<>();

        try (Connection conexion = conexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_BUSCAR_POR_TEXTO)) {
            sentencia.setString(1, patron);
            sentencia.setString(2, patron);
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    usuarios.add(mapearUsuario(resultado));
                }
            }
        }
        return usuarios;
    }

    @Override
    public Usuario registrar(Usuario usuario) throws SQLException {
        if (usuario == null) {
            throw new IllegalArgumentException("El usuario a registrar es obligatorio.");
        }

        try (Connection conexion = conexionBD.obtenerConexion()) {
            int idRol = obtenerIdRol(conexion, usuario.getRol());
            int estadoNumerico = usuario.isActivo() ? ESTADO_ACTIVO : ESTADO_INACTIVO;

            try (PreparedStatement sentencia = conexion.prepareStatement(
                    SQL_INSERTAR_USUARIO, Statement.RETURN_GENERATED_KEYS)) {
                sentencia.setString(1, usuario.getNombre());
                sentencia.setString(2, usuario.getCorreoTexto());
                sentencia.setString(3, usuario.getContrasenaHash());
                sentencia.setInt(4, idRol);
                sentencia.setInt(5, estadoNumerico);
                sentencia.executeUpdate();

                try (ResultSet llaves = sentencia.getGeneratedKeys()) {
                    if (llaves.next()) {
                        usuario.setIdUsuario(llaves.getInt(1));
                    }
                }
            }
        }
        return usuario;
    }

    @Override
    public boolean actualizarDatos(Usuario usuario) throws SQLException {
        if (usuario == null || usuario.getIdUsuario() <= 0) {
            throw new IllegalArgumentException("El usuario a actualizar debe tener un identificador valido.");
        }

        try (Connection conexion = conexionBD.obtenerConexion()) {
            int idRol = obtenerIdRol(conexion, usuario.getRol());

            try (PreparedStatement sentencia = conexion.prepareStatement(SQL_ACTUALIZAR_DATOS)) {
                sentencia.setString(1, usuario.getNombre());
                sentencia.setString(2, usuario.getCorreoTexto());
                sentencia.setInt(3, idRol);
                sentencia.setInt(4, usuario.getIdUsuario());
                return sentencia.executeUpdate() > 0;
            }
        }
    }

    @Override
    public boolean actualizarContrasena(int idUsuario, String contrasenaHash) throws SQLException {
        if (idUsuario <= 0) {
            throw new IllegalArgumentException("El identificador del usuario debe ser mayor que cero.");
        }
        if (contrasenaHash == null || contrasenaHash.isBlank()) {
            throw new IllegalArgumentException("El hash de contrasena es obligatorio.");
        }

        try (Connection conexion = conexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_ACTUALIZAR_CONTRASENA)) {
            sentencia.setString(1, contrasenaHash);
            sentencia.setInt(2, idUsuario);
            return sentencia.executeUpdate() > 0;
        }
    }

    @Override
    public boolean activar(int idUsuario) throws SQLException {
        return cambiarEstadoNumerico(idUsuario, ESTADO_ACTIVO);
    }

    @Override
    public boolean desactivar(int idUsuario) throws SQLException {
        return cambiarEstadoNumerico(idUsuario, ESTADO_INACTIVO);
    }

    private boolean cambiarEstadoNumerico(int idUsuario, int nuevoEstado) throws SQLException {
        if (idUsuario <= 0) {
            throw new IllegalArgumentException("El identificador del usuario debe ser mayor que cero.");
        }

        try (Connection conexion = conexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_ACTUALIZAR_ESTADO)) {
            sentencia.setInt(1, nuevoEstado);
            sentencia.setInt(2, idUsuario);
            return sentencia.executeUpdate() > 0;
        }
    }

    private int obtenerIdRol(Connection conexion, RolUsuario rol) throws SQLException {
        try (PreparedStatement sentencia = conexion.prepareStatement(SQL_BUSCAR_ID_ROL)) {
            sentencia.setString(1, rol.getNombreBD());
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    return resultado.getInt("id_rol");
                }
                throw new SQLException("No existe el rol en el catalogo de la base de datos: " + rol.getNombreBD());
            }
        }
    }

    private Usuario mapearUsuario(ResultSet resultado) throws SQLException {
        int idUsuario = resultado.getInt("id_usuario");
        String nombre = resultado.getString("nombre");
        CorreoElectronico correo = new CorreoElectronico(resultado.getString("correo"));
        String contrasenaHash = resultado.getString("contrasena_hash");
        RolUsuario rol = RolUsuario.desdeNombre(resultado.getString("nombre_rol"));
        boolean activo = resultado.getInt("activo") == ESTADO_ACTIVO;
        Timestamp marcaTiempo = resultado.getTimestamp("fecha_registro");
        LocalDateTime fechaRegistro = marcaTiempo != null ? marcaTiempo.toLocalDateTime() : null;

        return new Usuario(idUsuario, nombre, correo, contrasenaHash, rol, activo, fechaRegistro);
    }
}