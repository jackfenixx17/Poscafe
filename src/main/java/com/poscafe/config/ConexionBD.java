package com.poscafe.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Administra la apertura de conexiones JDBC hacia la base de datos MySQL.
 */
public class ConexionBD {
    private final ConfiguracionBD configuracion;

    /**
     * Crea un proveedor de conexiones con la configuracion indicada.
     *
     * @param configuracion parametros de acceso a MySQL
     * @throws IllegalArgumentException si la configuracion es nula
     */
    public ConexionBD(ConfiguracionBD configuracion) {
        if (configuracion == null) {
            throw new IllegalArgumentException("La configuracion de base de datos no puede ser nula.");
        }
        this.configuracion = configuracion;
    }

    /**
     * Abre una nueva conexion JDBC usando la configuracion cargada.
     *
     * @return conexion activa hacia MySQL
     * @throws SQLException si ocurre un error al conectar con el servidor
     */
    public Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(
                configuracion.getUrl(),
                configuracion.getUsuario(),
                configuracion.getContrasena()
        );
    }
}