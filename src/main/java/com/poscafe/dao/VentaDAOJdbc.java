package com.poscafe.dao;

import com.poscafe.config.ConexionBD;
import com.poscafe.modelo.DetalleVenta;
import com.poscafe.modelo.MetodoPago;
import com.poscafe.modelo.Venta;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementacion JDBC de {@link VentaDAO} conectada a MySQL.
 */
public class VentaDAOJdbc implements VentaDAO {
    private static final String CONSULTA_VENTA_BASE =
            "SELECT v.id_venta, v.fecha_hora, v.id_usuario, u.nombre AS nombre_usuario, "
                    + "mp.nombre AS nombre_metodo, v.total "
                    + "FROM ventas v "
                    + "INNER JOIN usuarios u ON v.id_usuario = u.id_usuario "
                    + "INNER JOIN metodos_pago mp ON v.id_metodo = mp.id_metodo ";
    private static final String SQL_DETALLES_VENTA =
            "SELECT dv.id_producto, p.nombre AS nombre_producto, dv.cantidad, dv.precio_unitario "
                    + "FROM detalle_ventas dv "
                    + "INNER JOIN productos p ON dv.id_producto = p.id_producto "
                    + "WHERE dv.id_venta = ? "
                    + "ORDER BY dv.id_detalle ASC";

    private final ConexionBD conexionBD;

    /**
     * Crea el DAO de ventas con el proveedor de conexiones JDBC.
     *
     * @param conexionBD proveedor de conexiones hacia MySQL
     * @throws IllegalArgumentException si {@code conexionBD} es nulo
     */
    public VentaDAOJdbc(ConexionBD conexionBD) {
        if (conexionBD == null) {
            throw new IllegalArgumentException("La conexion a la base de datos es obligatoria.");
        }
        this.conexionBD = conexionBD;
    }

    @Override
    public Venta registrar(Venta venta) throws SQLException {
        if (venta == null) {
            throw new IllegalArgumentException("La venta a registrar es obligatoria.");
        }

        try (Connection conexion = conexionBD.obtenerConexion()) {
            conexion.setAutoCommit(false);
            try {
                int idMetodo = obtenerIdMetodoPago(conexion, venta.getMetodoPago());
                int idVenta = insertarEncabezadoVenta(conexion, venta, idMetodo);
                venta.setIdVenta(idVenta);
                registrarDetallesYDescontarStock(conexion, venta);

                conexion.commit();
                return venta;
            } catch (SQLException | RuntimeException excepcion) {
                conexion.rollback();
                throw excepcion;
            } finally {
                conexion.setAutoCommit(true);
            }
        }
    }

