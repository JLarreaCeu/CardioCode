package server;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Arrays;

/**
 * Turns passwords into secure hashes and checks them.
 * It uses PBKDF2 (HMAC-SHA256, 100,000 iterations) with a different random salt
 * for every password, so two users with the same password get different hashes.
 * The result has 48 bytes: the first 16 are the salt and the next 32 are the hash.
 * It is stored as it is in the password column (BLOB) of the users table
 */
public class PasswordHasher {

    private static final String ALGORITHM = "PBKDF2WithHmacSHA256"; // Key derivation algorithm used to hash the passwords
    private static final int SALT_LENGTH = 16; // Length of the salt, in bytes
    private static final int HASH_LENGTH = 256; // Length of the hash, in bits (32 bytes)
    private static final int ITERATIONS = 100_000; // Number of PBKDF2 iterations: more is more secure but slower

    /**
     * Creates the hash of a new password (registration or password change).
     * A new random salt is generated every time
     * @param password plain password
     * @return 48 bytes: 16 bytes of salt followed by 32 bytes of hash
     */
    public static byte[] hash(String password) {
        byte[] salt = new byte[SALT_LENGTH];
        new SecureRandom().nextBytes(salt);
        byte[] hash = pbkdf2(password, salt);

        byte[] result = new byte[SALT_LENGTH + hash.length];
        System.arraycopy(salt, 0, result, 0, SALT_LENGTH);
        System.arraycopy(hash, 0, result, SALT_LENGTH, hash.length);
        return result;
    }

    /**
     * Checks if a password matches the stored hash (login).
     * The salt is taken from the stored bytes and the comparison takes the same
     * time whatever the result, so it does not give hints to an attacker
     * @param password plain password typed by the user
     * @param stored bytes returned by #hash(String) and saved in the database
     * @return true if the password is correct; false if it is wrong or any of the arguments is null or invalid
     */
    public static boolean verify(String password, byte[] stored) {
        if (password == null || stored == null || stored.length <= SALT_LENGTH) {
            return false;
        }
        byte[] salt = Arrays.copyOfRange(stored, 0, SALT_LENGTH);
        byte[] expectedHash = Arrays.copyOfRange(stored, SALT_LENGTH, stored.length);
        byte[] actualHash = pbkdf2(password, salt);
        return MessageDigest.isEqual(expectedHash, actualHash);
    }

    /**
     * Applies PBKDF2 to a password with the given salt
     * @param password plain password
     * @param salt salt of the password
     * @return 32-byte hash
     * @throws IllegalStateException if the algorithm is not available in the JVM
     */
    private static byte[] pbkdf2(String password, byte[] salt) {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, ITERATIONS, HASH_LENGTH);
        try {
            SecretKeyFactory factory = SecretKeyFactory.getInstance(ALGORITHM);
            return factory.generateSecret(spec).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalStateException("Could not hash the password", e);
        } finally {
            spec.clearPassword();
        }
    }
}
