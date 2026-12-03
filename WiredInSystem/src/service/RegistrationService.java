
package service;

import dao.UserDAO;

import java.security.SecureRandom;
import java.security.spec.KeySpec;
import java.security.NoSuchAlgorithmException;
import java.security.spec.InvalidKeySpecException;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

import java.util.Base64;

public class RegistrationService {

    private UserDAO userDAO = new UserDAO();

    // Register a new member
    public String registerMember(
            String firstName,
            String lastName,
            String pin,
            String confirmPin) throws Exception {

        // 1. Validate first name
        if (firstName == null || firstName.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "First name is required."
            );
        }

        // 2. Validate last name
        if (lastName == null || lastName.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Last name is required."
            );
        }

        // 3. Validate PIN
        if (pin == null || !pin.matches("\\d{4}")) {
            throw new IllegalArgumentException(
                "PIN must contain exactly 4 digits."
            );
        }

        // 4. Confirm PIN
        if (!pin.equals(confirmPin)) {
            throw new IllegalArgumentException(
                "PINs do not match."
            );
        }

        // 5. Generate random salt
        String salt = generateSalt();

        // 6. Hash PIN
        String hashedPin = hashPIN(pin, salt);

        // 7. Save member to database
        return userDAO.registerMember(
            firstName.trim(),
            lastName.trim(),
            salt,
            hashedPin
        );
    }

    // Generate random salt
    private String generateSalt() {

        byte[] salt = new byte[16];

        new SecureRandom().nextBytes(salt);

        return Base64.getEncoder().encodeToString(salt);
    }

    // Securely hash the PIN
    private String hashPIN(String pin, String salt)
            throws NoSuchAlgorithmException,
                   InvalidKeySpecException {

        int iterations = 120000;
        int keyLength = 256;

        byte[] saltBytes =
            Base64.getDecoder().decode(salt);

        KeySpec spec = new PBEKeySpec(
            pin.toCharArray(),
            saltBytes,
            iterations,
            keyLength
        );

        SecretKeyFactory factory =
            SecretKeyFactory.getInstance(
                "PBKDF2WithHmacSHA256"
            );

        byte[] hashedBytes =
            factory.generateSecret(spec).getEncoded();

        return Base64.getEncoder()
                     .encodeToString(hashedBytes);
    }
}
