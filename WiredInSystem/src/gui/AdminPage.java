package gui;

import dao.UserDAO;
import model.MemberRecord;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class AdminPage extends JFrame {

    // ---------- Theme ----------
    private static final Color PAGE_BG   = new Color(0xF1F4F2);
    private static final Color CARD_BG   = Color.WHITE;
    private static final Color BORDER_C  = new Color(0xDDE3E0);
    private static final Color GREEN     = new Color(0x17, 0x66, 0x57);
    private static final Color DARK_TEXT = new Color(0x1C, 0x2B, 0x27);
    private static final Color MUTED     = new Color(0x6B, 0x75, 0x72);
    private static final Color HEADER_BG = new Color(0xF4F6F5);

    private static final String FONT = "Segoe UI";
    private static final int ROW_HEIGHT = 52;

    // ---------- State ----------
    private Timer refreshTimer;
    private String activeSort = "Most Recent Activity";
    private boolean sortAscending = false; // Most Recent = newest first by default

    // ---------- UI pieces ----------
    private JPanel tableBody;
    private JPanel tabsPanel;
    private JTextField searchField;
    private JComboBox<String> statusBox, membershipBox;

    private final JLabel totalLbl = bigNumber();
    private final JLabel wiredLbl = bigNumber();
    private final JLabel expiringLbl = bigNumber();
    private final JLabel inactiveLbl = bigNumber();
    private final JLabel summaryLogins = valueLabel();
    private final JLabel summaryExpiring = valueLabel();
    private final JLabel summaryInactive = valueLabel();

    public AdminPage() {
        setTitle("Wired-In Admin");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1000, 650));
        setExtendedState(JFrame.MAXIMIZED_BOTH); // fullscreen

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(PAGE_BG);
        root.add(buildHeader(), BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(buildContent());
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        root.add(scroll, BorderLayout.CENTER);

        setContentPane(root);
        refresh();

        // Automatically refresh membership statuses every 60 seconds
        refreshTimer = new Timer(60000, e -> refresh());
        refreshTimer.start();
    }

    @Override
    public void dispose() {
        if (refreshTimer != null) {
            refreshTimer.stop();
        }
        super.dispose();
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

        left.add(navTab("Overview", true));
        left.add(navTab("Bookings", false));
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
        if (text.equals("Bookings")) {
            l.addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) {
                    dispose();
                    new BookingsPage().setVisible(true);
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

        // Title row
        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setOpaque(false);

        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Member Dashboard");
        title.setFont(new Font(FONT, Font.BOLD, 34));
        title.setForeground(DARK_TEXT);
        JLabel sub = new JLabel("Manage your members and keep an eye on gym activity.");
        sub.setFont(new Font(FONT, Font.PLAIN, 14));
        sub.setForeground(GREEN);
        sub.setBorder(new EmptyBorder(6, 0, 0, 0));
        titles.add(title);
        titles.add(sub);
        titleRow.add(titles, BorderLayout.WEST);

        JLabel date = new JLabel(LocalDate.now().format(
                DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy", Locale.ENGLISH)));
        date.setFont(new Font(FONT, Font.PLAIN, 13));
        date.setForeground(DARK_TEXT);
        date.setBorder(new EmptyBorder(8, 0, 0, 0));
        titleRow.add(date, BorderLayout.EAST);
        titleRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        titleRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        content.add(titleRow);
        content.add(Box.createVerticalStrut(20));

        // Stat cards
        JPanel stats = new JPanel(new GridLayout(1, 4, 16, 0));
        stats.setOpaque(false);
        stats.add(statCard("Total accounts", totalLbl, "All registered users"));
        stats.add(statCard("Wired-In accounts", wiredLbl, "Memberships with a healthy lifespan"));
        stats.add(statCard("Expiring accounts", expiringLbl, "5 days until the membership expires"));
        stats.add(statCard("Inactive accounts", inactiveLbl, "Accounts without memberships"));
        stats.setAlignmentX(Component.LEFT_ALIGNMENT);
        stats.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        content.add(stats);
        content.add(Box.createVerticalStrut(24));

        // Main row: users table + summary
        JPanel main = new JPanel(new GridBagLayout());
        main.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridy = 0;
        gc.weighty = 0;
        gc.anchor = GridBagConstraints.NORTH;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(0, 0, 0, 24);
        gc.gridx = 0;
        gc.weightx = 2.1;
        main.add(buildUsersCard(), gc);

        gc.gridx = 1;
        gc.weightx = 1;
        gc.insets = new Insets(0, 0, 0, 0);
        main.add(buildSummaryCard(), gc);

        // Wrapper keeps the row pinned to the top
        JPanel mainWrap = new JPanel(new BorderLayout());
        mainWrap.setOpaque(false);
        mainWrap.add(main, BorderLayout.NORTH);
        mainWrap.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(mainWrap);
        return content;
    }

    private JComponent statCard(String label, JLabel number, String caption) {
        RoundedPanel card = new RoundedPanel(10);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(14, 14, 14, 14));

        JLabel l = new JLabel(label);
        l.setFont(new Font(FONT, Font.PLAIN, 12));
        l.setForeground(DARK_TEXT);

        JLabel c = new JLabel(caption);
        c.setFont(new Font(FONT, Font.PLAIN, 10));
        c.setForeground(MUTED);

        card.add(l);
        card.add(number);
        card.add(c);
        return card;
    }

    // ---------- Users card ----------
    private JComponent buildUsersCard() {
        RoundedPanel card = new RoundedPanel(10);
        card.setLayout(new BorderLayout());
        card.setBorder(new EmptyBorder(20, 16, 16, 16));

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));

        JLabel h = new JLabel("All Users");
        h.setFont(new Font(FONT, Font.BOLD, 18));
        h.setForeground(DARK_TEXT);
        h.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel s = new JLabel("View accounts, membership status, and recent activity.");
        s.setFont(new Font(FONT, Font.PLAIN, 12));
        s.setForeground(MUTED);
        s.setBorder(new EmptyBorder(4, 0, 14, 0));
        s.setAlignmentX(Component.LEFT_ALIGNMENT);
        top.add(h);
        top.add(s);

        // Search row
        JPanel searchRow = new JPanel(new GridBagLayout());
        searchRow.setOpaque(false);
        searchRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(0, 0, 0, 10);

        searchField = new JTextField() {
            @Override protected void paintComponent(Graphics gr) {
                super.paintComponent(gr);
                if (getText().isEmpty() && !isFocusOwner()) {
                    Graphics2D g2 = (Graphics2D) gr.create();
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                            RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    g2.setColor(MUTED);
                    g2.setFont(getFont());
                    g2.drawString("Search Name or ID...", getInsets().left,
                            (getHeight() + g2.getFontMetrics().getAscent()
                                    - g2.getFontMetrics().getDescent()) / 2);
                    g2.dispose();
                }
            }
        };
        searchField.setFont(new Font(FONT, Font.PLAIN, 12));
        searchField.setBorder(new CompoundBorder(new LineBorder(BORDER_C, 1, true),
                new EmptyBorder(0, 10, 0, 10)));
        searchField.setPreferredSize(new Dimension(200, 34));
        searchField.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) { searchField.repaint(); }
            public void focusLost(FocusEvent e)   { searchField.repaint(); }
        });
        searchField.addActionListener(e -> refresh());
        g.gridx = 0; g.weightx = 1;
        searchRow.add(searchField, g);

        statusBox = new JComboBox<String>();
        statusBox.addItem("All statuses");
        statusBox.addItem("Wired-In");
        statusBox.addItem("Expiring");
        statusBox.addItem("Inactive");
        styleCombo(statusBox, 110);
        g.gridx = 1; g.weightx = 0;
        searchRow.add(statusBox, g);

        membershipBox = new JComboBox<String>();
        membershipBox.addItem("All memberships");
        membershipBox.addItem("Annual");
        membershipBox.addItem("Quarterly");
        membershipBox.addItem("Monthly");
        membershipBox.addItem("2-Weeks");
        styleCombo(membershipBox, 140);
        g.gridx = 2;
        searchRow.add(membershipBox, g);

        JButton searchBtn = new JButton("Search");
        searchBtn.setFont(new Font(FONT, Font.BOLD, 12));
        searchBtn.setBackground(GREEN);
        searchBtn.setForeground(Color.WHITE);
        searchBtn.setFocusPainted(false);
        searchBtn.setBorder(new EmptyBorder(0, 22, 0, 22));
        searchBtn.setPreferredSize(new Dimension(88, 34));
        searchBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        searchBtn.setOpaque(true);
        searchBtn.setBorderPainted(false);
        searchBtn.addActionListener(e -> refresh());
        g.gridx = 3; g.insets = new Insets(0, 0, 0, 0);
        searchRow.add(searchBtn, g);

        statusBox.addActionListener(e -> refresh());
        membershipBox.addActionListener(e -> refresh());

        top.add(searchRow);
        top.add(Box.createVerticalStrut(14));
        top.add(buildSortTabs());

        card.add(top, BorderLayout.NORTH);
        card.add(buildTable(), BorderLayout.CENTER);
        return card;
    }

    private void styleCombo(JComboBox<String> box, int width) {
        box.setFont(new Font(FONT, Font.BOLD, 12));
        box.setBackground(Color.WHITE);
        box.setPreferredSize(new Dimension(width, 34));
        box.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    // ---------- Sort tabs ----------
    private JComponent buildSortTabs() {
        tabsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 28, 0));
        tabsPanel.setOpaque(false);
        tabsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        tabsPanel.setBorder(new MatteBorder(0, 0, 1, 0, BORDER_C));
        tabsPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        return tabsPanel;
    }

    /** Rebuilds the tab buttons so the active one is highlighted. */
    private void rebuildTabs() {
        tabsPanel.removeAll();
        addTab("Most Recent Activity");
        addTab("A-Z");
        addTab("ID");
        addTab("Wired-In");
        addTab("Expiring");
        addTab("Inactive");
        tabsPanel.revalidate();
        tabsPanel.repaint();
    }

    private void addTab(String name) {
        boolean active = name.equals(activeSort);
        String text = name;
        if (active && isSortable(name)) {
            text = name + (sortAscending ? "  \u25B2" : "  \u25BC");
        }

        JButton b = new JButton(text);
        b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setForeground(active ? GREEN : MUTED);
        b.setFont(new Font(FONT, active ? Font.BOLD : Font.PLAIN, 12));
        b.setBorder(new CompoundBorder(
                new MatteBorder(0, 0, active ? 2 : 0, 0, GREEN),
                new EmptyBorder(6, 4, active ? 6 : 8, 4)));

        b.addActionListener(e -> {
            if (name.equals(activeSort) && isSortable(name)) {
                sortAscending = !sortAscending;                    // click again = flip direction
            } else {
                activeSort = name;
                sortAscending = !name.equals("Most Recent Activity"); // A-Z / ID start ascending
            }
            refresh();
        });

        tabsPanel.add(b);
    }

    private boolean isSortable(String tab) {
        return tab.equals("Most Recent Activity") || tab.equals("A-Z") || tab.equals("ID");
    }

    private boolean isStatusTab(String tab) {
        return tab.equals("Wired-In") || tab.equals("Expiring") || tab.equals("Inactive");
    }

    // ---------- Table (built from panels, rows come straight from the database) ----------
    private JComponent buildTable() {
        JPanel table = new JPanel(new BorderLayout());
        table.setOpaque(false);

        // Header row
        JPanel header = makeRow(36, HEADER_BG);
        addCell(header, headerLabel("USER"), 0, 0.34, GridBagConstraints.WEST);
        addCell(header, headerLabel("MEMBERSHIP"), 1, 0.18, GridBagConstraints.WEST);
        addCell(header, headerLabel("MEMBER STATUS"), 2, 0.18, GridBagConstraints.WEST);
        addCell(header, headerLabel("TIME LOGGED IN"), 3, 0.22, GridBagConstraints.WEST);
        addCell(header, headerLabel(""), 4, 0.08, GridBagConstraints.EAST);
        table.add(header, BorderLayout.NORTH);

        // Body (rows are added in refresh())
        tableBody = new JPanel();
        tableBody.setLayout(new BoxLayout(tableBody, BoxLayout.Y_AXIS));
        tableBody.setBackground(Color.WHITE);
        table.add(tableBody, BorderLayout.CENTER);

        return table;
    }

    private JLabel headerLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font(FONT, Font.BOLD, 10));
        l.setForeground(MUTED);
        return l;
    }

    private JPanel makeRow(int height, Color bg) {
        JPanel row = new JPanel(new GridBagLayout());
        row.setBackground(bg);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setPreferredSize(new Dimension(0, height));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
        return row;
    }

    /**
     * Adds a cell to a row. Every cell reports a preferred width of 0 so the
     * column widths come only from the weights, which keeps all rows aligned.
     */
    private void addCell(JPanel row, JComponent comp, int column, double weight, int anchor) {
        JPanel cell = new JPanel(new GridBagLayout());
        cell.setOpaque(false);
        cell.setPreferredSize(new Dimension(0, 10));
        cell.setMinimumSize(new Dimension(0, 0));

        GridBagConstraints inner = new GridBagConstraints();
        inner.weightx = 1;
        inner.anchor = anchor;
        inner.insets = new Insets(0, 8, 0, 8);
        cell.add(comp, inner);

        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = column;
        gc.weightx = weight;
        gc.weighty = 1;
        gc.fill = GridBagConstraints.BOTH;
        row.add(cell, gc);
    }

    /** Receives each member from the database and adds one table row for it. */
    private class RowBuilder implements UserDAO.MemberVisitor {

        int count = 0;

        @Override
        public void visit(MemberRecord m) {
            JPanel row = makeRow(ROW_HEIGHT, Color.WHITE);
            row.setBorder(new MatteBorder(0, 0, 1, 0, BORDER_C));

            // USER column
            JLabel user = new JLabel("<html><b style='font-size:11px'>" + escape(m.getFullName())
                    + "</b><br><span style='color:#6B7572;font-size:9px'>ID - "
                    + escape(m.getMemberId()) + "</span></html>");
            user.setForeground(DARK_TEXT);

            // MEMBERSHIP column
            String plan = m.getMembership() == null ? "NONE" : m.getMembership().toUpperCase();
            JLabel membership = new JLabel(plan);
            membership.setFont(new Font(FONT, Font.PLAIN, 11));
            membership.setForeground(DARK_TEXT);

            // STATUS column
            PillLabel pill = new PillLabel(displayStatus(m.getStatus()));

            // TIME column
            JLabel time = new JLabel(formatTime(m.getCreatedAt()));
            time.setFont(new Font(FONT, Font.PLAIN, 10));
            time.setForeground(MUTED);

            // DELETE column
            JLabel delete = new JLabel("Delete");
            delete.setFont(new Font(FONT, Font.BOLD, 11));
            delete.setForeground(GREEN);
            delete.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            delete.addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) {
                    deleteUser(m);
                }
            });

            addCell(row, user, 0, 0.34, GridBagConstraints.WEST);
            addCell(row, membership, 1, 0.18, GridBagConstraints.WEST);
            addCell(row, pill, 2, 0.18, GridBagConstraints.WEST);
            addCell(row, time, 3, 0.22, GridBagConstraints.WEST);
            addCell(row, delete, 4, 0.08, GridBagConstraints.EAST);

            tableBody.add(row);
            count++;
        }
    }

    // ---------- Summary card ----------
    private JComponent buildSummaryCard() {
        RoundedPanel card = new RoundedPanel(10);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(24, 16, 24, 16));

        JLabel h = new JLabel("Summary of the Day");
        h.setFont(new Font(FONT, Font.BOLD, 16));
        h.setForeground(DARK_TEXT);
        h.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel s = new JLabel("The summation of data of the ongoing day");
        s.setFont(new Font(FONT, Font.PLAIN, 11));
        s.setForeground(MUTED);
        s.setBorder(new EmptyBorder(4, 0, 14, 0));
        s.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(h);
        card.add(s);
        card.add(summaryRow("Members logged in today", summaryLogins));
        card.add(summaryRow("Memberships expiring soon", summaryExpiring));
        card.add(summaryRow("Inactive accounts", summaryInactive));
        return card;
    }

    private JComponent summaryRow(String label, JLabel value) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.setBorder(new CompoundBorder(new MatteBorder(1, 0, 0, 0, BORDER_C),
                new EmptyBorder(12, 0, 12, 0)));
        JLabel l = new JLabel(label);
        l.setFont(new Font(FONT, Font.PLAIN, 12));
        l.setForeground(DARK_TEXT);
        row.add(l, BorderLayout.WEST);
        row.add(value, BorderLayout.EAST);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        return row;
    }

    // =====================================================
    //  LOGIC
    // =====================================================

    /** Reloads the table and statistics from the database using the current search, filters and sort. */
    private void refresh() {
        String search = searchField.getText().trim();
        String status = (String) statusBox.getSelectedItem();
        String membership = (String) membershipBox.getSelectedItem();

        // The Wired-In / Expiring / Inactive tabs act as a status filter
        String statusFilter = status.startsWith("All") ? null : status;
        if (isStatusTab(activeSort)) {
            statusFilter = activeSort;
        }
        String membershipFilter = membership.startsWith("All") ? null : membership;

        // Sorting
        String sortBy;
        boolean ascending;
        if (activeSort.equals("A-Z") || activeSort.equals("ID")) {
            sortBy = activeSort;
            ascending = sortAscending;
        } else {
            sortBy = "Most Recent Activity";
            ascending = activeSort.equals("Most Recent Activity") && sortAscending;
        }

        tableBody.removeAll();
        RowBuilder builder = new RowBuilder();

        try {
            UserDAO dao = new UserDAO();
            dao.forEachMember(search, statusFilter, membershipFilter, sortBy, ascending, builder);

            if (builder.count == 0) {
                JLabel empty = new JLabel("No members found.");
                empty.setFont(new Font(FONT, Font.PLAIN, 12));
                empty.setForeground(MUTED);
                empty.setBorder(new EmptyBorder(18, 8, 18, 8));
                empty.setAlignmentX(Component.LEFT_ALIGNMENT);
                tableBody.add(empty);
            }

            updateStats(dao);

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Unable to load members from database:\n" + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }

        tableBody.revalidate();
        tableBody.repaint();
        rebuildTabs();
    }

    private void updateStats(UserDAO dao) throws SQLException {
        int expiring = dao.countMembers("EXPIRING");
        int inactive = dao.countMembers("INACTIVE");

        totalLbl.setText(String.valueOf(dao.countMembers(null)));
        wiredLbl.setText(String.valueOf(dao.countMembers("WIRED-IN")));
        expiringLbl.setText(String.valueOf(expiring));
        inactiveLbl.setText(String.valueOf(inactive));

        summaryLogins.setText(String.valueOf(dao.countCreatedToday()));
        summaryExpiring.setText(String.valueOf(expiring));
        summaryInactive.setText(String.valueOf(inactive));
    }

    private void deleteUser(MemberRecord m) {

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Permanently delete " + m.getFullName() + " (ID - " + m.getMemberId() + ")?\n"
                        + "This action cannot be undone.",
                "Confirm Permanent Deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (choice == JOptionPane.YES_OPTION) {

            try {
                boolean deleted = new UserDAO().deleteMember(m.getMemberId());

                if (deleted) {
                    refresh();

                    JOptionPane.showMessageDialog(
                            this,
                            "Member " + m.getMemberId()
                                    + " has been permanently deleted.",
                            "Deletion Successful",
                            JOptionPane.INFORMATION_MESSAGE
                    );

                } else {
                    JOptionPane.showMessageDialog(
                            this,
                            "Member could not be found in the database.",
                            "Deletion Failed",
                            JOptionPane.WARNING_MESSAGE
                    );
                }

            } catch (Exception e) {
                JOptionPane.showMessageDialog(
                        this,
                        "Unable to delete member:\n" + e.getMessage(),
                        "Database Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }

    /** Turns a DB status (WIRED-IN, EXPIRING, INACTIVE) into the label shown on the dashboard. */
    private String displayStatus(String dbStatus) {
        if ("WIRED-IN".equalsIgnoreCase(dbStatus)) return "Wired-In";
        if ("EXPIRING".equalsIgnoreCase(dbStatus)) return "Expiring";
        return "Inactive";
    }

    /** Turns a DB timestamp/date into "Today, 1:42 PM" or "Dec 5, 2026". */
    private String formatTime(String raw) {
        if (raw == null || raw.isBlank()) return "-";
        try {
            String t = raw.trim().replace(' ', 'T');
            if (t.length() > 19) t = t.substring(0, 19);
            if (t.length() == 10) { // date only
                LocalDate d = LocalDate.parse(t);
                return d.equals(LocalDate.now()) ? "Today"
                        : d.format(DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.ENGLISH));
            }
            LocalDateTime dt = LocalDateTime.parse(t);
            if (dt.toLocalDate().equals(LocalDate.now()))
                return "Today, " + dt.format(DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH));
            return dt.format(DateTimeFormatter.ofPattern("MMM d, h:mm a", Locale.ENGLISH));
        } catch (Exception ex) {
            return raw;
        }
    }

    private static String escape(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    // =====================================================
    //  SMALL HELPERS
    // =====================================================
    private static JLabel bigNumber() {
        JLabel l = new JLabel("0");
        l.setFont(new Font(FONT, Font.BOLD, 28));
        l.setForeground(GREEN);
        return l;
    }

    private static JLabel valueLabel() {
        JLabel l = new JLabel("0");
        l.setFont(new Font(FONT, Font.BOLD, 13));
        l.setForeground(GREEN);
        return l;
    }

    /** White rounded card with a thin border. */
    private static class RoundedPanel extends JPanel {
        private final int arc;
        RoundedPanel(int arc) { this.arc = arc; setOpaque(false); }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(CARD_BG);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
            g2.setColor(BORDER_C);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Small coloured status badge (Wired-In / Expiring / Inactive). */
    private static class PillLabel extends JLabel {
        private final Color bg;

        PillLabel(String status) {
            super(status);
            Color fg;
            switch (status) {
                case "Wired-In": bg = new Color(0xC9F7DD); fg = new Color(0x1B6B3A); break;
                case "Expiring": bg = new Color(0xFDEBC8); fg = new Color(0x9A5B00); break;
                default:         bg = new Color(0xFAD4D4); fg = new Color(0xB02A2A); break;
            }
            setForeground(fg);
            setFont(new Font(FONT, Font.PLAIN, 10));
            setBorder(new EmptyBorder(4, 10, 4, 10));
            setOpaque(false);
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 6, 6);
            g2.dispose();
            super.paintComponent(g);
        }
    }
}