package com.poscafe.vista;

import com.poscafe.modelo.PeriodoReporte;
import com.poscafe.modelo.ProductoMasVendido;
import com.poscafe.modelo.RangoFechas;
import com.poscafe.modelo.ResumenVentas;
import com.poscafe.modelo.Usuario;
import com.poscafe.servicio.ReporteService;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 * Panel grafico para consultar reportes de ventas por periodo o rango de fechas (RF-08).
 */
public class PanelReportesVentas extends JPanel {
    private static final int MARGEN_PANEL = 12;
    private static final int ESPACIO_LAYOUT = 10;
    private static final int ESPACIO_FILTROS = 6;
    private static final int ESPACIO_CONTROLES = 8;
    private static final int ANCHO_CAMPO_FECHA = 10;
    private static final int FILAS_FILTRO = 2;
    private static final int COLUMNAS_RESUMEN = 3;
    private static final String[] COLUMNAS_PRODUCTOS = {"Producto", "Unidades vendidas", "Ingresos ($)"};

    private final Usuario usuarioActual;
    private final ReporteService reporteService;

    private final JComboBox<PeriodoReporte> selectorPeriodo;
    private final JTextField campoFechaInicio;
    private final JTextField campoFechaFin;
    private final JLabel etiquetaCantidadVentas;
    private final JLabel etiquetaTotalVendido;
    private final JLabel etiquetaTicketPromedio;
    private final JLabel etiquetaRangoConsultado;
    private final DefaultTableModel modeloProductos;

    public PanelReportesVentas(Usuario usuarioActual, ReporteService reporteService) {
        if (usuarioActual == null || reporteService == null) {
            throw new IllegalArgumentException("El usuario autenticado y el servicio son obligatorios.");
        }
        this.usuarioActual = usuarioActual;
        this.reporteService = reporteService;

        String fechaHoy = LocalDate.now().toString();
        this.selectorPeriodo = new JComboBox<>(PeriodoReporte.values());
        this.campoFechaInicio = new JTextField(fechaHoy, ANCHO_CAMPO_FECHA);
        this.campoFechaFin = new JTextField(fechaHoy, ANCHO_CAMPO_FECHA);
        this.etiquetaCantidadVentas = new JLabel("Ventas: 0");
        this.etiquetaTotalVendido = new JLabel("Total vendido: $0.00");
        this.etiquetaTicketPromedio = new JLabel("Ticket promedio: $0.00");
        this.etiquetaRangoConsultado = new JLabel("Periodo consultado: -");
        this.modeloProductos = crearModeloSoloLectura();

        inicializarComponentes();
        consultarPorPeriodo();
    }

    private void inicializarComponentes() {
        setLayout(new BorderLayout(ESPACIO_LAYOUT, ESPACIO_LAYOUT));
        setBorder(BorderFactory.createEmptyBorder(MARGEN_PANEL, MARGEN_PANEL, MARGEN_PANEL, MARGEN_PANEL));

        JPanel panelSuperior = new JPanel(new BorderLayout(0, ESPACIO_LAYOUT));
        panelSuperior.add(crearPanelFiltros(), BorderLayout.NORTH);
        panelSuperior.add(crearPanelIndicadores(), BorderLayout.SOUTH);

        JTable tablaProductos = new JTable(modeloProductos);
        JScrollPane panelTabla = new JScrollPane(tablaProductos);
        panelTabla.setBorder(BorderFactory.createTitledBorder("Productos mas vendidos del periodo"));

        add(panelSuperior, BorderLayout.NORTH);
        add(panelTabla, BorderLayout.CENTER);
        add(etiquetaRangoConsultado, BorderLayout.SOUTH);
    }

