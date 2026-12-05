package com.poscafe.servicio;

import com.poscafe.dao.UsuarioDAO;
import com.poscafe.modelo.CorreoElectronico;
import com.poscafe.modelo.Usuario;
import com.poscafe.seguridad.PasswordHasher;
import java.sql.SQLException;
import java.util.Optional;

/**
 * Maneja el inicio de sesión de los trabajadores de PosCafe (corresponde al RF-01).
 */
public class AuthService {
    private final UsuarioDAO usuarioDAO;
    private final PasswordHasher passwordHasher;

    /**
     * Crea el servicio con el DAO y el verificador de contraseñas.
     *
     * @param usuarioDAO repositorio de consulta de usuarios
     * @param passwordHasher herramienta para verificar contraseñas
     * @throws IllegalArgumentException si alguna dependencia es nula
     */
    public AuthService(UsuarioDAO usuarioDAO, PasswordHasher passwordHasher) {
        if (usuarioDAO == null) {
            throw new IllegalArgumentException("El DAO de usuarios es obligatorio.");
        }
        if (passwordHasher == null) {
            throw new IllegalArgumentException("El verificador de contrasenas es obligatorio.");
        }
        this.usuarioDAO = usuarioDAO;
        this.passwordHasher = passwordHasher;
    }

    /**
     * Verifica las credenciales y comprueba que el usuario esté activo.
     *
     * @param correoTexto correo electronico ingresado por el trabajador
     * @param contrasenaPlana contrasena en texto plano ingresada
     * @return usuario autenticado, o vacio si las credenciales son invalidas o la cuenta esta inactiva
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    public Optional<Usuario> iniciarSesion(String correoTexto, String contrasenaPlana) throws SQLException {
        if (correoTexto == null || correoTexto.isBlank() || contrasenaPlana == null || contrasenaPlana.isEmpty()) {
            return Optional.empty();
        }

        CorreoElectronico correo;
        try {
            correo = new CorreoElectronico(correoTexto);
        } catch (IllegalArgumentException excepcion) {
            return Optional.empty();
        }

        Optional<Usuario> usuarioEncontrado = usuarioDAO.buscarPorCorreo(correo);
        if (usuarioEncontrado.isEmpty()) {
            return Optional.empty();
        }

        Usuario usuario = usuarioEncontrado.get();
        if (!usuario.isActivo()) {
            return Optional.empty();
        }

        boolean contrasenaValida = passwordHasher.verificar(contrasenaPlana, usuario.getContrasenaHash());
        if (!contrasenaValida) {
            return Optional.empty();
        }
        return Optional.of(usuario);
    }
}