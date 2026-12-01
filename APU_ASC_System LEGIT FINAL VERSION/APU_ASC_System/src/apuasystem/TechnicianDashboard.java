package apuasystem;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class TechnicianDashboard extends BaseDashboard {

    private static final long serialVersionUID = 1L;

    private final DefaultTableModel apptModel = new DefaultTableModel(
            new String[]{"ID", "Customer", "Type", "Status", "Price"}, 0) {
        private static final long serialVersionUID = 1L;
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable apptTable = new JTable(apptModel);

    public TechnicianDashboard(String username) {
        super("Technician", username);

        addPage("appts", "My Appointments", buildApptPage());
        addSidebarSpacer();

        UITheme.styleTable(apptTable);

        refreshAppts();
        showPage("appts");
        setVisible(true);
    }

    private JPanel buildApptPage() {
        JPanel p = new JPanel(new BorderLayout(0, 12));
        p.setBackground(UITheme.CONTENT_BG);

        JLabel hint = UITheme.muted("Showing appointments assigned to: " + username);
        hint.setBorder(BorderFactory.createEmptyBorder(0, 2, 6, 0));
        p.add(hint, BorderLayout.NORTH);

        p.add(UITheme.scrollPane(apptTable), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actions.setBackground(UITheme.CONTENT_BG);
        JButton refresh  = UITheme.secondaryButton("Refresh");
        JButton complete = UITheme.successButton("Mark Completed");
        JButton feedback = UITheme.primaryButton("Send Feedback");
        refresh.addActionListener(e -> refreshAppts());
        complete.addActionListener(e -> markCompleted());
        feedback.addActionListener(e -> sendFeedback());
        actions.add(refresh);
        actions.add(complete);
        actions.add(feedback);
        p.add(actions, BorderLayout.SOUTH);
        return p;
    }

    private void markCompleted() {
        int row = apptTable.getSelectedRow();
        if (row == -1) { UITheme.error(this, "Select an appointment first."); return; }
        String id = apptTable.getValueAt(row, 0).toString();

        ArrayList<String> updated = new ArrayList<>();
        for (String line : FileHandler.read("appointments.txt")) {
            String[] d = line.split(",");
            if (d.length == 6 && d[0].equals(id)) {
                d[4] = "COMPLETED";
                updated.add(String.join(",", d));
            } else updated.add(line);
        }
        FileHandler.writeAll("appointments.txt", updated);
        refreshAppts();
        UITheme.info(this, "Appointment marked as Completed.");
    }

    private void sendFeedback() {
        int row = apptTable.getSelectedRow();
        if (row == -1) { UITheme.error(this, "Select an appointment first."); return; }
        String custUsername = apptTable.getValueAt(row, 1).toString();
        String msg = JOptionPane.showInputDialog(this, "Feedback for " + custUsername + ":");
        if (msg == null || msg.trim().isEmpty()) return;
        FileHandler.write("feedback.txt",
                custUsername + ",Technician," + msg.trim());
        UITheme.info(this, "Feedback sent.");
    }

    private void refreshAppts() {
        apptModel.setRowCount(0);
        for (String line : FileHandler.read("appointments.txt")) {
            String[] d = line.split(",");
            if (d.length == 6 && d[3].equals(username)) {
                apptModel.addRow(new Object[]{d[0], d[1], d[2], d[4], d[5]});
            }
        }
    }
}
