package com.poscafe.dao;

import com.poscafe.modelo.ProductoMasVendido;
import com.poscafe.modelo.RangoFechas;
import com.poscafe.modelo.ResumenVentas;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementacion en memoria de {@link ReporteDAO} para verificar el comportamiento de {@code ReporteService}.
 */
public class ReporteDAOEnMemoria implements ReporteDAO {
    private int cantidadVentas;
    private BigDecimal totalVendido = BigDecimal.ZERO;
    private List<ProductoMasVendido> productos = List.of();
    private RangoFechas ultimoRangoConsultado;
    private int ultimoLimiteConsultado;

    /**
     * Define los datos que devolvera la siguiente consulta de reporte.
     *
     * @param cantidadVentas numero de ventas simuladas
     * @param totalVendido importe total simulado
     * @param productos lista de productos vendidos
     */
    public void configurarResultado(
            int cantidadVentas,
            BigDecimal totalVendido,
            List<ProductoMasVendido> productos) {
        this.cantidadVentas = cantidadVentas;
        this.totalVendido = totalVendido;
        this.productos = new ArrayList<>(productos);
    }

    @Override
    public ResumenVentas obtenerResumenVentas(RangoFechas rangoFechas, int limiteProductos) throws SQLException {
        if (rangoFechas == null) {
            throw new IllegalArgumentException("El rango de fechas es obligatorio.");
        }
        if (limiteProductos <= 0) {
            throw new IllegalArgumentException("El limite de productos debe ser mayor que cero.");
        }
        this.ultimoRangoConsultado = rangoFechas;
        this.ultimoLimiteConsultado = limiteProductos;

        int elementos = Math.min(limiteProductos, productos.size());
        List<ProductoMasVendido> sublista = productos.subList(0, elementos);
        return new ResumenVentas(rangoFechas, cantidadVentas, totalVendido, sublista);
    }

    public RangoFechas getUltimoRangoConsultado() {
        return ultimoRangoConsultado;
    }

    public int getUltimoLimiteConsultado() {
        return ultimoLimiteConsultado;
    }
}