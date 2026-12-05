package com.poscafe.dao;

import com.poscafe.modelo.RangoFechas;
import com.poscafe.modelo.ResumenVentas;
import java.sql.SQLException;

/**
 * Define las operaciones para consultar reportes de ventas.
 */
public interface ReporteDAO {

    /**
     * Consulta los totales de ventas y los productos mas vendidos dentro de un rango de fechas.
     *
     * @param rangoFechas intervalo de fechas a consultar
     * @param limiteProductos cantidad maxima de productos mas vendidos a incluir; debe ser mayor que cero
     * @return resumen con indicadores del periodo
     * @throws SQLException si ocurre un error de acceso a la base de datos
     */
    ResumenVentas obtenerResumenVentas(RangoFechas rangoFechas, int limiteProductos) throws SQLException;
}