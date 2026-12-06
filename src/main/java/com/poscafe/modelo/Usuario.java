package com.poscafe.modelo;

import java.time.LocalDateTime;

/**
 * Entidad de dominio que representa a un trabajador registrado en PosCafe.
 */
public class Usuario {
    private static final int LONGITUD_MAXIMA_NOMBRE = 80;

    private int idUsuario;
    private String nombre;
    private CorreoElectronico correo;
    private String contrasenaHash;
    private RolUsuario rol;
    private boolean activo;
    private LocalDateTime fechaRegistro;

    /**
     * Crea un nuevo usuario con los datos proporcionados.
     *
     * @param nombre nombre completo del trabajador (maximo 80 caracteres)
     * @param correo correo electronico validado
     * @param contrasenaHash hash seguro de la contrasena
     * @param rol rol asignado al usuario
     * @throws IllegalArgumentException si algun campo obligatorio es invalido
     */
    public Usuario(String nombre, CorreoElectronico correo, String contrasenaHash, RolUsuario rol) {
        this(0, nombre, correo, contrasenaHash, rol, true, null);
    }

    /**
     * Crea un usuario con los datos recuperados de la base de datos.
     *
     * @param idUsuario identificador unico en base de datos
     * @param nombre nombre completo del trabajador
     * @param correo correo electronico validado
     * @param contrasenaHash hash seguro almacenado
     * @param rol rol asignado
     * @param activo indica si la cuenta puede iniciar sesion
     * @param fechaRegistro fecha de alta registrada por MySQL
     * @throws IllegalArgumentException si algun dato obligatorio es invalido
     */
    public Usuario(
            int idUsuario,
            String nombre,
            CorreoElectronico correo,
            String contrasenaHash,
            RolUsuario rol,
            boolean activo,
            LocalDateTime fechaRegistro) {
        if (idUsuario < 0) {
            throw new IllegalArgumentException("El identificador del usuario no puede ser negativo.");
        }
        validarNombre(nombre);
        if (correo == null) {
            throw new IllegalArgumentException("El correo electronico es obligatorio.");
        }
        if (contrasenaHash == null || contrasenaHash.isBlank()) {
            throw new IllegalArgumentException("El hash de contrasena es obligatorio.");
        }
        if (rol == null) {
            throw new IllegalArgumentException("El rol del usuario es obligatorio.");
        }

        this.idUsuario = idUsuario;
        this.nombre = nombre.trim();
        this.correo = correo;
        this.contrasenaHash = contrasenaHash;
        this.rol = rol;
        this.activo = activo;
        this.fechaRegistro = fechaRegistro;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        if (idUsuario <= 0) {
            throw new IllegalArgumentException("El identificador asignado debe ser mayor que cero.");
        }
        this.idUsuario = idUsuario;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        validarNombre(nombre);
        this.nombre = nombre.trim();
    }

    public CorreoElectronico getCorreo() {
        return correo;
    }

    public void setCorreo(CorreoElectronico correo) {
        if (correo == null) {
            throw new IllegalArgumentException("El correo electronico es obligatorio.");
        }
        this.correo = correo;
    }

    /**
     * Obtiene el correo electrónico como texto.
     *
     * @return correo electronico normalizado
     */
    public String getCorreoTexto() {
        return correo.getValor();
    }

    public String getContrasenaHash() {
        return contrasenaHash;
    }

    public void setContrasenaHash(String contrasenaHash) {
        if (contrasenaHash == null || contrasenaHash.isBlank()) {
            throw new IllegalArgumentException("El hash de contrasena es obligatorio.");
        }
        this.contrasenaHash = contrasenaHash;
    }

    public RolUsuario getRol() {
        return rol;
    }

    public void setRol(RolUsuario rol) {
        if (rol == null) {
            throw new IllegalArgumentException("El rol del usuario es obligatorio.");
        }
        this.rol = rol;
    }

    public boolean isActivo() {
        return activo;
    }

    /**
     * Marca la cuenta como activa para permitir el acceso al sistema.
     */
    public void activar() {
        this.activo = true;
    }

    /**
     * Aplica la baja logica de la cuenta sin eliminar el registro historico (RF-02).
     */
    public void desactivar() {
        this.activo = false;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public boolean esAdministrador() {
        return rol == RolUsuario.ADMINISTRADOR;
    }

    /**
     * Indica si el usuario tiene rol de administrador y su cuenta se encuentra activa.
     *
     * @return {@code true} si es administrador activo; {@code false} en caso contrario
     */
    public boolean esAdministradorActivo() {
        return activo && esAdministrador();
    }

    private void validarNombre(String nombrePorValidar) {
        if (nombrePorValidar == null || nombrePorValidar.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del usuario es obligatorio.");
        }
        if (nombrePorValidar.trim().length() > LONGITUD_MAXIMA_NOMBRE) {
            throw new IllegalArgumentException("El nombre del usuario excede los 80 caracteres.");
        }
    }
}