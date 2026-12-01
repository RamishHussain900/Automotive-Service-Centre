package apuasystem;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.FileWriter;
import java.util.ArrayList;

public class CounterStaffDashboard extends BaseDashboard {

    private static final long serialVersionUID = 1L;

    private final DefaultTableModel apptModel = new DefaultTableModel(
            new String[]{"ID", "Customer", "Type", "Technician", "Status", "Price"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };

    private final JTable apptTable = new JTable(apptModel);

    private final DefaultTableModel custModel = new DefaultTableModel(
            new String[]{"ID", "Name", "Phone"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };

    private final JTable custTable = new JTable(custModel);

    // SEARCH + FILTER
    private final JTextField searchField = new JTextField(15);
    private final JComboBox<String> filterBox =
            new JComboBox<>(new String[]{"ALL", "PENDING", "ASSIGNED", "PAID"});

    public CounterStaffDashboard(String username) {
        super("Counter Staff", username);

        addPage("appts", "Appointments", buildApptPage());
        addPage("customers", "Customers", buildCustPage());
        addSidebarSpacer();

        UITheme.styleTable(apptTable);
        UITheme.styleTable(custTable);

        refreshAppts();
        refreshCust();

        searchField.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent e) {
                applyFilter();
            }
        });

        filterBox.addActionListener(e -> applyFilter());

