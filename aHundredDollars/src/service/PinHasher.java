package service;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.security.spec.KeySpec;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Salts and hashes PINs (PBKDF2). Used by both registration and login,
 * so the hashing rules live in one place.
 */
public final class PinHasher {

    private static final int ITERATIONS = 120000;
    private static final int KEY_LENGTH = 256;

    private PinHasher() {
        // only static methods
    }

    /** New random salt, Base64 encoded. */
    public static String generateSalt() {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }

    /** Hash of the PIN with the given salt, Base64 encoded. */
    public static String hash(String pin, String salt) throws GeneralSecurityException {
        KeySpec spec = new PBEKeySpec(pin.toCharArray(),
                Base64.getDecoder().decode(salt), ITERATIONS, KEY_LENGTH);

        byte[] hashed = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                .generateSecret(spec).getEncoded();

        return Base64.getEncoder().encodeToString(hashed);
    }

    /** True when the PIN produces the stored hash (constant-time compare). */
    public static boolean matches(String pin, String salt, String storedHash)
            throws GeneralSecurityException {
        byte[] entered = Base64.getDecoder().decode(hash(pin, salt));
        byte[] stored = Base64.getDecoder().decode(storedHash);
        return MessageDigest.isEqual(entered, stored);
    }

    /** Prints a salt and hash for a PIN, e.g. to create an admin account by hand. */
    public static void main(String[] args) throws GeneralSecurityException {
        String pin = args.length > 0 ? args[0] : "0000";
        String salt = generateSalt();
        System.out.println("pin_salt = " + salt);
        System.out.println("pin_hash = " + hash(pin, salt));
    }
}
