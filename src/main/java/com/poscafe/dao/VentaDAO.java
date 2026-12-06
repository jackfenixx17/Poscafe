package com.poscafe.dao;

import com.poscafe.modelo.Venta;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Para el registro de ventas, descuento de inventario y consulta de historial (RF-05, RF-06, RF-07).
 */
public interface VentaDAO {

    /**
     * Registra una venta con sus detalles y descuenta las existencias en una misma transaccion.
     *
     * @param venta venta que se va a registrar
     * @return venta registrada con su identificador asignado
     * @throws IllegalArgumentException si {@code venta} es nula
     * @throws IllegalStateException si algun producto esta inactivo o no cuenta con existencias suficientes
     * @throws SQLException si ocurre un error al ejecutar la transaccion en base de datos
     */
    Venta registrar(Venta venta) throws SQLException;

    /**
     * Lista todas las ventas registradas ordenadas de la mas reciente a la mas antigua, incluyendo sus detalles.
     *
     * @return historial completo de ventas
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    List<Venta> listarHistorial() throws SQLException;

    /**
     *  Busca una venta por su identificador, incluyendo sus productos vendidos.
     *
     * @param idVenta identificador de la venta
     * @return {@code Optional} con la venta encontrada o vacio si no existe
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    Optional<Venta> buscarPorId(int idVenta) throws SQLException;
}