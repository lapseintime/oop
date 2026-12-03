package gui;

import dao.BookingDAO;
import dao.UserDAO;
import model.Member;
import model.MembershipPlan;
import model.User;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

import static gui.UI.*;

/**
 * Lets staff give any member a plan, or lets a member pick a plan for themselves.
 * What the page allows depends on who is logged in (currentUser.canManageMembers()).
 */
public class BookingsPage extends JFrame {

    private final User currentUser;
    private final boolean staffMode;

    // One clickable card per plan (built from MembershipPlan.all())
    private final JPanel plansPanel = new JPanel(new GridLayout(1, 4, 16, 0));

    private Member foundMember;
    private MembershipPlan selectedPlan;

    private JTextField idField;
    private JLabel memberInfo;
    private JLabel summary;
    private JButton confirmBtn;

    /**
     * @param currentUser who is logged in (Admin or Member)
     * @param memberId    member to fill in automatically (may be null for staff)
     */
    public BookingsPage(User currentUser, String memberId) {
        this.currentUser = currentUser;
        this.staffMode = currentUser.canManageMembers();

        setTitle(staffMode ? "Wired-In Admin - Bookings" : "Wired-In - Choose a Plan");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1000, 650));
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(PAGE_BG);
        root.add(buildHeader(), BorderLayout.NORTH);

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setBackground(PAGE_BG);
        wrap.add(buildContent(), BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(wrap);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        root.add(scroll, BorderLayout.CENTER);

        setContentPane(root);
        refreshConfirm();

        // A member can only book for themselves, so their ID is filled in and locked
        String startId = staffMode ? memberId : currentUser.getUserId();
        if (startId != null) {
            idField.setText(startId);
            findMember();
        }
    }

    // =====================================================
    //  HEADER
    // =====================================================
    private JComponent buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(new MatteBorder(0, 0, 1, 0, BORDER_C));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 24, 0));
        left.setOpaque(false);
        left.setBorder(new EmptyBorder(0, 48, 0, 0));
        left.add(sectionLogo(staffMode ? "ADMIN" : "MEMBER"));

        if (staffMode) {
            left.add(navTab("Overview", false, () -> {
                dispose();
                new AdminPage(currentUser).setVisible(true);
            }));
        } else {
            left.add(navTab("My Membership", false, this::openMemberPage));
        }
        left.add(navTab("Bookings", true, null));
        header.add(left, BorderLayout.WEST);

        header.add(headerLink("< Log out", () -> {
            dispose();
            new LoginPage().setVisible(true);
        }), BorderLayout.EAST);
        return header;
    }

    // =====================================================
    //  CONTENT
    // =====================================================
    private JComponent buildContent() {
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(PAGE_BG);
        content.setBorder(new EmptyBorder(32, 48, 40, 48));

        JLabel title = left(label("Membership Booking", Font.BOLD, 34, DARK_TEXT));
        JLabel sub = left(label(staffMode
                ? "Enter a member's ID, then pick the plan they want."
                : "Pick the plan you want. It starts today.", Font.PLAIN, 14, GREEN));
        sub.setBorder(new EmptyBorder(6, 0, 20, 0));
        content.add(title);
        content.add(sub);

        content.add(buildMemberCard());
        content.add(Box.createVerticalStrut(20));
        content.add(buildPlanCard());
        return content;
    }

    // ---------- Step 1: member ID ----------
    private JComponent buildMemberCard() {
        RoundedPanel card = new RoundedPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(20, 16, 20, 16));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(left(cardTitle(staffMode ? "1. Find the member" : "1. Your account")));
        card.add(left(cardSub(staffMode
                ? "Type the member's ID (for example 0132)."
                : "Plans can only be booked for your own Member ID.")));

        JPanel row = new JPanel(new GridBagLayout());
        row.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(0, 0, 0, 10);

        idField = new SearchField("Member ID...", 260);
        idField.setPreferredSize(new Dimension(260, 36));
        idField.addActionListener(e -> findMember());
        idField.setEditable(staffMode);
        g.gridx = 0; g.weightx = 0;
        row.add(idField, g);

        if (staffMode) {
            JButton find = greenButton("Find member");
            find.setPreferredSize(new Dimension(120, 36));
            find.addActionListener(e -> findMember());
            g.gridx = 1; g.insets = new Insets(0, 0, 0, 0);
            row.add(find, g);
        }

        g.gridx = 2; g.weightx = 1; // filler pushes controls to the left
        row.add(Box.createGlue(), g);

        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        card.add(Box.createVerticalStrut(12));
        card.add(row);

        memberInfo = new JLabel(" ");
        memberInfo.setFont(new Font(FONT, Font.PLAIN, 13));
        memberInfo.setBorder(new EmptyBorder(12, 0, 0, 0));
        card.add(left(memberInfo));
        return card;
    }

    // ---------- Step 2: choose plan ----------
    private JComponent buildPlanCard() {
        RoundedPanel card = new RoundedPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(20, 16, 20, 16));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(left(cardTitle("2. Choose a membership plan")));
        card.add(left(cardSub("Pick one of the plans below.")));

        // POLYMORPHISM: every plan object supplies its own name, duration and description
        plansPanel.setOpaque(false);
        for (MembershipPlan plan : MembershipPlan.all()) {
            plansPanel.add(new PlanCard(plan));
        }
        plansPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        plansPanel.setBorder(new EmptyBorder(14, 0, 0, 0));
        plansPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));
        card.add(plansPanel);

        summary = new JLabel(" ");
        summary.setFont(new Font(FONT, Font.PLAIN, 13));
        summary.setForeground(DARK_TEXT);
        summary.setBorder(new EmptyBorder(18, 0, 10, 0));
        card.add(left(summary));

        confirmBtn = greenButton("Confirm booking");
        confirmBtn.setPreferredSize(new Dimension(160, 38));
        confirmBtn.addActionListener(e -> confirmBooking());
        card.add(left(confirmBtn));
        return card;
    }

    // =====================================================
    //  LOGIC
    // =====================================================
    private void findMember() {
        String input = idField.getText().trim();
        foundMember = null;

        if (input.isEmpty()) {
            setInfo("Please enter a member ID.", false);
            refreshConfirm();
            return;
        }
        if (!input.matches("(?i)(ID\\s*-?\\s*)?\\d{1,4}")) {
            setInfo("A member ID is up to 4 digits, for example 0132.", false);
            refreshConfirm();
            return;
        }

        try {
            foundMember = new UserDAO().findMember(input);
        } catch (Exception e) {
            setInfo("Database error: " + e.getMessage(), false);
            refreshConfirm();
            return;
        }

        if (foundMember == null) {
            setInfo("No member found with ID \"" + input + "\".", false);
        } else {
            setInfo("Member found: " + foundMember.getFullName()
                    + "  (ID - " + foundMember.getMemberId() + ")  |  Current plan: "
                    + foundMember.getPlanCode() + "  |  " + displayStatus(foundMember.getStatus()),
                    true);
        }
        refreshConfirm();
    }

    private void selectPlan(MembershipPlan plan) {
        selectedPlan = plan;
        for (Component c : plansPanel.getComponents()) {
            PlanCard card = (PlanCard) c;
            card.setSelected(card.plan == plan);
        }
        refreshConfirm();
    }

    private void refreshConfirm() {
        boolean ready = foundMember != null && selectedPlan != null;
        confirmBtn.setEnabled(ready);
        confirmBtn.setBackground(ready ? GREEN : new Color(0xA9C4BD));

        if (foundMember == null && selectedPlan == null) {
            summary.setText("Find a member and pick a plan to continue.");
        } else if (foundMember == null) {
            summary.setText("Now find the member to book " + selectedPlan + " for.");
        } else if (selectedPlan == null) {
            summary.setText("Now pick a plan for " + foundMember.getFullName() + ".");
        } else {
            summary.setText(foundMember.getFullName() + ":  "
                    + foundMember.getPlanCode() + "  →  " + selectedPlan.getCode()
                    + "  (" + selectedPlan.getDurationText() + ", starting today)");
        }
    }

    private void confirmBooking() {
        if (foundMember == null || selectedPlan == null) return;

        // Booking a new plan restarts the membership from today
        if (foundMember.hasActiveMembership()) {
            int choice = JOptionPane.showConfirmDialog(this,
                    foundMember.getFullName() + " still has " + foundMember.getDaysLeft()
                            + " day(s) left on the " + foundMember.getPlanCode() + " plan.\n"
                            + "The new plan replaces it and starts today. Continue?",
                    "Replace current plan?", JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE);
            if (choice != JOptionPane.YES_OPTION) return;
        }

        try {
            boolean ok = new BookingDAO().bookPlan(foundMember.getMemberId(), selectedPlan);

            if (ok) {
                JOptionPane.showMessageDialog(this,
                        foundMember.getFullName() + " is now on the "
                                + selectedPlan + " plan.",
                        "Booking confirmed", JOptionPane.INFORMATION_MESSAGE);
                dispose();
                if (staffMode) {
                    new AdminPage(currentUser).setVisible(true);
                } else {
                    openMemberPage();
                }
            } else {
                JOptionPane.showMessageDialog(this, "No member was updated. Check the ID and try again.",
                        "Booking failed", JOptionPane.WARNING_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Could not update membership:\n" + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Reloads the logged-in member (so the plan is up to date) and opens their page. */
    private void openMemberPage() {
        try {
            Member me = new UserDAO().findMember(currentUser.getUserId());
            dispose();
            if (me == null) {
                new LoginPage().setVisible(true);
            } else {
                new MemberPage(me).setVisible(true);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Could not load your account:\n" + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void setInfo(String text, boolean ok) {
        memberInfo.setText(text);
        memberInfo.setForeground(ok ? GREEN : ERROR_C);
    }

    // =====================================================
    //  PLAN CARD
    // =====================================================

    /** Clickable plan option. */
    private class PlanCard extends JPanel {
        final MembershipPlan plan;
        private boolean selected;

        PlanCard(MembershipPlan plan) {
            this.plan = plan;
            setOpaque(false);
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setBorder(new EmptyBorder(18, 18, 18, 18));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            JLabel name = label(plan.getCode(), Font.BOLD, 20, GREEN);
            JLabel dur = label(plan.getDurationText(), Font.BOLD, 13, DARK_TEXT);
            dur.setBorder(new EmptyBorder(4, 0, 6, 0));
            JLabel cap = label("<html>" + plan.getDescription() + "</html>", Font.PLAIN, 11, MUTED);

            add(name);
            add(dur);
            add(cap);

            addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) { selectPlan(plan); }
            });
        }

        void setSelected(boolean s) { selected = s; repaint(); }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(selected ? GREEN_BG : Color.WHITE);
            g2.fillRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 10, 10);
            g2.setColor(selected ? GREEN : BORDER_C);
            g2.setStroke(new BasicStroke(selected ? 2.5f : 1f));
            g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 10, 10);
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
