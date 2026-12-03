package dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

import database.DatabaseConnection;
import model.Admin;
import model.LoginCredentials;
import model.Member;
import model.MembershipPlan;
import model.User;

/** Reads and writes the users table. */
public class UserDAO {

    // Membership status is calculated from the expiry date
    private static final String STATUS_CASE =
            "CASE "
            + "WHEN membership_expiry_date IS NULL THEN 'INACTIVE' "
            + "WHEN membership_expiry_date <= CURDATE() THEN 'INACTIVE' "
            + "WHEN DATEDIFF(membership_expiry_date, CURDATE()) <= 5 THEN 'EXPIRING' "
            + "ELSE 'WIRED-IN' "
            + "END";

    private static final String MEMBER_INNER =
            "SELECT u.member_id, u.first_name, u.last_name, u.membership_type, "
            + "u.membership_expiry_date, u.created_at, "
            + "(SELECT MAX(a.check_in_time) FROM attendance a "
            + " WHERE a.member_id = u.member_id) AS last_check_in, "
            + STATUS_CASE + " AS calculated_status "
            + "FROM users u WHERE u.role = 'MEMBER'";

    private static final String MEMBER_VIEW =
            "SELECT * FROM (" + MEMBER_INNER + ") AS m WHERE 1 = 1";

    // =====================================================
    //  REGISTRATION
    // =====================================================

    /** Saves a new member and returns the generated four-digit ID. */
    public String registerMember(
            String firstName,
            String lastName,
            String pinSalt,
            String pinHash) throws SQLException {

        try (Connection connection = DatabaseConnection.getConnection()) {

            // Start database transaction
            connection.setAutoCommit(false);

            try {
                int nextNumber;

                // Get the next available member number (locked until commit)
                String selectSQL =
                    "SELECT next_number FROM member_sequence WHERE id = 1 FOR UPDATE";

                try (PreparedStatement statement = connection.prepareStatement(selectSQL);
                     ResultSet result = statement.executeQuery()) {

                    if (!result.next()) {
                        throw new SQLException("Member sequence was not found.");
                    }
                    nextNumber = result.getInt("next_number");
                }

                // Check the four-digit ID limit
                if (nextNumber > 9999) {
                    throw new SQLException("Maximum member ID limit reached.");
                }

                // Generate ID with leading zeroes (e.g. 7 becomes 0007)
                String memberId = String.format("%04d", nextNumber);

                String updateSQL =
                    "UPDATE member_sequence SET next_number = next_number + 1 WHERE id = 1";

                try (PreparedStatement statement = connection.prepareStatement(updateSQL)) {
                    statement.executeUpdate();
                }

                String insertSQL =
                    "INSERT INTO users "
                    + "(member_id, first_name, last_name, pin_salt, pin_hash, role, membership_type) "
                    + "VALUES (?, ?, ?, ?, ?, 'MEMBER', 'NONE')";

                try (PreparedStatement statement = connection.prepareStatement(insertSQL)) {
                    statement.setString(1, memberId);
                    statement.setString(2, firstName);
                    statement.setString(3, lastName);
                    statement.setString(4, pinSalt);
                    statement.setString(5, pinHash);
                    statement.executeUpdate();
                }

                connection.commit();
                return memberId;

            } catch (SQLException e) {
                // Undo changes if registration fails
                connection.rollback();
                throw e;
            }
        }
    }

    // =====================================================
    //  LOGIN
    // =====================================================

