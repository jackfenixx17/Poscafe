package com.poscafe.modelo;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Objects;

/**
 * Representa un rango de fechas para consultar reportes.
 */
public final class RangoFechas {
    private static final int DIAS_RETROCESO_SEMANA = 6;
    private static final int MESES_RETROCESO_MES = 1;

    private final LocalDate fechaInicio;
    private final LocalDate fechaFin;

    /**
     * Crea un rango de fechas y verifica que sea válido.
     *
     * @param fechaInicio primer dia incluido en el rango
     * @param fechaFin ultimo dia incluido en el rango
     * @throws IllegalArgumentException si alguna fecha es nula o el rango esta invertido
     */
    public RangoFechas(LocalDate fechaInicio, LocalDate fechaFin) {
        if (fechaInicio == null || fechaFin == null) {
            throw new IllegalArgumentException("Las fechas de inicio y fin son obligatorias.");
        }
        if (fechaInicio.isAfter(fechaFin)) {
            throw new IllegalArgumentException("La fecha de inicio no puede ser posterior a la fecha de fin.");
        }
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
    }

    /**
     * Construye un rango de fechas a partir de un periodo predefinido tomando una fecha de referencia.
     *
     * @param periodo periodo solicitado (hoy, ultima semana o ultimo mes)
     * @param fechaReferencia fecha hasta la que se realizará la consulta
     * @return rango de fechas calculado
     * @throws IllegalArgumentException si el periodo o la fecha de referencia son nulos
     */
    public static RangoFechas desdePeriodo(PeriodoReporte periodo, LocalDate fechaReferencia) {
        if (periodo == null) {
            throw new IllegalArgumentException("El periodo del reporte es obligatorio.");
        }
        if (fechaReferencia == null) {
            throw new IllegalArgumentException("La fecha de referencia es obligatoria.");
        }

        LocalDate inicio = switch (periodo) {
            case HOY -> fechaReferencia;
            case ULTIMA_SEMANA -> fechaReferencia.minusDays(DIAS_RETROCESO_SEMANA);
            case ULTIMO_MES -> fechaReferencia.minusMonths(MESES_RETROCESO_MES);
        };
        return new RangoFechas(inicio, fechaReferencia);
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public LocalDate getFechaFin() {
        return fechaFin;
    }

    /**
     * Obtiene la fecha de inicio del primer dia del rango a las 00:00:00.
     *
     * @return fecha y hora de inicio
     */
    public LocalDateTime getInicioDelDia() {
        return fechaInicio.atStartOfDay();
    }

    /**
     * Obtiene la fecha final del ultimo dia del rango a las 23:59:59.999999999.
     *
     * @return fecha y hora de cierre
     */
    public LocalDateTime getFinDelDia() {
        return fechaFin.atTime(LocalTime.MAX);
    }

    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (!(otro instanceof RangoFechas)) {
            return false;
        }
        RangoFechas rango = (RangoFechas) otro;
        return Objects.equals(fechaInicio, rango.fechaInicio)
                && Objects.equals(fechaFin, rango.fechaFin);
    }

    @Override
    public int hashCode() {
        return Objects.hash(fechaInicio, fechaFin);
    }
}