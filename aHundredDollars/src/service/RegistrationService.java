package service;

import dao.UserDAO;

/** Validates a new member's details and saves the account. */
public class RegistrationService {

    // Letters (any language), spaces, hyphens, apostrophes and periods
    private static final String NAME_PATTERN = "[\\p{L} .'-]+";
    private static final int MAX_NAME_LENGTH = 50;

    private final UserDAO userDAO = new UserDAO();

    /** Registers a new member and returns the generated four-digit Member ID. */
    public String registerMember(
            String firstName,
            String lastName,
            String pin,
            String confirmPin) throws Exception {

        String first = checkName(firstName, "First name");
        String last = checkName(lastName, "Last name");

        if (pin == null || !pin.matches("\\d{4}")) {
            throw new IllegalArgumentException("PIN must contain exactly 4 digits.");
        }
        if (!pin.equals(confirmPin)) {
            throw new IllegalArgumentException("PINs do not match.");
        }

        String salt = PinHasher.generateSalt();
        String hashedPin = PinHasher.hash(pin, salt);

        return userDAO.registerMember(first, last, salt, hashedPin);
    }

    private String checkName(String value, String label) {
        String name = value == null ? "" : value.trim().replaceAll("\\s+", " ");

        if (name.isEmpty()) {
            throw new IllegalArgumentException(label + " is required.");
        }
        if (name.length() > MAX_NAME_LENGTH) {
            throw new IllegalArgumentException(
                    label + " must be " + MAX_NAME_LENGTH + " characters or fewer.");
        }
        if (!name.matches(NAME_PATTERN)) {
            throw new IllegalArgumentException(
                    label + " can only contain letters, spaces, hyphens and apostrophes.");
        }
        return name;
    }
}
