package com.poscafe.modelo;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Representa un correo electrónico y valida su formato y longitud.
 */
public final class CorreoElectronico {
    private static final int LONGITUD_MAXIMA = 100;
    private static final Pattern PATRON_CORREO = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    private final String valor;

    /**
     * Construye un correo normalizado en minusculas tras validar formato y longitud.
     *
     * @param correo texto del correo electronico
     * @throws IllegalArgumentException si el correo es nulo, vacio, supera 100 caracteres o tiene formato invalido
     */
    public CorreoElectronico(String correo) {
        if (correo == null || correo.trim().isEmpty()) {
            throw new IllegalArgumentException("El correo electronico es obligatorio.");
        }

        String normalizado = correo.trim().toLowerCase();
        if (normalizado.length() > LONGITUD_MAXIMA) {
            throw new IllegalArgumentException("El correo electronico excede el maximo de 100 caracteres.");
        }
        if (!PATRON_CORREO.matcher(normalizado).matches()) {
            throw new IllegalArgumentException("El formato del correo electronico no es valido.");
        }
        this.valor = normalizado;
    }

    public String getValor() {
        return valor;
    }

    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (!(otro instanceof CorreoElectronico)) {
            return false;
        }
        CorreoElectronico correo = (CorreoElectronico) otro;
        return Objects.equals(valor, correo.valor);
    }

    @Override
    public int hashCode() {
        return Objects.hash(valor);
    }

    @Override
    public String toString() {
        return valor;
    }
}