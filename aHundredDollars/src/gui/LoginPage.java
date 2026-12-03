package gui;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

import static gui.UI.*;
import model.Member;
import model.User;
import service.AuthService;

public class LoginPage extends JFrame {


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
        form.add(left(hint("Your 4-digit Member ID, for example 0132")));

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


    // =====================================================
    //  LOGIN LOGIC
    // =====================================================
    private void doLogin() {
        String userId = memberIdField.getText().trim();
        String pin = new String(pinField.getPassword());

        try {
            // Admins and members both log in with their 4-digit ID and PIN.
            // The service returns an Admin or a Member object (null = wrong ID/PIN).
            User user = new AuthService().login(userId, pin);

            if (user == null) {
                JOptionPane.showMessageDialog(this, "Invalid Member ID or PIN.",
                        "Login Failed", JOptionPane.ERROR_MESSAGE);
                pinField.setText("");
                return;
            }

            if (user instanceof Member && !((Member) user).hasActiveMembership()) {
                // Correct PIN but no running plan: let the member pick one
                JOptionPane.showMessageDialog(this,
                        "Hi " + user.getFirstName() + ", your membership is inactive.\n"
                                + "Choose a plan to start training again.",
                        "Membership Inactive", JOptionPane.WARNING_MESSAGE);
                dispose();
                new BookingsPage(user, user.getUserId()).setVisible(true);
                return;
            }

            JOptionPane.showMessageDialog(this, welcomeText(user),
                    "Login Successful", JOptionPane.INFORMATION_MESSAGE);
            dispose();
            Navigation.openHome(user);

        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Check your details", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Could not log in right now:\n" + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String welcomeText(User user) {
        if (user instanceof Member) {
            return "Welcome back, " + user.getFirstName() + "! You are checked in.";
        }
        return "Welcome, " + user.getFullName() + " (" + user.getRole() + ")!";
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new LoginPage().setVisible(true);
        });
    }
}