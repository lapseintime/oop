
package model;

public class Admin extends User {

    public Admin(String userId,
                          String firstName,
                          String lastName) {

        super(userId, firstName, lastName);
    }

    @Override
    public String getRole() {
        return "Front Desk Staff";
    }

    public boolean canManageMembers() {
        return true;
    }
}
