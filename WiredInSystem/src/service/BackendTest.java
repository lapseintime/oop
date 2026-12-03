
package service;

public class BackendTest {

    public static void main(String[] args) {

        RegistrationService registration =
                new RegistrationService();

        AuthService authentication =
                new AuthService();

        try {

            // Register a test member
            String memberId = registration.registerMember(
                    "Test",
                    "Member",
                    "1234",
                    "1234"
            );

            System.out.println("Registration successful!");
            System.out.println("Generated Member ID: " + memberId);

            // Test correct PIN
            boolean correctLogin =
                    authentication.authenticateMember(
                            memberId, "1234"
                    );

            System.out.println(
                    "Correct PIN login: " + correctLogin
            );

            // Test incorrect PIN
            boolean wrongLogin =
                    authentication.authenticateMember(
                            memberId, "9999"
                    );

            System.out.println(
                    "Wrong PIN login: " + wrongLogin
            );

        } catch (Exception e) {

            System.out.println("TEST FAILED!");
            System.out.println(e.getMessage());

            e.printStackTrace();
        }
    }
}
