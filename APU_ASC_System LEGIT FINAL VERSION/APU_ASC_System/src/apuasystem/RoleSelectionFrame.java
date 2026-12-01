package apuasystem;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class RoleSelectionFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    public RoleSelectionFrame() {
        setTitle("APU ASC - Choose Your Role");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.CONTENT_BG);
        setContentPane(root);

        JPanel header = new JPanel();
        header.setBackground(UITheme.SIDEBAR);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBorder(new EmptyBorder(30, 40, 30, 40));

        JLabel title = new JLabel("Select Your Role");
        title.setFont(UITheme.TITLE_FONT);
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("Choose the portal that matches your account.");
        subtitle.setFont(UITheme.BODY_FONT);
        subtitle.setForeground(new Color(189, 195, 199));
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        header.add(title);
        header.add(Box.createVerticalStrut(4));
        header.add(subtitle);

        root.add(header, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(2, 2, 22, 22));
        grid.setBackground(UITheme.CONTENT_BG);
        grid.setBorder(new EmptyBorder(30, 40, 30, 40));

        grid.add(roleCard("Manager",      "Oversee staff, prices and reports",   new Color(155, 89, 182)));
        grid.add(roleCard("CounterStaff", "Manage customers and appointments",   new Color(52, 152, 219)));
        grid.add(roleCard("Technician",   "Update jobs and submit feedback",     new Color(46, 204, 113)));
        grid.add(roleCard("Customer",     "View history and leave comments",     new Color(243, 156, 18)));

        root.add(grid, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.setBackground(UITheme.CONTENT_BG);
        footer.setBorder(new EmptyBorder(0, 40, 16, 40));
        JButton back = UITheme.secondaryButton("Back");
        back.addActionListener(e -> {
            new WelcomeFrame().setVisible(true);
            dispose();
        });
        footer.add(back);
        root.add(footer, BorderLayout.SOUTH);
        
        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private JPanel roleCard(String role, String desc, Color accent) {
        JPanel card = new JPanel();
        card.setBackground(UITheme.CARD_BG);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 4, 0, accent),
                new EmptyBorder(24, 24, 24, 24)
        ));

        JLabel badge = new JLabel(role.toUpperCase());
        badge.setForeground(accent);
        badge.setFont(new Font("Segoe UI", Font.BOLD, 13));
        badge.setAlignmentX(Component.LEFT_ALIGNMENT);

        String displayName = role.equals("CounterStaff") ? "Counter Staff" : role;
        JLabel name = new JLabel(displayName);
        name.setFont(new Font("Segoe UI", Font.BOLD, 24));
        name.setForeground(UITheme.TEXT_DARK);
        name.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel descLbl = new JLabel("<html>" + desc + "</html>");
        descLbl.setForeground(UITheme.TEXT_MUTED);
        descLbl.setFont(UITheme.BODY_FONT);
        descLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton open = new UITheme.FlatButton("Login as " + displayName, accent, Color.WHITE);
        open.setAlignmentX(Component.LEFT_ALIGNMENT);
        open.addActionListener(e -> {
            new LoginFrame(role).setVisible(true);
            dispose();
        });

        card.add(badge);
        card.add(Box.createVerticalStrut(8));
        card.add(name);
        card.add(Box.createVerticalStrut(10));
        card.add(descLbl);
        card.add(Box.createVerticalGlue());
        card.add(Box.createVerticalStrut(12));
        card.add(open);

        return card;
    }
}