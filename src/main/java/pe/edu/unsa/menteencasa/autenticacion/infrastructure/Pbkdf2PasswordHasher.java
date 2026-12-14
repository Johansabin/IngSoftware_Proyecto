package pe.edu.unsa.menteencasa.autenticacion.infrastructure;

import pe.edu.unsa.menteencasa.autenticacion.application.PasswordHasherPort;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Implementación de {@link PasswordHasherPort} usando PBKDF2WithHmacSHA256 y sal aleatoria de 16 bytes.
 */
public class Pbkdf2PasswordHasher implements PasswordHasherPort {

    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final String PREFIX = "pbkdf2_sha256";
    private static final int DEFAULT_ITERATIONS = 65_536;
    private static final int SALT_BYTES = 16;
    private static final int KEY_BITS = 256;

    private final SecureRandom secureRandom = new SecureRandom();
    private final int iterations;

    public Pbkdf2PasswordHasher() {
        this(DEFAULT_ITERATIONS);
    }

    public Pbkdf2PasswordHasher(int iterations) {
        if (iterations <= 0) {
            throw new IllegalArgumentException("El número de iteraciones debe ser positivo.");
        }
        this.iterations = iterations;
    }

    @Override
    public String hashear(String contrasenaPlana) {
        if (contrasenaPlana == null || contrasenaPlana.isBlank()) {
            throw new IllegalArgumentException("La contraseña no puede ser nula ni vacía.");
        }
        byte[] salt = new byte[SALT_BYTES];
        secureRandom.nextBytes(salt);
        byte[] hash = derivarClave(contrasenaPlana.toCharArray(), salt, iterations, KEY_BITS);
        return PREFIX + "$" + iterations + "$"
                + Base64.getEncoder().encodeToString(salt) + "$"
                + Base64.getEncoder().encodeToString(hash);
    }

    @Override
    public boolean verificar(String contrasenaPlana, String hashAlmacenado) {
        if (contrasenaPlana == null || hashAlmacenado == null || hashAlmacenado.isBlank()) {
            return false;
        }
        String[] partes = hashAlmacenado.split("\\$");
        if (partes.length != 4 || !PREFIX.equals(partes[0])) {
            return false;
        }
        try {
            int iteraciones = Integer.parseInt(partes[1]);
            if (iteraciones <= 0) {
                return false;
            }
            byte[] salt = Base64.getDecoder().decode(partes[2]);
            byte[] hashEsperado = Base64.getDecoder().decode(partes[3]);
            if (salt.length == 0 || hashEsperado.length == 0) {
                return false;
            }
            byte[] hashCalculado = derivarClave(
                    contrasenaPlana.toCharArray(),
                    salt,
                    iteraciones,
                    hashEsperado.length * 8
            );
            return MessageDigest.isEqual(hashCalculado, hashEsperado);
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    private byte[] derivarClave(char[] password, byte[] salt, int iteraciones, int keyBits) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password, salt, iteraciones, keyBits);
            SecretKeyFactory factory = SecretKeyFactory.getInstance(ALGORITHM);
            return factory.generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("Error al procesar el hash de contraseña.", ex);
        }
    }
}
