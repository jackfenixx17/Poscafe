package com.poscafe.servicio;

import com.poscafe.dao.UsuarioDAO;
import com.poscafe.modelo.CorreoElectronico;
import com.poscafe.modelo.RolUsuario;
import com.poscafe.modelo.Usuario;
import com.poscafe.seguridad.PasswordHasher;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Implementa las reglas de negocio para la administracion de usuarios y roles (corresponde a RF-02).
 */
public class UsuarioService {
    private static final int LONGITUD_MINIMA_CONTRASENA = 8;
    private static final int LONGITUD_MAXIMA_CONTRASENA = 64;

    private final UsuarioDAO usuarioDAO;
    private final PasswordHasher passwordHasher;

    /**
     * Crea el servicio con el DAO y el generador de hashes.
     *
     * @param usuarioDAO repositorio de persistencia de usuarios
     * @param passwordHasher herramienta para generar hashes de contraseñas
     * @throws IllegalArgumentException si alguna dependencia es nula
     */
    public UsuarioService(UsuarioDAO usuarioDAO, PasswordHasher passwordHasher) {
        if (usuarioDAO == null) {
            throw new IllegalArgumentException("El DAO de usuarios es obligatorio.");
        }
        if (passwordHasher == null) {
            throw new IllegalArgumentException("El generador de hashes es obligatorio.");
        }
        this.usuarioDAO = usuarioDAO;
        this.passwordHasher = passwordHasher;
    }

    /**
     * Obtiene la lista completa de usuarios registrados.
     *
     * @param solicitante usuario autenticado que solicita la consulta
     * @return lista de usuarios ordenados por nombre
     * @throws SecurityException si el solicitante no es un administrador activo
     * @throws SQLException si ocurre un error de acceso a la base de datos
     */
    public List<Usuario> listarUsuarios(Usuario solicitante) throws SQLException {
        validarPermisoAdministrador(solicitante);
        return usuarioDAO.listarTodos();
    }

    /**
     * Filtra usuarios por coincidencias en nombre o correo electronico.
     *
     * @param solicitante usuario autenticado que solicita la busqueda
     * @param criterio texto que se desea buscar; si está vacío, devuelve todos los usuarios
     * @return lista de usuarios coincidentes
     * @throws SecurityException si el solicitante no es un administrador activo
     * @throws SQLException si ocurre un error de acceso a la base de datos
     */
    public List<Usuario> buscarUsuarios(Usuario solicitante, String criterio) throws SQLException {
        validarPermisoAdministrador(solicitante);
        return usuarioDAO.buscarPorTexto(criterio);
    }

    /**
     * Registra una cuenta nueva y valida que el correo no esté registrado.
     *
     * @param solicitante administrador que realiza el registro
     * @param nombre nombre completo del trabajador
     * @param correoTexto correo electronico unico
     * @param contrasenaPlana contrasena de entre 8 y 64 caracteres
     * @param rol rol asignado al usuario
     * @return usuario registrado con su identificador asignado
     * @throws SecurityException si el solicitante no es un administrador activo
     * @throws IllegalArgumentException si los datos son invalidos o el correo ya esta registrado
     * @throws SQLException si ocurre un error al persistir el usuario
     */
    public Usuario registrarUsuario(
            Usuario solicitante,
            String nombre,
            String correoTexto,
            String contrasenaPlana,
            RolUsuario rol) throws SQLException {
        validarPermisoAdministrador(solicitante);
        validarContrasenaPlana(contrasenaPlana);

        CorreoElectronico correo = new CorreoElectronico(correoTexto);
        if (usuarioDAO.buscarPorCorreo(correo).isPresent()) {
            throw new IllegalArgumentException("Ya existe un usuario registrado con ese correo electronico.");
        }

        String contrasenaHash = passwordHasher.generarHash(contrasenaPlana);
        Usuario nuevoUsuario = new Usuario(nombre, correo, contrasenaHash, rol);
        return usuarioDAO.registrar(nuevoUsuario);
    }

    /**
     * Modifica el nombre, correo y rol de un usuario existente.
     *
     * @param solicitante administrador que realiza la modificacion
     * @param idUsuario identificador del usuario a modificar
     * @param nombre nuevo nombre completo
     * @param correoTexto nuevo correo electronico
     * @param rol nuevo rol asignado
     * @return usuario con sus datos actualizados
     * @throws SecurityException si el solicitante no es un administrador activo
     * @throws IllegalArgumentException si el usuario no existe, el correo ya pertenece a otro usuario o intenta quitarse su propio rol de administrador
     * @throws SQLException si ocurre un error al actualizar la base de datos
     */
    public Usuario actualizarDatosUsuario(
            Usuario solicitante,
            int idUsuario,
            String nombre,
            String correoTexto,
            RolUsuario rol) throws SQLException {
        validarPermisoAdministrador(solicitante);
        Usuario existente = obtenerUsuarioObligatorio(idUsuario);

        if (rol == null) {
            throw new IllegalArgumentException("El rol del usuario es obligatorio.");
        }
        // Evita que el administrador en sesion pierda sus propios permisos y deje el sistema sin acceso administrativo.
        if (solicitante.getIdUsuario() == idUsuario && rol != RolUsuario.ADMINISTRADOR) {
            throw new IllegalArgumentException("No puede cambiar su propio rol de administrador.");
        }

        CorreoElectronico nuevoCorreo = new CorreoElectronico(correoTexto);
        validarCorreoDisponibleParaActualizacion(nuevoCorreo, idUsuario);

        existente.setNombre(nombre);
        existente.setCorreo(nuevoCorreo);
        existente.setRol(rol);

        usuarioDAO.actualizarDatos(existente);
        return existente;
    }

