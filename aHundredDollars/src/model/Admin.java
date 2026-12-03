package model;

/** INHERITANCE: front desk staff account. Reuses everything in User. */
public class Admin extends User {

    public Admin(String userId, String firstName, String lastName) {
        super(userId, firstName, lastName);
    }

    @Override
    public String getRole() {
        return "Front Desk Staff";
    }

    @Override
    public boolean canManageMembers() {
        return true;
    }
}
