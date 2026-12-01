package apuasystem;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;

public class WelcomeFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private static final Color BG = new Color(232, 240, 250);

    public WelcomeFrame() {
        setTitle("APU ASC - Welcome");
        setSize(720, 540);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG);
        setContentPane(root);

        JPanel centreWrap = new JPanel(new GridBagLayout());
        centreWrap.setBackground(BG);
        centreWrap.add(buildCard());
        root.add(centreWrap, BorderLayout.CENTER);

        JLabel footer = new JLabel("CT038-3-2-OODJ Group Assignment", SwingConstants.CENTER);
        footer.setForeground(UITheme.TEXT_MUTED);
        footer.setFont(UITheme.SMALL_FONT);
        footer.setBorder(new EmptyBorder(0, 0, 18, 0));
        root.add(footer, BorderLayout.SOUTH);
    }

    private JPanel buildCard() {
        JPanel card = new JPanel();
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(210, 220, 235), 1),
                new EmptyBorder(46, 60, 46, 60)
        ));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(560, 410));

        JPanel accent = new JPanel();
        accent.setBackground(UITheme.PRIMARY);
        accent.setPreferredSize(new Dimension(80, 6));
        accent.setMaximumSize(new Dimension(80, 6));
        accent.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel logo = new JLabel("APU ASC");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 54));
        logo.setForeground(UITheme.TEXT_DARK);
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel tagline = new JLabel("Automotive Service Centre");
        tagline.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        tagline.setForeground(UITheme.PRIMARY);
        tagline.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel desc = new JLabel("<html><div style='text-align:center; width:380px;'>"
                + "Welcome to the APU Automotive Service Centre management system. "
                + "Click below to choose your role and sign in."
                + "</div></html>");
        desc.setFont(UITheme.BODY_FONT);
        desc.setForeground(UITheme.TEXT_MUTED);
        desc.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton enter = UITheme.primaryButton("Enter System");
        enter.setAlignmentX(Component.CENTER_ALIGNMENT);
        enter.setPreferredSize(new Dimension(220, 50));
        enter.setMaximumSize(new Dimension(220, 50));
        enter.addActionListener(e -> {
            new RoleSelectionFrame().setVisible(true);
            dispose();
        });

        card.add(accent);
        card.add(Box.createVerticalStrut(22));
        card.add(logo);
        card.add(Box.createVerticalStrut(6));
        card.add(tagline);
        card.add(Box.createVerticalStrut(24));
        card.add(desc);
        card.add(Box.createVerticalStrut(34));
        card.add(enter);

        return card;
    }
}