    /**
     * Cambia la contraseña de un usuario existente almacenando un nuevo hash con sal.
     *
     * @param solicitante administrador que realiza el cambio
     * @param idUsuario identificador del usuario
     * @param nuevaContrasena contrasena nueva de entre 8 y 64 caracteres
     * @throws SecurityException si el solicitante no es un administrador activo
     * @throws IllegalArgumentException si el usuario no existe o la contrasena no cumple las reglas
     * @throws SQLException si ocurre un error al actualizar la base de datos
     */
    public void cambiarContrasena(Usuario solicitante, int idUsuario, String nuevaContrasena) throws SQLException {
        validarPermisoAdministrador(solicitante);
        obtenerUsuarioObligatorio(idUsuario);
        validarContrasenaPlana(nuevaContrasena);

        String nuevoHash = passwordHasher.generarHash(nuevaContrasena);
        usuarioDAO.actualizarContrasena(idUsuario, nuevoHash);
    }

    /**
     * Desactiva la cuenta de un usuario mediante baja logica (RF-02).
     *
     * @param solicitante administrador que ejecuta la baja
     * @param idUsuario identificador del usuario a desactivar
     * @throws SecurityException si el solicitante no es un administrador activo
     * @throws IllegalArgumentException si intenta desactivar su propia cuenta, el usuario no existe o ya esta inactivo
     * @throws SQLException si ocurre un error al actualizar el estado
     */
    public void desactivarUsuario(Usuario solicitante, int idUsuario) throws SQLException {
        validarPermisoAdministrador(solicitante);
        if (solicitante.getIdUsuario() == idUsuario) {
            throw new IllegalArgumentException("No puede desactivar la cuenta con la que inicio sesion.");
        }

        Usuario existente = obtenerUsuarioObligatorio(idUsuario);
        if (!existente.isActivo()) {
            throw new IllegalArgumentException("La cuenta seleccionada ya se encuentra inactiva.");
        }
        usuarioDAO.desactivar(idUsuario);
    }

    /**
     * Reactiva una cuenta previamente dada de baja.
     *
     * @param solicitante administrador que reactiva la cuenta
     * @param idUsuario identificador del usuario a activar
     * @throws SecurityException si el solicitante no es un administrador activo
     * @throws IllegalArgumentException si el usuario no existe o ya esta activo
     * @throws SQLException si ocurre un error al actualizar el estado
     */
    public void activarUsuario(Usuario solicitante, int idUsuario) throws SQLException {
        validarPermisoAdministrador(solicitante);

        Usuario existente = obtenerUsuarioObligatorio(idUsuario);
        if (existente.isActivo()) {
            throw new IllegalArgumentException("La cuenta seleccionada ya se encuentra activa.");
        }
        usuarioDAO.activar(idUsuario);
    }

    private void validarPermisoAdministrador(Usuario solicitante) {
        if (solicitante == null || !solicitante.isActivo() || !solicitante.esAdministrador()) {
            throw new SecurityException("Solo un administrador activo puede administrar usuarios.");
        }
    }

    private Usuario obtenerUsuarioObligatorio(int idUsuario) throws SQLException {
        if (idUsuario <= 0) {
            throw new IllegalArgumentException("El identificador del usuario debe ser mayor que cero.");
        }
        Optional<Usuario> usuario = usuarioDAO.buscarPorId(idUsuario);
        if (usuario.isEmpty()) {
            throw new IllegalArgumentException("No se encontro el usuario solicitado.");
        }
        return usuario.get();
    }

    private void validarCorreoDisponibleParaActualizacion(CorreoElectronico correo, int idUsuarioActual)
            throws SQLException {
        Optional<Usuario> usuarioConCorreo = usuarioDAO.buscarPorCorreo(correo);
        if (usuarioConCorreo.isPresent() && usuarioConCorreo.get().getIdUsuario() != idUsuarioActual) {
            throw new IllegalArgumentException("Ya existe otro usuario registrado con ese correo electronico.");
        }
    }

    private void validarContrasenaPlana(String contrasenaPlana) {
        if (contrasenaPlana == null || contrasenaPlana.isBlank()) {
            throw new IllegalArgumentException("La contrasena es obligatoria.");
        }
        if (contrasenaPlana.length() < LONGITUD_MINIMA_CONTRASENA) {
            throw new IllegalArgumentException(
                    "La contrasena debe tener al menos " + LONGITUD_MINIMA_CONTRASENA + " caracteres.");
        }
        if (contrasenaPlana.length() > LONGITUD_MAXIMA_CONTRASENA) {
            throw new IllegalArgumentException(
                    "La contrasena no debe exceder " + LONGITUD_MAXIMA_CONTRASENA + " caracteres.");
        }
    }
}