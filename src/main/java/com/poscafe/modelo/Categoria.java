package com.poscafe.modelo;

import java.util.Objects;

/**
 * Representa una categoria para organizar los productos del menu de PosCafe (corresponde a RF-03).
 */
public class Categoria {
    private static final int LONGITUD_MAXIMA_NOMBRE = 50;
    private static final int LONGITUD_MAXIMA_DESCRIPCION = 120;

    private int idCategoria;
    private String nombre;
    private String descripcion;

    /**
     * Crea una nueva categoria para registrarse en la base de datos.
     *
     * @param nombre nombre unico de la categoria (maximo 50 caracteres)
     * @param descripcion descripcion opcional (maximo 120 caracteres)
     * @throws IllegalArgumentException si el nombre es invalido o excede la longitud permitida
     */
    public Categoria(String nombre, String descripcion) {
        this(0, nombre, descripcion);
    }

    /**
     * Crea una categoria con los datos recuperados de la base de datos.
     *
     * @param idCategoria identificador unico en base de datos
     * @param nombre nombre de la categoria
     * @param descripcion descripcion opcional
     * @throws IllegalArgumentException si algun dato incumple las reglas de longitud
     */
    public Categoria(int idCategoria, String nombre, String descripcion) {
        if (idCategoria < 0) {
            throw new IllegalArgumentException("El identificador de la categoria no puede ser negativo.");
        }
        validarNombre(nombre);
        String descripcionLimpia = limpiarDescripcion(descripcion);

        this.idCategoria = idCategoria;
        this.nombre = nombre.trim();
        this.descripcion = descripcionLimpia;
    }

    public int getIdCategoria() {
        return idCategoria;
    }

    public void setIdCategoria(int idCategoria) {
        if (idCategoria <= 0) {
            throw new IllegalArgumentException("El identificador asignado debe ser mayor que cero.");
        }
        this.idCategoria = idCategoria;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        validarNombre(nombre);
        this.nombre = nombre.trim();
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = limpiarDescripcion(descripcion);
    }

    private void validarNombre(String nombrePorValidar) {
        if (nombrePorValidar == null || nombrePorValidar.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre de la categoria es obligatorio.");
        }
        if (nombrePorValidar.trim().length() > LONGITUD_MAXIMA_NOMBRE) {
            throw new IllegalArgumentException("El nombre de la categoria excede los 50 caracteres.");
        }
    }

    private String limpiarDescripcion(String descripcionPorValidar) {
        if (descripcionPorValidar == null || descripcionPorValidar.isBlank()) {
            return "";
        }
        String textoLimpio = descripcionPorValidar.trim();
        if (textoLimpio.length() > LONGITUD_MAXIMA_DESCRIPCION) {
            throw new IllegalArgumentException("La descripcion de la categoria excede los 120 caracteres.");
        }
        return textoLimpio;
    }

    @Override
    public String toString() {
        return nombre;
    }

    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (!(otro instanceof Categoria categoria)) {
            return false;
        }
        if (idCategoria > 0 && categoria.idCategoria > 0) {
            return idCategoria == categoria.idCategoria;
        }
        return nombre.equalsIgnoreCase(categoria.nombre);
    }

    @Override
    public int hashCode() {
        return idCategoria > 0 ? Objects.hash(idCategoria) : Objects.hash(nombre.toLowerCase());
    }
}