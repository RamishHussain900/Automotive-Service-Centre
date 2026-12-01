package apuasystem;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LoginFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private final String role;
    private final JTextField     usernameField = UITheme.textField();
    private final JPasswordField passwordField = UITheme.passwordField();

    public LoginFrame(String role) {
        this.role = role;

        setTitle(displayRole() + " Login");
        setSize(880, 560);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.CONTENT_BG);
        setContentPane(root);

        root.add(buildLeftPanel(), BorderLayout.WEST);
        root.add(buildFormPanel(), BorderLayout.CENTER);
    }

    private String displayRole() {
        return role.equals("CounterStaff") ? "Counter Staff" : role;
    }

    private JPanel buildLeftPanel() {
        JPanel p = new JPanel();
        p.setPreferredSize(new Dimension(360, 0));
        p.setBackground(UITheme.SIDEBAR);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(new EmptyBorder(60, 40, 40, 40));

        JLabel badge = new JLabel(displayRole().toUpperCase() + " PORTAL");
        badge.setForeground(UITheme.PRIMARY);
        badge.setFont(new Font("Segoe UI", Font.BOLD, 13));
        badge.setAlignmentX(Component.LEFT_ALIGNMENT);
        badge.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));

        JLabel name = new JLabel("APU ASC");
        name.setFont(new Font("Segoe UI", Font.BOLD, 44));
        name.setForeground(Color.WHITE);
        name.setAlignmentX(Component.LEFT_ALIGNMENT);
        name.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));

        JLabel sub = new JLabel("Automotive Service Centre");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        sub.setForeground(new Color(189, 195, 199));
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        sub.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));

        JTextArea desc = new JTextArea(
                "Sign in with your " + displayRole()
                + " account to continue.");
        desc.setWrapStyleWord(true);
        desc.setLineWrap(true);
        desc.setEditable(false);
        desc.setOpaque(false);
        desc.setForeground(new Color(189, 195, 199));
        desc.setFont(UITheme.BODY_FONT);
        desc.setAlignmentX(Component.LEFT_ALIGNMENT);
        desc.setBorder(new EmptyBorder(18, 0, 0, 0));
        desc.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));

        p.add(badge);
        p.add(Box.createVerticalStrut(18));
        p.add(name);
        p.add(Box.createVerticalStrut(6));
        p.add(sub);
        p.add(desc);
        p.add(Box.createVerticalGlue());

        return p;
    }

    private JPanel buildFormPanel() {
        JPanel wrap = new JPanel(new GridBagLayout());
        wrap.setBackground(Color.WHITE);

        JPanel form = new JPanel();
        form.setBackground(Color.WHITE);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setPreferredSize(new Dimension(380, 420));
        form.setMaximumSize(new Dimension(380, 420));

        JLabel welcome = new JLabel("Welcome back");
        welcome.setFont(UITheme.TITLE_FONT);
        welcome.setForeground(UITheme.TEXT_DARK);
        welcome.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel helper = new JLabel("Login with your " + displayRole() + " account.");
        helper.setFont(UITheme.BODY_FONT);
        helper.setForeground(UITheme.TEXT_MUTED);
        helper.setAlignmentX(Component.LEFT_ALIGNMENT);

        usernameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        usernameField.setAlignmentX(Component.LEFT_ALIGNMENT);
        usernameField.setBackground(Color.WHITE);
        usernameField.setForeground(UITheme.TEXT_DARK);
        usernameField.setCaretColor(UITheme.TEXT_DARK);

        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        passwordField.setAlignmentX(Component.LEFT_ALIGNMENT);
        passwordField.setBackground(Color.WHITE);
        passwordField.setForeground(UITheme.TEXT_DARK);
        passwordField.setCaretColor(UITheme.TEXT_DARK);

        JButton loginBtn = UITheme.primaryButton("Login");
        loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        loginBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginBtn.addActionListener(e -> attemptLogin());
        passwordField.addActionListener(e -> attemptLogin());

        JButton backBtn = UITheme.secondaryButton("Back to roles");
        backBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        backBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        backBtn.addActionListener(e -> {
            new RoleSelectionFrame().setVisible(true);
            dispose();
        });

        form.add(welcome);
        form.add(Box.createVerticalStrut(6));
        form.add(helper);
        form.add(Box.createVerticalStrut(28));
        form.add(fieldLabel("Username"));
        form.add(Box.createVerticalStrut(6));
        form.add(usernameField);
        form.add(Box.createVerticalStrut(16));
        form.add(fieldLabel("Password"));
        form.add(Box.createVerticalStrut(6));
        form.add(passwordField);
        form.add(Box.createVerticalStrut(24));
        form.add(loginBtn);
        form.add(Box.createVerticalStrut(10));
        form.add(backBtn);

        wrap.add(form);
        return wrap;
    }

    private JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 13));
        l.setForeground(UITheme.TEXT_DARK);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        l.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
        return l;
    }

    private void attemptLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            UITheme.error(this, "Please enter both username and password.");
            return;
        }

        for (String line : FileHandler.read("users.txt")) {
            String[] p = line.split(",");
            if (p.length == 3
                    && p[0].equals(username)
                    && p[1].equals(password)
                    && p[2].equals(role)) {

                dispose();
                openDashboard(username);
                return;
            }
        }
        UITheme.error(this, "Invalid username or password for " + displayRole() + ".");
    }

    private void openDashboard(String username) {
        switch (role) {
            case "Manager":      new ManagerDashboard(username);      break;
            case "CounterStaff": new CounterStaffDashboard(username); break;
            case "Technician":   new TechnicianDashboard(username);   break;
            case "Customer":     new CustomerDashboard(username);     break;
            default: UITheme.error(null, "Unknown role: " + role);
        }
    }
}
