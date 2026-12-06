package com.poscafe.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.poscafe.dao.UsuarioDAOEnMemoria;
import com.poscafe.modelo.CorreoElectronico;
import com.poscafe.modelo.RolUsuario;
import com.poscafe.modelo.Usuario;
import com.poscafe.seguridad.PasswordHasher;
import java.sql.SQLException;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Pruebas unitarias para las reglas de negocio de {@link UsuarioService}.
 */
class UsuarioServiceTest {
    private UsuarioDAOEnMemoria usuarioDAO;
    private PasswordHasher passwordHasher;
    private UsuarioService usuarioService;
    private Usuario administrador;
    private Usuario cajero;

    @BeforeEach
    void configurarEscenario() throws SQLException {
        usuarioDAO = new UsuarioDAOEnMemoria();
        passwordHasher = new PasswordHasher();
        usuarioService = new UsuarioService(usuarioDAO, passwordHasher);

        administrador = usuarioDAO.registrar(new Usuario(
                "Admin Base",
                new CorreoElectronico("admin@poscafe.com"),
                passwordHasher.generarHash("Admin123!"),
                RolUsuario.ADMINISTRADOR));

        cajero = usuarioDAO.registrar(new Usuario(
                "Carlos Cajero",
                new CorreoElectronico("carlos@poscafe.com"),
                passwordHasher.generarHash("Cajero123!"),
                RolUsuario.CAJERO));
    }

    @Test
    void debeRegistrarNuevoUsuarioConContrasenaEnLongitudMinima() throws SQLException {
        Usuario registrado = usuarioService.registrarUsuario(
                administrador,
                "Laura Perez",
                "laura@poscafe.com",
                "12345678",
                RolUsuario.CAJERO);

        assertTrue(registrado.getIdUsuario() > 0);
        assertTrue(registrado.isActivo());
        assertTrue(passwordHasher.verificar("12345678", registrado.getContrasenaHash()));
    }

    @Test
    void debeRechazarContrasenaMenorALongitudMinima() {
        assertThrows(
                IllegalArgumentException.class,
                () -> usuarioService.registrarUsuario(
                        administrador,
                        "Laura Perez",
                        "laura@poscafe.com",
                        "1234567",
                        RolUsuario.CAJERO));
    }

    @Test
    void debeRechazarCorreoDuplicadoAlRegistrar() {
        assertThrows(
                IllegalArgumentException.class,
                () -> usuarioService.registrarUsuario(
                        administrador,
                        "Otro Usuario",
                        "CARLOS@poscafe.com",
                        "ClaveSegura1",
                        RolUsuario.CAJERO));
    }

    @Test
    void debeImpedirOperacionesAUsuarioSinRolAdministrador() {
        assertThrows(
                SecurityException.class,
                () -> usuarioService.listarUsuarios(cajero));

        assertThrows(
                SecurityException.class,
                () -> usuarioService.desactivarUsuario(cajero, administrador.getIdUsuario()));
    }

    @Test
    void debeActualizarDatosYPermitirConservarElMismoCorreo() throws SQLException {
        Usuario actualizado = usuarioService.actualizarDatosUsuario(
                administrador,
                cajero.getIdUsuario(),
                "Carlos Mendez",
                "carlos@poscafe.com",
                RolUsuario.ADMINISTRADOR);

        assertEquals("Carlos Mendez", actualizado.getNombre());
        assertEquals(RolUsuario.ADMINISTRADOR, actualizado.getRol());
    }

    @Test
    void debeImpedirQueElAdministradorSeQuiteSuPropioRol() {
        assertThrows(
                IllegalArgumentException.class,
                () -> usuarioService.actualizarDatosUsuario(
                        administrador,
                        administrador.getIdUsuario(),
                        "Admin Base",
                        "admin@poscafe.com",
                        RolUsuario.CAJERO));
    }

    @Test
    void debeCambiarContrasenaYVerificarNuevoHash() throws SQLException {
        usuarioService.cambiarContrasena(administrador, cajero.getIdUsuario(), "NuevaClave2026");

        Usuario actualizado = usuarioDAO.buscarPorId(cajero.getIdUsuario()).orElseThrow();
        assertTrue(passwordHasher.verificar("NuevaClave2026", actualizado.getContrasenaHash()));
        assertFalse(passwordHasher.verificar("Cajero123!", actualizado.getContrasenaHash()));
    }

    @Test
    void debeDesactivarYReactivarCuentaConBajaLogica() throws SQLException {
        usuarioService.desactivarUsuario(administrador, cajero.getIdUsuario());
        assertFalse(usuarioDAO.buscarPorId(cajero.getIdUsuario()).orElseThrow().isActivo());

        usuarioService.activarUsuario(administrador, cajero.getIdUsuario());
        assertTrue(usuarioDAO.buscarPorId(cajero.getIdUsuario()).orElseThrow().isActivo());
    }

    @Test
    void debeImpedirQueElAdministradorDesactiveSuPropiaCuenta() {
        assertThrows(
                IllegalArgumentException.class,
                () -> usuarioService.desactivarUsuario(administrador, administrador.getIdUsuario()));
    }

    @Test
    void debeBuscarUsuariosPorTextoDeNombreOCorreo() throws SQLException {
        List<Usuario> encontrados = usuarioService.buscarUsuarios(administrador, "carlos");

        assertEquals(1, encontrados.size());
        assertEquals("carlos@poscafe.com", encontrados.get(0).getCorreoTexto());
    }
}