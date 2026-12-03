package model;

import java.time.LocalDate;

/** One row of the bookings table: a plan that a member bought. */
public class Booking {

    private final int bookingId;
    private final String memberId;
    private final MembershipPlan plan;
    private final LocalDate startDate;
    private final LocalDate expiryDate;
    private final String bookedAt;

    public Booking(int bookingId, String memberId, MembershipPlan plan,
                   LocalDate startDate, LocalDate expiryDate, String bookedAt) {
        this.bookingId = bookingId;
        this.memberId = memberId;
        this.plan = plan;
        this.startDate = startDate;
        this.expiryDate = expiryDate;
        this.bookedAt = bookedAt;
    }

    public int getBookingId()        { return bookingId; }
    public String getMemberId()      { return memberId; }
    public MembershipPlan getPlan()  { return plan; }
    public LocalDate getStartDate()  { return startDate; }
    public LocalDate getExpiryDate() { return expiryDate; }
    public String getBookedAt()      { return bookedAt; }
}
