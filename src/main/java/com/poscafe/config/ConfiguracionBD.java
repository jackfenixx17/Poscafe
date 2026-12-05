package com.poscafe.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Carga y valida los parametros de conexion a la base de datos MySQL
 * 
 */
public final class ConfiguracionBD {
    private static final String ARCHIVO_PROPIEDADES = "/db.properties";
    private static final String PROP_URL = "db.url";
    private static final String PROP_USUARIO = "db.user";
    private static final String PROP_CONTRASENA = "db.password";
    private static final String ENV_URL = "POSCAFE_DB_URL";
    private static final String ENV_USUARIO = "POSCAFE_DB_USER";
    private static final String ENV_CONTRASENA = "POSCAFE_DB_PASSWORD";

    private final String url;
    private final String usuario;
    private final String contrasena;

    /**
     * Crea una configuracion explicita de conexion.
     *
     * @param url cadena JDBC de conexion a MySQL
     * @param usuario nombre de usuario de la base de datos
     * @param contrasena contrasena de acceso a la base de datos
     * @throws IllegalArgumentException si algun parametro es nulo o vacio
     */
    public ConfiguracionBD(String url, String usuario, String contrasena) {
        if (estaVacio(url) || estaVacio(usuario) || contrasena == null) {
            throw new IllegalArgumentException("Los parametros de conexion a la base de datos son obligatorios.");
        }
        this.url = url.trim();
        this.usuario = usuario.trim();
        this.contrasena = contrasena;
    }

    /**
     * Carga la configuracion desde {@code db.properties} permitiendo
     * sobrescribir cada valor con variables de entorno.
     *
     * @return configuracion lista para establecer conexiones JDBC
     * @throws IllegalStateException si no se puede leer el archivo o faltan valores
     */
    public static ConfiguracionBD cargarPorDefecto() {
        Properties propiedades = leerArchivoPropiedades();

        String url = resolverValor(ENV_URL, propiedades.getProperty(PROP_URL));
        String usuario = resolverValor(ENV_USUARIO, propiedades.getProperty(PROP_USUARIO));
        String contrasena = resolverValor(ENV_CONTRASENA, propiedades.getProperty(PROP_CONTRASENA));

        if (estaVacio(url) || estaVacio(usuario) || contrasena == null) {
            throw new IllegalStateException("Faltan parametros de conexion en db.properties o variables de entorno.");
        }
        return new ConfiguracionBD(url, usuario, contrasena);
    }

    public String getUrl() {
        return url;
    }

    public String getUsuario() {
        return usuario;
    }

    public String getContrasena() {
        return contrasena;
    }

    private static Properties leerArchivoPropiedades() {
        Properties propiedades = new Properties();
        try (InputStream entrada = ConfiguracionBD.class.getResourceAsStream(ARCHIVO_PROPIEDADES)) {
            if (entrada == null) {
                throw new IllegalStateException("No se encontro el archivo " + ARCHIVO_PROPIEDADES + " en resources.");
            }
            propiedades.load(entrada);
            return propiedades;
        } catch (IOException excepcion) {
            throw new IllegalStateException("No fue posible leer la configuracion de la base de datos.", excepcion);
        }
    }

    private static String resolverValor(String variableEntorno, String valorArchivo) {
        String valorEntorno = System.getenv(variableEntorno);
        if (!estaVacio(valorEntorno)) {
            return valorEntorno;
        }
        return valorArchivo;
    }

    private static boolean estaVacio(String texto) {
        return texto == null || texto.trim().isEmpty();
    }
}