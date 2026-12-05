package com.poscafe.dao;

import com.poscafe.config.ConexionBD;
import com.poscafe.modelo.ProductoMasVendido;
import com.poscafe.modelo.RangoFechas;
import com.poscafe.modelo.ResumenVentas;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementacion JDBC de {@link ReporteDAO} sobre las tablas {@code ventas},
 * {@code detalle_ventas} y {@code productos}.
 */
public class ReporteDAOJdbc implements ReporteDAO {
    private static final String SQL_TOTALES_PERIODO =
            "SELECT COUNT(id_venta) AS cantidad_ventas, "
                    + "COALESCE(SUM(total), 0.00) AS total_vendido "
                    + "FROM ventas "
                    + "WHERE fecha_hora >= ? AND fecha_hora < ?";

    private static final String SQL_PRODUCTOS_MAS_VENDIDOS =
            "SELECT p.nombre AS nombre_producto, "
                    + "SUM(dv.cantidad) AS unidades_vendidas, "
                    + "COALESCE(SUM(dv.subtotal), 0.00) AS ingresos_generados "
                    + "FROM detalle_ventas dv "
                    + "INNER JOIN ventas v ON v.id_venta = dv.id_venta "
                    + "INNER JOIN productos p ON p.id_producto = dv.id_producto "
                    + "WHERE v.fecha_hora >= ? AND v.fecha_hora < ? "
                    + "GROUP BY p.id_producto, p.nombre "
                    + "ORDER BY unidades_vendidas DESC, ingresos_generados DESC "
                    + "LIMIT ?";

    private final ConexionBD conexionBD;

    /**
     * Crea el DAO de reportes con el proveedor de conexiones indicado.
     *
     * @param conexionBD proveedor de conexiones JDBC hacia MySQL
     * @throws IllegalArgumentException si {@code conexionBD} es nulo
     */
    public ReporteDAOJdbc(ConexionBD conexionBD) {
        if (conexionBD == null) {
            throw new IllegalArgumentException("La conexion de base de datos es obligatoria.");
        }
        this.conexionBD = conexionBD;
    }

    @Override
    public ResumenVentas obtenerResumenVentas(RangoFechas rangoFechas, int limiteProductos) throws SQLException {
        if (rangoFechas == null) {
            throw new IllegalArgumentException("El rango de fechas es obligatorio.");
        }
        if (limiteProductos <= 0) {
            throw new IllegalArgumentException("El limite de productos debe ser mayor que cero.");
        }

        // Se usa el inicio del día siguiente como límite exclusivo para incluir todo el último día.
        Timestamp inicioInclusivo = Timestamp.valueOf(rangoFechas.getInicioDelDia());
        LocalDateTime diaSiguiente = rangoFechas.getFechaFin().plusDays(1).atStartOfDay();
        Timestamp finExclusivo = Timestamp.valueOf(diaSiguiente);

        try (Connection conexion = conexionBD.obtenerConexion()) {
            TotalesConsulta totales = consultarTotales(conexion, inicioInclusivo, finExclusivo);
            List<ProductoMasVendido> productos = consultarProductosMasVendidos(
                    conexion, inicioInclusivo, finExclusivo, limiteProductos);

            return new ResumenVentas(
                    rangoFechas,
                    totales.cantidadVentas,
                    totales.totalVendido,
                    productos);
        }
    }

    private TotalesConsulta consultarTotales(
            Connection conexion,
            Timestamp inicioInclusivo,
            Timestamp finExclusivo) throws SQLException {
        try (PreparedStatement sentencia = conexion.prepareStatement(SQL_TOTALES_PERIODO)) {
            sentencia.setTimestamp(1, inicioInclusivo);
            sentencia.setTimestamp(2, finExclusivo);

            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    int cantidadVentas = resultado.getInt("cantidad_ventas");
                    BigDecimal totalVendido = resultado.getBigDecimal("total_vendido");
                    return new TotalesConsulta(cantidadVentas, totalVendido != null ? totalVendido : BigDecimal.ZERO);
                }
                return new TotalesConsulta(0, BigDecimal.ZERO);
            }
        }
    }

    private List<ProductoMasVendido> consultarProductosMasVendidos(
            Connection conexion,
            Timestamp inicioInclusivo,
            Timestamp finExclusivo,
            int limiteProductos) throws SQLException {
        List<ProductoMasVendido> productos = new ArrayList<>();

        try (PreparedStatement sentencia = conexion.prepareStatement(SQL_PRODUCTOS_MAS_VENDIDOS)) {
            sentencia.setTimestamp(1, inicioInclusivo);
            sentencia.setTimestamp(2, finExclusivo);
            sentencia.setInt(3, limiteProductos);

            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    String nombreProducto = resultado.getString("nombre_producto");
                    int unidadesVendidas = resultado.getInt("unidades_vendidas");
                    BigDecimal ingresos = resultado.getBigDecimal("ingresos_generados");
                    productos.add(new ProductoMasVendido(
                            nombreProducto,
                            unidadesVendidas,
                            ingresos != null ? ingresos : BigDecimal.ZERO));
                }
            }
        }
        return productos;
    }

    private static final class TotalesConsulta {
        private final int cantidadVentas;
        private final BigDecimal totalVendido;

        private TotalesConsulta(int cantidadVentas, BigDecimal totalVendido) {
            this.cantidadVentas = cantidadVentas;
            this.totalVendido = totalVendido;
        }
    }
}