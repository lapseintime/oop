package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import database.DatabaseConnection;

/** Reads and writes the attendance table (one row per gym check-in). */
public class AttendanceDAO {

    /** Records that a member checked in at the gym right now. */
    public void recordCheckIn(String memberId) throws SQLException {

        String sql = "INSERT INTO attendance (member_id) VALUES (?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, memberId);
            statement.executeUpdate();
        }
    }

    /** How many different members checked in today. */
    public int countMembersCheckedInToday() throws SQLException {
        return count("SELECT COUNT(DISTINCT member_id) FROM attendance "
                + "WHERE DATE(check_in_time) = CURDATE()", null);
    }

    /** How many times one member checked in during the current month. */
    public int countCheckInsThisMonth(String memberId) throws SQLException {
        return count("SELECT COUNT(*) FROM attendance WHERE member_id = ? "
                + "AND YEAR(check_in_time) = YEAR(CURDATE()) "
                + "AND MONTH(check_in_time) = MONTH(CURDATE())", memberId);
    }

    private int count(String sql, String memberId) throws SQLException {

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            if (memberId != null) {
                statement.setString(1, memberId);
            }
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? result.getInt(1) : 0;
            }
        }
    }
}
