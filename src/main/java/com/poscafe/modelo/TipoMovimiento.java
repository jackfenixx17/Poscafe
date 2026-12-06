package com.poscafe.modelo;

/**
 * Define los tipos de movimiento permitidos en el control de inventario (corresponde a RF-05).
 */
public enum TipoMovimiento {
    ENTRADA("Entrada"),
    AJUSTE("Ajuste"),
    MERMA("Merma");

    private final String nombreBD;

    TipoMovimiento(String nombreBD) {
        this.nombreBD = nombreBD;
    }

    /**
     * Devuelve el nombre exacto almacenado en la tabla {@code movimientos_inventario}.
     *
     * @return texto del tipo de movimiento
     */
    public String getNombreBD() {
        return nombreBD;
    }

    /**
     * Convierte el nombre recibido en su tipo de movimiento correspondiente.
     *
     * @param nombre texto a convertir
     * @return tipo de movimiento correspondiente
     * @throws IllegalArgumentException si el valor no corresponde a un tipo valido
     */
    public static TipoMovimiento desdeNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El tipo de movimiento es obligatorio.");
        }
        return switch (nombre.trim().toLowerCase()) {
            case "entrada" -> ENTRADA;
            case "ajuste" -> AJUSTE;
            case "merma" -> MERMA;
            default -> throw new IllegalArgumentException("Tipo de movimiento no reconocido: " + nombre);
        };
    }

    @Override
    public String toString() {
        return nombreBD;
    }
}