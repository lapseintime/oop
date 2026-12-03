package gui;

import dao.UserDAO;
import model.MemberRecord;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

public class BookingsPage extends JFrame {

    // ---------- Theme (same as AdminPage) ----------
    private static final Color PAGE_BG   = new Color(0xF1F4F2);
    private static final Color BORDER_C  = new Color(0xDDE3E0);
    private static final Color GREEN     = new Color(0x17, 0x66, 0x57);
    private static final Color GREEN_BG  = new Color(0xE8F3EE);
    private static final Color DARK_TEXT = new Color(0x1C, 0x2B, 0x27);
    private static final Color MUTED     = new Color(0x6B, 0x75, 0x72);
    private static final Color ERROR_C   = new Color(0xB0, 0x2A, 0x2A);
    private static final String FONT = "Segoe UI";

    // The four plan cards
    private PlanCard planAnnual;
    private PlanCard planQuarterly;
    private PlanCard planMonthly;
    private PlanCard planTwoWeeks;

    private MemberRecord foundMember;
    private String selectedPlan;

    private JTextField idField;
    private JLabel memberInfo;
    private JLabel summary;
    private JButton confirmBtn;

    public BookingsPage() {
        this(null);
    }

    public BookingsPage(String memberId) {
        setTitle("Wired-In Admin - Bookings");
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

        // Automatically find the newly registered member
        if (memberId != null) {
            idField.setText(memberId);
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

        JLabel logo = new JLabel("<html><i><b>WIRED-IN // <span style='color:#176657'>ADMIN</span></b></i></html>");
        logo.setFont(new Font(FONT, Font.BOLD, 22));
        logo.setForeground(DARK_TEXT);
        logo.setBorder(new EmptyBorder(18, 0, 18, 0));
        left.add(logo);

        left.add(navTab("Overview", false));
        left.add(navTab("Bookings", true));
        header.add(left, BorderLayout.WEST);

        JButton memberLogin = new JButton("< Member Login");
        memberLogin.setFont(new Font(FONT, Font.ITALIC, 16));
        memberLogin.setForeground(DARK_TEXT);
        memberLogin.setContentAreaFilled(false);
        memberLogin.setBorder(new EmptyBorder(0, 0, 0, 48));
        memberLogin.setFocusPainted(false);
        memberLogin.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        memberLogin.addActionListener(e -> {
            dispose();
            new LoginPage().setVisible(true);
        });
        header.add(memberLogin, BorderLayout.EAST);
        return header;
    }

    private JComponent navTab(String text, boolean active) {
        JLabel l = new JLabel(text);
        l.setFont(new Font(FONT, active ? Font.BOLD : Font.PLAIN, 12));
        l.setForeground(active ? GREEN : MUTED);
        l.setBorder(new CompoundBorder(
                new MatteBorder(0, 0, active ? 3 : 0, 0, GREEN),
                new EmptyBorder(26, 0, active ? 20 : 23, 0)));
        l.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        if (text.equals("Overview")) {
            l.addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) {
                    dispose();
                    new AdminPage().setVisible(true);
                }
            });
        }
        return l;
    }

    // =====================================================
    //  CONTENT
    // =====================================================
    private JComponent buildContent() {
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(PAGE_BG);
        content.setBorder(new EmptyBorder(32, 48, 40, 48));

        JLabel title = new JLabel("Membership Booking");
        title.setFont(new Font(FONT, Font.BOLD, 34));
        title.setForeground(DARK_TEXT);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel sub = new JLabel("Enter a member's ID, then pick the plan they want.");
        sub.setFont(new Font(FONT, Font.PLAIN, 14));
        sub.setForeground(GREEN);
        sub.setBorder(new EmptyBorder(6, 0, 20, 0));
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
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

        card.add(left(cardTitle("1. Find the member")));
        card.add(left(cardSub("Type the member's ID (for example 0132).")));

        JPanel row = new JPanel(new GridBagLayout());
        row.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(0, 0, 0, 10);

        idField = new JTextField() {
            @Override protected void paintComponent(Graphics gr) {
                super.paintComponent(gr);
                if (getText().isEmpty() && !isFocusOwner()) {
                    Graphics2D g2 = (Graphics2D) gr.create();
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                            RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    g2.setColor(MUTED);
                    g2.setFont(getFont());
                    g2.drawString("Member ID...", getInsets().left,
                            (getHeight() + g2.getFontMetrics().getAscent()
                                    - g2.getFontMetrics().getDescent()) / 2);
                    g2.dispose();
                }
            }
        };
        idField.setFont(new Font(FONT, Font.PLAIN, 13));
        idField.setBorder(new CompoundBorder(new LineBorder(BORDER_C, 1, true),
                new EmptyBorder(0, 10, 0, 10)));
        idField.setPreferredSize(new Dimension(260, 36));
        idField.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) { idField.repaint(); }
            public void focusLost(FocusEvent e)   { idField.repaint(); }
        });
        idField.addActionListener(e -> findMember());
        g.gridx = 0; g.weightx = 0;
        row.add(idField, g);

        JButton find = greenButton("Find member");
        find.setPreferredSize(new Dimension(120, 36));
        find.addActionListener(e -> findMember());
        g.gridx = 1; g.insets = new Insets(0, 0, 0, 0);
        row.add(find, g);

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
        card.add(left(cardSub("Pick one of the four plans below.")));

        planAnnual    = new PlanCard("Annual",    "12 months", "Best value for long-term members");
        planQuarterly = new PlanCard("Quarterly", "3 months",  "A steady commitment, billed every 3 months");
        planMonthly   = new PlanCard("Monthly",   "1 month",   "Flexible month-to-month access");
        planTwoWeeks  = new PlanCard("2-Weeks",   "14 days",   "Short pass to try the gym");

        JPanel plans = new JPanel(new GridLayout(1, 4, 16, 0));
        plans.setOpaque(false);
        plans.add(planAnnual);
        plans.add(planQuarterly);
        plans.add(planMonthly);
        plans.add(planTwoWeeks);
        plans.setAlignmentX(Component.LEFT_ALIGNMENT);
        plans.setBorder(new EmptyBorder(14, 0, 0, 0));
        plans.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));
        card.add(plans);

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

        try {
            // The database does the searching, so no list of members is needed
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
                    + currentPlan(), true);
        }
        refreshConfirm();
    }

    private String currentPlan() {
        String plan = foundMember.getMembership();
        return plan == null ? "NONE" : plan.toUpperCase();
    }

    private void selectPlan(String plan) {
        selectedPlan = plan;
        planAnnual.setSelected(plan.equals("Annual"));
        planQuarterly.setSelected(plan.equals("Quarterly"));
        planMonthly.setSelected(plan.equals("Monthly"));
        planTwoWeeks.setSelected(plan.equals("2-Weeks"));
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
                    + currentPlan() + "  \u2192  " + selectedPlan.toUpperCase());
        }
    }

    private void confirmBooking() {
        if (foundMember == null || selectedPlan == null) return;

        try {
            // member_id is stored like "0003", so pass it exactly as the database gave it
            boolean ok = new UserDAO().updateMembership(
                    foundMember.getMemberId(), selectedPlan.toUpperCase());

            if (ok) {
                JOptionPane.showMessageDialog(this,
                        foundMember.getFullName() + " is now on the "
                                + selectedPlan + " plan.",
                        "Booking confirmed", JOptionPane.INFORMATION_MESSAGE);
                // Reopen the dashboard so the table shows the updated plan
                dispose();
                new AdminPage().setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "No member was updated. Check the ID and try again.",
                        "Booking failed", JOptionPane.WARNING_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Could not update membership:\n" + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void setInfo(String text, boolean ok) {
        memberInfo.setText(text);
        memberInfo.setForeground(ok ? GREEN : ERROR_C);
    }

    // =====================================================
    //  SMALL HELPERS
    // =====================================================
    private static JLabel cardTitle(String t) {
        JLabel l = new JLabel(t);
        l.setFont(new Font(FONT, Font.BOLD, 18));
        l.setForeground(DARK_TEXT);
        return l;
    }

    private static JLabel cardSub(String t) {
        JLabel l = new JLabel(t);
        l.setFont(new Font(FONT, Font.PLAIN, 12));
        l.setForeground(MUTED);
        l.setBorder(new EmptyBorder(4, 0, 0, 0));
        return l;
    }

    private static JComponent left(JComponent c) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        return c;
    }

    private static JButton greenButton(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font(FONT, Font.BOLD, 12));
        b.setBackground(GREEN);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setBorder(new EmptyBorder(0, 20, 0, 20));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    /** White rounded card with a thin border. */
    private static class RoundedPanel extends JPanel {
        RoundedPanel() { setOpaque(false); }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            g2.setColor(BORDER_C);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Clickable plan option. */
    private class PlanCard extends JPanel {
        final String plan;
        private boolean selected;

        PlanCard(String plan, String duration, String caption) {
            this.plan = plan;
            setOpaque(false);
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setBorder(new EmptyBorder(18, 18, 18, 18));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            JLabel name = new JLabel(plan.toUpperCase());
            name.setFont(new Font(FONT, Font.BOLD, 20));
            name.setForeground(GREEN);

            JLabel dur = new JLabel(duration);
            dur.setFont(new Font(FONT, Font.BOLD, 13));
            dur.setForeground(DARK_TEXT);
            dur.setBorder(new EmptyBorder(4, 0, 6, 0));

            JLabel cap = new JLabel("<html>" + caption + "</html>");
            cap.setFont(new Font(FONT, Font.PLAIN, 11));
            cap.setForeground(MUTED);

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