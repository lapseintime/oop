package dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

import database.DatabaseConnection;
import model.Booking;
import model.MembershipPlan;

/** Reads and writes the bookings table (the history of plans each member bought). */
public class BookingDAO {

    /**
     * Gives a member a new plan starting today and records it in the booking history.
     * Both changes are saved together or not at all.
     */
    public boolean bookPlan(String memberId, MembershipPlan plan) throws SQLException {

        if (plan == null) {
            throw new IllegalArgumentException("Please choose a membership plan.");
        }

        // POLYMORPHISM: each plan object knows its own duration
        int days = plan.getDurationDays();

        String updateUser =
                "UPDATE users SET "
                + "membership_type = ?, "
                + "membership_status = 'ACTIVE', "
                + "membership_start_date = CURDATE(), "
                + "membership_expiry_date = DATE_ADD(CURDATE(), INTERVAL ? DAY) "
                + "WHERE member_id = ? AND role = 'MEMBER'";

        String insertBooking =
                "INSERT INTO bookings (member_id, membership_type, start_date, expiry_date) "
                + "VALUES (?, ?, CURDATE(), DATE_ADD(CURDATE(), INTERVAL ? DAY))";

        try (Connection connection = DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {
                int updated;
                try (PreparedStatement statement = connection.prepareStatement(updateUser)) {
                    statement.setString(1, plan.getCode());
                    statement.setInt(2, days);
                    statement.setString(3, memberId);
                    updated = statement.executeUpdate();
                }

                if (updated == 0) {
                    connection.rollback();
                    return false;
                }

                try (PreparedStatement statement = connection.prepareStatement(insertBooking)) {
                    statement.setString(1, memberId);
                    statement.setString(2, plan.getCode());
                    statement.setInt(3, days);
                    statement.executeUpdate();
                }

                connection.commit();
                return true;

            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    /** Hands each booking of one member to the visitor, newest first. */
    public void forEachBookingOf(String memberId, RecordVisitor<Booking> visitor)
            throws SQLException {

        String sql = "SELECT booking_id, member_id, membership_type, start_date, "
                + "expiry_date, booked_at FROM bookings "
                + "WHERE member_id = ? ORDER BY booked_at DESC, booking_id DESC";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, memberId);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    Date start = result.getDate("start_date");
                    Date expiry = result.getDate("expiry_date");
                    Timestamp booked = result.getTimestamp("booked_at");

                    visitor.visit(new Booking(
                            result.getInt("booking_id"),
                            result.getString("member_id"),
                            MembershipPlan.fromCode(result.getString("membership_type")),
                            start == null ? null : start.toLocalDate(),
                            expiry == null ? null : expiry.toLocalDate(),
                            booked == null ? "" : booked.toString()));
                }
            }
        }
    }
}
