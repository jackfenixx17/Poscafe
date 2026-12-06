package com.poscafe.servicio;

import com.poscafe.dao.CategoriaDAO;
import com.poscafe.dao.ProductoDAO;
import com.poscafe.modelo.Producto;
import com.poscafe.modelo.TipoMovimiento;
import com.poscafe.modelo.Usuario;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Contiene las operaciones para gestionar productos e inventario. (corresponde a RF-04, RF-05).
 */
public class ProductoService {
    private static final int LONGITUD_MAXIMA_MOTIVO = 100;

    private final ProductoDAO productoDAO;
    private final CategoriaDAO categoriaDAO;

    /**
     * Crea el servicio utilizando los DAO de productos y categorías.
     *
     * @param productoDAO repositorio de persistencia de productos e inventario
     * @param categoriaDAO repositorio para validar la existencia de categorias
     * @throws IllegalArgumentException si alguna dependencia es nula
     */
    public ProductoService(ProductoDAO productoDAO, CategoriaDAO categoriaDAO) {
        if (productoDAO == null) {
            throw new IllegalArgumentException("El DAO de productos es obligatorio.");
        }
        if (categoriaDAO == null) {
            throw new IllegalArgumentException("El DAO de categorias es obligatorio.");
        }
        this.productoDAO = productoDAO;
        this.categoriaDAO = categoriaDAO;
    }

    /**
     * Lista todos los productos del catalogo.
     *
     * @param solicitante usuario autenticado que consulta el catalogo
     * @return lista de productos ordenados por nombre
     * @throws SecurityException si el solicitante no es un usuario activo
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    public List<Producto> listarProductos(Usuario solicitante) throws SQLException {
        validarUsuarioActivo(solicitante);
        return productoDAO.listarTodos();
    }

    /**
     * Busca productos por nombre o categoría.
     *
     * @param solicitante usuario autenticado que realiza la busqueda
     * @param criterio texto a buscar; si esta vacio devuelve todo el catalogo
     * @return lista de productos coincidentes
     * @throws SecurityException si el solicitante no es un usuario activo
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    public List<Producto> buscarProductos(Usuario solicitante, String criterio) throws SQLException {
        validarUsuarioActivo(solicitante);
        if (criterio == null || criterio.isBlank()) {
            return productoDAO.listarTodos();
        }
        return productoDAO.buscarPorTexto(criterio);
    }

    /**
     * Registra un producto y comprueba que la categoría exista y el nombre no esté registrado.
     *
     * @param solicitante administrador que registra el producto
     * @param nombre nombre unico del producto
     * @param descripcion descripcion opcional
     * @param precio precio unitario mayor a cero
     * @param existencias stock inicial disponible
     * @param existenciasMinimas umbral minimo para alertas de reposicion
     * @param idCategoria identificador de la categoria asignada
     * @return producto registrado con su identificador generado
     * @throws SecurityException si el solicitante no es un administrador activo
     * @throws IllegalArgumentException si los datos son invalidos, no existe la categoria o el nombre ya esta en uso
     * @throws SQLException si ocurre un error al persistir en base de datos
     */
    public Producto registrarProducto(
            Usuario solicitante,
            String nombre,
            String descripcion,
            BigDecimal precio,
            int existencias,
            int existenciasMinimas,
            int idCategoria) throws SQLException {
        validarPermisoAdministrador(solicitante);

        Producto nuevoProducto = new Producto(
                nombre, descripcion, precio, existencias, existenciasMinimas, idCategoria);

        validarCategoriaExistente(idCategoria);
        if (productoDAO.buscarPorNombre(nuevoProducto.getNombre()).isPresent()) {
            throw new IllegalArgumentException("Ya existe un producto registrado con ese nombre.");
        }
        return productoDAO.registrar(nuevoProducto);
    }

    /**
     * Actualiza los datos de un producto sin modificar sus existencias actuales.
     *
     * @param solicitante administrador que modifica el producto
     * @param idProducto identificador del producto
     * @param nombre nuevo nombre
     * @param descripcion nueva descripcion opcional
     * @param precio nuevo precio unitario
     * @param existenciasMinimas nuevo minimo de stock
     * @param idCategoria identificador de la categoria
     * @return producto con los datos actualizados
     * @throws SecurityException si el solicitante no es un administrador activo
     * @throws IllegalArgumentException si el producto o la categoria no existen o el nombre esta duplicado
     * @throws SQLException si ocurre un error al actualizar la base de datos
     */
    public Producto actualizarDatosProducto(
            Usuario solicitante,
            int idProducto,
            String nombre,
            String descripcion,
            BigDecimal precio,
            int existenciasMinimas,
            int idCategoria) throws SQLException {
        validarPermisoAdministrador(solicitante);
        Producto existente = obtenerProductoObligatorio(idProducto);
        validarCategoriaExistente(idCategoria);

        existente.setNombre(nombre);
        existente.setDescripcion(descripcion);
        existente.setPrecio(precio);
        existente.setExistenciasMinimas(existenciasMinimas);
        existente.setIdCategoria(idCategoria);
        validarNombreDisponibleParaActualizacion(existente.getNombre(), idProducto);

        productoDAO.actualizarDatos(existente);
        return existente;
    }

