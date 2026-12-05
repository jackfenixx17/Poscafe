package com.poscafe.modelo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Contiene el resumen de ventas de un periodo dado.
 */
public final class ResumenVentas {
    private static final int ESCALA_MONETARIA = 2;

    private final RangoFechas rangoFechas;
    private final int cantidadVentas;
    private final BigDecimal totalVendido;
    private final List<ProductoMasVendido> productosMasVendidos;

    /**
     * Crea un resumen con los datos de ventas del periodo.
     *
     * @param rangoFechas periodo consultado
     * @param cantidadVentas numero de ventas registradas en el periodo
     * @param totalVendido importe total acumulado en pesos
     * @param productosMasVendidos lista ordenada de los productos con mayor demanda
     * @throws IllegalArgumentException si algun argumento es nulo o negativo
     */
    public ResumenVentas(
            RangoFechas rangoFechas,
            int cantidadVentas,
            BigDecimal totalVendido,
            List<ProductoMasVendido> productosMasVendidos) {
        if (rangoFechas == null) {
            throw new IllegalArgumentException("El rango de fechas es obligatorio.");
        }
        if (cantidadVentas < 0) {
            throw new IllegalArgumentException("La cantidad de ventas no puede ser negativa.");
        }
        if (totalVendido == null || totalVendido.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El total vendido no puede ser nulo ni negativo.");
        }
        if (productosMasVendidos == null) {
            throw new IllegalArgumentException("La lista de productos mas vendidos no puede ser nula.");
        }

        this.rangoFechas = rangoFechas;
        this.cantidadVentas = cantidadVentas;
        this.totalVendido = totalVendido.setScale(ESCALA_MONETARIA, RoundingMode.HALF_UP);
        this.productosMasVendidos = List.copyOf(productosMasVendidos);
    }

    public RangoFechas getRangoFechas() {
        return rangoFechas;
    }

    public int getCantidadVentas() {
        return cantidadVentas;
    }

    public BigDecimal getTotalVendido() {
        return totalVendido;
    }

    public List<ProductoMasVendido> getProductosMasVendidos() {
        return productosMasVendidos;
    }

    /**
     * Calcula el promedio de venta del periodo.
     *
     * @return promedio por venta en pesos con dos decimales, o {@code 0.00} si no hubo ventas en el periodo
     */
    public BigDecimal calcularTicketPromedio() {
        if (cantidadVentas == 0) {
            return BigDecimal.ZERO.setScale(ESCALA_MONETARIA, RoundingMode.HALF_UP);
        }
        BigDecimal divisor = BigDecimal.valueOf(cantidadVentas);
        return totalVendido.divide(divisor, ESCALA_MONETARIA, RoundingMode.HALF_UP);
    }
}