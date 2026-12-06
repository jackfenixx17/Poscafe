package com.poscafe.modelo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Representa una venta con sus productos, cajero y metodo de pago (corrsponde a RF-06, RF-07).
 */
public class Venta {
    private static final int ESCALA_MONETARIA = 2;

    private int idVenta;
    private final LocalDateTime fechaHora;
    private final int idUsuario;
    private final String nombreUsuario;
    private final MetodoPago metodoPago;
    private final BigDecimal total;
    private final List<DetalleVenta> detalles;

    /**
     * Crea una venta nueva y calcula su total a partir de los detalles.
     *
     * @param idUsuario identificador del trabajador que atiende la venta
     * @param nombreUsuario nombre del trabajador que atiende
     * @param metodoPago metodo de pago seleccionado
     * @param detalles lista no vacia de productos incluidos en la orden
     * @throws IllegalArgumentException si algun dato obligatorio es nulo o no hay productos
     */
    public Venta(int idUsuario, String nombreUsuario, MetodoPago metodoPago, List<DetalleVenta> detalles) {
        this(0, LocalDateTime.now(), idUsuario, nombreUsuario, metodoPago, calcularTotal(detalles), detalles);
    }

    /**
     * Crea una venta con los datos recuperados de la base de datos.
     *
     * @param idVenta identificador unico de la venta
     * @param fechaHora fecha y hora de registro
     * @param idUsuario identificador del trabajador que atendio
     * @param nombreUsuario nombre del trabajador que atendio
     * @param metodoPago metodo de pago utilizado
     * @param total monto total cobrado
     * @param detalles lista de productos vendidos en esta transaccion
     * @throws IllegalArgumentException si algun dato incumple las reglas de dominio
     */
    public Venta(
            int idVenta,
            LocalDateTime fechaHora,
            int idUsuario,
            String nombreUsuario,
            MetodoPago metodoPago,
            BigDecimal total,
            List<DetalleVenta> detalles) {
        if (idVenta < 0) {
            throw new IllegalArgumentException("El identificador de la venta no puede ser negativo.");
        }
        if (fechaHora == null) {
            throw new IllegalArgumentException("La fecha y hora de la venta son obligatorias.");
        }
        if (idUsuario <= 0) {
            throw new IllegalArgumentException("El identificador del cajero debe ser mayor que cero.");
        }
        if (metodoPago == null) {
            throw new IllegalArgumentException("El metodo de pago es obligatorio.");
        }
        if (total == null || total.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El total de la venta no puede ser negativo.");
        }
        if (detalles == null || detalles.isEmpty()) {
            throw new IllegalArgumentException("La venta debe incluir al menos un producto.");
        }

        this.idVenta = idVenta;
        this.fechaHora = fechaHora;
        this.idUsuario = idUsuario;
        this.nombreUsuario = nombreUsuario != null ? nombreUsuario.trim() : "";
        this.metodoPago = metodoPago;
        this.total = total.setScale(ESCALA_MONETARIA, RoundingMode.HALF_UP);
        this.detalles = new ArrayList<>(detalles);
    }

    public int getIdVenta() {
        return idVenta;
    }

    public void setIdVenta(int idVenta) {
        if (idVenta <= 0) {
            throw new IllegalArgumentException("El identificador asignado debe ser mayor que cero.");
        }
        this.idVenta = idVenta;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public MetodoPago getMetodoPago() {
        return metodoPago;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public List<DetalleVenta> getDetalles() {
        return Collections.unmodifiableList(detalles);
    }

    /**
     * Genera un texto resumido con los productos y cantidades vendidas para mostrar en el historial.
     *
     * @return cadena con formato {@code Producto xCantidad, ...}
     */
    public String obtenerResumenProductos() {
        StringBuilder resumen = new StringBuilder();
        for (int i = 0; i < detalles.size(); i++) {
            DetalleVenta detalle = detalles.get(i);
            if (i > 0) {
                resumen.append(", ");
            }
            resumen.append(detalle.getNombreProducto()).append(" x").append(detalle.getCantidad());
        }
        return resumen.toString();
    }

    private static BigDecimal calcularTotal(List<DetalleVenta> detalles) {
        if (detalles == null || detalles.isEmpty()) {
            throw new IllegalArgumentException("La venta debe incluir al menos un producto.");
        }
        BigDecimal acumulado = BigDecimal.ZERO;
        for (DetalleVenta detalle : detalles) {
            if (detalle == null) {
                throw new IllegalArgumentException("No se permiten renglones nulos dentro de una venta.");
            }
            acumulado = acumulado.add(detalle.getSubtotal());
        }
        return acumulado.setScale(ESCALA_MONETARIA, RoundingMode.HALF_UP);
    }
}