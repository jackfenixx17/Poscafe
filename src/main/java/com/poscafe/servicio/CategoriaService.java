package com.poscafe.servicio;

import com.poscafe.dao.CategoriaDAO;
import com.poscafe.modelo.Categoria;
import com.poscafe.modelo.Usuario;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Contiene las operaciones para gestionar las categorías del catálogo. (corrresponde a RF-03).
 */
public class CategoriaService {
    private final CategoriaDAO categoriaDAO;

    /**
     * Crea el servicio utilizando el DAO de categorías.
     *
     * @param categoriaDAO repositorio de persistencia de categorias
     * @throws IllegalArgumentException si {@code categoriaDAO} es nulo
     */
    public CategoriaService(CategoriaDAO categoriaDAO) {
        if (categoriaDAO == null) {
            throw new IllegalArgumentException("El DAO de categorias es obligatorio.");
        }
        this.categoriaDAO = categoriaDAO;
    }

    /**
     * Obtiene todas las categorias registradas ordenadas alfabeticamente.
     *
     * @param solicitante usuario que realiza la consulta
     * @return lista de categorias
     * @throws SecurityException si el solicitante no es un usuario activo
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    public List<Categoria> listarCategorias(Usuario solicitante) throws SQLException {
        if (solicitante == null || !solicitante.isActivo()) {
            throw new SecurityException("Solo un usuario activo puede consultar categorias.");
        }
        return categoriaDAO.listarTodas();
    }

    /**
     * Registra una nueva categoria validando que su nombre no este duplicado.
     *
     * @param solicitante administrador que registra la categoria
     * @param nombre nombre unico de la categoria
     * @param descripcion descripcion opcional
     * @return categoria registrada con su identificador generado
     * @throws SecurityException si el solicitante no es un administrador activo
     * @throws IllegalArgumentException si los datos son invalidos o el nombre ya existe
     * @throws SQLException si ocurre un error al persistir en base de datos
     */
    public Categoria registrarCategoria(Usuario solicitante, String nombre, String descripcion) throws SQLException {
        if (solicitante == null || !solicitante.esAdministradorActivo()) {
            throw new SecurityException("Solo un administrador activo puede administrar categorias.");
        }

        Categoria nuevaCategoria = new Categoria(nombre, descripcion);
        if (categoriaDAO.buscarPorNombre(nuevaCategoria.getNombre()).isPresent()) {
            throw new IllegalArgumentException("Ya existe una categoria registrada con ese nombre.");
        }
        return categoriaDAO.registrar(nuevaCategoria);
    }

    /**
     * Actualiza el nombre y la descripcion de una categoria existente.
     *
     * @param solicitante administrador que modifica la categoria
     * @param idCategoria identificador de la categoria a modificar
     * @param nombre nuevo nombre de la categoria
     * @param descripcion nueva descripcion opcional
     * @return categoria con sus datos actualizados
     * @throws SecurityException si el solicitante no es un administrador activo
     * @throws IllegalArgumentException si no existe la categoria o el nombre pertenece a otra
     * @throws SQLException si ocurre un error al actualizar la base de datos
     */
    public Categoria actualizarCategoria(
            Usuario solicitante,
            int idCategoria,
            String nombre,
            String descripcion) throws SQLException {
        if (solicitante == null || !solicitante.esAdministradorActivo()) {
            throw new SecurityException("Solo un administrador activo puede administrar categorias.");
        }
        if (idCategoria <= 0) {
            throw new IllegalArgumentException("El identificador de la categoria debe ser mayor que cero.");
        }

        Optional<Categoria> encontrada = categoriaDAO.buscarPorId(idCategoria);
        if (encontrada.isEmpty()) {
            throw new IllegalArgumentException("No se encontro la categoria solicitada.");
        }

        Categoria existente = encontrada.get();
        existente.setNombre(nombre);
        existente.setDescripcion(descripcion);

        Optional<Categoria> duplicada = categoriaDAO.buscarPorNombre(existente.getNombre());
        if (duplicada.isPresent() && duplicada.get().getIdCategoria() != idCategoria) {
            throw new IllegalArgumentException("Ya existe otra categoria registrada con ese nombre.");
        }

        categoriaDAO.actualizar(existente);
        return existente;
    }

    /**
     * Elimina una categoria siempre que no tenga productos asociados.
     *
     * @param solicitante administrador que solicita la eliminacion
     * @param idCategoria identificador de la categoria a eliminar
     * @throws SecurityException si el solicitante no es un administrador activo
     * @throws IllegalArgumentException si la categoria no existe o tiene productos vinculados
     * @throws SQLException si ocurre un error al eliminar en base de datos
     */
    public void eliminarCategoria(Usuario solicitante, int idCategoria) throws SQLException {
        if (solicitante == null || !solicitante.esAdministradorActivo()) {
            throw new SecurityException("Solo un administrador activo puede administrar categorias.");
        }
        if (idCategoria <= 0) {
            throw new IllegalArgumentException("El identificador de la categoria debe ser mayor que cero.");
        }

        Optional<Categoria> encontrada = categoriaDAO.buscarPorId(idCategoria);
        if (encontrada.isEmpty()) {
            throw new IllegalArgumentException("No se encontro la categoria solicitada.");
        }

        // No permite eliminar la categoría si tiene productos asociados.
        if (categoriaDAO.tieneProductosAsociados(idCategoria)) {
            throw new IllegalArgumentException(
                    "No se puede eliminar la categoria porque tiene productos asociados.");
        }
        categoriaDAO.eliminar(idCategoria);
    }
}