    /** Login information of an account (null if the ID does not exist). */
    public LoginCredentials getLoginCredentials(String userId) throws SQLException {

        String sql = "SELECT pin_salt, pin_hash, role, "
                + STATUS_CASE + " AS calculated_status "
                + "FROM users WHERE member_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, userId);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return new LoginCredentials(
                            result.getString("pin_salt"),
                            result.getString("pin_hash"),
                            result.getString("role"),
                            result.getString("calculated_status"));
                }
            }
        }
        return null;
    }

    /**
     * Loads an account as the right kind of object:
     * an Admin for role ADMIN, a Member for role MEMBER (null if not found).
     */
    public User findUser(String userId) throws SQLException {

        String sql = "SELECT role, first_name, last_name FROM users WHERE member_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, userId);

            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return null;
                }
                if ("ADMIN".equals(result.getString("role"))) {
                    return new Admin(userId,
                            result.getString("first_name"),
                            result.getString("last_name"));
                }
            }
        }
        return findMember(userId);
    }

    // =====================================================
    //  READING MEMBERS
    // =====================================================

    /**
     * Finds one member by ID. Accepts "0132", "132" or "ID - 0132".
     * Returns null when nobody matches.
     */
    public Member findMember(String input) throws SQLException {

        String id = input.trim().replaceFirst("(?i)^ID\\s*-?\\s*", "");
        boolean numeric = id.matches("\\d{1,15}");

        String sql = MEMBER_VIEW
                + " AND (member_id = ?"
                + (numeric ? " OR CAST(member_id AS UNSIGNED) = ?" : "")
                + ") LIMIT 1";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, id);
            if (numeric) {
                statement.setLong(2, Long.parseLong(id));
            }

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return readMember(result);
                }
            }
        }
        return null;
    }

    /**
     * Reads members that match the filters and hands each one to the visitor,
     * already sorted.
     *
     * @param search     text to look for in the name or ID (null/empty = no search)
     * @param status     WIRED-IN, EXPIRING or INACTIVE (null = all)
     * @param plan       membership plan (null = all)
     * @param sortBy     "A-Z", "ID" or anything else for most recent activity
     * @param ascending  sort direction
     */
    public void forEachMember(String search, String status, MembershipPlan plan,
                              String sortBy, boolean ascending,
                              RecordVisitor<Member> visitor) throws SQLException {

        boolean hasSearch = search != null && !search.trim().isEmpty();
        boolean hasStatus = status != null && !status.isEmpty();
        boolean hasPlan = plan != null;

        StringBuilder sql = new StringBuilder(MEMBER_VIEW);

        if (hasSearch) {
            sql.append(" AND (LOWER(CONCAT(first_name, ' ', last_name)) LIKE ?"
                    + " OR member_id LIKE ?)");
        }
        if (hasStatus) {
            sql.append(" AND calculated_status = ?");
        }
        if (hasPlan) {
            sql.append(" AND UPPER(membership_type) = ?");
        }

        String direction = ascending ? " ASC" : " DESC";

        if ("A-Z".equals(sortBy)) {
            sql.append(" ORDER BY first_name").append(direction)
               .append(", last_name").append(direction);
        } else if ("ID".equals(sortBy)) {
            sql.append(" ORDER BY CAST(member_id AS UNSIGNED)").append(direction);
        } else {
            // Most recent activity = last check-in, or sign-up date if never checked in
            sql.append(" ORDER BY COALESCE(last_check_in, created_at)").append(direction);
        }

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql.toString())) {

            int index = 1;

            if (hasSearch) {
                String pattern = "%" + search.trim().toLowerCase() + "%";
                statement.setString(index++, pattern);
                statement.setString(index++, pattern);
            }
            if (hasStatus) {
                statement.setString(index++, status.toUpperCase());
            }
            if (hasPlan) {
                statement.setString(index++, plan.getCode());
            }

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    visitor.visit(readMember(result));
                }
            }
        }
    }

    /** Counts all members, or only those with the given calculated status. */
    public int countMembers(String status) throws SQLException {

        String sql = "SELECT COUNT(*) FROM (" + MEMBER_INNER + ") AS m WHERE 1 = 1"
                + (status == null ? "" : " AND calculated_status = ?");

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            if (status != null) {
                statement.setString(1, status);
            }
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? result.getInt(1) : 0;
            }
        }
    }

    private Member readMember(ResultSet result) throws SQLException {

        Timestamp created = result.getTimestamp("created_at");
        Timestamp lastCheckIn = result.getTimestamp("last_check_in");
        Date expiry = result.getDate("membership_expiry_date");

        return new Member(
                result.getString("member_id"),
                result.getString("first_name"),
                result.getString("last_name"),
                MembershipPlan.fromCode(result.getString("membership_type")),
                result.getString("calculated_status"),
                expiry == null ? null : expiry.toLocalDate(),
                created == null ? "" : created.toString(),
                lastCheckIn == null ? null : lastCheckIn.toString());
    }

    // =====================================================
    //  DELETING MEMBERS
    // =====================================================

    /** Permanently deletes a member together with their bookings and check-ins. */
    public boolean deleteMember(String memberId) throws SQLException {

        String deleteBookings   = "DELETE FROM bookings WHERE member_id = ?";
        String deleteAttendance = "DELETE FROM attendance WHERE member_id = ?";
        String deleteMember     = "DELETE FROM users WHERE member_id = ? AND role = 'MEMBER'";

        try (Connection connection = DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {
                runUpdate(connection, deleteBookings, memberId);
                runUpdate(connection, deleteAttendance, memberId);
                int deleted = runUpdate(connection, deleteMember, memberId);

                connection.commit();
                return deleted > 0;

            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    private int runUpdate(Connection connection, String sql, String memberId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, memberId);
            return statement.executeUpdate();
        }
    }
}
