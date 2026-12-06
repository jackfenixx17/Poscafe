package com.poscafe.dao;

import com.poscafe.modelo.Categoria;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Define las operaciones para trabajar con las categorías del catálogo.(corresponde a RF-03).
 */
public interface CategoriaDAO {

    /**
     * Lista todas las categorias registradas ordenadas por nombre.
     *
     * @return lista de categorias
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    List<Categoria> listarTodas() throws SQLException;

    /**
     * Busca una categoria por su identificador unico.
     *
     * @param idCategoria identificador de la categoria
     * @return {@code Optional} con la categoria encontrada o vacio si no existe
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    Optional<Categoria> buscarPorId(int idCategoria) throws SQLException;

    /**
     * Busca una categoria por nombre ignorando mayusculas y minusculas.
     *
     * @param nombre nombre de la categoria
     * @return {@code Optional} con la categoria encontrada o vacio si no existe
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    Optional<Categoria> buscarPorNombre(String nombre) throws SQLException;

    /**
     * Registra una categoría y obtiene el ID generado por la base de datos.
     *
     * @param categoria categoria a insertar
     * @return categoria registrada con su identificador
     * @throws SQLException si ocurre un error al insertar el registro
     */
    Categoria registrar(Categoria categoria) throws SQLException;

    /**
     * Actualiza el nombre y la descripcion de una categoria existente.
     *
     * @param categoria categoria con los datos modificados
     * @return {@code true} si se actualizo un registro; {@code false} si no existia
     * @throws SQLException si ocurre un error al actualizar el registro
     */
    boolean actualizar(Categoria categoria) throws SQLException;

    /**
     * Elimina una categoria por su identificador.
     *
     * @param idCategoria identificador de la categoria a eliminar
     * @return {@code true} si se elimino un registro; {@code false} si no existia
     * @throws SQLException si ocurre un error al eliminar el registro
     */
    boolean eliminar(int idCategoria) throws SQLException;

    /**
     * Comprueba si hay productos asociados a una categoría indicada.
     *
     * @param idCategoria identificador de la categoria
     * @return {@code true} si al menos un producto referencia la categoria
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    boolean tieneProductosAsociados(int idCategoria) throws SQLException;
}
