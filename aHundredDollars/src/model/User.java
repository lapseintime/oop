package model;

/**
 * ABSTRACTION + INHERITANCE
 * Parent of every account that can log in (Admin and Member).
 * It holds what all accounts share and leaves the role-specific
 * behaviour (getRole, canManageMembers) to the subclasses.
 */
public abstract class User {

    // ENCAPSULATION: fields are private and only readable through getters
    private final String userId;
    private final String firstName;
    private final String lastName;

    protected User(String userId, String firstName, String lastName) {
        this.userId = userId;
        this.firstName = firstName;
        this.lastName = lastName;
    }

    public String getUserId()    { return userId; }
    public String getFirstName() { return firstName; }
    public String getLastName()  { return lastName; }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    /** POLYMORPHISM: each subclass describes its own role. */
    public abstract String getRole();

    /**
     * POLYMORPHISM: decides which pages this account may open.
     * Admin -> true (dashboard, bookings for anyone, delete).
     * Member -> false (own page and own bookings only).
     */
    public abstract boolean canManageMembers();
}
