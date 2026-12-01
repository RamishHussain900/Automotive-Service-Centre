package apuasystem;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class ManagerDashboard extends BaseDashboard {

    private static final long serialVersionUID = 1L;

    private final DefaultTableModel userModel =
            new DefaultTableModel(new String[]{"Username", "Password", "Role"}, 0) {
                private static final long serialVersionUID = 1L;
                @Override public boolean isCellEditable(int r, int c) { return false; }
            };
    private final JTable userTable = new JTable(userModel);

    private final DefaultTableModel priceModel =
            new DefaultTableModel(new String[]{"Service", "Price (RM)"}, 0) {
                private static final long serialVersionUID = 1L;
                @Override public boolean isCellEditable(int r, int c) { return false; }
            };
    private final JTable priceTable = new JTable(priceModel);

    private final DefaultTableModel feedbackModel =
            new DefaultTableModel(new String[]{"From", "Target", "Message"}, 0) {
                private static final long serialVersionUID = 1L;
                @Override public boolean isCellEditable(int r, int c) { return false; }
            };
    private final JTable feedbackTable = new JTable(feedbackModel);

    private final JLabel kUsers   = new JLabel("0");
    private final JLabel kAppts   = new JLabel("0");
    private final JLabel kPays    = new JLabel("0");
    private final JLabel kRevenue = new JLabel("RM 0");

    public ManagerDashboard(String username) {
        super("Manager", username);

        addPage("overview",  "Overview",        buildOverview());
        addPage("users",     "Manage Users",    buildUsersPage());
        addPage("prices",    "Service Prices",  buildPricesPage());
        addPage("feedback",  "Feedback",        buildFeedbackPage());
        addPage("reports",   "Reports",         buildReportsPage());
        addSidebarSpacer();

        UITheme.styleTable(userTable);
        UITheme.styleTable(priceTable);
        UITheme.styleTable(feedbackTable);

        refreshAll();
        showPage("overview");
        setVisible(true);
    }

    private JPanel buildOverview() {
        JPanel p = new JPanel(new BorderLayout(0, 16));
        p.setBackground(UITheme.CONTENT_BG);

        JPanel grid = new JPanel(new GridLayout(1, 4, 16, 16));
        grid.setBackground(UITheme.CONTENT_BG);
        grid.add(statCard("Total Users",        kUsers,   UITheme.PRIMARY));
        grid.add(statCard("Appointments",       kAppts,   UITheme.SUCCESS));
        grid.add(statCard("Payments collected", kPays,    UITheme.WARNING));
        grid.add(statCard("Total revenue",      kRevenue, new Color(155, 89, 182)));

        JPanel welcome = UITheme.card();
        welcome.setLayout(new BoxLayout(welcome, BoxLayout.Y_AXIS));
        JLabel w = UITheme.heading("Welcome back, " + username);
        w.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel d = UITheme.muted("Use the sidebar to manage staff accounts, set service prices, "
                + "review feedback and check business performance.");
        d.setAlignmentX(Component.LEFT_ALIGNMENT);
        welcome.add(w);
        welcome.add(Box.createVerticalStrut(8));
        welcome.add(d);

        p.add(grid,    BorderLayout.NORTH);
        p.add(welcome, BorderLayout.CENTER);
        return p;
    }

    private JPanel statCard(String title, JLabel valueRef, Color accent) {
        JPanel c = UITheme.card();
        c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS));
        JLabel t = new JLabel(title);
        t.setFont(UITheme.BODY_FONT);
        t.setForeground(UITheme.TEXT_MUTED);
        t.setAlignmentX(Component.LEFT_ALIGNMENT);

        valueRef.setFont(new Font("Segoe UI", Font.BOLD, 30));
        valueRef.setForeground(accent);
        valueRef.setAlignmentX(Component.LEFT_ALIGNMENT);

        c.add(t);
        c.add(Box.createVerticalStrut(6));
        c.add(valueRef);
        return c;
    }

    private JPanel buildUsersPage() {
        JPanel p = new JPanel(new BorderLayout(0, 12));
        p.setBackground(UITheme.CONTENT_BG);
        p.add(UITheme.scrollPane(userTable), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actions.setBackground(UITheme.CONTENT_BG);
        JButton refresh = UITheme.secondaryButton("Refresh");
        JButton add     = UITheme.successButton("Add User");
        JButton delete  = UITheme.dangerButton("Delete Selected");
        refresh.addActionListener(e -> refreshUsers());
        add.addActionListener(e -> addUser());
        delete.addActionListener(e -> deleteUser());
        actions.add(refresh);
        actions.add(add);
        actions.add(delete);
        p.add(actions, BorderLayout.SOUTH);
        return p;
    }

    private void addUser() {
        JTextField uf = new JTextField(); JTextField pf = new JTextField();
        JComboBox<String> rf = new JComboBox<>(
                new String[]{"Manager", "CounterStaff", "Technician", "Customer"});

        Object[] msg = { "Username:", uf, "Password:", pf, "Role:", rf };
        int r = JOptionPane.showConfirmDialog(this, msg, "New User",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (r != JOptionPane.OK_OPTION) return;
        String u = uf.getText().trim(), pw = pf.getText().trim();
        if (u.isEmpty() || pw.isEmpty()) { UITheme.error(this, "Both fields required."); return; }
        FileHandler.write("users.txt", u + "," + pw + "," + rf.getSelectedItem());
        UITheme.info(this, "User added.");
        refreshUsers();
    }

    private void deleteUser() {
        int row = userTable.getSelectedRow();
        if (row == -1) { UITheme.error(this, "Select a user first."); return; }
        String u = userTable.getValueAt(row, 0).toString();
        if (u.equals(username)) { UITheme.error(this, "You cannot delete yourself."); return; }
        if (!UITheme.confirm(this, "Delete user '" + u + "'?")) return;

        ArrayList<String> kept = new ArrayList<>();
        for (String line : FileHandler.read("users.txt")) {
            String[] p = line.split(",");
            if (p.length >= 1 && !p[0].equals(u)) kept.add(line);
        }
        FileHandler.writeAll("users.txt", kept);
        refreshUsers();
    }

    private JPanel buildPricesPage() {
        JPanel p = new JPanel(new BorderLayout(0, 12));
        p.setBackground(UITheme.CONTENT_BG);
        p.add(UITheme.scrollPane(priceTable), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actions.setBackground(UITheme.CONTENT_BG);
        JButton refresh = UITheme.secondaryButton("Refresh");
        JButton update  = UITheme.primaryButton("Update Selected Price");
        JButton add     = UITheme.successButton("Add Service");
        refresh.addActionListener(e -> refreshPrices());
        update.addActionListener(e -> updatePrice());
        add.addActionListener(e -> addPrice());
        actions.add(refresh);
        actions.add(update);
        actions.add(add);
        p.add(actions, BorderLayout.SOUTH);
        return p;
    }

    private void updatePrice() {
        int row = priceTable.getSelectedRow();
        if (row == -1) { UITheme.error(this, "Select a service first."); return; }
        String svc   = priceTable.getValueAt(row, 0).toString();
        String oldP  = priceTable.getValueAt(row, 1).toString();
        String input = JOptionPane.showInputDialog(this, "New price for " + svc + ":", oldP);
        if (input == null) return;
        try {
            double v = Double.parseDouble(input.trim());
            if (v < 0) { UITheme.error(this, "Negative prices not allowed."); return; }
            ArrayList<String> updated = new ArrayList<>();
            for (String line : FileHandler.read("prices.txt")) {
                String[] p = line.split(",");
                if (p.length >= 2 && p[0].equals(svc)) updated.add(svc + "," + v);
                else                                    updated.add(line);
            }
            FileHandler.writeAll("prices.txt", updated);
            refreshPrices();
        } catch (NumberFormatException ex) { UITheme.error(this, "Please enter a number."); }
    }

    private void addPrice() {
        JTextField sf = new JTextField(); JTextField pf = new JTextField();
        Object[] msg = { "Service Name:", sf, "Price (RM):", pf };
        int r = JOptionPane.showConfirmDialog(this, msg, "New Service",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (r != JOptionPane.OK_OPTION) return;
        String name = sf.getText().trim();
        String price = pf.getText().trim();
        if (name.isEmpty() || price.isEmpty()) {
            UITheme.error(this, "Both fields required."); return;
        }
        try {
            double v = Double.parseDouble(price);
            FileHandler.write("prices.txt", name + "," + v);
            refreshPrices();
        } catch (NumberFormatException ex) { UITheme.error(this, "Price must be a number."); }
    }

    private JPanel buildFeedbackPage() {
        JPanel p = new JPanel(new BorderLayout(0, 12));
        p.setBackground(UITheme.CONTENT_BG);
        p.add(UITheme.scrollPane(feedbackTable), BorderLayout.CENTER);

        JPanel south = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        south.setBackground(UITheme.CONTENT_BG);
        JButton refresh = UITheme.secondaryButton("Refresh");
        refresh.addActionListener(e -> refreshFeedback());
        south.add(refresh);
        p.add(south, BorderLayout.SOUTH);
        return p;
    }
    private JPanel buildReportsPage() {

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UITheme.CONTENT_BG);

        JTextArea reportArea = new JTextArea();
        reportArea.setEditable(false);
        reportArea.setFont(new Font("Monospaced", Font.PLAIN, 14));

        JButton generate = UITheme.primaryButton("Generate Report");
        JButton clear = UITheme.dangerButton("Clear Report");
        clear.addActionListener(e -> {
            reportArea.setText("");
        });
        generate.addActionListener(e -> {

            int totalUsers = FileHandler.read("users.txt").size();
            int totalCustomers = FileHandler.read("customers.txt").size();
            int totalAppointments = FileHandler.read("appointments.txt").size();
            int totalPayments = FileHandler.read("payments.txt").size();

            int completed = 0;
            int pending = 0;

            for(String line : FileHandler.read("appointments.txt")) {

                String[] d = line.split(",");

                if(d.length == 6) {

                    if(d[4].equalsIgnoreCase("COMPLETED"))
                        completed++;

                    else if(d[4].equalsIgnoreCase("PENDING"))
                        pending++;
                }
            }

            double revenue = 0;

            for(String line : FileHandler.read("payments.txt")) {

                String[] d = line.split(",");

                if(d.length >= 3) {

                    try {
                        revenue += Double.parseDouble(d[2]);
                    } catch(Exception ignored) {}
                }
            }

            String report =
                    "===== APU ASC SERVICE REPORT =====\n\n" +
                    "Total Users: " + totalUsers + "\n" +
                    "Total Customers: " + totalCustomers + "\n\n" +
                    "Total Appointments: " + totalAppointments + "\n" +
                    "Completed Appointments: " + completed + "\n" +
                    "Pending Appointments: " + pending + "\n\n" +
                    "Total Payments: " + totalPayments + "\n" +
                    "Total Revenue: RM " + revenue + "\n";

            reportArea.setText(report);
        });

        panel.add(UITheme.scrollPane(reportArea), BorderLayout.CENTER);

        JPanel south = new JPanel();
        south.setBackground(UITheme.CONTENT_BG);
        south.add(generate);
        south.add(clear);

        panel.add(south, BorderLayout.SOUTH);

        return panel;
    }
    private void refreshAll() {
        refreshUsers();
        refreshPrices();
        refreshFeedback();
        refreshStats();
    }

    private void refreshUsers() {
        userModel.setRowCount(0);
        for (String line : FileHandler.read("users.txt")) {
            String[] d = line.split(",");
            if (d.length == 3) userModel.addRow(new Object[]{d[0], d[1], d[2]});
        }
        refreshStats();
    }

    private void refreshPrices() {
        priceModel.setRowCount(0);
        for (String line : FileHandler.read("prices.txt")) {
            String[] d = line.split(",");
            if (d.length == 2) priceModel.addRow(new Object[]{d[0], d[1]});
        }
    }

    private void refreshFeedback() {
        feedbackModel.setRowCount(0);
        for (String line : FileHandler.read("feedback.txt")) {
            String[] d = line.split(",", 3);
            if (d.length == 3) feedbackModel.addRow(new Object[]{d[0], d[1], d[2]});
        }
    }

    private void refreshStats() {
        kUsers.setText(String.valueOf(FileHandler.read("users.txt").size()));
        kAppts.setText(String.valueOf(FileHandler.read("appointments.txt").size()));

        double revenue = 0;
        int paid = 0;
        for (String line : FileHandler.read("payments.txt")) {
            String[] d = line.split(",");
            if (d.length >= 4) {
                paid++;
                try { revenue += Double.parseDouble(d[2]); } catch (Exception ignored) {}
            }
        }
        kPays.setText(String.valueOf(paid));
        kRevenue.setText("RM " + (int) revenue);
    }
}
