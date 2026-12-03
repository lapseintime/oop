package model;

public abstract class Member extends User {

    private String memberId;
    private String pinHash;
    private String membershipStatus;

    public Member(String userId, String firstName,
                  String lastName, String memberId,
                  String pinHash, String membershipStatus) {

        super(userId, firstName, lastName);

        this.memberId = memberId;
        this.pinHash = pinHash;
        this.membershipStatus = membershipStatus;
    }

    public String getMemberId() {
        return memberId;
    }

    public String getPinHash() {
        return pinHash;
    }

    public String getMembershipStatus() {
        return membershipStatus;
    }

    public void setMembershipStatus(String status) {
        this.membershipStatus = status;
    }

    // Polymorphism
    public abstract boolean isAllowedDuringPeakHours();

    public boolean canEnter(boolean isPeakHour) {

        if (!membershipStatus.equalsIgnoreCase("active")) {
            return false;
        }

        if (isPeakHour && !isAllowedDuringPeakHours()) {
            return false;
        }

        return true;
    }
}