    private DefaultTableModel crearModeloSoloLectura() {
        return new DefaultTableModel(COLUMNAS_PRODUCTOS, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
    }

    private JPanel crearPanelFiltros() {
        JPanel filtros = new JPanel(new GridLayout(FILAS_FILTRO, 1, 0, ESPACIO_FILTROS));
        filtros.setBorder(BorderFactory.createTitledBorder("Filtros de consulta"));

        JPanel filaPeriodo = new JPanel(new FlowLayout(FlowLayout.LEFT, ESPACIO_CONTROLES, 0));
        JButton botonPeriodo = new JButton("Consultar periodo");
        botonPeriodo.addActionListener(evento -> consultarPorPeriodo());
        filaPeriodo.add(new JLabel("Periodo:"));
        filaPeriodo.add(selectorPeriodo);
        filaPeriodo.add(botonPeriodo);

        JPanel filaRango = new JPanel(new FlowLayout(FlowLayout.LEFT, ESPACIO_CONTROLES, 0));
        JButton botonRango = new JButton("Consultar rango");
        botonRango.addActionListener(evento -> consultarPorRango());
        filaRango.add(new JLabel("Desde (AAAA-MM-DD):"));
        filaRango.add(campoFechaInicio);
        filaRango.add(new JLabel("Hasta (AAAA-MM-DD):"));
        filaRango.add(campoFechaFin);
        filaRango.add(botonRango);

        filtros.add(filaPeriodo);
        filtros.add(filaRango);
        return filtros;
    }

    private JPanel crearPanelIndicadores() {
        JPanel indicadores = new JPanel(new GridLayout(1, COLUMNAS_RESUMEN, ESPACIO_LAYOUT, 0));
        indicadores.setBorder(BorderFactory.createTitledBorder("Resumen del periodo"));
        indicadores.add(etiquetaCantidadVentas);
        indicadores.add(etiquetaTotalVendido);
        indicadores.add(etiquetaTicketPromedio);
        return indicadores;
    }

    private void consultarPorPeriodo() {
        PeriodoReporte periodo = (PeriodoReporte) selectorPeriodo.getSelectedItem();
        try {
            ResumenVentas resumen = reporteService.generarReportePorPeriodo(usuarioActual, periodo);
            mostrarResumen(resumen);
        } catch (IllegalArgumentException | SecurityException excepcion) {
            mostrarMensajeError(excepcion.getMessage());
        } catch (SQLException excepcion) {
            mostrarMensajeError("No fue posible consultar el reporte de ventas en la base de datos.");
        }
    }

    private void consultarPorRango() {
        LocalDate fechaInicio;
        LocalDate fechaFin;
        try {
            fechaInicio = LocalDate.parse(campoFechaInicio.getText().trim());
            fechaFin = LocalDate.parse(campoFechaFin.getText().trim());
        } catch (DateTimeParseException excepcion) {
            mostrarMensajeError("Ingrese las fechas con el formato AAAA-MM-DD (por ejemplo, 2026-12-05).");
            return;
        }

        try {
            ResumenVentas resumen = reporteService.generarReportePorRango(usuarioActual, fechaInicio, fechaFin);
            mostrarResumen(resumen);
        } catch (IllegalArgumentException | SecurityException excepcion) {
            mostrarMensajeError(excepcion.getMessage());
        } catch (SQLException excepcion) {
            mostrarMensajeError("No fue posible consultar el reporte de ventas en la base de datos.");
        }
    }

    private void mostrarResumen(ResumenVentas resumen) {
        etiquetaCantidadVentas.setText("Ventas: " + resumen.getCantidadVentas());
        etiquetaTotalVendido.setText("Total vendido: $" + resumen.getTotalVendido().toPlainString());
        etiquetaTicketPromedio.setText("Ticket promedio: $" + resumen.calcularTicketPromedio().toPlainString());

        RangoFechas rango = resumen.getRangoFechas();
        etiquetaRangoConsultado.setText(
                "Periodo consultado: " + rango.getFechaInicio() + " al " + rango.getFechaFin());

        modeloProductos.setRowCount(0);
        for (ProductoMasVendido producto : resumen.getProductosMasVendidos()) {
            modeloProductos.addRow(new Object[]{
                producto.getNombreProducto(),
                producto.getUnidadesVendidas(),
                "$" + producto.getIngresosGenerados().toPlainString()
            });
        }
    }

    private void mostrarMensajeError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Reportes de ventas", JOptionPane.ERROR_MESSAGE);
    }
}