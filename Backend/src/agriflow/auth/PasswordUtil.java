
package agriflow.auth;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

public final class PasswordUtil {

    private static final int ITERATIONS = 600000;
    private static final int KEY_LENGTH = 256;
    private static final int SALT_LENGTH = 16;

    private PasswordUtil() {}

    public static byte[] generateSalt() {
        byte[] salt = new byte[SALT_LENGTH];
        new SecureRandom().nextBytes(salt);
        return salt;
    }

    public static String hashPassword(String password, byte[] salt) {
        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException(
                "Password minimal 8 karakter."
            );
        }

        if (salt == null || salt.length != SALT_LENGTH) {
            throw new IllegalArgumentException("Salt tidak valid.");
        }

        byte[] hash = generateHash(
            password.toCharArray(), salt, ITERATIONS
        );

        return Base64.getEncoder().encodeToString(hash);
    }

    public static boolean verifyPassword(
        String password,
        byte[] salt,
        String storedHash
    ) {
        if (password == null || salt == null || storedHash == null) {
            return false;
        }

        try {
            byte[] expected = Base64.getDecoder().decode(storedHash);

            byte[] actual = generateHash(
                password.toCharArray(), salt, ITERATIONS
            );

            return MessageDigest.isEqual(expected, actual);

        } catch (Exception e) {
            return false;
        }
    }

    private static byte[] generateHash(
        char[] password,
        byte[] salt,
        int iterations
    ) {
        PBEKeySpec spec = new PBEKeySpec(
            password, salt, iterations, KEY_LENGTH
        );

        try {
            SecretKeyFactory factory =
                SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

            return factory.generateSecret(spec).getEncoded();

        } catch (Exception e) {
            throw new IllegalStateException(
                "Gagal memproses password.", e
            );

        } finally {
            spec.clearPassword();
            java.util.Arrays.fill(password, '\0');
        }
    }
}
