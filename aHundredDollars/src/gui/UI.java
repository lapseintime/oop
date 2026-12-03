package gui;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Colours, fonts and small components shared by every page,
 * so each page does not keep its own copy.
 * Pages use it with:  import static gui.UI.*;
 */
public final class UI {

    // ---------- Theme ----------
    public static final Color PAGE_BG   = new Color(0xF1F4F2);
    public static final Color LEFT_BG   = new Color(0xE8F1EC);
    public static final Color CARD_BG   = Color.WHITE;
    public static final Color HEADER_BG = new Color(0xF4F6F5);
    public static final Color BORDER_C  = new Color(0xDDE3E0);
    public static final Color GREEN     = new Color(0x17, 0x66, 0x57);
    public static final Color GREEN_BG  = new Color(0xE8F3EE);
    public static final Color DARK_TEXT = new Color(0x1C, 0x2B, 0x27);
    public static final Color MUTED     = new Color(0x6B, 0x75, 0x72);
    public static final Color ERROR_C   = new Color(0xB0, 0x2A, 0x2A);
    public static final String FONT = "Segoe UI";

    private UI() {
        // only static members
    }

    // =====================================================
    //  SMALL HELPERS
    // =====================================================
    public static <T extends JComponent> T left(T c) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        return c;
    }

    public static JLabel label(String text, int style, int size, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(new Font(FONT, style, size));
        l.setForeground(color);
        return l;
    }

    public static JButton greenButton(String text) {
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

    /** Plain text button used in page headers (e.g. "Log out"). */
    public static JButton headerLink(String text, Runnable action) {
        JButton b = new JButton(text);
        b.setFont(new Font(FONT, Font.ITALIC, 16));
        b.setForeground(DARK_TEXT);
        b.setContentAreaFilled(false);
        b.setBorder(new EmptyBorder(0, 0, 0, 48));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(e -> action.run());
        return b;
    }

    /** Header tab. The action may be null for the active tab. */
    public static JComponent navTab(String text, boolean active, Runnable action) {
        JLabel l = new JLabel(text);
        l.setFont(new Font(FONT, active ? Font.BOLD : Font.PLAIN, 12));
        l.setForeground(active ? GREEN : MUTED);
        l.setBorder(new CompoundBorder(
                new MatteBorder(0, 0, active ? 3 : 0, 0, GREEN),
                new EmptyBorder(26, 0, active ? 20 : 23, 0)));
        if (action != null) {
            l.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            l.addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) { action.run(); }
            });
        }
        return l;
    }

    /** "WIRED-IN // SECTION" logo used by the dashboard pages. */
    public static JLabel sectionLogo(String section) {
        JLabel logo = new JLabel("<html><i><b>WIRED-IN // <span style='color:#176657'>"
                + section + "</span></b></i></html>");
        logo.setFont(new Font(FONT, Font.BOLD, 22));
        logo.setForeground(DARK_TEXT);
        logo.setBorder(new EmptyBorder(18, 0, 18, 0));
        return logo;
    }

    public static JLabel cardTitle(String t) {
        return label(t, Font.BOLD, 18, DARK_TEXT);
    }

    public static JLabel cardSub(String t) {
        JLabel l = label(t, Font.PLAIN, 12, MUTED);
        l.setBorder(new EmptyBorder(4, 0, 0, 0));
        return l;
    }

    /** Big headline used on the login and register pages. */
    public static JLabel headline(String text) {
        return label(text, Font.BOLD, 40, DARK_TEXT);
    }

    /** Numbered step (01, 02, 03) used on the login and register pages. */
    public static JComponent step(String number, String title, String desc) {
        JPanel p = new JPanel(new BorderLayout(18, 0));
        p.setOpaque(false);

        JLabel num = label(number, Font.BOLD, 13, GREEN);
        num.setVerticalAlignment(SwingConstants.TOP);
        num.setPreferredSize(new Dimension(34, 20));
        p.add(num, BorderLayout.WEST);

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        JLabel d = label(desc, Font.PLAIN, 12, MUTED);
        d.setBorder(new EmptyBorder(4, 0, 0, 0));
        text.add(label(title, Font.BOLD, 15, DARK_TEXT));
        text.add(d);
        p.add(text, BorderLayout.CENTER);
        return p;
    }

    /** Turns a calculated status (WIRED-IN, EXPIRING, INACTIVE) into the text shown on screen. */
    public static String displayStatus(String dbStatus) {
        if ("WIRED-IN".equalsIgnoreCase(dbStatus)) return "Wired-In";
        if ("EXPIRING".equalsIgnoreCase(dbStatus)) return "Expiring";
        return "Inactive";
    }

    /** Turns a DB timestamp/date into "Today, 1:42 PM" or "Dec 5, 2026". */
    public static String formatTime(String raw) {
        if (raw == null || raw.isBlank()) return "-";
        try {
            String t = raw.trim().replace(' ', 'T');
            if (t.length() > 19) t = t.substring(0, 19);
            if (t.length() == 10) { // date only
                LocalDate d = LocalDate.parse(t);
                return d.equals(LocalDate.now()) ? "Today" : formatDate(d);
            }
            LocalDateTime dt = LocalDateTime.parse(t);
            if (dt.toLocalDate().equals(LocalDate.now()))
                return "Today, " + dt.format(DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH));
            return dt.format(DateTimeFormatter.ofPattern("MMM d, h:mm a", Locale.ENGLISH));
        } catch (Exception ex) {
            return raw;
        }
    }

    public static String formatDate(LocalDate d) {
        return d == null ? "-" : d.format(DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.ENGLISH));
    }

    public static String escape(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    // =====================================================
    //  FIELDS
    // =====================================================
    private static Border fieldBorder(boolean focused) {
        return new CompoundBorder(
                new LineBorder(focused ? GREEN : BORDER_C, 1, true),
                new EmptyBorder(0, 12, 0, 12));
    }

    private static void styleField(JTextField f) {
        f.setFont(new Font(FONT, Font.PLAIN, 13));
        f.setForeground(DARK_TEXT);
        f.setBorder(fieldBorder(false));
        f.setPreferredSize(new Dimension(100, 42));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        f.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { f.setBorder(fieldBorder(true)); }
            @Override public void focusLost(FocusEvent e)   { f.setBorder(fieldBorder(false)); }
        });
    }

    private static void paintHint(JTextComponent c, Graphics g, String hint) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setColor(MUTED);
        g2.setFont(c.getFont());
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(hint, c.getInsets().left, (c.getHeight() + fm.getAscent() - fm.getDescent()) / 2);
        g2.dispose();
    }

    /** Large form field with grey hint text (login / register). */
    public static class HintTextField extends JTextField {
        private final String hint;
        public HintTextField(String hint) { this.hint = hint; styleField(this); }
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getText().isEmpty()) paintHint(this, g, hint);
        }
    }

    /** Large PIN field with grey hint text (login / register). */
    public static class HintPasswordField extends JPasswordField {
        private final String hint;
        public HintPasswordField(String hint) { this.hint = hint; styleField(this); }
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getPassword().length == 0) paintHint(this, g, hint);
        }
    }

    /** Small search field whose hint disappears while it has focus (dashboards). */
    public static class SearchField extends JTextField {
        private final String hint;

        public SearchField(String hint, int width) {
            this.hint = hint;
            setFont(new Font(FONT, Font.PLAIN, 12));
            setBorder(new CompoundBorder(new LineBorder(BORDER_C, 1, true),
                    new EmptyBorder(0, 10, 0, 10)));
            setPreferredSize(new Dimension(width, 34));
            addFocusListener(new FocusAdapter() {
                @Override public void focusGained(FocusEvent e) { repaint(); }
                @Override public void focusLost(FocusEvent e)   { repaint(); }
            });
        }

        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getText().isEmpty() && !isFocusOwner()) paintHint(this, g, hint);
        }
    }

    // =====================================================
    //  PANELS AND BUTTONS
    // =====================================================

    /** Rounded button, optionally with an outline. */
    public static class RoundedButton extends JButton {
        private final Color bg, outline;

        public RoundedButton(String text, Color bg, Color fg, Color outline) {
            super(text);
            this.bg = bg;
            this.outline = outline;
            setForeground(fg);
            setFont(new Font(FONT, Font.BOLD, 13));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
            if (outline != null) {
                g2.setColor(outline);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** White rounded card with a thin border. */
    public static class RoundedPanel extends JPanel {
        private final int arc;

        public RoundedPanel() { this(10); }
        public RoundedPanel(int arc) { this.arc = arc; setOpaque(false); }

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
    public static class PillLabel extends JLabel {
        private final Color bg;

        public PillLabel(String status) {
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
