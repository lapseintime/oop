package model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * INHERITANCE: a gym member is a User with a membership.
 * One Member object represents one row of the users table (role = MEMBER).
 */
public class Member extends User {

    public static final String WIRED_IN = "WIRED-IN";
    public static final String EXPIRING = "EXPIRING";
    public static final String INACTIVE = "INACTIVE";

    private final MembershipPlan plan;     // null when the member has no plan yet
    private final String status;           // WIRED-IN, EXPIRING or INACTIVE
    private final LocalDate expiryDate;    // null when there is no plan
    private final String createdAt;
    private final String lastCheckIn;      // null when the member never checked in

    public Member(String memberId, String firstName, String lastName,
                  MembershipPlan plan, String status, LocalDate expiryDate,
                  String createdAt, String lastCheckIn) {
        super(memberId, firstName, lastName);
        this.plan = plan;
        this.status = status == null ? INACTIVE : status.toUpperCase();
        this.expiryDate = expiryDate;
        this.createdAt = createdAt;
        this.lastCheckIn = lastCheckIn;
    }

    public String getMemberId()        { return getUserId(); }
    public MembershipPlan getPlan()    { return plan; }
    public String getStatus()          { return status; }
    public LocalDate getExpiryDate()   { return expiryDate; }
    public String getCreatedAt()       { return createdAt; }
    public String getLastCheckIn()     { return lastCheckIn; }

    /** Plan name for display, e.g. "ANNUAL", or "NONE". */
    public String getPlanCode() {
        return plan == null ? "NONE" : plan.getCode();
    }

    /** A member may enter the gym (and be checked in) only with a running plan. */
    public boolean hasActiveMembership() {
        return !INACTIVE.equals(status);
    }

    /** Days until the plan ends (0 when there is no running plan). */
    public long getDaysLeft() {
        if (expiryDate == null || !hasActiveMembership()) {
            return 0;
        }
        return Math.max(0, ChronoUnit.DAYS.between(LocalDate.now(), expiryDate));
    }

    @Override
    public String getRole() {
        return "Member";
    }

    @Override
    public boolean canManageMembers() {
        return false;
    }
}
