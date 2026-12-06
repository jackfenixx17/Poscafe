package com.poscafe.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.poscafe.dao.UsuarioDAOEnMemoria;
import com.poscafe.modelo.CorreoElectronico;
import com.poscafe.modelo.RolUsuario;
import com.poscafe.modelo.Usuario;
import com.poscafe.seguridad.PasswordHasher;
import java.sql.SQLException;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Pruebas unitarias para los diferentes casos de autenticacion de {@link AuthService}.
 */
class AuthServiceTest {
    private static final String CORREO_ADMIN = "admin@poscafe.com";
    private static final String CONTRASENA_VALIDA = "Admin123!";

    private UsuarioDAOEnMemoria usuarioDAO;
    private PasswordHasher passwordHasher;
    private AuthService authService;

    @BeforeEach
    void configurarEscenario() throws SQLException {
        usuarioDAO = new UsuarioDAOEnMemoria();
        passwordHasher = new PasswordHasher();
        authService = new AuthService(usuarioDAO, passwordHasher);

        String hash = passwordHasher.generarHash(CONTRASENA_VALIDA);
        Usuario admin = new Usuario(
                "Administrador Principal",
                new CorreoElectronico(CORREO_ADMIN),
                hash,
                RolUsuario.ADMINISTRADOR);
        usuarioDAO.registrar(admin);
    }

    @Test
    void debeAutenticarUsuarioActivoConCredencialesCorrectas() throws SQLException {
        Optional<Usuario> resultado = authService.iniciarSesion("ADMIN@poscafe.com", CONTRASENA_VALIDA);

        assertTrue(resultado.isPresent());
        assertEquals(CORREO_ADMIN, resultado.get().getCorreoTexto());
        assertEquals(RolUsuario.ADMINISTRADOR, resultado.get().getRol());
    }

    @Test
    void debeRechazarContrasenaIncorrecta() throws SQLException {
        Optional<Usuario> resultado = authService.iniciarSesion(CORREO_ADMIN, "Incorrecta99");

        assertTrue(resultado.isEmpty());
    }

    @Test
    void debeRechazarUsuarioInexistente() throws SQLException {
        Optional<Usuario> resultado = authService.iniciarSesion("noexiste@poscafe.com", CONTRASENA_VALIDA);

        assertTrue(resultado.isEmpty());
    }

    @Test
    void debeRechazarCuentaDesactivada() throws SQLException {
        usuarioDAO.desactivar(1);

        Optional<Usuario> resultado = authService.iniciarSesion(CORREO_ADMIN, CONTRASENA_VALIDA);

        assertTrue(resultado.isEmpty());
    }

    @Test
    void debeRechazarEntradasVaciasOFormatoDeCorreoInvalido() throws SQLException {
        assertTrue(authService.iniciarSesion("", CONTRASENA_VALIDA).isEmpty());
        assertTrue(authService.iniciarSesion(CORREO_ADMIN, "").isEmpty());
        assertTrue(authService.iniciarSesion("correo-invalido", CONTRASENA_VALIDA).isEmpty());
    }
}