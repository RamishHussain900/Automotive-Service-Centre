package apuasystem;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class UITheme {

    public static final Color SIDEBAR        = new Color(44, 62, 80);
    public static final Color SIDEBAR_HOVER  = new Color(52, 73, 94);
    public static final Color SIDEBAR_ACTIVE = new Color(52, 152, 219);
    public static final Color CONTENT_BG     = new Color(245, 246, 250);
    public static final Color TOP_BAR        = Color.WHITE;
    public static final Color CARD_BG        = Color.WHITE;

    public static final Color PRIMARY        = new Color(52, 152, 219);
    public static final Color PRIMARY_DARK   = new Color(41, 128, 185);
    public static final Color SUCCESS        = new Color(46, 204, 113);
    public static final Color WARNING        = new Color(243, 156, 18);
    public static final Color DANGER         = new Color(231, 76, 60);

    public static final Color TEXT_DARK      = new Color(44, 62, 80);
    public static final Color TEXT_MUTED     = new Color(127, 140, 141);
    public static final Color TEXT_LIGHT     = Color.WHITE;
    public static final Color DIVIDER        = new Color(220, 224, 230);

    public static final Font TITLE_FONT    = new Font("Segoe UI", Font.BOLD, 26);
    public static final Font HEADING_FONT  = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font SUBHEAD_FONT  = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font BUTTON_FONT   = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font BODY_FONT     = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font SMALL_FONT    = new Font("Segoe UI", Font.PLAIN, 12);

    public static void setup() {
        try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); }
        catch (Exception ignored) {}
    }

    public static class FlatButton extends JButton {
        private static final long serialVersionUID = 1L;
        private Color bg;
        private Color hover;
        private boolean hovering = false;

        public FlatButton(String text, Color bg, Color fg) {
            super(text);
            this.bg = bg;
            this.hover = bg.darker();
            setForeground(fg);
            setFont(BUTTON_FONT);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setBorder(new EmptyBorder(10, 20, 10, 20));
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hovering = true;  repaint(); }
                @Override public void mouseExited (MouseEvent e) { hovering = false; repaint(); }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(hovering ? hover : bg);
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }

        public void setBgColor(Color c) {
            this.bg = c;
            this.hover = c.darker();
            repaint();
        }
    }

    public static JButton primaryButton(String text) { return new FlatButton(text, PRIMARY, TEXT_LIGHT); }
    public static JButton successButton(String text) { return new FlatButton(text, SUCCESS, TEXT_LIGHT); }
    public static JButton warningButton(String text) { return new FlatButton(text, WARNING, TEXT_LIGHT); }
    public static JButton dangerButton(String text)  { return new FlatButton(text, DANGER,  TEXT_LIGHT); }

    public static JButton secondaryButton(String text) {
        FlatButton b = new FlatButton(text, CARD_BG, TEXT_DARK);
        b.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(DIVIDER, 1),
                new EmptyBorder(8, 18, 8, 18)));
        return b;
    }

    public static JButton sidebarButton(String text) {
        FlatButton b = new FlatButton(text, SIDEBAR, TEXT_LIGHT);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setBorder(new EmptyBorder(12, 22, 12, 22));
        return b;
    }

    public static JTextField textField() {
        JTextField f = new JTextField();
        styleField(f);
        return f;
    }

    public static JPasswordField passwordField() {
        JPasswordField f = new JPasswordField();
        styleField(f);
        return f;
    }

    private static void styleField(JTextField f) {
        f.setFont(BODY_FONT);
        f.setBackground(Color.WHITE);
        f.setForeground(TEXT_DARK);
        f.setCaretColor(TEXT_DARK);
        f.setOpaque(true);
        f.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(DIVIDER, 1, true),
                new EmptyBorder(8, 12, 8, 12)));
    }

    public static void styleTable(JTable t) {
        t.setFont(BODY_FONT);
        t.setRowHeight(32);
        t.setShowVerticalLines(false);
        t.setGridColor(DIVIDER);
        t.setSelectionBackground(new Color(52, 152, 219, 80));
        t.setSelectionForeground(TEXT_DARK);
        t.setFillsViewportHeight(true);

        JTableHeader h = t.getTableHeader();
        h.setFont(new Font("Segoe UI", Font.BOLD, 13));
        h.setBackground(new Color(236, 240, 241));
        h.setForeground(TEXT_DARK);
        h.setPreferredSize(new Dimension(0, 38));
    }

    public static JScrollPane scrollPane(Component c) {
        JScrollPane sp = new JScrollPane(c);
        sp.setBorder(new LineBorder(DIVIDER, 1));
        sp.getViewport().setBackground(CARD_BG);
        return sp;
    }

    public static JPanel card() {
        JPanel p = new JPanel();
        p.setBackground(CARD_BG);
        p.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(DIVIDER, 1),
                new EmptyBorder(18, 20, 18, 20)));
        return p;
    }

    public static JLabel heading(String text) {
        JLabel l = new JLabel(text);
        l.setFont(HEADING_FONT);
        l.setForeground(TEXT_DARK);
        return l;
    }

    public static JLabel muted(String text) {
        JLabel l = new JLabel(text);
        l.setFont(BODY_FONT);
        l.setForeground(TEXT_MUTED);
        return l;
    }

    public static void info (Component p, String m) { JOptionPane.showMessageDialog(p, m, "APU ASC", JOptionPane.INFORMATION_MESSAGE); }
    public static void error(Component p, String m) { JOptionPane.showMessageDialog(p, m, "APU ASC", JOptionPane.ERROR_MESSAGE); }
    public static boolean confirm(Component p, String m) {
        int r = JOptionPane.showConfirmDialog(p, m, "APU ASC",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        return r == JOptionPane.YES_OPTION;
    }
}
