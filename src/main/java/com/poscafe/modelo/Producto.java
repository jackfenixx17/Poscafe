package com.poscafe.modelo;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Representa un producto del catalogo e inventario de PosCafe (corresponde a RF-04, RF-05).
 */
public class Producto {
    private static final int LONGITUD_MAXIMA_NOMBRE = 80;
    private static final int LONGITUD_MAXIMA_DESCRIPCION = 200;
    private static final int ESCALA_MONETARIA = 2;

    private int idProducto;
    private String nombre;
    private String descripcion;
    private BigDecimal precio;
    private int existencias;
    private int existenciasMinimas;
    private int idCategoria;
    private String nombreCategoria;
    private boolean activo;

    /**
     * Crea un producto nuevo activo.
     *
     * @param nombre nombre unico del producto (maximo 80 caracteres)
     * @param descripcion descripcion opcional (maximo 200 caracteres)
     * @param precio precio unitario mayor a cero
     * @param existencias cantidad inicial disponible (mayor o igual a cero)
     * @param existenciasMinimas umbral minimo de alerta (mayor o igual a cero)
     * @param idCategoria identificador de la categoria asignada
     * @throws IllegalArgumentException si algun campo obligatorio es invalido
     */
    public Producto(
            String nombre,
            String descripcion,
            BigDecimal precio,
            int existencias,
            int existenciasMinimas,
            int idCategoria) {
        this(0, nombre, descripcion, precio, existencias, existenciasMinimas, idCategoria, "", true);
    }

    /**
     * Crea un producto con los datos recuperados de la base de datos.
     *
     * @param idProducto identificador unico en base de datos
     * @param nombre nombre del producto
     * @param descripcion descripcion opcional
     * @param precio precio unitario
     * @param existencias unidades disponibles actualmente
     * @param existenciasMinimas umbral minimo de stock
     * @param idCategoria identificador de la categoria
     * @param nombreCategoria nombre descriptivo de la categoria
     * @param activo indica si el producto esta disponible en catalogo
     * @throws IllegalArgumentException si algun dato incumple las reglas de dominio
     */
    public Producto(
            int idProducto,
            String nombre,
            String descripcion,
            BigDecimal precio,
            int existencias,
            int existenciasMinimas,
            int idCategoria,
            String nombreCategoria,
            boolean activo) {
        if (idProducto < 0) {
            throw new IllegalArgumentException("El identificador del producto no puede ser negativo.");
        }
        validarNombre(nombre);
        BigDecimal precioNormalizado = validarPrecio(precio);
        validarExistencias(existencias, "Las existencias no pueden ser negativas.");
        validarExistencias(existenciasMinimas, "Las existencias minimas no pueden ser negativas.");
        if (idCategoria <= 0) {
            throw new IllegalArgumentException("Debe seleccionar una categoria valida.");
        }

        this.idProducto = idProducto;
        this.nombre = nombre.trim();
        this.descripcion = limpiarDescripcion(descripcion);
        this.precio = precioNormalizado;
        this.existencias = existencias;
        this.existenciasMinimas = existenciasMinimas;
        this.idCategoria = idCategoria;
        this.nombreCategoria = nombreCategoria != null ? nombreCategoria.trim() : "";
        this.activo = activo;
    }

    public int getIdProducto() {
        return idProducto;
    }

    public void setIdProducto(int idProducto) {
        if (idProducto <= 0) {
            throw new IllegalArgumentException("El identificador asignado debe ser mayor que cero.");
        }
        this.idProducto = idProducto;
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

    public BigDecimal getPrecio() {
        return precio;
    }

    public void setPrecio(BigDecimal precio) {
        this.precio = validarPrecio(precio);
    }

    public int getExistencias() {
        return existencias;
    }

    public void setExistencias(int existencias) {
        validarExistencias(existencias, "Las existencias no pueden ser negativas.");
        this.existencias = existencias;
    }

    public int getExistenciasMinimas() {
        return existenciasMinimas;
    }

    public void setExistenciasMinimas(int existenciasMinimas) {
        validarExistencias(existenciasMinimas, "Las existencias minimas no pueden ser negativas.");
        this.existenciasMinimas = existenciasMinimas;
    }

    public int getIdCategoria() {
        return idCategoria;
    }

    public void setIdCategoria(int idCategoria) {
        if (idCategoria <= 0) {
            throw new IllegalArgumentException("Debe seleccionar una categoria valida.");
        }
        this.idCategoria = idCategoria;
    }

    public String getNombreCategoria() {
        return nombreCategoria;
    }

    public boolean isActivo() {
        return activo;
    }

    /**
     * Marca el producto como disponible en el catalogo.
     */
    public void activar() {
        this.activo = true;
    }

    /**
     * Desactiva el producto sin eliminarlo de la base de datos. (RF-04).
     */
    public void desactivar() {
        this.activo = false;
    }

    /**
     * Comprueba si el producto tiene pocas existencias.
     *
     * @return {@code true} si requiere reposicion; {@code false} en caso contrario
     */
    public boolean tieneStockBajo() {
        return existencias <= existenciasMinimas;
    }

    private void validarNombre(String nombrePorValidar) {
        if (nombrePorValidar == null || nombrePorValidar.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del producto es obligatorio.");
        }
        if (nombrePorValidar.trim().length() > LONGITUD_MAXIMA_NOMBRE) {
            throw new IllegalArgumentException("El nombre del producto excede los 80 caracteres.");
        }
    }

    private String limpiarDescripcion(String descripcionPorValidar) {
        if (descripcionPorValidar == null || descripcionPorValidar.isBlank()) {
            return "";
        }
        String textoLimpio = descripcionPorValidar.trim();
        if (textoLimpio.length() > LONGITUD_MAXIMA_DESCRIPCION) {
            throw new IllegalArgumentException("La descripcion del producto excede los 200 caracteres.");
        }
        return textoLimpio;
    }

    private BigDecimal validarPrecio(BigDecimal precioPorValidar) {
        if (precioPorValidar == null || precioPorValidar.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El precio del producto debe ser mayor que cero.");
        }
        return precioPorValidar.setScale(ESCALA_MONETARIA, RoundingMode.HALF_UP);
    }

    private void validarExistencias(int cantidad, String mensajeError) {
        if (cantidad < 0) {
            throw new IllegalArgumentException(mensajeError);
        }
    }
}