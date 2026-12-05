package com.poscafe.modelo;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Representa el resumen de ventas de un producto.
 */
public final class ProductoMasVendido {
    private static final int ESCALA_MONETARIA = 2;

    private final String nombreProducto;
    private final int unidadesVendidas;
    private final BigDecimal ingresosGenerados;

    /**
     * Crea un registro de ventas de un producto.
     *
     * @param nombreProducto nombre del producto vendido
     * @param unidadesVendidas cantidad total de unidades vendidas; debe ser mayor o igual a cero
     * @param ingresosGenerados monto total generado en pesos; debe ser mayor o igual a cero
     * @throws IllegalArgumentException si algun argumento es invalido
     */
    public ProductoMasVendido(String nombreProducto, int unidadesVendidas, BigDecimal ingresosGenerados) {
        if (nombreProducto == null || nombreProducto.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del producto es obligatorio.");
        }
        if (unidadesVendidas < 0) {
            throw new IllegalArgumentException("Las unidades vendidas no pueden ser negativas.");
        }
        if (ingresosGenerados == null || ingresosGenerados.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Los ingresos generados no pueden ser nulos ni negativos.");
        }

        this.nombreProducto = nombreProducto.trim();
        this.unidadesVendidas = unidadesVendidas;
        this.ingresosGenerados = ingresosGenerados.setScale(ESCALA_MONETARIA, RoundingMode.HALF_UP);
    }

    public String getNombreProducto() {
        return nombreProducto;
    }

    public int getUnidadesVendidas() {
        return unidadesVendidas;
    }

    public BigDecimal getIngresosGenerados() {
        return ingresosGenerados;
    }
}