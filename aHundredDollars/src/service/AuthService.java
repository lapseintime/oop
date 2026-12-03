package service;

import dao.AttendanceDAO;
import dao.UserDAO;
import model.LoginCredentials;
import model.Member;
import model.User;

/** Checks a login and returns the account that logged in. */
public class AuthService {

    private final UserDAO userDAO = new UserDAO();
    private final AttendanceDAO attendanceDAO = new AttendanceDAO();

    /**
     * Logs in an admin or a member.
     *
     * @return an Admin or a Member object, or null when the ID or PIN is wrong
     * @throws IllegalArgumentException when the ID or PIN is not 4 digits
     */
    public User login(String userId, String pin) throws Exception {

        if (userId == null || !userId.matches("\\d{4}")) {
            throw new IllegalArgumentException("Member ID must contain 4 digits.");
        }
        if (pin == null || !pin.matches("\\d{4}")) {
            throw new IllegalArgumentException("PIN must contain 4 digits.");
        }

        LoginCredentials credentials = userDAO.getLoginCredentials(userId);

        if (credentials == null
                || !PinHasher.matches(pin, credentials.getPinSalt(), credentials.getPinHash())) {
            return null;
        }

        // The DAO builds an Admin or a Member depending on the role column
        User user = userDAO.findUser(userId);

        // A member with a running plan is checked in at the gym
        if (user instanceof Member && ((Member) user).hasActiveMembership()) {
            attendanceDAO.recordCheckIn(userId);
        }

        return user;
    }
}
