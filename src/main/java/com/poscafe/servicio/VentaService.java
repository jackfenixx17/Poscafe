package com.poscafe.servicio;

import com.poscafe.dao.ProductoDAO;
import com.poscafe.dao.VentaDAO;
import com.poscafe.modelo.DetalleVenta;
import com.poscafe.modelo.MetodoPago;
import com.poscafe.modelo.Producto;
import com.poscafe.modelo.Usuario;
import com.poscafe.modelo.Venta;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Implementa las reglas de negocio para el punto de venta y el historial de ventas (RF-05, RF-06, RF-07).
 */
public class VentaService {
    private final VentaDAO ventaDAO;
    private final ProductoDAO productoDAO;

    /**
     * Crea el servicio de ventas con los DAO necesarios.
     *
     * @param ventaDAO para registrar y consultar ventas
     * @param productoDAO repositorio para consultar productos y existencias
     * @throws IllegalArgumentException si alguna dependencia es nula
     */
    public VentaService(VentaDAO ventaDAO, ProductoDAO productoDAO) {
        if (ventaDAO == null) {
            throw new IllegalArgumentException("El DAO de ventas es obligatorio.");
        }
        if (productoDAO == null) {
            throw new IllegalArgumentException("El DAO de productos es obligatorio.");
        }
        this.ventaDAO = ventaDAO;
        this.productoDAO = productoDAO;
    }

    /**
     * Obtiene los productos activos que tienen existencias disponibles (RF-06).
     *
     * @param solicitante usuario que opera el punto de venta
     * @return lista de productos activos con existencias mayores a cero
     * @throws SecurityException si el solicitante no es un usuario activo
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    public List<Producto> listarProductosDisponibles(Usuario solicitante) throws SQLException {
        if (solicitante == null || !solicitante.isActivo()) {
            throw new SecurityException("Solo un usuario activo puede operar el punto de venta.");
        }

        List<Producto> todos = productoDAO.listarTodos();
        List<Producto> disponibles = new ArrayList<>();
        for (Producto producto : todos) {
            if (producto.isActivo() && producto.getExistencias() > 0) {
                disponibles.add(producto);
            }
        }
        return disponibles;
    }

    /**
     * Valida los productos de la orden, verifica sus existencias y registra la venta (RF-05, RF-06).
     *
     * @param solicitante cajero o administrador activo que registra el cobro
     * @param metodoPago metodo de pago elegido por el cliente
     * @param carrito lista no vacia de productos y cantidades seleccionados
     * @return venta persistida con su identificador y total calculado en {@code BigDecimal}
     * @throws SecurityException si el solicitante no es un usuario activo
     * @throws IllegalArgumentException si faltan datos, algun producto esta inactivo o no hay stock suficiente
     * @throws IllegalStateException si las existencias cambiaron durante la transaccion
     * @throws SQLException si ocurre un error al guardar en la base de datos
     */
    public Venta registrarVenta(
            Usuario solicitante,
            MetodoPago metodoPago,
            List<DetalleVenta> carrito) throws SQLException {
        if (solicitante == null || !solicitante.isActivo()) {
            throw new SecurityException("Solo un usuario activo puede registrar ventas.");
        }
        if (metodoPago == null) {
            throw new IllegalArgumentException("Debe seleccionar un metodo de pago.");
        }
        if (carrito == null || carrito.isEmpty()) {
            throw new IllegalArgumentException("Debe agregar al menos un producto a la orden.");
        }

        // Consolida cantidades por producto para respetar la restriccion UNIQUE (id_venta, id_producto).
        Map<Integer, Integer> cantidadesPorProducto = new LinkedHashMap<>();
        for (DetalleVenta item : carrito) {
            if (item == null) {
                throw new IllegalArgumentException("No se permiten renglones nulos en la orden.");
            }
            int idProducto = item.getIdProducto();
            int cantidadAcumulada = cantidadesPorProducto.getOrDefault(idProducto, 0) + item.getCantidad();
            cantidadesPorProducto.put(idProducto, cantidadAcumulada);
        }

        List<DetalleVenta> detallesValidados = new ArrayList<>();
        for (Map.Entry<Integer, Integer> entrada : cantidadesPorProducto.entrySet()) {
            int idProducto = entrada.getKey();
            int cantidadSolicitada = entrada.getValue();

            Optional<Producto> encontrado = productoDAO.buscarPorId(idProducto);
            if (encontrado.isEmpty()) {
                throw new IllegalArgumentException("No se encontro el producto solicitado (ID " + idProducto + ").");
            }

            Producto producto = encontrado.get();
            if (!producto.isActivo()) {
                throw new IllegalArgumentException(
                        "El producto '" + producto.getNombre() + "' esta inactivo y no puede venderse.");
            }
            if (cantidadSolicitada > producto.getExistencias()) {
                throw new IllegalArgumentException(
                        "Existencias insuficientes para '" + producto.getNombre()
                                + "'. Disponibles: " + producto.getExistencias() + ".");
            }

            detallesValidados.add(new DetalleVenta(
                    producto.getIdProducto(),
                    producto.getNombre(),
                    cantidadSolicitada,
                    producto.getPrecio()));
        }

        Venta nuevaVenta = new Venta(
                solicitante.getIdUsuario(),
                solicitante.getNombre(),
                metodoPago,
                detallesValidados);
        return ventaDAO.registrar(nuevaVenta);
    }

    /**
     * Consulta el historial de ventas ordenado de la mas reciente a la mas antigua (RF-07).
     *
     * @param solicitante usuario que consulta el historial
     * @return lista de ventas con sus productos vendidos
     * @throws SecurityException si el solicitante no es un usuario activo
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    public List<Venta> listarHistorialVentas(Usuario solicitante) throws SQLException {
        if (solicitante == null || !solicitante.isActivo()) {
            throw new SecurityException("Solo un usuario activo puede consultar el historial de ventas.");
        }
        return ventaDAO.listarHistorial();
    }

    /**
     * Busca una venta registrada por su identificador unico (RF-07).
     *
     * @param solicitante usuario que realiza la consulta
     * @param idVenta identificador de la venta
     * @return {@code Optional} con la venta encontrada o vacio si no existe
     * @throws SecurityException si el solicitante no es un usuario activo
     * @throws IllegalArgumentException si el identificador es menor o igual a cero
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    public Optional<Venta> buscarVentaPorId(Usuario solicitante, int idVenta) throws SQLException {
        if (solicitante == null || !solicitante.isActivo()) {
            throw new SecurityException("Solo un usuario activo puede consultar el historial de ventas.");
        }
        if (idVenta <= 0) {
            throw new IllegalArgumentException("El identificador de la venta debe ser mayor que cero.");
        }
        return ventaDAO.buscarPorId(idVenta);
    }
}