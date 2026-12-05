package com.poscafe.modelo;

/**
 * Roles disponibles para los trabajadores del sistema PosCafe.
 */
public enum RolUsuario {
    ADMINISTRADOR("Administrador"),
    CAJERO("Cajero");

    private final String nombreBD;

    RolUsuario(String nombreBD) {
        this.nombreBD = nombreBD;
    }

    /**
     * Obtiene el nombre del rol utilizado en la base de datos en la tabla {@code roles}.
     *
     * @return nombre del rol en base de datos
     */
    public String getNombreBD() {
        return nombreBD;
    }

    /**
     * Convierte un nombre de rol en su constante enumerada correspondiente.
     *
     * @param nombre nombre del rol obtenido de la base de datos o la interfaz
     * @return rol correspondiente
     * @throws IllegalArgumentException si el nombre es nulo o no corresponde a un rol valido
     */
    public static RolUsuario desdeNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del rol no puede estar vacio.");
        }

        String valorLimpio = nombre.trim();
        for (RolUsuario rol : values()) {
            if (rol.nombreBD.equalsIgnoreCase(valorLimpio)) {
                return rol;
            }
        }
        throw new IllegalArgumentException("Rol no soportado: " + nombre);
    }

    @Override
    public String toString() {
        return nombreBD;
    }
}