package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

import database.DatabaseConnection;
import model.LoginCredentials;
import model.MemberRecord;

public class UserDAO {

    /**
     * Receives members one at a time while they are read from the database,
     * so no list or array is needed to hold them.
     */
    public interface MemberVisitor {
        void visit(MemberRecord member);
    }

    // Membership status is calculated from the expiry date
    private static final String STATUS_CASE =
            "CASE "
            + "WHEN membership_expiry_date IS NULL THEN 'INACTIVE' "
            + "WHEN membership_expiry_date <= CURDATE() THEN 'INACTIVE' "
            + "WHEN DATEDIFF(membership_expiry_date, CURDATE()) <= 5 THEN 'EXPIRING' "
            + "ELSE 'WIRED-IN' "
            + "END";

    private static final String MEMBER_INNER =
            "SELECT member_id, first_name, last_name, membership_type, created_at, "
            + STATUS_CASE + " AS calculated_status "
            + "FROM users WHERE role = 'MEMBER'";

    private static final String MEMBER_VIEW =
            "SELECT * FROM (" + MEMBER_INNER + ") AS m WHERE 1 = 1";

    // =====================================================
    //  REGISTRATION
    // =====================================================

    // Register a new member and generate a four-digit ID
    public String registerMember(
            String firstName,
            String lastName,
            String pinSalt,
            String pinHash) throws SQLException {

        try (Connection connection =
                DatabaseConnection.getConnection()) {

            // Start database transaction
            connection.setAutoCommit(false);

            try {

                int nextNumber;

                // Get the next available member number
                String selectSQL =
                    "SELECT next_number FROM member_sequence "
                    + "WHERE id = 1 FOR UPDATE";

                try (PreparedStatement statement =
                        connection.prepareStatement(selectSQL);
                     ResultSet result =
                        statement.executeQuery()) {

                    if (!result.next()) {
                        throw new SQLException(
                            "Member sequence was not found."
                        );
                    }

                    nextNumber = result.getInt("next_number");
                }

                // Check the four-digit ID limit
                if (nextNumber > 9999) {
                    throw new SQLException(
                        "Maximum member ID limit reached."
                    );
                }

                // Generate ID with leading zeroes (e.g. 7 becomes 0007)
                String memberId = String.valueOf(nextNumber);
                while (memberId.length() < 4) {
                    memberId = "0" + memberId;
                }

                // Increase the next available number
                String updateSQL =
                    "UPDATE member_sequence "
                    + "SET next_number = next_number + 1 "
                    + "WHERE id = 1";

                try (PreparedStatement statement =
                        connection.prepareStatement(updateSQL)) {

                    statement.executeUpdate();
                }

                // Save the new member
                String insertSQL =
                    "INSERT INTO users "
                    + "(member_id, first_name, last_name, "
                    + "pin_salt, pin_hash, role, membership_type) "
                    + "VALUES (?, ?, ?, ?, ?, 'MEMBER', 'NONE')";

                try (PreparedStatement statement =
                        connection.prepareStatement(insertSQL)) {

                    statement.setString(1, memberId);
                    statement.setString(2, firstName);
                    statement.setString(3, lastName);
                    statement.setString(4, pinSalt);
                    statement.setString(5, pinHash);

                    statement.executeUpdate();
                }

                // Save all database changes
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

    // Retrieve member login information (null if the member does not exist)
    public LoginCredentials getLoginCredentials(String memberId)
            throws SQLException {

        String sql =
                "SELECT pin_salt, pin_hash, role, "
                + STATUS_CASE + " AS calculated_status "
                + "FROM users "
                + "WHERE member_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, memberId);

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

    // =====================================================
    //  READING MEMBERS
    // =====================================================

    /**
     * Finds one member by ID. Accepts "0132", "132" or "ID - 0132".
     * Returns null when nobody matches.
     */
    public MemberRecord findMember(String input) throws SQLException {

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
     * @param membership plan name such as ANNUAL (null = all)
     * @param sortBy     "A-Z", "ID" or anything else for most recent
     * @param ascending  sort direction
     */
    public void forEachMember(String search, String status, String membership,
                              String sortBy, boolean ascending,
                              MemberVisitor visitor) throws SQLException {

        boolean hasSearch = search != null && !search.trim().isEmpty();
        boolean hasStatus = status != null && !status.isEmpty();
        boolean hasMembership = membership != null && !membership.isEmpty();

        StringBuilder sql = new StringBuilder(MEMBER_VIEW);

        if (hasSearch) {
            sql.append(" AND (LOWER(CONCAT(first_name, ' ', last_name)) LIKE ?"
                    + " OR member_id LIKE ?)");
        }
        if (hasStatus) {
            sql.append(" AND calculated_status = ?");
        }
        if (hasMembership) {
            sql.append(" AND UPPER(membership_type) = ?");
        }

        String direction = ascending ? " ASC" : " DESC";

        if ("A-Z".equals(sortBy)) {
            sql.append(" ORDER BY first_name").append(direction)
               .append(", last_name").append(direction);
        } else if ("ID".equals(sortBy)) {
            sql.append(" ORDER BY CAST(member_id AS UNSIGNED)").append(direction);
        } else {
            sql.append(" ORDER BY created_at").append(direction);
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
            if (hasMembership) {
                statement.setString(index++, membership.toUpperCase());
            }

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    visitor.visit(readMember(result));
                }
            }
        }
    }

    // Count all members, or only those with a given calculated status
    public int countMembers(String status) throws SQLException {

        String sql = "SELECT COUNT(*) FROM (" + MEMBER_INNER + ") AS m WHERE 1 = 1"
                + (status == null ? "" : " AND calculated_status = ?");

        return count(sql, status);
    }

    // Count members whose account was created today
    public int countCreatedToday() throws SQLException {

        String sql = "SELECT COUNT(*) FROM users "
                + "WHERE role = 'MEMBER' AND DATE(created_at) = CURDATE()";

        return count(sql, null);
    }

    private int count(String sql, String parameter) throws SQLException {

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            if (parameter != null) {
                statement.setString(1, parameter);
            }

            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? result.getInt(1) : 0;
            }
        }
    }

    private MemberRecord readMember(ResultSet result) throws SQLException {

        Timestamp created = result.getTimestamp("created_at");

        return new MemberRecord(
                result.getString("member_id"),
                result.getString("first_name"),
                result.getString("last_name"),
                result.getString("membership_type"),
                result.getString("calculated_status"),
                created == null ? "" : created.toString());
    }

    // =====================================================
    //  UPDATING MEMBERS
    // =====================================================

    public boolean updateMembership(String memberId, String plan) throws SQLException {

        int durationDays;

        switch (plan.toUpperCase()) {
            case "ANNUAL":
                durationDays = 365;
                break;

            case "QUARTERLY":
                durationDays = 90;
                break;

            case "MONTHLY":
                durationDays = 30;
                break;

            case "2-WEEKS":
                durationDays = 14;
                break;

            default:
                throw new IllegalArgumentException("Invalid membership plan.");
        }

        String sql =
                "UPDATE users SET "
                + "membership_type = ?, "
                + "membership_status = 'ACTIVE', "
                + "membership_start_date = CURDATE(), "
                + "membership_expiry_date = DATE_ADD(CURDATE(), INTERVAL ? DAY) "
                + "WHERE member_id = ? AND role = 'MEMBER'";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, plan.toUpperCase());
            statement.setInt(2, durationDays);
            statement.setString(3, memberId);

            return statement.executeUpdate() > 0;
        }
    }

    public boolean deactivateMember(String memberId) throws SQLException {

        String sql =
                "UPDATE users SET "
                + "membership_status = 'INACTIVE', "
                + "membership_expiry_date = CURDATE() "
                + "WHERE member_id = ? AND role = 'MEMBER'";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, memberId);

            return statement.executeUpdate() > 0;
        }
    }

    public boolean deleteMember(String memberId) throws SQLException {

        String deleteBookings =
                "DELETE FROM bookings WHERE member_id = ?";

        String deleteAttendance =
                "DELETE FROM attendance WHERE member_id = ?";

        String deleteMember =
                "DELETE FROM users WHERE member_id = ? AND role = 'MEMBER'";

        try (Connection connection = DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {
                // Delete the member's related booking records
                try (PreparedStatement statement =
                        connection.prepareStatement(deleteBookings)) {
                    statement.setString(1, memberId);
                    statement.executeUpdate();
                }

                // Delete the member's attendance records
                try (PreparedStatement statement =
                        connection.prepareStatement(deleteAttendance)) {
                    statement.setString(1, memberId);
                    statement.executeUpdate();
                }

                // Permanently delete the member's account
                int deleted;

                try (PreparedStatement statement =
                        connection.prepareStatement(deleteMember)) {
                    statement.setString(1, memberId);
                    deleted = statement.executeUpdate();
                }

                connection.commit();
                return deleted > 0;

            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }
}