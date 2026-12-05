package com.poscafe.modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/**
 * Pruebas unitarias para el calculo de rangos de fechas y su validacion de {@link RangoFechas}.
 */
class RangoFechasTest {

    @Test
    void debePermitirRangoDeUnSoloDia() {
        LocalDate fecha = LocalDate.of(2026, 12, 5);

        RangoFechas rango = new RangoFechas(fecha, fecha);

        assertEquals(fecha, rango.getFechaInicio());
        assertEquals(fecha, rango.getFechaFin());
    }

    @Test
    void debeRechazarRangoInvertido() {
        LocalDate inicio = LocalDate.of(2026, 12, 10);
        LocalDate fin = LocalDate.of(2026, 12, 5);

        assertThrows(IllegalArgumentException.class, () -> new RangoFechas(inicio, fin));
    }

    @Test
    void debeRechazarFechasNulas() {
        LocalDate fecha = LocalDate.of(2026, 12, 5);

        assertThrows(IllegalArgumentException.class, () -> new RangoFechas(null, fecha));
        assertThrows(IllegalArgumentException.class, () -> new RangoFechas(fecha, null));
    }

    @Test
    void debeCalcularRangoParaPeriodoHoy() {
        LocalDate referencia = LocalDate.of(2026, 12, 5);

        RangoFechas rango = RangoFechas.desdePeriodo(PeriodoReporte.HOY, referencia);

        assertEquals(LocalDate.of(2026, 12, 5), rango.getFechaInicio());
        assertEquals(LocalDate.of(2026, 12, 5), rango.getFechaFin());
    }

    @Test
    void debeCalcularSieteDiasInclusivosParaUltimaSemana() {
        LocalDate referencia = LocalDate.of(2026, 12, 5);

        RangoFechas rango = RangoFechas.desdePeriodo(PeriodoReporte.ULTIMA_SEMANA, referencia);

        assertEquals(LocalDate.of(2026, 11, 29), rango.getFechaInicio());
        assertEquals(LocalDate.of(2026, 12, 5), rango.getFechaFin());
    }

    @Test
    void debeCalcularUnMesHaciaAtrasParaUltimoMes() {
        LocalDate referencia = LocalDate.of(2026, 12, 5);

        RangoFechas rango = RangoFechas.desdePeriodo(PeriodoReporte.ULTIMO_MES, referencia);

        assertEquals(LocalDate.of(2026, 11, 5), rango.getFechaInicio());
        assertEquals(LocalDate.of(2026, 12, 5), rango.getFechaFin());
    }
}