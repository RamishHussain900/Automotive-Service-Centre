package apuasystem;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

public abstract class BaseDashboard extends JFrame {

    private static final long serialVersionUID = 1L;

    protected final String username;
    protected final String roleLabel;

    private final JPanel sidebar    = new JPanel();
    private final JPanel topBar     = new JPanel();
    private final JLabel pageTitle  = new JLabel();
    private final JPanel pageHost   = new JPanel(new CardLayout());

    private final Map<String, JButton> navButtons = new HashMap<>();

    protected BaseDashboard(String roleLabel, String username) {
        this.roleLabel = roleLabel;
        this.username  = username;

        setTitle("APU ASC - " + roleLabel + " Dashboard");
        setSize(1200, 720);
        setMinimumSize(new Dimension(1100, 660));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.CONTENT_BG);
        setContentPane(root);

        buildSidebar();
        buildTopBar();

        pageHost.setBackground(UITheme.CONTENT_BG);
        pageHost.setBorder(new EmptyBorder(20, 24, 24, 24));

        root.add(sidebar, BorderLayout.WEST);

        JPanel right = new JPanel(new BorderLayout());
        right.setBackground(UITheme.CONTENT_BG);
        right.add(topBar,   BorderLayout.NORTH);
        right.add(pageHost, BorderLayout.CENTER);
        root.add(right, BorderLayout.CENTER);
    }

    private void buildSidebar() {
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(UITheme.SIDEBAR);
        sidebar.setPreferredSize(new Dimension(250, 0));
        sidebar.setBorder(new EmptyBorder(28, 0, 18, 0));

        JLabel logo = new JLabel("  APU ASC");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 26));
        logo.setForeground(Color.WHITE);
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);
        logo.setBorder(new EmptyBorder(0, 22, 0, 0));
        logo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        JLabel sub = new JLabel("  " + roleLabel + " Console");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        sub.setForeground(UITheme.PRIMARY);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        sub.setBorder(new EmptyBorder(2, 22, 0, 0));
        sub.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));

        JLabel who = new JLabel("  Signed in: " + username);
        who.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        who.setForeground(new Color(189, 195, 199));
        who.setAlignmentX(Component.LEFT_ALIGNMENT);
        who.setBorder(new EmptyBorder(2, 22, 18, 0));
        who.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));

        sidebar.add(logo);
        sidebar.add(sub);
        sidebar.add(who);
    }

    private void buildTopBar() {
        topBar.setBackground(UITheme.TOP_BAR);
        topBar.setPreferredSize(new Dimension(0, 70));
        topBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.DIVIDER),
                new EmptyBorder(0, 24, 0, 24)
        ));
        topBar.setLayout(new BorderLayout(12, 0));

        JPanel leftBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        leftBar.setOpaque(false);

        JButton back = backButton();
        back.addActionListener(e -> {
            if (UITheme.confirm(this, "Go back to role selection? You will be signed out.")) {
                dispose();
                new RoleSelectionFrame().setVisible(true);
            }
        });

        pageTitle.setFont(UITheme.HEADING_FONT);
        pageTitle.setForeground(UITheme.TEXT_DARK);

        leftBar.add(back);
        leftBar.add(pageTitle);
        topBar.add(leftBar, BorderLayout.WEST);

        JButton logout = UITheme.dangerButton("Logout");
        logout.addActionListener(e -> {
            if (UITheme.confirm(this, "Are you sure you want to log out?")) {
                dispose();
                new RoleSelectionFrame().setVisible(true);
            }
        });
        topBar.add(logout, BorderLayout.EAST);
    }

    private JButton backButton() {
        JButton b = new JButton("← Back");
        b.setBackground(UITheme.CARD_BG);
        b.setForeground(UITheme.TEXT_DARK);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.DIVIDER),
                new EmptyBorder(7, 14, 7, 14)));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return b;
    }

    protected void addPage(String key, String label, JPanel page) {
        page.setBackground(UITheme.CONTENT_BG);
        pageHost.add(page, key);

        JButton btn = UITheme.sidebarButton("  " + label);
        btn.addActionListener(e -> showPage(key));
        sidebar.add(btn);
        sidebar.add(Box.createVerticalStrut(2));
        navButtons.put(key, btn);
    }

    protected void addSidebarSpacer() {
        sidebar.add(Box.createVerticalGlue());
    }

    protected void showPage(String key) {
        ((CardLayout) pageHost.getLayout()).show(pageHost, key);
        pageTitle.setText(labelOf(key));
        for (Map.Entry<String, JButton> e : navButtons.entrySet()) {
            boolean active = e.getKey().equals(key);
            JButton b = e.getValue();
            if (b instanceof UITheme.FlatButton) {
                ((UITheme.FlatButton) b).setBgColor(active ? UITheme.SIDEBAR_ACTIVE : UITheme.SIDEBAR);
            }
        }
    }

    private String labelOf(String key) {
        JButton b = navButtons.get(key);
        return b == null ? key : b.getText().trim();
    }
}
