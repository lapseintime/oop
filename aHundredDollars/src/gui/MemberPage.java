package gui;

import dao.AttendanceDAO;
import dao.BookingDAO;
import model.Booking;
import model.Member;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.sql.SQLException;

import static gui.UI.*;

/** A member's own page: plan, status, visits and booking history. */
public class MemberPage extends JFrame {

    private static final int ROW_HEIGHT = 44;

    private final Member member;
    private JPanel historyBody;
    private int historyCount;

    public MemberPage(Member member) {
        this.member = member;

        setTitle("Wired-In | My Membership");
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
        loadHistory();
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
        left.add(sectionLogo("MEMBER"));
        left.add(navTab("My Membership", true, null));
        left.add(navTab("Bookings", false, this::openBookings));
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

        content.add(left(label("Hi, " + member.getFirstName() + "!", Font.BOLD, 34, DARK_TEXT)));
        JLabel sub = left(label("Member ID " + member.getMemberId()
                + "  |  Your membership at a glance.", Font.PLAIN, 14, GREEN));
        sub.setBorder(new EmptyBorder(6, 0, 20, 0));
        content.add(sub);

        // Stat cards
        JPanel stats = new JPanel(new GridLayout(1, 4, 16, 0));
        stats.setOpaque(false);
        stats.add(statCard("Current plan", label(member.getPlanCode(), Font.BOLD, 24, GREEN),
                member.getPlan() == null ? "No plan yet" : member.getPlan().getDurationText()));
        stats.add(statCard("Status", new PillLabel(displayStatus(member.getStatus())),
                member.hasActiveMembership() ? member.getDaysLeft() + " day(s) left" : "Book a plan to train"));
        stats.add(statCard("Expires on", label(formatDate(member.getExpiryDate()), Font.BOLD, 20, GREEN),
                "Renew before this date"));
        stats.add(statCard("Visits this month", label(String.valueOf(visitsThisMonth()), Font.BOLD, 24, GREEN),
                "Check-ins recorded at login"));
        stats.setAlignmentX(Component.LEFT_ALIGNMENT);
        stats.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
        content.add(stats);
        content.add(Box.createVerticalStrut(24));

        content.add(buildHistoryCard());
        return content;
    }

    private JComponent statCard(String title, JComponent value, String caption) {
        RoundedPanel card = new RoundedPanel(10);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(14, 14, 14, 14));

        JLabel t = left(label(title, Font.PLAIN, 12, DARK_TEXT));
        t.setBorder(new EmptyBorder(0, 0, 6, 0));
        JLabel c = left(label(caption, Font.PLAIN, 10, MUTED));
        c.setBorder(new EmptyBorder(6, 0, 0, 0));

        card.add(t);
        card.add(left(value));
        card.add(c);
        return card;
    }

    // ---------- Booking history ----------
    private JComponent buildHistoryCard() {
        RoundedPanel card = new RoundedPanel(10);
        card.setLayout(new BorderLayout());
        card.setBorder(new EmptyBorder(20, 16, 16, 16));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.setBorder(new EmptyBorder(0, 0, 14, 0));

        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.add(left(cardTitle("Booking History")));
        titles.add(left(cardSub("Every plan you have booked, newest first.")));
        top.add(titles, BorderLayout.WEST);

        JButton book = greenButton(member.hasActiveMembership() ? "Renew / change plan" : "Book a plan");
        book.setPreferredSize(new Dimension(170, 36));
        book.addActionListener(e -> openBookings());
        top.add(book, BorderLayout.EAST);
        card.add(top, BorderLayout.NORTH);

        JPanel table = new JPanel(new BorderLayout());
        table.setOpaque(false);

        JPanel header = row(36, HEADER_BG);
        header.add(small("BOOKED ON", true));
        header.add(small("PLAN", true));
        header.add(small("START", true));
        header.add(small("EXPIRES", true));
        table.add(header, BorderLayout.NORTH);

        historyBody = new JPanel();
        historyBody.setLayout(new BoxLayout(historyBody, BoxLayout.Y_AXIS));
        historyBody.setBackground(Color.WHITE);
        table.add(historyBody, BorderLayout.CENTER);

        card.add(table, BorderLayout.CENTER);
        return card;
    }

    private JPanel row(int height, Color bg) {
        JPanel row = new JPanel(new GridLayout(1, 4, 8, 0));
        row.setBackground(bg);
        row.setBorder(new CompoundBorder(new MatteBorder(0, 0, 1, 0, BORDER_C),
                new EmptyBorder(0, 8, 0, 8)));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setPreferredSize(new Dimension(0, height));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
        return row;
    }

    private JLabel small(String text, boolean heading) {
        return heading ? label(text, Font.BOLD, 10, MUTED) : label(text, Font.PLAIN, 12, DARK_TEXT);
    }

    // =====================================================
    //  LOGIC
    // =====================================================
    private void loadHistory() {
        historyBody.removeAll();
        historyCount = 0;

        try {
            new BookingDAO().forEachBookingOf(member.getMemberId(), this::addHistoryRow);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Unable to load your booking history:\n" + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }

        if (historyCount == 0) {
            JLabel empty = left(label("No bookings yet.", Font.PLAIN, 12, MUTED));
            empty.setBorder(new EmptyBorder(18, 8, 18, 8));
            historyBody.add(empty);
        }
        historyBody.revalidate();
        historyBody.repaint();
    }

    private void addHistoryRow(Booking b) {
        JPanel r = row(ROW_HEIGHT, Color.WHITE);
        r.add(small(formatTime(b.getBookedAt()), false));
        r.add(small(b.getPlan() == null ? "-" : b.getPlan().getDisplayName(), false));
        r.add(small(formatDate(b.getStartDate()), false));
        r.add(small(formatDate(b.getExpiryDate()), false));
        historyBody.add(r);
        historyCount++;
    }

    private int visitsThisMonth() {
        try {
            return new AttendanceDAO().countCheckInsThisMonth(member.getMemberId());
        } catch (SQLException e) {
            return 0;
        }
    }

    private void openBookings() {
        dispose();
        new BookingsPage(member, member.getMemberId()).setVisible(true);
    }
}
