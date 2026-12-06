package com.poscafe.dao;

import com.poscafe.config.ConexionBD;
import com.poscafe.modelo.Categoria;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementacion JDBC de {@link CategoriaDAO} conectada a MySQL.
 */
public class CategoriaDAOJdbc implements CategoriaDAO {
    private final ConexionBD conexionBD;

    /**
     * Crea el DAO utilizando la conexión a la base de datos.

     * @param conexionBD proveedor de conexiones hacia MySQL
     * @throws IllegalArgumentException si {@code conexionBD} es nulo
     */
    public CategoriaDAOJdbc(ConexionBD conexionBD) {
        if (conexionBD == null) {
            throw new IllegalArgumentException("La conexion a la base de datos es obligatoria.");
        }
        this.conexionBD = conexionBD;
    }

    @Override
    public List<Categoria> listarTodas() throws SQLException {
        String sql = "SELECT id_categoria, nombre, descripcion FROM categorias ORDER BY nombre ASC";
        List<Categoria> categorias = new ArrayList<>();

        try (Connection conexion = conexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                Categoria categoria = new Categoria(
                        resultado.getInt("id_categoria"),
                        resultado.getString("nombre"),
                        resultado.getString("descripcion"));
                categorias.add(categoria);
            }
        }
        return categorias;
    }

    @Override
    public Optional<Categoria> buscarPorId(int idCategoria) throws SQLException {
        String sql = "SELECT id_categoria, nombre, descripcion FROM categorias WHERE id_categoria = ?";

        try (Connection conexion = conexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, idCategoria);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    Categoria categoria = new Categoria(
                            resultado.getInt("id_categoria"),
                            resultado.getString("nombre"),
                            resultado.getString("descripcion"));
                    return Optional.of(categoria);
                }
            }
        }
        return Optional.empty();
    }

    @Override
    public Optional<Categoria> buscarPorNombre(String nombre) throws SQLException {
        String sql = "SELECT id_categoria, nombre, descripcion FROM categorias WHERE LOWER(nombre) = LOWER(?)";

        try (Connection conexion = conexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, nombre.trim());
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    Categoria categoria = new Categoria(
                            resultado.getInt("id_categoria"),
                            resultado.getString("nombre"),
                            resultado.getString("descripcion"));
                    return Optional.of(categoria);
                }
            }
        }
        return Optional.empty();
    }

    @Override
    public Categoria registrar(Categoria categoria) throws SQLException {
        String sql = "INSERT INTO categorias (nombre, descripcion) VALUES (?, ?)";

        try (Connection conexion = conexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            sentencia.setString(1, categoria.getNombre());
            sentencia.setString(2, categoria.getDescripcion().isEmpty() ? null : categoria.getDescripcion());
            sentencia.executeUpdate();

            try (ResultSet llaves = sentencia.getGeneratedKeys()) {
                if (llaves.next()) {
                    categoria.setIdCategoria(llaves.getInt(1));
                }
            }
        }
        return categoria;
    }

    @Override
    public boolean actualizar(Categoria categoria) throws SQLException {
        String sql = "UPDATE categorias SET nombre = ?, descripcion = ? WHERE id_categoria = ?";

        try (Connection conexion = conexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, categoria.getNombre());
            sentencia.setString(2, categoria.getDescripcion().isEmpty() ? null : categoria.getDescripcion());
            sentencia.setInt(3, categoria.getIdCategoria());
            return sentencia.executeUpdate() > 0;
        }
    }

    @Override
    public boolean eliminar(int idCategoria) throws SQLException {
        String sql = "DELETE FROM categorias WHERE id_categoria = ?";

        try (Connection conexion = conexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, idCategoria);
            return sentencia.executeUpdate() > 0;
        }
    }

    @Override
    public boolean tieneProductosAsociados(int idCategoria) throws SQLException {
        String sql = "SELECT COUNT(*) AS total FROM productos WHERE id_categoria = ?";

        try (Connection conexion = conexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, idCategoria);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    return resultado.getInt("total") > 0;
                }
            }
        }
        return false;
    }
}