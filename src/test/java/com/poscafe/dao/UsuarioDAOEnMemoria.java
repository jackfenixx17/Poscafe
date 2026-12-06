package com.poscafe.dao;

import com.poscafe.modelo.CorreoElectronico;
import com.poscafe.modelo.Usuario;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Implementacion en memoria de {@link UsuarioDAO} para realizar pruebas sin depender de MySQL.
 */
public class UsuarioDAOEnMemoria implements UsuarioDAO {
    private final Map<Integer, Usuario> usuariosPorId = new LinkedHashMap<>();
    private int siguienteId = 1;

    @Override
    public Optional<Usuario> buscarPorCorreo(CorreoElectronico correo) throws SQLException {
        if (correo == null) {
            throw new IllegalArgumentException("El correo electronico es obligatorio.");
        }
        for (Usuario usuario : usuariosPorId.values()) {
            if (usuario.getCorreo().equals(correo)) {
                return Optional.of(clonar(usuario));
            }
        }
        return Optional.empty();
    }

    @Override
    public Optional<Usuario> buscarPorId(int idUsuario) throws SQLException {
        if (idUsuario <= 0) {
            throw new IllegalArgumentException("El identificador del usuario debe ser mayor que cero.");
        }
        Usuario encontrado = usuariosPorId.get(idUsuario);
        return encontrado != null ? Optional.of(clonar(encontrado)) : Optional.empty();
    }

    @Override
    public List<Usuario> listarTodos() throws SQLException {
        List<Usuario> resultado = new ArrayList<>();
        for (Usuario usuario : usuariosPorId.values()) {
            resultado.add(clonar(usuario));
        }
        resultado.sort(Comparator.comparing(Usuario::getNombre, String.CASE_INSENSITIVE_ORDER));
        return resultado;
    }

    @Override
    public List<Usuario> buscarPorTexto(String criterio) throws SQLException {
        if (criterio == null || criterio.isBlank()) {
            return listarTodos();
        }
        String textoBuscado = criterio.trim().toLowerCase();
        List<Usuario> resultado = new ArrayList<>();
        for (Usuario usuario : listarTodos()) {
            boolean coincideNombre = usuario.getNombre().toLowerCase().contains(textoBuscado);
            boolean coincideCorreo = usuario.getCorreoTexto().toLowerCase().contains(textoBuscado);
            if (coincideNombre || coincideCorreo) {
                resultado.add(usuario);
            }
        }
        return resultado;
    }

    @Override
    public Usuario registrar(Usuario usuario) throws SQLException {
        if (usuario == null) {
            throw new IllegalArgumentException("El usuario a registrar es obligatorio.");
        }
        if (usuario.getIdUsuario() == 0) {
            usuario.setIdUsuario(siguienteId++);
        } else if (usuario.getIdUsuario() >= siguienteId) {
            siguienteId = usuario.getIdUsuario() + 1;
        }
        usuariosPorId.put(usuario.getIdUsuario(), clonar(usuario));
        return usuario;
    }

    @Override
    public boolean actualizarDatos(Usuario usuario) throws SQLException {
        if (usuario == null || usuario.getIdUsuario() <= 0) {
            throw new IllegalArgumentException("El usuario a actualizar debe tener un identificador valido.");
        }
        if (!usuariosPorId.containsKey(usuario.getIdUsuario())) {
            return false;
        }
        usuariosPorId.put(usuario.getIdUsuario(), clonar(usuario));
        return true;
    }

    @Override
    public boolean actualizarContrasena(int idUsuario, String contrasenaHash) throws SQLException {
        Usuario existente = usuariosPorId.get(idUsuario);
        if (existente == null) {
            return false;
        }
        existente.setContrasenaHash(contrasenaHash);
        return true;
    }

    @Override
    public boolean activar(int idUsuario) throws SQLException {
        Usuario existente = usuariosPorId.get(idUsuario);
        if (existente == null) {
            return false;
        }
        existente.activar();
        return true;
    }

    @Override
    public boolean desactivar(int idUsuario) throws SQLException {
        Usuario existente = usuariosPorId.get(idUsuario);
        if (existente == null) {
            return false;
        }
        existente.desactivar();
        return true;
    }

    private Usuario clonar(Usuario origen) {
        return new Usuario(
                origen.getIdUsuario(),
                origen.getNombre(),
                origen.getCorreo(),
                origen.getContrasenaHash(),
                origen.getRol(),
                origen.isActivo(),
                origen.getFechaRegistro());
    }
}