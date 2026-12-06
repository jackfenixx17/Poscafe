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

        String sqlMetodo = "SELECT id_metodo FROM metodos_pago WHERE LOWER(nombre) = LOWER(?)";
        String sqlVenta = "INSERT INTO ventas (fecha_hora, id_usuario, id_metodo, total) VALUES (?, ?, ?, ?)";
        String sqlDescontar = "UPDATE productos SET existencias = existencias - ? "
                + "WHERE id_producto = ? AND activo = 1 AND existencias >= ?";
        String sqlDetalle = "INSERT INTO detalle_ventas "
                + "(id_venta, id_producto, cantidad, precio_unitario, subtotal) VALUES (?, ?, ?, ?, ?)";

        try (Connection conexion = conexionBD.obtenerConexion()) {
            conexion.setAutoCommit(false);
            try {
                int idMetodo;
                try (PreparedStatement sentenciaMetodo = conexion.prepareStatement(sqlMetodo)) {
                    sentenciaMetodo.setString(1, venta.getMetodoPago().getNombreBD());
                    try (ResultSet resultadoMetodo = sentenciaMetodo.executeQuery()) {
                        if (!resultadoMetodo.next()) {
                            throw new SQLException(
                                    "No se encontro el metodo de pago en la base de datos: "
                                            + venta.getMetodoPago().getNombreBD());
                        }
                        idMetodo = resultadoMetodo.getInt("id_metodo");
                    }
                }

                try (PreparedStatement sentenciaVenta = conexion.prepareStatement(
                        sqlVenta, Statement.RETURN_GENERATED_KEYS)) {
                    sentenciaVenta.setTimestamp(1, Timestamp.valueOf(venta.getFechaHora()));
                    sentenciaVenta.setInt(2, venta.getIdUsuario());
                    sentenciaVenta.setInt(3, idMetodo);
                    sentenciaVenta.setBigDecimal(4, venta.getTotal());
                    sentenciaVenta.executeUpdate();

                    try (ResultSet llaves = sentenciaVenta.getGeneratedKeys()) {
                        if (!llaves.next()) {
                            throw new SQLException("No se pudo obtener el identificador de la venta registrada.");
                        }
                        venta.setIdVenta(llaves.getInt(1));
                    }
                }

                // Descuenta existencias y guarda cada detalle dentro de la misma transaccion (RF-05, RF-06).
                try (PreparedStatement sentenciaDescontar = conexion.prepareStatement(sqlDescontar);
                     PreparedStatement sentenciaDetalle = conexion.prepareStatement(sqlDetalle)) {
                    for (DetalleVenta detalle : venta.getDetalles()) {
                        sentenciaDescontar.setInt(1, detalle.getCantidad());
                        sentenciaDescontar.setInt(2, detalle.getIdProducto());
                        sentenciaDescontar.setInt(3, detalle.getCantidad());
                        int filasActualizadas = sentenciaDescontar.executeUpdate();
                        if (filasActualizadas == 0) {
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
        String sqlVentas = "SELECT v.id_venta, v.fecha_hora, v.id_usuario, u.nombre AS nombre_usuario, "
                + "mp.nombre AS nombre_metodo, v.total "
                + "FROM ventas v "
                + "INNER JOIN usuarios u ON v.id_usuario = u.id_usuario "
                + "INNER JOIN metodos_pago mp ON v.id_metodo = mp.id_metodo "
                + "ORDER BY v.fecha_hora DESC, v.id_venta DESC";
        String sqlDetalles = "SELECT dv.id_producto, p.nombre AS nombre_producto, dv.cantidad, dv.precio_unitario "
                + "FROM detalle_ventas dv "
                + "INNER JOIN productos p ON dv.id_producto = p.id_producto "
                + "WHERE dv.id_venta = ? "
                + "ORDER BY dv.id_detalle ASC";

        List<Venta> historial = new ArrayList<>();

        try (Connection conexion = conexionBD.obtenerConexion();
             PreparedStatement sentenciaVentas = conexion.prepareStatement(sqlVentas);
             ResultSet resultadoVentas = sentenciaVentas.executeQuery()) {
            while (resultadoVentas.next()) {
                int idVenta = resultadoVentas.getInt("id_venta");
                List<DetalleVenta> detalles = new ArrayList<>();

                try (PreparedStatement sentenciaDetalles = conexion.prepareStatement(sqlDetalles)) {
                    sentenciaDetalles.setInt(1, idVenta);
                    try (ResultSet resultadoDetalles = sentenciaDetalles.executeQuery()) {
                        while (resultadoDetalles.next()) {
                            DetalleVenta detalle = new DetalleVenta(
                                    resultadoDetalles.getInt("id_producto"),
                                    resultadoDetalles.getString("nombre_producto"),
                                    resultadoDetalles.getInt("cantidad"),
                                    resultadoDetalles.getBigDecimal("precio_unitario"));
                            detalles.add(detalle);
                        }
                    }
                }

                if (!detalles.isEmpty()) {
                    Venta venta = new Venta(
                            idVenta,
                            resultadoVentas.getTimestamp("fecha_hora").toLocalDateTime(),
                            resultadoVentas.getInt("id_usuario"),
                            resultadoVentas.getString("nombre_usuario"),
                            MetodoPago.desdeNombre(resultadoVentas.getString("nombre_metodo")),
                            resultadoVentas.getBigDecimal("total"),
                            detalles);
                    historial.add(venta);
                }
            }
        }
        return historial;
    }

    @Override
    public Optional<Venta> buscarPorId(int idVenta) throws SQLException {
        String sqlVenta = "SELECT v.id_venta, v.fecha_hora, v.id_usuario, u.nombre AS nombre_usuario, "
                + "mp.nombre AS nombre_metodo, v.total "
                + "FROM ventas v "
                + "INNER JOIN usuarios u ON v.id_usuario = u.id_usuario "
                + "INNER JOIN metodos_pago mp ON v.id_metodo = mp.id_metodo "
                + "WHERE v.id_venta = ?";
        String sqlDetalles = "SELECT dv.id_producto, p.nombre AS nombre_producto, dv.cantidad, dv.precio_unitario "
                + "FROM detalle_ventas dv "
                + "INNER JOIN productos p ON dv.id_producto = p.id_producto "
                + "WHERE dv.id_venta = ? "
                + "ORDER BY dv.id_detalle ASC";

        try (Connection conexion = conexionBD.obtenerConexion();
             PreparedStatement sentenciaVenta = conexion.prepareStatement(sqlVenta)) {
            sentenciaVenta.setInt(1, idVenta);
            try (ResultSet resultadoVenta = sentenciaVenta.executeQuery()) {
                if (resultadoVenta.next()) {
                    List<DetalleVenta> detalles = new ArrayList<>();
                    try (PreparedStatement sentenciaDetalles = conexion.prepareStatement(sqlDetalles)) {
                        sentenciaDetalles.setInt(1, idVenta);
                        try (ResultSet resultadoDetalles = sentenciaDetalles.executeQuery()) {
                            while (resultadoDetalles.next()) {
                                DetalleVenta detalle = new DetalleVenta(
                                        resultadoDetalles.getInt("id_producto"),
                                        resultadoDetalles.getString("nombre_producto"),
                                        resultadoDetalles.getInt("cantidad"),
                                        resultadoDetalles.getBigDecimal("precio_unitario"));
                                detalles.add(detalle);
                            }
                        }
                    }

                    if (!detalles.isEmpty()) {
                        Venta venta = new Venta(
                                resultadoVenta.getInt("id_venta"),
                                resultadoVenta.getTimestamp("fecha_hora").toLocalDateTime(),
                                resultadoVenta.getInt("id_usuario"),
                                resultadoVenta.getString("nombre_usuario"),
                                MetodoPago.desdeNombre(resultadoVenta.getString("nombre_metodo")),
                                resultadoVenta.getBigDecimal("total"),
                                detalles);
                        return Optional.of(venta);
                    }
                }
            }
        }
        return Optional.empty();
    }
}