    /**
     * Desactiva un producto sin eliminarlo de la base de datos, conservando el historial de ventas. (corresponde a RF-04).
     *
     * @param solicitante administrador que desactiva el producto
     * @param idProducto identificador del producto
     * @throws SecurityException si el solicitante no es un administrador activo
     * @throws IllegalArgumentException si el producto no existe o ya esta inactivo
     * @throws SQLException si ocurre un error al actualizar el estado
     */
    public void desactivarProducto(Usuario solicitante, int idProducto) throws SQLException {
        validarPermisoAdministrador(solicitante);
        Producto existente = obtenerProductoObligatorio(idProducto);
        if (!existente.isActivo()) {
            throw new IllegalArgumentException("El producto seleccionado ya se encuentra inactivo.");
        }
        productoDAO.desactivar(idProducto);
    }

    /**
     * Reactiva un producto dado de baja previamente.
     *
     * @param solicitante administrador que reactiva el producto
     * @param idProducto identificador del producto
     * @throws SecurityException si el solicitante no es un administrador activo
     * @throws IllegalArgumentException si el producto no existe o ya esta activo
     * @throws SQLException si ocurre un error al actualizar el estado
     */
    public void activarProducto(Usuario solicitante, int idProducto) throws SQLException {
        validarPermisoAdministrador(solicitante);
        Producto existente = obtenerProductoObligatorio(idProducto);
        if (existente.isActivo()) {
            throw new IllegalArgumentException("El producto seleccionado ya se encuentra activo.");
        }
        productoDAO.activar(idProducto);
    }

    /**
     * Registra una entrada, ajuste o merma y actualiza las existencias del producto (RF-05).
     *
     * @param solicitante administrador que registra el movimiento
     * @param idProducto identificador del producto
     * @param tipo tipo de movimiento (Entrada suma, Merma resta, Ajuste fija el nuevo total)
     * @param cantidad cantidad de unidades involucradas en el movimiento
     * @param motivo motivo opcional del ajuste (maximo 100 caracteres)
     * @throws SecurityException si el solicitante no es un administrador activo
     * @throws IllegalArgumentException si el producto no existe o la cantidad es invalida
     * @throws SQLException si ocurre un error durante la transaccion en base de datos
     */
    public void registrarMovimientoInventario(
            Usuario solicitante,
            int idProducto,
            TipoMovimiento tipo,
            int cantidad,
            String motivo) throws SQLException {
        validarPermisoAdministrador(solicitante);
        if (tipo == null) {
            throw new IllegalArgumentException("Debe seleccionar un tipo de movimiento.");
        }
        validarMotivo(motivo);

        Producto producto = obtenerProductoObligatorio(idProducto);
        int cantidadAnterior = producto.getExistencias();
        int cantidadNueva = calcularNuevasExistencias(tipo, cantidadAnterior, cantidad);

        productoDAO.registrarMovimientoInventario(
                idProducto,
                solicitante.getIdUsuario(),
                tipo,
                cantidadAnterior,
                cantidadNueva,
                motivo);
    }

    private void validarUsuarioActivo(Usuario solicitante) {
        if (solicitante == null || !solicitante.isActivo()) {
            throw new SecurityException("Solo un usuario activo puede consultar el inventario.");
        }
    }

    private void validarPermisoAdministrador(Usuario solicitante) {
        if (solicitante == null || !solicitante.esAdministradorActivo()) {
            throw new SecurityException("Solo un administrador activo puede administrar productos e inventario.");
        }
    }

    private Producto obtenerProductoObligatorio(int idProducto) throws SQLException {
        if (idProducto <= 0) {
            throw new IllegalArgumentException("El identificador del producto debe ser mayor que cero.");
        }
        Optional<Producto> producto = productoDAO.buscarPorId(idProducto);
        if (producto.isEmpty()) {
            throw new IllegalArgumentException("No se encontro el producto solicitado.");
        }
        return producto.get();
    }

    private void validarCategoriaExistente(int idCategoria) throws SQLException {
        if (categoriaDAO.buscarPorId(idCategoria).isEmpty()) {
            throw new IllegalArgumentException("La categoria seleccionada no existe.");
        }
    }

    private void validarNombreDisponibleParaActualizacion(String nombre, int idProductoActual) throws SQLException {
        Optional<Producto> duplicado = productoDAO.buscarPorNombre(nombre);
        if (duplicado.isPresent() && duplicado.get().getIdProducto() != idProductoActual) {
            throw new IllegalArgumentException("Ya existe otro producto registrado con ese nombre.");
        }
    }

    private void validarMotivo(String motivo) {
        if (motivo != null && motivo.trim().length() > LONGITUD_MAXIMA_MOTIVO) {
            throw new IllegalArgumentException(
                    "El motivo del movimiento excede los " + LONGITUD_MAXIMA_MOTIVO + " caracteres.");
        }
    }

    private int calcularNuevasExistencias(TipoMovimiento tipo, int cantidadAnterior, int cantidad) {
        return switch (tipo) {
            case ENTRADA -> {
                if (cantidad <= 0) {
                    throw new IllegalArgumentException("La cantidad de entrada debe ser mayor que cero.");
                }
                yield cantidadAnterior + cantidad;
            }
            case MERMA -> {
                if (cantidad <= 0) {
                    throw new IllegalArgumentException("La cantidad de merma debe ser mayor que cero.");
                }
                if (cantidad > cantidadAnterior) {
                    throw new IllegalArgumentException("La merma no puede superar las existencias actuales.");
                }
                yield cantidadAnterior - cantidad;
            }
            case AJUSTE -> {
                if (cantidad < 0) {
                    throw new IllegalArgumentException("Las existencias del ajuste no pueden ser negativas.");
                }
                yield cantidad;
            }
            default -> throw new IllegalArgumentException("Tipo de movimiento no soportado.");
        };
    }
}