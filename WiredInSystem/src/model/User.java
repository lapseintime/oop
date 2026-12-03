package model;

public abstract class User {

    // Encapsulation: private attributes
    private String userId;
    private String firstName;
    private String lastName;

    // Constructor
    public User(String userId, String firstName, String lastName) {
        this.userId = userId;
        this.firstName = firstName;
        this.lastName = lastName;
    }

    // Getters
    public String getUserId() {
        return userId;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    // Abstraction
    public abstract String getRole();

    // Common method
    public String getFullName() {
        return firstName + " " + lastName;
    }
}