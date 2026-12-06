package com.poscafe.modelo;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Representa un producto agregado a una orden de venta con su cantidad, precio unitario y subtotal (RF-06).
 */
public class DetalleVenta {
    private static final int ESCALA_MONETARIA = 2;

    private final int idProducto;
    private final String nombreProducto;
    private final int cantidad;
    private final BigDecimal precioUnitario;
    private final BigDecimal subtotal;

    /**
     * Crea un detalle de venta y calcula su subtotal.
     *
     * @param idProducto identificador del producto vendido
     * @param nombreProducto nombre descriptivo del producto
     * @param cantidad unidades vendidas (mayor que cero)
     * @param precioUnitario precio unitario vigente al momento de la venta (mayor que cero)
     * @throws IllegalArgumentException si algun campo obligatorio es invalido
     */
    public DetalleVenta(int idProducto, String nombreProducto, int cantidad, BigDecimal precioUnitario) {
        if (idProducto <= 0) {
            throw new IllegalArgumentException("El identificador del producto debe ser mayor que cero.");
        }
        if (nombreProducto == null || nombreProducto.isBlank()) {
            throw new IllegalArgumentException("El nombre del producto es obligatorio.");
        }
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad vendida debe ser mayor que cero.");
        }
        if (precioUnitario == null || precioUnitario.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El precio unitario debe ser mayor que cero.");
        }

        this.idProducto = idProducto;
        this.nombreProducto = nombreProducto.trim();
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario.setScale(ESCALA_MONETARIA, RoundingMode.HALF_UP);
        this.subtotal = this.precioUnitario
                .multiply(BigDecimal.valueOf(cantidad))
                .setScale(ESCALA_MONETARIA, RoundingMode.HALF_UP);
    }

    public int getIdProducto() {
        return idProducto;
    }

    public String getNombreProducto() {
        return nombreProducto;
    }

    public int getCantidad() {
        return cantidad;
    }

    public BigDecimal getPrecioUnitario() {
        return precioUnitario;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }
}