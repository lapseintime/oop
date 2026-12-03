package service;

import dao.BookingDAO;
import model.Member;
import model.MembershipPlan;
import model.MonthlyPlan;
import model.User;

/** Quick console test of registration, booking and login (no GUI). */
public class BackendTest {

    public static void main(String[] args) {

        RegistrationService registration = new RegistrationService();
        AuthService authentication = new AuthService();

        try {
            String memberId = registration.registerMember("Test", "Member", "1234", "1234");
            System.out.println("Registration successful! Member ID: " + memberId);

            User beforePlan = authentication.login(memberId, "1234");
            System.out.println("Login before booking -> " + describe(beforePlan));

            MembershipPlan plan = new MonthlyPlan();
            boolean booked = new BookingDAO().bookPlan(memberId, plan);
            System.out.println("Booked " + plan.getDisplayName() + ": " + booked);

            User afterPlan = authentication.login(memberId, "1234");
            System.out.println("Login after booking  -> " + describe(afterPlan));

            System.out.println("Wrong PIN login      -> " + describe(authentication.login(memberId, "9999")));

        } catch (Exception e) {
            System.out.println("TEST FAILED!");
            e.printStackTrace();
        }
    }

    private static String describe(User user) {
        if (user == null) {
            return "rejected";
        }
        String text = user.getRole() + " " + user.getFullName();
        if (user instanceof Member) {
            Member m = (Member) user;
            text += " | plan " + m.getPlanCode() + " | " + m.getStatus();
        }
        return text;
    }
}
