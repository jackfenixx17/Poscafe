package com.poscafe.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.poscafe.dao.ReporteDAOEnMemoria;
import com.poscafe.modelo.CorreoElectronico;
import com.poscafe.modelo.PeriodoReporte;
import com.poscafe.modelo.ProductoMasVendido;
import com.poscafe.modelo.RangoFechas;
import com.poscafe.modelo.ResumenVentas;
import com.poscafe.modelo.RolUsuario;
import com.poscafe.modelo.Usuario;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Pruebas unitarias para la generacion de reportes y el calculo del ticket promedio en {@link ReporteService}.
 */
class ReporteServiceTest {
    private ReporteDAOEnMemoria reporteDAO;
    private ReporteService reporteService;
    private Usuario administrador;
    private Usuario cajero;

    @BeforeEach
    void configurarEscenario() {
        reporteDAO = new ReporteDAOEnMemoria();
        reporteService = new ReporteService(reporteDAO);

        administrador = new Usuario(
                1,
                "Admin Reportes",
                new CorreoElectronico("admin@poscafe.com"),
                "hashValido",
                RolUsuario.ADMINISTRADOR,
                true,
                null);

        cajero = new Usuario(
                2,
                "Cajero Turno",
                new CorreoElectronico("cajero@poscafe.com"),
                "hashValido",
                RolUsuario.CAJERO,
                true,
                null);
    }

    @Test
    void debeGenerarReportePorPeriodoYCalcularTicketPromedioConPrecision() throws SQLException {
        List<ProductoMasVendido> productos = List.of(
                new ProductoMasVendido("Capuchino", 4, new BigDecimal("220.00")),
                new ProductoMasVendido("Americano", 2, new BigDecimal("80.00")));
        reporteDAO.configurarResultado(3, new BigDecimal("300.00"), productos);
        LocalDate fechaReferencia = LocalDate.of(2026, 12, 5);

        ResumenVentas resumen = reporteService.generarReportePorPeriodo(
                administrador, PeriodoReporte.ULTIMA_SEMANA, fechaReferencia);

        assertEquals(new RangoFechas(LocalDate.of(2026, 11, 29), fechaReferencia),
                reporteDAO.getUltimoRangoConsultado());
        assertEquals(10, reporteDAO.getUltimoLimiteConsultado());
        assertEquals(3, resumen.getCantidadVentas());
        assertEquals(new BigDecimal("300.00"), resumen.getTotalVendido());
        assertEquals(new BigDecimal("100.00"), resumen.calcularTicketPromedio());
        assertEquals(2, resumen.getProductosMasVendidos().size());
    }

    @Test
    void debeDevolverTicketPromedioCeroCuandoNoHayVentas() throws SQLException {
        reporteDAO.configurarResultado(0, BigDecimal.ZERO, List.of());

        ResumenVentas resumen = reporteService.generarReportePorRango(
                administrador,
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2026, 12, 5));

        assertEquals(0, resumen.getCantidadVentas());
        assertEquals(new BigDecimal("0.00"), resumen.getTotalVendido());
        assertEquals(new BigDecimal("0.00"), resumen.calcularTicketPromedio());
    }

    @Test
    void debeRechazarConsultaDeRangoInvertido() {
        assertThrows(
                IllegalArgumentException.class,
                () -> reporteService.generarReportePorRango(
                        administrador,
                        LocalDate.of(2026, 12, 10),
                        LocalDate.of(2026, 12, 5)));
    }

    @Test
    void debeImpedirConsultaDeReportesACajero() {
        assertThrows(
                SecurityException.class,
                () -> reporteService.generarReportePorPeriodo(
                        cajero, PeriodoReporte.HOY, LocalDate.of(2026, 12, 5)));
    }
}