package gui;

import model.Member;
import model.User;

/** Decides which page an account sees after logging in or finishing a booking. */
final class Navigation {

    private Navigation() {
    }

    /**
     * POLYMORPHISM: canManageMembers() is answered differently by Admin and Member,
     * so staff land on the dashboard and members on their own page.
     */
    static void openHome(User user) {
        if (user.canManageMembers()) {
            new AdminPage(user).setVisible(true);
        } else {
            new MemberPage((Member) user).setVisible(true);
        }
    }
}
