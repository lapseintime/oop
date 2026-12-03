package gui;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.awt.event.*;
import service.AuthService;

public class LoginPage extends JFrame {

    // ---------- Theme ----------
    private static final Color LEFT_BG   = new Color(0xE8F1EC);
    private static final Color BORDER_C  = new Color(0xDDE3E0);
    private static final Color GREEN     = new Color(0x17, 0x66, 0x57);
    private static final Color DARK_TEXT = new Color(0x1C, 0x2B, 0x27);
    private static final Color MUTED     = new Color(0x6B, 0x75, 0x72);
    private static final String FONT = "Segoe UI";

    private static final int FORM_WIDTH = 460;

    private JTextField memberIdField;
    private JPasswordField pinField;
    private JButton loginButton;
    private JButton createAccountButton;

    public LoginPage() {

        setTitle("Wired-In | Member Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1000, 650));
        setExtendedState(JFrame.MAXIMIZED_BOTH); // fullscreen

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Color.WHITE);
        root.add(buildHeader(), BorderLayout.NORTH);

        // Body: left panel (44%) + right panel (56%)
        JPanel body = new JPanel(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.BOTH;
        gc.weighty = 1;
        gc.gridy = 0;
        gc.gridx = 0;
        gc.weightx = 0.443;
        body.add(buildLeftPanel(), gc);
        gc.gridx = 1;
        gc.weightx = 0.557;
        body.add(buildRightPanel(), gc);
        root.add(body, BorderLayout.CENTER);

        setContentPane(root);
        getRootPane().setDefaultButton(loginButton);
    }

    // =====================================================
    //  HEADER
    // =====================================================
    private JComponent buildHeader() {
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 18, 0));
        header.setBackground(Color.WHITE);
        header.setBorder(new CompoundBorder(
                new MatteBorder(0, 0, 1, 0, BORDER_C),
                new EmptyBorder(0, 48, 0, 0)));

        JLabel logo = new JLabel("<html><i><b>WIRED-IN</b></i></html>");
        logo.setFont(new Font(FONT, Font.BOLD, 22));
        logo.setForeground(DARK_TEXT);
        logo.setBorder(new EmptyBorder(18, 0, 18, 0));

        JLabel tag = new JLabel("FITNESS STUDIO");
        tag.setFont(new Font(FONT, Font.PLAIN, 10));
        tag.setForeground(MUTED);

