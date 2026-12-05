package com.poscafe.dao;

import com.poscafe.modelo.CorreoElectronico;
import com.poscafe.modelo.Usuario;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Define las operaciones para consultar y guardar usuarios.
 */
public interface UsuarioDAO {

    /**
     * Busca un usuario por su correo electronico normalizado.
     *
     * @param correo correo que se desea buscar
     * @return usuario encontrado o vacio si no existe
     * @throws SQLException si ocurre un error de acceso a la base de datos
     */
    Optional<Usuario> buscarPorCorreo(CorreoElectronico correo) throws SQLException;

    /**
     * Busca un usuario por su ID
     *
     * @param idUsuario identificador del usuario
     * @return usuario encontrado o vacio si no existe
     * @throws SQLException si ocurre un error de acceso a la base de datos
     */
    Optional<Usuario> buscarPorId(int idUsuario) throws SQLException;

    /**
     * Obtiene todos los usuarios registrados ordenados por nombre.
     *
     * @return lista de usuarios; vacia si no existen registros
     * @throws SQLException si ocurre un error de acceso a la base de datos
     */
    List<Usuario> listarTodos() throws SQLException;

    /**
     * Busca usuarios cuyo nombre o correo coincida parcialmente con el criterio indicado.
     *
     * @param criterio texto que se desea buscar
     * @return lista de usuarios coincidentes
     * @throws SQLException si ocurre un error de acceso a la base de datos
     */
    List<Usuario> buscarPorTexto(String criterio) throws SQLException;

    /**
     * Inserta un nuevo usuario en la base de datos y asigna su identificador generado.
     *
     * @param usuario entidad con los datos validados del nuevo usuario
     * @return el usuario persistido con su identificador asignado
     * @throws SQLException si ocurre un error al insertar el registro
     */
    Usuario registrar(Usuario usuario) throws SQLException;

    /**
     * Actualiza el nombre, correo y rol de un usuario existente.
     *
     * @param usuario usuario con los datos actualizados
     * @return {@code true} si se actualizo el registro; {@code false} si no existia
     * @throws SQLException si ocurre un error de acceso a la base de datos
     */
    boolean actualizarDatos(Usuario usuario) throws SQLException;

    /**
     * Actualiza el hash de contrasena de un usuario existente.
     *
     * @param idUsuario identificador del usuario
     * @param contrasenaHash nuevo hash seguro generado
     * @return {@code true} si se actualizo el registro; {@code false} si no existia
     * @throws SQLException si ocurre un error de acceso a la base de datos
     */
    boolean actualizarContrasena(int idUsuario, String contrasenaHash) throws SQLException;

    /**
     * Reactiva la cuenta de un usuario cambiando su estado a activo.
     *
     * @param idUsuario identificador del usuario
     * @return {@code true} si se modifico el registro; {@code false} si no existia
     * @throws SQLException si ocurre un error de acceso a la base de datos
     */
    boolean activar(int idUsuario) throws SQLException;

    /**
     * Desactiva la cuenta de un usuario sin eliminar su registro.
     *
     * @param idUsuario identificador del usuario
     * @return {@code true} si se modifico el registro; {@code false} si no existia
     * @throws SQLException si ocurre un error de acceso a la base de datos
     */
    boolean desactivar(int idUsuario) throws SQLException;
}