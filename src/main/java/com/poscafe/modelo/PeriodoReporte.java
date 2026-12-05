package com.poscafe.modelo;

/**
 * Periodos disponibles para consultar reportes basicos de ventas (corresponde a RF-08).
 */
public enum PeriodoReporte {
    HOY("Hoy"),
    ULTIMA_SEMANA("Ultima semana"),
    ULTIMO_MES("Ultimo mes");

    private final String etiqueta;

    PeriodoReporte(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}