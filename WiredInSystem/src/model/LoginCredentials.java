package model;

/**
 * Holds the login information of one member.
 * Used instead of a String[] returned by UserDAO.getLoginCredentials().
 */
public class LoginCredentials {

    private final String pinSalt;
    private final String pinHash;
    private final String role;
    private final String status;

    public LoginCredentials(String pinSalt, String pinHash, String role, String status) {
        this.pinSalt = pinSalt;
        this.pinHash = pinHash;
        this.role = role;
        this.status = status;
    }

    public String getPinSalt() { return pinSalt; }
    public String getPinHash() { return pinHash; }
    public String getRole()    { return role; }
    public String getStatus()  { return status; }
}