package com.poscafe.seguridad;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Genera y verifica hashes de contraseñas utilizando PBKDF2WithHmacSHA256
 * y una sal aleatoria para cada usuario. Corresponde a la RNF-04.
 */
public class PasswordHasher {
    private static final String ALGORITMO = "PBKDF2WithHmacSHA256";
    private static final int ITERACIONES = 65536;
    private static final int LONGITUD_SALT_BYTES = 16;
    private static final int LONGITUD_CLAVE_BITS = 256;
    private static final String SEPARADOR = ":";
    private static final int PARTES_ESPERADAS = 2;

    private final SecureRandom generadorAleatorio;

   /**
    * Inicializa el generador de números aleatorios para las sales.
    */
    public PasswordHasher() {
        this.generadorAleatorio = new SecureRandom();
    }

    /**
     * Calcula un hash seguro en formato {@code saltBase64:hashBase64}.
     *
     * @param contrasenaPlana contrasena ingresada por el usuario
     * @return hash codificado para almacenarse en la base de datos
     * @throws IllegalArgumentException si la contrasena es nula o esta en blanco
     */
    public String generarHash(String contrasenaPlana) {
        if (contrasenaPlana == null || contrasenaPlana.isBlank()) {
            throw new IllegalArgumentException("La contrasena no puede estar vacia.");
        }

        byte[] salt = generarSalt();
        byte[] hash = derivarClave(contrasenaPlana.toCharArray(), salt);

        String saltCodificada = Base64.getEncoder().encodeToString(salt);
        String hashCodificado = Base64.getEncoder().encodeToString(hash);
        return saltCodificada + SEPARADOR + hashCodificado;
    }

    /**
     * Comprueba si la contraseña ingresada coincide con el hash almacenado.
     *
     * @param contrasenaPlana contrasena ingresada durante el inicio de sesion
     * @param hashAlmacenado hash obtenido de la base de datos
     * @return {@code true} si la contrasena corresponde al hash; {@code false} en caso contrario
     */
    public boolean verificar(String contrasenaPlana, String hashAlmacenado) {
        if (contrasenaPlana == null || hashAlmacenado == null) {
            return false;
        }

        String[] partes = hashAlmacenado.split(SEPARADOR);
        if (partes.length != PARTES_ESPERADAS) {
            return false;
        }

        byte[] salt;
        byte[] hashEsperado;
        try {
            salt = Base64.getDecoder().decode(partes[0]);
            hashEsperado = Base64.getDecoder().decode(partes[1]);
        } catch (IllegalArgumentException excepcion) {
            return false;
        }

        byte[] hashCalculado = derivarClave(contrasenaPlana.toCharArray(), salt);
        return MessageDigest.isEqual(hashEsperado, hashCalculado);
    }

     /**
     * Genera una sal aleatoria para utilizarla en el hash.
     */
    private byte[] generarSalt() {
        byte[] salt = new byte[LONGITUD_SALT_BYTES];
        generadorAleatorio.nextBytes(salt);
        return salt;
    }

    /**
     * Deriva una clave a partir de la contraseña y la sal proporcionada.
     */
    private byte[] derivarClave(char[] contrasena, byte[] salt) {
        PBEKeySpec especificacion = new PBEKeySpec(contrasena, salt, ITERACIONES, LONGITUD_CLAVE_BITS);
        try {
            SecretKeyFactory fabrica = SecretKeyFactory.getInstance(ALGORITMO);
            return fabrica.generateSecret(especificacion).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException excepcion) {
            throw new IllegalStateException("No fue posible derivar el hash de la contrasena.", excepcion);
        } finally {
            especificacion.clearPassword();
        }
    }
}