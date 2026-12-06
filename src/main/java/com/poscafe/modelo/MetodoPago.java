package com.poscafe.modelo;

/**
 *  Representa los metodos de pago disponibles en PosCafe  (corresponde a RF-06).
 */
public enum MetodoPago {
    EFECTIVO("Efectivo"),
    TARJETA("Tarjeta"),
    TRANSFERENCIA("Transferencia");

    private final String nombreBD;

    MetodoPago(String nombreBD) {
        this.nombreBD = nombreBD;
    }

    /**
     * Devuelve el nombre exacto almacenado en la tabla {@code metodos_pago}.
     *
     * @return nombre del metodo de pago en base de datos
     */
    public String getNombreBD() {
        return nombreBD;
    }

    /**
     * Convierte el texto proveniente de base de datos en su constante correspondiente.
     *
     * @param nombre texto del metodo de pago
     * @return metodo de pago equivalente
     * @throws IllegalArgumentException si el texto es nulo o no corresponde a un metodo valido
     */
    public static MetodoPago desdeNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El metodo de pago es obligatorio.");
        }
        return switch (nombre.trim().toLowerCase()) {
            case "efectivo" -> EFECTIVO;
            case "tarjeta" -> TARJETA;
            case "transferencia" -> TRANSFERENCIA;
            default -> throw new IllegalArgumentException("Metodo de pago no reconocido: " + nombre);
        };
    }

    @Override
    public String toString() {
        return nombreBD;
    }
}