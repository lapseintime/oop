package service;

import dao.UserDAO;
import model.LoginCredentials;

import java.security.MessageDigest;
import java.security.spec.KeySpec;
import java.security.spec.InvalidKeySpecException;
import java.security.NoSuchAlgorithmException;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

import java.util.Base64;

public class AuthService {

    private UserDAO userDAO = new UserDAO();

    // Authenticate member login
    public boolean authenticateMember(
            String memberId,
            String pin) throws Exception {

        // Validate Member ID
        if (memberId == null ||
            !memberId.matches("\\d{4}")) {

            throw new IllegalArgumentException(
                "Member ID must contain 4 digits."
            );
        }

        // Validate PIN
        if (pin == null || !pin.matches("\\d{4}")) {

            throw new IllegalArgumentException(
                "PIN must contain 4 digits."
            );
        }

        // Retrieve saved account information
        LoginCredentials credentials =
            userDAO.getLoginCredentials(memberId);

        if (credentials == null) {
            return false;
        }

        String salt = credentials.getPinSalt();
        String storedHash = credentials.getPinHash();
        String role = credentials.getRole();
        String status = credentials.getStatus();

        // Only allow member accounts here
        if (!"MEMBER".equals(role)) {
            return false;
        }

        // Check calculated membership status
        if ("INACTIVE".equalsIgnoreCase(status)) {
            return false;
        }

        if (!"WIRED-IN".equalsIgnoreCase(status)
                && !"EXPIRING".equalsIgnoreCase(status)) {
            return false;
        }

        // Hash the entered PIN
        String enteredHash = hashPIN(pin, salt);

        // Compare entered PIN with saved hash
        byte[] enteredBytes =
            Base64.getDecoder().decode(enteredHash);

        byte[] storedBytes =
            Base64.getDecoder().decode(storedHash);

        return MessageDigest.isEqual(
            enteredBytes,
            storedBytes
        );
    }

    // Hash PIN using the same method as registration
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