        header.add(logo);
        header.add(tag);
        return header;
    }

    // =====================================================
    //  LEFT PANEL
    // =====================================================
    private JComponent buildLeftPanel() {
        JPanel left = new JPanel(new BorderLayout());
        left.setBackground(LEFT_BG);

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        JLabel eyebrow = new JLabel("YOUR TRAINING, SIMPLIFIED");
        eyebrow.setFont(new Font(FONT, Font.BOLD, 11));
        eyebrow.setForeground(GREEN);
        eyebrow.setBorder(new EmptyBorder(0, 0, 22, 0));
        content.add(left(eyebrow));

        content.add(left(headline("A little planning.")));
        content.add(Box.createVerticalStrut(6));
        content.add(left(headline("A stronger you.")));

        JLabel para = new JLabel("<html><div style='width:340px'>Book your next session and keep your "
                + "membership in one place.</div></html>");
        para.setFont(new Font(FONT, Font.PLAIN, 16));
        para.setForeground(MUTED);
        para.setBorder(new EmptyBorder(26, 0, 56, 0));
        content.add(left(para));

        content.add(left(step("01", "Find your rhythm",
                "View our gym to check if it corresponds to your workout plan.")));
        content.add(Box.createVerticalStrut(26));
        content.add(left(step("02", "Make it yours",
                "Pick a membership that suits your needs.")));
        content.add(Box.createVerticalStrut(26));
        content.add(left(step("03", "Show up ready",
                "Use the same Member ID and PIN at the gym.")));

        // Center the content block vertically, keep it left-aligned
        JPanel centerWrap = new JPanel(new GridBagLayout());
        centerWrap.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.anchor = GridBagConstraints.WEST;
        g.weightx = 1;
        g.insets = new Insets(0, 72, 0, 24);
        centerWrap.add(content, g);
        left.add(centerWrap, BorderLayout.CENTER);

        JLabel footer = new JLabel("WIRED-IN  /  MEMBERSHIP & DIGITAL BOOKING");
        footer.setFont(new Font(FONT, Font.PLAIN, 10));
        footer.setForeground(MUTED);
        footer.setBorder(new EmptyBorder(0, 72, 36, 0));
        left.add(footer, BorderLayout.SOUTH);

        return left;
    }

    private JLabel headline(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font(FONT, Font.BOLD, 40));
        l.setForeground(DARK_TEXT);
        return l;
    }

    private JComponent step(String number, String title, String desc) {
        JPanel p = new JPanel(new BorderLayout(18, 0));
        p.setOpaque(false);

        JLabel num = new JLabel(number);
        num.setFont(new Font(FONT, Font.BOLD, 13));
        num.setForeground(GREEN);
        num.setVerticalAlignment(SwingConstants.TOP);
        num.setPreferredSize(new Dimension(34, 20));
        p.add(num, BorderLayout.WEST);

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        JLabel t = new JLabel(title);
        t.setFont(new Font(FONT, Font.BOLD, 15));
        t.setForeground(DARK_TEXT);
        JLabel d = new JLabel(desc);
        d.setFont(new Font(FONT, Font.PLAIN, 12));
        d.setForeground(MUTED);
        d.setBorder(new EmptyBorder(4, 0, 0, 0));
        text.add(t);
        text.add(d);
        p.add(text, BorderLayout.CENTER);
        return p;
    }

    // =====================================================
    //  RIGHT PANEL
    // =====================================================
    private JComponent buildRightPanel() {
        JPanel right = new JPanel(new BorderLayout());
        right.setBackground(Color.WHITE);

        // ----- form column -----
        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setPreferredSize(new Dimension(FORM_WIDTH, 560));

        JLabel eyebrow = new JLabel("MEMBER LOGIN");
        eyebrow.setFont(new Font(FONT, Font.BOLD, 11));
        eyebrow.setForeground(GREEN);
        form.add(left(eyebrow));

        JLabel welcome = new JLabel("Welcome Back!");
        welcome.setFont(new Font(FONT, Font.BOLD, 32));
        welcome.setForeground(DARK_TEXT);
        welcome.setBorder(new EmptyBorder(14, 0, 0, 0));
        form.add(left(welcome));

        JLabel sub = new JLabel("Use the same credentials you use. Every. Single. Time.");
        sub.setFont(new Font(FONT, Font.PLAIN, 13));
        sub.setForeground(MUTED);
        sub.setBorder(new EmptyBorder(10, 0, 32, 0));
        form.add(left(sub));

        form.add(left(fieldLabel("Member ID")));
        memberIdField = new HintTextField("Enter your Member ID");
        form.add(left(memberIdField));
        form.add(left(hint("4-digit identification number or numeric Member ID")));

        form.add(Box.createVerticalStrut(22));
        form.add(left(fieldLabel("4-digit PIN")));
        pinField = new HintPasswordField("Enter your PIN");
        form.add(left(pinField));

        form.add(Box.createVerticalStrut(34));
        loginButton = new RoundedButton("Log in", GREEN, Color.WHITE, null);
        loginButton.setPreferredSize(new Dimension(FORM_WIDTH, 42));
        loginButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        loginButton.addActionListener(e -> doLogin());
        form.add(left(loginButton));

        // Divider
        form.add(Box.createVerticalStrut(26));
        JSeparator sep = new JSeparator();
        sep.setForeground(BORDER_C);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        form.add(left(sep));

        // New account section
        JLabel newTo = new JLabel("New to Wired-In?");
        newTo.setFont(new Font(FONT, Font.BOLD, 13));
        newTo.setForeground(DARK_TEXT);
        newTo.setBorder(new EmptyBorder(22, 0, 0, 0));
        form.add(left(newTo));

        JLabel reg = new JLabel("Register to get your Member ID and PIN.");
        reg.setFont(new Font(FONT, Font.PLAIN, 12));
        reg.setForeground(MUTED);
        reg.setBorder(new EmptyBorder(8, 0, 14, 0));
        form.add(left(reg));

        createAccountButton = new RoundedButton("Create account", Color.WHITE, DARK_TEXT, new Color(0xB8C2BE));
        createAccountButton.setPreferredSize(new Dimension(FORM_WIDTH, 40));
        createAccountButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        createAccountButton.addActionListener(e -> {
            new RegisterPage().setVisible(true);
            dispose();
        });
        form.add(left(createAccountButton));

        // Center the form column in the right panel
        JPanel centerWrap = new JPanel(new GridBagLayout());
        centerWrap.setOpaque(false);
        centerWrap.add(form);
        right.add(centerWrap, BorderLayout.CENTER);

        // ----- footer (aligned with the form column) -----
        JPanel footerCol = new JPanel();
        footerCol.setOpaque(false);
        footerCol.setLayout(new BoxLayout(footerCol, BoxLayout.Y_AXIS));
        footerCol.setPreferredSize(new Dimension(FORM_WIDTH, 60));
        footerCol.add(left(footerLine("Your PIN is private. Never share it with anyone.")));
        footerCol.add(left(footerLine("If you forgot your pin, please consult our admins.")));

        JPanel footerWrap = new JPanel(new GridBagLayout());
        footerWrap.setOpaque(false);
        footerWrap.setBorder(new EmptyBorder(0, 0, 18, 0));
        footerWrap.add(footerCol);
        right.add(footerWrap, BorderLayout.SOUTH);

        return right;
    }

    private JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font(FONT, Font.BOLD, 13));
        l.setForeground(DARK_TEXT);
        l.setBorder(new EmptyBorder(0, 0, 8, 0));
        return l;
    }

    private JLabel hint(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font(FONT, Font.PLAIN, 11));
        l.setForeground(MUTED);
        l.setBorder(new EmptyBorder(8, 0, 0, 0));
        return l;
    }

    private JLabel footerLine(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font(FONT, Font.PLAIN, 11));
        l.setForeground(MUTED);
        return l;
    }

    private static JComponent left(JComponent c) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        return c;
    }

    // =====================================================
    //  LOGIN LOGIC (unchanged behaviour)
    // =====================================================