        showPage("appts");
        setVisible(true);
    }

    // ================= APPOINTMENTS =================
    private JPanel buildApptPage() {

        JPanel p = new JPanel(new BorderLayout(0, 12));
        p.setBackground(UITheme.CONTENT_BG);

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topBar.setBackground(UITheme.CONTENT_BG);

        topBar.add(new JLabel("Search:"));
        topBar.add(searchField);

        topBar.add(new JLabel("Filter:"));
        topBar.add(filterBox);

        p.add(topBar, BorderLayout.NORTH);
        p.add(UITheme.scrollPane(apptTable), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actions.setBackground(UITheme.CONTENT_BG);

        JButton refresh = UITheme.secondaryButton("Refresh");
        JButton create = UITheme.successButton("Create Appointment");
        JButton assign = UITheme.primaryButton("Assign Technician");
        JButton pay = UITheme.warningButton("Collect Payment");

        refresh.addActionListener(e -> refreshAppts());
        create.addActionListener(e -> createAppointment());
        assign.addActionListener(e -> assignTechnician());
        pay.addActionListener(e -> collectPayment());

        actions.add(refresh);
        actions.add(create);
        actions.add(assign);
        actions.add(pay);

        p.add(actions, BorderLayout.SOUTH);
        return p;
    }

    // ================= CUSTOMERS =================
    private JPanel buildCustPage() {

        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(UITheme.CONTENT_BG);

        p.add(UITheme.scrollPane(custTable), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actions.setBackground(UITheme.CONTENT_BG);

        JButton refresh = UITheme.secondaryButton("Refresh");
        JButton add = UITheme.successButton("Add Customer");
        JButton del = UITheme.dangerButton("Delete Selected");

        refresh.addActionListener(e -> refreshCust());
        add.addActionListener(e -> addCustomer());
        del.addActionListener(e -> deleteCustomer());

        actions.add(refresh);
        actions.add(add);
        actions.add(del);

        p.add(actions, BorderLayout.SOUTH);
        return p;
    }

    // ================= FILTER =================
    private void applyFilter() {

        String search = searchField.getText().toLowerCase();
        String filter = filterBox.getSelectedItem().toString();

        apptModel.setRowCount(0);

        for (String line : FileHandler.read("appointments.txt")) {

            String[] d = line.split(",");
            if (d.length != 6) continue;

            String id = d[0];
            String cust = d[1];
            String type = d[2];
            String tech = d[3];
            String status = d[4];
            String price = d[5];

            boolean matchesSearch =
                    id.toLowerCase().contains(search) ||
                    cust.toLowerCase().contains(search) ||
                    tech.toLowerCase().contains(search) ||
                    status.toLowerCase().contains(search);

            boolean matchesFilter =
                    filter.equals("ALL") || status.equalsIgnoreCase(filter);

            if (matchesSearch && matchesFilter) {
                apptModel.addRow(new Object[]{id, cust, type, tech, status, price});
            }
        }
    }

    // ================= APPOINTMENT ACTIONS =================
    private void createAppointment() {

        JTextField cf = new JTextField();
        JTextField sf = new JTextField();

        int r = JOptionPane.showConfirmDialog(this,
                new Object[]{
                        "Customer:", cf,
                        "Service:", sf
                },
                "Create Appointment",
                JOptionPane.OK_CANCEL_OPTION);

        if (r != JOptionPane.OK_OPTION) return;

        String id = "A" + System.currentTimeMillis();

        FileHandler.write("appointments.txt",
                id + "," + cf.getText() + "," + sf.getText() + ",NONE,PENDING,50");

        refreshAppts();
    }

    private void assignTechnician() {

        int row = apptTable.getSelectedRow();
        if (row == -1) {
            UITheme.error(this, "Select appointment");
            return;
        }

        String tech = JOptionPane.showInputDialog(this, "Technician:");
        String id = apptTable.getValueAt(row, 0).toString();

        ArrayList<String> updated = new ArrayList<>();

        for (String line : FileHandler.read("appointments.txt")) {
            String[] d = line.split(",");

            if (d[0].equals(id)) {
                d[3] = tech;
                d[4] = "ASSIGNED";
                updated.add(String.join(",", d));
            } else {
                updated.add(line);
            }
        }

        FileHandler.writeAll("appointments.txt", updated);
        refreshAppts();
    }

    private void collectPayment() {

        int row = apptTable.getSelectedRow();

        if (row == -1) {
            UITheme.error(this, "Select an appointment first.");
            return;
        }

        String id = apptTable.getValueAt(row, 0).toString();
        String status = apptTable.getValueAt(row, 4).toString();

        boolean isPending = status.equalsIgnoreCase("PENDING");

        String price = "0";

        ArrayList<String> updated = new ArrayList<>();

        for (String line : FileHandler.read("appointments.txt")) {
            String[] d = line.split(",");

            if (d.length == 6 && d[0].equals(id)) {

                price = d[5];

                // only change status if pending
                if (isPending) {
                    d[4] = "PAID";
                }

                updated.add(String.join(",", d));
            } else {
                updated.add(line);
            }
        }

        FileHandler.writeAll("appointments.txt", updated);

        String paymentId = "P" + System.currentTimeMillis();

        FileHandler.write("payments.txt",
                paymentId + "," + id + "," + price + "," +
                        (isPending ? "PAID" : "RECEIPT_ONLY"));

        refreshAppts();

        // ================= POPUP 1 =================
        JOptionPane.showMessageDialog(
                this,
                isPending
                        ? "Payment collected successfully!"
                        : "Receipt generated successfully!"
        );

        // ================= RECEIPT =================
        String receipt =
                "===== APU ASC RECEIPT =====\n" +
                "Payment ID: " + paymentId + "\n" +
                "Appointment ID: " + id + "\n" +
                "Status: " + (isPending ? "PAID" : "RECEIPT_ONLY") + "\n" +
                "Amount: RM " + price + "\n" +
                "==========================";

        // ================= POPUP 2 =================
        int choice = JOptionPane.showOptionDialog(
                this,
                receipt + "\n\nDownload receipt?",
                "Receipt",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.INFORMATION_MESSAGE,
                null,
                new String[]{"Download Receipt"},
                "Download Receipt"
        );

        if (choice == 0) {
            downloadReceipt(receipt);
        }
    }

    // ================= CUSTOMER =================
    private void addCustomer() {

        JTextField id = new JTextField();
        JTextField name = new JTextField();
        JTextField phone = new JTextField();

        int r = JOptionPane.showConfirmDialog(this,
                new Object[]{"ID:", id, "Name:", name, "Phone:", phone},
                "Add Customer",
                JOptionPane.OK_CANCEL_OPTION);

        if (r != JOptionPane.OK_OPTION) return;

        FileHandler.write("customers.txt",
                id.getText() + "," + name.getText() + "," + phone.getText());

        refreshCust();
    }

    private void deleteCustomer() {

        int row = custTable.getSelectedRow();
        if (row == -1) return;

        String id = custTable.getValueAt(row, 0).toString();

        ArrayList<String> kept = new ArrayList<>();

        for (String line : FileHandler.read("customers.txt")) {
            if (!line.startsWith(id + ",")) {
                kept.add(line);
            }
        }

        FileHandler.writeAll("customers.txt", kept);
        refreshCust();
    }

    // ================= REFRESH =================
    private void refreshAppts() {

        apptModel.setRowCount(0);

        for (String line : FileHandler.read("appointments.txt")) {
            String[] d = line.split(",");
            if (d.length == 6) {
                apptModel.addRow(d);
            }
        }
    }

    private void refreshCust() {

        custModel.setRowCount(0);

        for (String line : FileHandler.read("customers.txt")) {
            String[] d = line.split(",");
            if (d.length == 3) {
                custModel.addRow(d);
            }
        }
    }

    // ================= RECEIPT =================
    private void downloadReceipt(String text) {

        JFileChooser chooser = new JFileChooser();

        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                FileWriter w = new FileWriter(chooser.getSelectedFile() + ".txt");
                w.write(text);
                w.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}