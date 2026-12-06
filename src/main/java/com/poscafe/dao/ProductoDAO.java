package com.poscafe.dao;

import com.poscafe.modelo.Producto;
import com.poscafe.modelo.TipoMovimiento;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Define las operaciones para trabajar con productos y movimientos de inventario (corresponde a RF-04, RF-05).
 */
public interface ProductoDAO {

    /**
     * Lista todos los productos registrados junto con el nombre de su categoria.
     *
     * @return lista de productos ordenados por nombre
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    List<Producto> listarTodos() throws SQLException;

    /**
     * Busca productos cuyo nombre o categoria coincida parcialmente con el texto indicado.
     *
     * @param criterio texto de busqueda
     * @return lista de productos coincidentes
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    List<Producto> buscarPorTexto(String criterio) throws SQLException;

    /**
     * Busca un producto por su ID.
     *
     * @param idProducto identificador del producto
     * @return {@code Optional} con el producto o vacio si no existe
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    Optional<Producto> buscarPorId(int idProducto) throws SQLException;

    /**
     * Busca un producto por nombre exacto sin distinguir mayusculas.
     *
     * @param nombre nombre del producto
     * @return {@code Optional} con el producto o vacio si no existe
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    Optional<Producto> buscarPorNombre(String nombre) throws SQLException;

    /**
     * Inserta un nuevo producto en la base de datos y asigna su ID.
     *
     * @param producto producto a registrar
     * @return producto con identificador asignado
     * @throws SQLException si ocurre un error al insertar el registro
     */
    Producto registrar(Producto producto) throws SQLException;

    /**
     * Actualiza el nombre, descripción, precio, existencias mínimas y categoría de un producto existente.
     *
     * @param producto producto con los datos actualizados
     * @return {@code true} si se actualizo un registro
     * @throws SQLException si ocurre un error al actualizar el registro
     */
    boolean actualizarDatos(Producto producto) throws SQLException;

    /**
     * Reactiva un producto dado de baja logica.
     *
     * @param idProducto identificador del producto
     * @return {@code true} si se actualizo el estado
     * @throws SQLException si ocurre un error al actualizar el registro
     */
    boolean activar(int idProducto) throws SQLException;

    /**
     * Desactiva un producto sin eliminarlo de la base de datos para preservar el historial de ventas.
     *
     * @param idProducto identificador del producto
     * @return {@code true} si se actualizo el estado
     * @throws SQLException si ocurre un error al actualizar el registro
     */
    boolean desactivar(int idProducto) throws SQLException;

    /**
     * Actualiza las existencias y registra el movimiento en una misma transacción.
     *
     * @param idProducto identificador del producto
     * @param idUsuario identificador del usuario que realiza el movimiento
     * @param tipo tipo de movimiento (Entrada, Ajuste o Merma)
     * @param cantidadAnterior existencias antes del movimiento
     * @param cantidadNueva existencias resultantes
     * @param motivo motivo opcional del ajuste
     * @return {@code true} si la transaccion se confirmo correctamente
     * @throws SQLException si ocurre un error durante la transaccion
     */
    boolean registrarMovimientoInventario(
            int idProducto,
            int idUsuario,
            TipoMovimiento tipo,
            int cantidadAnterior,
            int cantidadNueva,
            String motivo) throws SQLException;
}