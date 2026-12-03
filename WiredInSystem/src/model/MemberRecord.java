package model;

/**
 * Holds the details of one member row.
 * Used instead of a String[] so the data has named fields.
 */
public class MemberRecord {

    private final String memberId;
    private final String firstName;
    private final String lastName;
    private final String membership;
    private final String status;     // WIRED-IN, EXPIRING or INACTIVE
    private final String createdAt;

    public MemberRecord(String memberId, String firstName, String lastName,
                        String membership, String status, String createdAt) {
        this.memberId = memberId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.membership = membership;
        this.status = status;
        this.createdAt = createdAt;
    }

    public String getMemberId()   { return memberId; }
    public String getFirstName()  { return firstName; }
    public String getLastName()   { return lastName; }
    public String getMembership() { return membership; }
    public String getStatus()     { return status; }
    public String getCreatedAt()  { return createdAt; }

    public String getFullName() {
        return firstName + " " + lastName;
    }
}