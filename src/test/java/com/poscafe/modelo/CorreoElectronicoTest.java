package com.poscafe.modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

/**
 * Pruebas unitarias para la normalizacion y validacion de {@link CorreoElectronico}.
 */
class CorreoElectronicoTest {

    @Test
    void debeNormalizarEspaciosYMayusculas() {
        CorreoElectronico correo = new CorreoElectronico("  Admin@PosCafe.COM  ");

        assertEquals("admin@poscafe.com", correo.getValor());
    }

    @Test
    void debeAceptarCorreoEnLongitudMaximaPermitida() {
        String dominio = "@poscafe.com";
        String prefijo = "a".repeat(100 - dominio.length());
        String correoLimite = prefijo + dominio;

        CorreoElectronico correo = new CorreoElectronico(correoLimite);

        assertEquals(100, correo.getValor().length());
    }

    @Test
    void debeRechazarCorreoQueExcedeLongitudMaxima() {
        String dominio = "@poscafe.com";
        String prefijo = "a".repeat(101 - dominio.length());
        String correoExcedido = prefijo + dominio;

        assertThrows(IllegalArgumentException.class, () -> new CorreoElectronico(correoExcedido));
    }

    @Test
    void debeRechazarCorreoNuloOVacio() {
        assertThrows(IllegalArgumentException.class, () -> new CorreoElectronico(null));
        assertThrows(IllegalArgumentException.class, () -> new CorreoElectronico("   "));
    }

    @Test
    void debeRechazarCorreoConFormatoInvalido() {
        assertThrows(IllegalArgumentException.class, () -> new CorreoElectronico("sin-arroba.com"));
        assertThrows(IllegalArgumentException.class, () -> new CorreoElectronico("usuario@dominio"));
        assertThrows(IllegalArgumentException.class, () -> new CorreoElectronico("usuario con@espacio.com"));
    }
}