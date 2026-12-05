package com.poscafe.servicio;

import com.poscafe.dao.ReporteDAO;
import com.poscafe.modelo.PeriodoReporte;
import com.poscafe.modelo.RangoFechas;
import com.poscafe.modelo.ResumenVentas;
import com.poscafe.modelo.Usuario;
import java.sql.SQLException;
import java.time.LocalDate;

/**
 * Maneja la generación de reportes de ventas por periodo o rango de fechas (corresponde a RF-08).
 */
public class ReporteService {
    private static final int LIMITE_PRODUCTOS_MAS_VENDIDOS = 10;

    private final ReporteDAO reporteDAO;

    /**
     * Crea el servicio de reportes con el DAO indicado.
     *
     * @param reporteDAO acceso a las consultas de reportes
     * @throws IllegalArgumentException si {@code reporteDAO} es nulo
     */
    public ReporteService(ReporteDAO reporteDAO) {
        if (reporteDAO == null) {
            throw new IllegalArgumentException("El DAO de reportes es obligatorio.");
        }
        this.reporteDAO = reporteDAO;
    }

    /**
     * Genera un reporte de ventas para un periodo seleccionado usando la fecha actual.
     *
     * @param solicitante administrador que consulta el reporte
     * @param periodo periodo predefinido (hoy, ultima semana o ultimo mes)
     * @return resumen de ventas del periodo
     * @throws SecurityException si el solicitante no es un administrador activo
     * @throws IllegalArgumentException si el periodo es nulo
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    public ResumenVentas generarReportePorPeriodo(Usuario solicitante, PeriodoReporte periodo) throws SQLException {
        return generarReportePorPeriodo(solicitante, periodo, LocalDate.now());
    }

    /**
     * Genera un reporte de ventas para un periodo tomando como referencia una fecha.
     *
     * @param solicitante administrador que consulta el reporte
     * @param periodo periodo predefinido
     * @param fechaReferencia fecha limite superior del reporte
     * @return resumen de ventas del periodo
     * @throws SecurityException si el solicitante no es un administrador activo
     * @throws IllegalArgumentException si el periodo o la fecha de referencia son nulos
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    public ResumenVentas generarReportePorPeriodo(
            Usuario solicitante,
            PeriodoReporte periodo,
            LocalDate fechaReferencia) throws SQLException {
        validarPermisoAdministrador(solicitante);
        RangoFechas rango = RangoFechas.desdePeriodo(periodo, fechaReferencia);
        return reporteDAO.obtenerResumenVentas(rango, LIMITE_PRODUCTOS_MAS_VENDIDOS);
    }

    /**
     * Genera un reporte de ventas para un rango de fechas personalizado.
     *
     * @param solicitante administrador que consulta el reporte
     * @param fechaInicio fecha inicial del reporte
     * @param fechaFin fecha final del reporte
     * @return resumen de ventas del rango solicitado
     * @throws SecurityException si el solicitante no es un administrador activo
     * @throws IllegalArgumentException si alguna fecha es nula o el rango esta invertido
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    public ResumenVentas generarReportePorRango(
            Usuario solicitante,
            LocalDate fechaInicio,
            LocalDate fechaFin) throws SQLException {
        validarPermisoAdministrador(solicitante);
        RangoFechas rango = new RangoFechas(fechaInicio, fechaFin);
        return reporteDAO.obtenerResumenVentas(rango, LIMITE_PRODUCTOS_MAS_VENDIDOS);
    }

    private void validarPermisoAdministrador(Usuario solicitante) {
        if (solicitante == null || !solicitante.isActivo() || !solicitante.esAdministrador()) {
            throw new SecurityException("Solo un administrador activo puede consultar reportes de ventas.");
        }
    }
}