private void doLogin() {
    String memberId = memberIdField.getText().trim();
    String pin = new String(pinField.getPassword());

    // ADMIN LOGIN
    if (memberId.equals("Admin") && pin.equals("0000")) {

        JOptionPane.showMessageDialog(
                this,
                "Welcome, Admin!",
                "Admin Login Successful",
                JOptionPane.INFORMATION_MESSAGE
        );

        new AdminPage().setVisible(true);
        dispose();
        return;
    }

    // MEMBER LOGIN
    AuthService auth = new AuthService();

    try {
        boolean success = auth.authenticateMember(memberId, pin);

        if (success) {
            JOptionPane.showMessageDialog(this,
                    "Login successful! Welcome to Wired-In.");

            new AdminPage().setVisible(true);
            dispose();
        }
        
        else {
            JOptionPane.showMessageDialog(
                    this,
                    "Invalid Member ID or PIN.",
                    "Login Failed",
                    JOptionPane.ERROR_MESSAGE
            );
        }

    } catch (Exception ex) {
        JOptionPane.showMessageDialog(
                this,
                ex.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE
        );
    }
}


    // =====================================================
    //  CUSTOM COMPONENTS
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
        f.setPreferredSize(new Dimension(FORM_WIDTH, 42));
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

    private static class HintTextField extends JTextField {
        private final String hint;
        HintTextField(String hint) { this.hint = hint; styleField(this); }
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getText().isEmpty()) paintHint(this, g, hint);
        }
    }

    private static class HintPasswordField extends JPasswordField {
        private final String hint;
        HintPasswordField(String hint) { this.hint = hint; styleField(this); }
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getPassword().length == 0) paintHint(this, g, hint);
        }
    }

    /** Rounded button, optionally with an outline. */
    private static class RoundedButton extends JButton {
        private final Color bg, outline;

        RoundedButton(String text, Color bg, Color fg, Color outline) {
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

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new LoginPage().setVisible(true);
        });
    }
}