    @Override
    public List<Venta> listarHistorial() throws SQLException {
        String sql = CONSULTA_VENTA_BASE + "ORDER BY v.fecha_hora DESC, v.id_venta DESC";
        List<Venta> historial = new ArrayList<>();

        try (Connection conexion = conexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                mapearVenta(conexion, resultado).ifPresent(historial::add);
            }
        }
        return historial;
    }

    @Override
    public Optional<Venta> buscarPorId(int idVenta) throws SQLException {
        String sql = CONSULTA_VENTA_BASE + "WHERE v.id_venta = ?";

        try (Connection conexion = conexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, idVenta);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    return mapearVenta(conexion, resultado);
                }
            }
        }
        return Optional.empty();
    }

    private int obtenerIdMetodoPago(Connection conexion, MetodoPago metodoPago) throws SQLException {
        String sql = "SELECT id_metodo FROM metodos_pago WHERE LOWER(nombre) = LOWER(?)";

        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, metodoPago.getNombreBD());
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (!resultado.next()) {
                    throw new SQLException(
                            "No se encontro el metodo de pago en la base de datos: " + metodoPago.getNombreBD());
                }
                return resultado.getInt("id_metodo");
            }
        }
    }

    private int insertarEncabezadoVenta(Connection conexion, Venta venta, int idMetodo) throws SQLException {
        String sql = "INSERT INTO ventas (fecha_hora, id_usuario, id_metodo, total) VALUES (?, ?, ?, ?)";

        try (PreparedStatement sentencia = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            sentencia.setTimestamp(1, Timestamp.valueOf(venta.getFechaHora()));
            sentencia.setInt(2, venta.getIdUsuario());
            sentencia.setInt(3, idMetodo);
            sentencia.setBigDecimal(4, venta.getTotal());
            sentencia.executeUpdate();

            try (ResultSet llaves = sentencia.getGeneratedKeys()) {
                if (!llaves.next()) {
                    throw new SQLException("No se pudo obtener el identificador de la venta registrada.");
                }
                return llaves.getInt(1);
            }
        }
    }

    private void registrarDetallesYDescontarStock(Connection conexion, Venta venta) throws SQLException {
        String sqlDescontar = "UPDATE productos SET existencias = existencias - ? "
                + "WHERE id_producto = ? AND activo = 1 AND existencias >= ?";
        String sqlDetalle = "INSERT INTO detalle_ventas "
                + "(id_venta, id_producto, cantidad, precio_unitario, subtotal) VALUES (?, ?, ?, ?, ?)";

        // Descuenta existencias y guarda cada detalle dentro de la misma transaccion (RF-05, RF-06).
        try (PreparedStatement sentenciaDescontar = conexion.prepareStatement(sqlDescontar);
             PreparedStatement sentenciaDetalle = conexion.prepareStatement(sqlDetalle)) {
            for (DetalleVenta detalle : venta.getDetalles()) {
                sentenciaDescontar.setInt(1, detalle.getCantidad());
                sentenciaDescontar.setInt(2, detalle.getIdProducto());
                sentenciaDescontar.setInt(3, detalle.getCantidad());
                if (sentenciaDescontar.executeUpdate() == 0) {
                    throw new IllegalStateException(
                            "Existencias insuficientes o producto inactivo: " + detalle.getNombreProducto());
                }

                sentenciaDetalle.setInt(1, venta.getIdVenta());
                sentenciaDetalle.setInt(2, detalle.getIdProducto());
                sentenciaDetalle.setInt(3, detalle.getCantidad());
                sentenciaDetalle.setBigDecimal(4, detalle.getPrecioUnitario());
                sentenciaDetalle.setBigDecimal(5, detalle.getSubtotal());
                sentenciaDetalle.executeUpdate();
            }
        }
    }

    private Optional<Venta> mapearVenta(Connection conexion, ResultSet resultadoVenta) throws SQLException {
        int idVenta = resultadoVenta.getInt("id_venta");
        List<DetalleVenta> detalles = consultarDetalles(conexion, idVenta);
        if (detalles.isEmpty()) {
            return Optional.empty();
        }
        Venta venta = new Venta(
                idVenta,
                resultadoVenta.getTimestamp("fecha_hora").toLocalDateTime(),
                resultadoVenta.getInt("id_usuario"),
                resultadoVenta.getString("nombre_usuario"),
                MetodoPago.desdeNombre(resultadoVenta.getString("nombre_metodo")),
                resultadoVenta.getBigDecimal("total"),
                detalles);
        return Optional.of(venta);
    }

    private List<DetalleVenta> consultarDetalles(Connection conexion, int idVenta) throws SQLException {
        List<DetalleVenta> detalles = new ArrayList<>();

        try (PreparedStatement sentencia = conexion.prepareStatement(SQL_DETALLES_VENTA)) {
            sentencia.setInt(1, idVenta);
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    detalles.add(new DetalleVenta(
                            resultado.getInt("id_producto"),
                            resultado.getString("nombre_producto"),
                            resultado.getInt("cantidad"),
                            resultado.getBigDecimal("precio_unitario")));
                }
            }
        }
        return detalles;
    }
}