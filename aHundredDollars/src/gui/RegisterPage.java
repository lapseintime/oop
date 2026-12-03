package gui;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

import static gui.UI.*;
import dao.UserDAO;
import model.Member;
import service.RegistrationService;

public class RegisterPage extends JFrame {


    private static final int FORM_WIDTH = 460;

    private JTextField firstNameField;
    private JTextField lastNameField;
    private JPasswordField pinField;
    private JPasswordField confirmPinField;
    private JButton createButton;

    public RegisterPage() {
        setTitle("Wired-In | Create Account");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1000, 650));
        setExtendedState(JFrame.MAXIMIZED_BOTH); // fullscreen

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Color.WHITE);
        root.add(buildHeader(), BorderLayout.NORTH);

        JPanel body = new JPanel(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.BOTH;
        gc.weighty = 1;
        gc.gridy = 0;
        gc.gridx = 0;
        gc.weightx = 0.5;
        body.add(buildLeftPanel(), gc);
        gc.gridx = 1;
        body.add(buildRightPanel(), gc);
        root.add(body, BorderLayout.CENTER);

        setContentPane(root);
        getRootPane().setDefaultButton(createButton);
    }

    // =====================================================
    //  HEADER
    // =====================================================
    private JComponent buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(new MatteBorder(0, 0, 1, 0, BORDER_C));

        JPanel leftSide = new JPanel(new FlowLayout(FlowLayout.LEFT, 18, 0));
        leftSide.setOpaque(false);
        leftSide.setBorder(new EmptyBorder(0, 48, 0, 0));

        JLabel logo = new JLabel("<html><b>WIRED-IN</b></html>");
        logo.setFont(new Font(FONT, Font.BOLD, 22));
        logo.setForeground(DARK_TEXT);
        logo.setBorder(new EmptyBorder(18, 0, 18, 0));

        JLabel tag = new JLabel("FITNESS STUDIO");
        tag.setFont(new Font(FONT, Font.PLAIN, 10));
        tag.setForeground(MUTED);

        leftSide.add(logo);
        leftSide.add(tag);
        header.add(leftSide, BorderLayout.WEST);

        JButton back = new JButton("Back to log in");
        back.setFont(new Font(FONT, Font.BOLD, 12));
        back.setForeground(GREEN);
        back.setContentAreaFilled(false);
        back.setBorder(new EmptyBorder(0, 0, 0, 48));
        back.setFocusPainted(false);
        back.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        back.addActionListener(e -> goToLogin());
        header.add(back, BorderLayout.EAST);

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

        JLabel eyebrow = new JLabel("NEW MEMBER");
        eyebrow.setFont(new Font(FONT, Font.BOLD, 11));
        eyebrow.setForeground(GREEN);
        eyebrow.setBorder(new EmptyBorder(0, 0, 22, 0));
        content.add(left(eyebrow));

        content.add(left(headline("Join in a minute.")));
        content.add(Box.createVerticalStrut(6));
        content.add(left(headline("Train on your terms.")));

        JLabel para = new JLabel("<html><div style='width:320px'>Create your account once, then book "
                + "sessions and check in with ease.</div></html>");
        para.setFont(new Font(FONT, Font.PLAIN, 16));
        para.setForeground(MUTED);
        para.setBorder(new EmptyBorder(26, 0, 56, 0));
        content.add(left(para));

        content.add(left(step("01", "Enter your name", "So our staff know who you are.")));
        content.add(Box.createVerticalStrut(26));
        content.add(left(step("02", "Choose a PIN", "Pick 4 digits you will remember.")));
        content.add(Box.createVerticalStrut(26));
        content.add(left(step("03", "Get your Member ID", "Log in with your Member ID and PIN.")));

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

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setPreferredSize(new Dimension(FORM_WIDTH, 600));

        JLabel eyebrow = new JLabel("CREATE ACCOUNT");
        eyebrow.setFont(new Font(FONT, Font.BOLD, 11));
        eyebrow.setForeground(GREEN);
        form.add(left(eyebrow));

        JLabel title = new JLabel("Join Wired-In");
        title.setFont(new Font(FONT, Font.BOLD, 32));
        title.setForeground(DARK_TEXT);
        title.setBorder(new EmptyBorder(14, 0, 0, 0));
        form.add(left(title));

        JLabel sub = new JLabel("You will get a 4-digit Member ID to log in with.");
        sub.setFont(new Font(FONT, Font.PLAIN, 13));
        sub.setForeground(MUTED);
        sub.setBorder(new EmptyBorder(10, 0, 30, 0));
        form.add(left(sub));

        // First name + Last name side by side
        firstNameField = new HintTextField("First name");
        lastNameField = new HintTextField("Last name");
        pinField = new HintPasswordField("Choose a PIN");
        confirmPinField = new HintPasswordField("Enter your PIN again");

        JPanel nameRow = new JPanel(new GridLayout(1, 2, 16, 0));
        nameRow.setOpaque(false);
        nameRow.add(labeled("First name", firstNameField));
        nameRow.add(labeled("Last name", lastNameField));
        nameRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 72));
        form.add(left(nameRow));

        form.add(Box.createVerticalStrut(20));
        form.add(left(labeled("4-digit PIN", pinField)));
        form.add(Box.createVerticalStrut(20));
        form.add(left(labeled("Confirm PIN", confirmPinField)));

        form.add(Box.createVerticalStrut(32));
        createButton = new RoundedButton("Create account", GREEN, Color.WHITE, null);
        createButton.setPreferredSize(new Dimension(FORM_WIDTH, 42));
        createButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        createButton.addActionListener(e -> createAccount());
        form.add(left(createButton));

        form.add(Box.createVerticalStrut(24));
        JSeparator sep = new JSeparator();
        sep.setForeground(BORDER_C);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        form.add(left(sep));

        JLabel already = new JLabel("Already have an account?");
        already.setFont(new Font(FONT, Font.BOLD, 13));
        already.setForeground(DARK_TEXT);
        already.setBorder(new EmptyBorder(20, 0, 12, 0));
        form.add(left(already));

        JButton loginBtn = new RoundedButton("Log in", Color.WHITE, DARK_TEXT, new Color(0xB8C2BE));
        loginBtn.setPreferredSize(new Dimension(FORM_WIDTH, 40));
        loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        loginBtn.addActionListener(e -> goToLogin());
        form.add(left(loginBtn));

        JPanel centerWrap = new JPanel(new GridBagLayout());
        centerWrap.setOpaque(false);
        centerWrap.add(form);
        right.add(centerWrap, BorderLayout.CENTER);

        // Footer aligned with form column
        JPanel footerCol = new JPanel();
        footerCol.setOpaque(false);
        footerCol.setLayout(new BoxLayout(footerCol, BoxLayout.Y_AXIS));
        footerCol.setPreferredSize(new Dimension(FORM_WIDTH, 40));
        JLabel note = new JLabel("Your PIN is private. Never share it with anyone.");
        note.setFont(new Font(FONT, Font.PLAIN, 11));
        note.setForeground(MUTED);
        footerCol.add(left(note));

        JPanel footerWrap = new JPanel(new GridBagLayout());
        footerWrap.setOpaque(false);
        footerWrap.setBorder(new EmptyBorder(0, 0, 18, 0));
        footerWrap.add(footerCol);
        right.add(footerWrap, BorderLayout.SOUTH);

        return right;
    }

    /** Label above a field. */
    private JComponent labeled(String label, JComponent field) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));

        JLabel l = new JLabel(label);
        l.setFont(new Font(FONT, Font.BOLD, 13));
        l.setForeground(DARK_TEXT);
        l.setBorder(new EmptyBorder(0, 0, 8, 0));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setAlignmentX(Component.LEFT_ALIGNMENT);

        p.add(l);
        p.add(field);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 72));
        return p;
    }


    // =====================================================
    //  LOGIC
    // =====================================================
    private void goToLogin() {
        dispose();
        new LoginPage().setVisible(true);
    }

    private void createAccount() {

        String firstName = firstNameField.getText();
        String lastName = lastNameField.getText();

        String pin = new String(pinField.getPassword());
        String confirmPin = new String(confirmPinField.getPassword());

        RegistrationService registration = new RegistrationService();

        try {
            String memberId = registration.registerMember(
                    firstName, lastName, pin, confirmPin);

            JOptionPane.showMessageDialog(
                    this,
                    "Account created successfully!\nYour Member ID is: " + memberId,
                    "Registration Successful",
                    JOptionPane.INFORMATION_MESSAGE);

            dispose();

            // Continue to the bookings page so the new member can pick a plan
            Member member = new UserDAO().findMember(memberId);
            new BookingsPage(member, memberId).setVisible(true);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Registration Failed",
                    JOptionPane.ERROR_MESSAGE);

            // Keep the names so the user only fixes what is wrong; clear the PINs
            pinField.setText("");
            confirmPinField.setText("");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new RegisterPage().setVisible(true);
        });
    }
}