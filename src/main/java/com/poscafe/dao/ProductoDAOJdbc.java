package com.poscafe.dao;

import com.poscafe.config.ConexionBD;
import com.poscafe.modelo.Producto;
import com.poscafe.modelo.TipoMovimiento;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementacion JDBC de {@link ProductoDAO} para operar sobre productos e inventario en MySQL.
 */
public class ProductoDAOJdbc implements ProductoDAO {
    private final ConexionBD conexionBD;

    /**
     * Crea el DAO de productos utilizando la conexión a la base de datos.
     *
     * @param conexionBD proveedor de conexiones hacia MySQL
     * @throws IllegalArgumentException si {@code conexionBD} es nulo
     */
    public ProductoDAOJdbc(ConexionBD conexionBD) {
        if (conexionBD == null) {
            throw new IllegalArgumentException("La conexion a la base de datos es obligatoria.");
        }
        this.conexionBD = conexionBD;
    }

    @Override
    public List<Producto> listarTodos() throws SQLException {
        String sql = "SELECT p.id_producto, p.nombre, p.descripcion, p.precio, p.existencias, "
                + "p.existencias_minimas, p.id_categoria, c.nombre AS nombre_categoria, p.activo "
                + "FROM productos p INNER JOIN categorias c ON p.id_categoria = c.id_categoria "
                + "ORDER BY p.nombre ASC";
        List<Producto> productos = new ArrayList<>();

        try (Connection conexion = conexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                Producto producto = new Producto(
                        resultado.getInt("id_producto"),
                        resultado.getString("nombre"),
                        resultado.getString("descripcion"),
                        resultado.getBigDecimal("precio"),
                        resultado.getInt("existencias"),
                        resultado.getInt("existencias_minimas"),
                        resultado.getInt("id_categoria"),
                        resultado.getString("nombre_categoria"),
                        resultado.getBoolean("activo"));
                productos.add(producto);
            }
        }
        return productos;
    }

    @Override
    public List<Producto> buscarPorTexto(String criterio) throws SQLException {
        String sql = "SELECT p.id_producto, p.nombre, p.descripcion, p.precio, p.existencias, "
                + "p.existencias_minimas, p.id_categoria, c.nombre AS nombre_categoria, p.activo "
                + "FROM productos p INNER JOIN categorias c ON p.id_categoria = c.id_categoria "
                + "WHERE LOWER(p.nombre) LIKE LOWER(?) OR LOWER(c.nombre) LIKE LOWER(?) "
                + "ORDER BY p.nombre ASC";
        List<Producto> productos = new ArrayList<>();
        String patron = "%" + criterio.trim() + "%";

        try (Connection conexion = conexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, patron);
            sentencia.setString(2, patron);
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    Producto producto = new Producto(
                            resultado.getInt("id_producto"),
                            resultado.getString("nombre"),
                            resultado.getString("descripcion"),
                            resultado.getBigDecimal("precio"),
                            resultado.getInt("existencias"),
                            resultado.getInt("existencias_minimas"),
                            resultado.getInt("id_categoria"),
                            resultado.getString("nombre_categoria"),
                            resultado.getBoolean("activo"));
                    productos.add(producto);
                }
            }
        }
        return productos;
    }

    @Override
    public Optional<Producto> buscarPorId(int idProducto) throws SQLException {
        String sql = "SELECT p.id_producto, p.nombre, p.descripcion, p.precio, p.existencias, "
                + "p.existencias_minimas, p.id_categoria, c.nombre AS nombre_categoria, p.activo "
                + "FROM productos p INNER JOIN categorias c ON p.id_categoria = c.id_categoria "
                + "WHERE p.id_producto = ?";

        try (Connection conexion = conexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, idProducto);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    Producto producto = new Producto(
                            resultado.getInt("id_producto"),
                            resultado.getString("nombre"),
                            resultado.getString("descripcion"),
                            resultado.getBigDecimal("precio"),
                            resultado.getInt("existencias"),
                            resultado.getInt("existencias_minimas"),
                            resultado.getInt("id_categoria"),
                            resultado.getString("nombre_categoria"),
                            resultado.getBoolean("activo"));
                    return Optional.of(producto);
                }
            }
        }
        return Optional.empty();
    }

    @Override
    public Optional<Producto> buscarPorNombre(String nombre) throws SQLException {
        String sql = "SELECT p.id_producto, p.nombre, p.descripcion, p.precio, p.existencias, "
                + "p.existencias_minimas, p.id_categoria, c.nombre AS nombre_categoria, p.activo "
                + "FROM productos p INNER JOIN categorias c ON p.id_categoria = c.id_categoria "
                + "WHERE LOWER(p.nombre) = LOWER(?)";

        try (Connection conexion = conexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, nombre.trim());
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    Producto producto = new Producto(
                            resultado.getInt("id_producto"),
                            resultado.getString("nombre"),
                            resultado.getString("descripcion"),
                            resultado.getBigDecimal("precio"),
                            resultado.getInt("existencias"),
                            resultado.getInt("existencias_minimas"),
                            resultado.getInt("id_categoria"),
                            resultado.getString("nombre_categoria"),
                            resultado.getBoolean("activo"));
                    return Optional.of(producto);
                }
            }
        }
        return Optional.empty();
    }

    @Override
    public Producto registrar(Producto producto) throws SQLException {
        String sql = "INSERT INTO productos (nombre, descripcion, precio, existencias, "
                + "existencias_minimas, id_categoria, activo) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conexion = conexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            sentencia.setString(1, producto.getNombre());
            sentencia.setString(2, producto.getDescripcion().isEmpty() ? null : producto.getDescripcion());
            sentencia.setBigDecimal(3, producto.getPrecio());
            sentencia.setInt(4, producto.getExistencias());
            sentencia.setInt(5, producto.getExistenciasMinimas());
            sentencia.setInt(6, producto.getIdCategoria());
            sentencia.setBoolean(7, producto.isActivo());
            sentencia.executeUpdate();

            try (ResultSet llaves = sentencia.getGeneratedKeys()) {
                if (llaves.next()) {
                    producto.setIdProducto(llaves.getInt(1));
                }
            }
        }
        return producto;
    }

    @Override
    public boolean actualizarDatos(Producto producto) throws SQLException {
        String sql = "UPDATE productos SET nombre = ?, descripcion = ?, precio = ?, "
                + "existencias_minimas = ?, id_categoria = ? WHERE id_producto = ?";

        try (Connection conexion = conexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, producto.getNombre());
            sentencia.setString(2, producto.getDescripcion().isEmpty() ? null : producto.getDescripcion());
            sentencia.setBigDecimal(3, producto.getPrecio());
            sentencia.setInt(4, producto.getExistenciasMinimas());
            sentencia.setInt(5, producto.getIdCategoria());
            sentencia.setInt(6, producto.getIdProducto());
            return sentencia.executeUpdate() > 0;
        }
    }

    @Override
    public boolean activar(int idProducto) throws SQLException {
        String sql = "UPDATE productos SET activo = 1 WHERE id_producto = ?";

        try (Connection conexion = conexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, idProducto);
            return sentencia.executeUpdate() > 0;
        }
    }

    @Override
    public boolean desactivar(int idProducto) throws SQLException {
        String sql = "UPDATE productos SET activo = 0 WHERE id_producto = ?";

        try (Connection conexion = conexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, idProducto);
            return sentencia.executeUpdate() > 0;
        }
    }

    @Override
    public boolean registrarMovimientoInventario(
            int idProducto,
            int idUsuario,
            TipoMovimiento tipo,
            int cantidadAnterior,
            int cantidadNueva,
            String motivo) throws SQLException {
        String sqlActualizar = "UPDATE productos SET existencias = ? WHERE id_producto = ?";
        String sqlMovimiento = "INSERT INTO movimientos_inventario "
                + "(id_producto, id_usuario, tipo, cantidad_anterior, cantidad_nueva, motivo) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conexion = conexionBD.obtenerConexion()) {
            conexion.setAutoCommit(false);
            try (PreparedStatement sentenciaActualizar = conexion.prepareStatement(sqlActualizar);
                 PreparedStatement sentenciaMovimiento = conexion.prepareStatement(sqlMovimiento)) {
                sentenciaActualizar.setInt(1, cantidadNueva);
                sentenciaActualizar.setInt(2, idProducto);
                int filasActualizadas = sentenciaActualizar.executeUpdate();
                if (filasActualizadas == 0) {
                    conexion.rollback();
                    return false;
                }

                sentenciaMovimiento.setInt(1, idProducto);
                sentenciaMovimiento.setInt(2, idUsuario);
                sentenciaMovimiento.setString(3, tipo.getNombreBD());
                sentenciaMovimiento.setInt(4, cantidadAnterior);
                sentenciaMovimiento.setInt(5, cantidadNueva);
                String motivoLimpio = (motivo == null || motivo.isBlank()) ? null : motivo.trim();
                sentenciaMovimiento.setString(6, motivoLimpio);
                sentenciaMovimiento.executeUpdate();

                conexion.commit();
                return true;
            } catch (SQLException excepcion) {
                conexion.rollback();
                throw excepcion;
            } finally {
                conexion.setAutoCommit(true);
            }
        }
    }
}