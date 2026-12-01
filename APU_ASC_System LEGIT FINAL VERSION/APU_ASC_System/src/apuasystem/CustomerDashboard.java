package apuasystem;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class CustomerDashboard extends BaseDashboard {

    private static final long serialVersionUID = 1L;

    private final DefaultTableModel historyModel = new DefaultTableModel(
            new String[]{"ID", "Type", "Technician", "Status", "Price"}, 0) {
        private static final long serialVersionUID = 1L;
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };

    private final JTable historyTable = new JTable(historyModel);

    private final JTextArea feedbackArea = new JTextArea();
    private final JTextArea commentArea  = new JTextArea(4, 20);

    public CustomerDashboard(String username) {
        super("Customer", username);

        addPage("history",  "Service History", buildHistoryPage());
        addPage("feedback", "Feedback",        buildFeedbackPage());
        addPage("comment",  "Leave Comment",   buildCommentPage());
        addPage("book",     "Book Service",    buildBookServicePage());

        addSidebarSpacer();

        UITheme.styleTable(historyTable);

        refreshHistory();
        loadFeedback();
        showPage("history");
        setVisible(true);
    }

    // ================= HISTORY =================
    private JPanel buildHistoryPage() {
        JPanel p = new JPanel(new BorderLayout(0, 12));
        p.setBackground(UITheme.CONTENT_BG);

        JLabel hint = UITheme.muted("Showing appointments for: " + username);
        hint.setBorder(BorderFactory.createEmptyBorder(0, 2, 6, 0));
        p.add(hint, BorderLayout.NORTH);

        p.add(UITheme.scrollPane(historyTable), BorderLayout.CENTER);

        JPanel south = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        south.setBackground(UITheme.CONTENT_BG);

        JButton refresh = UITheme.secondaryButton("Refresh");
        refresh.addActionListener(e -> refreshHistory());

        JButton cancel = UITheme.secondaryButton("Cancel Appointment");
        cancel.addActionListener(e -> {

            int row = historyTable.getSelectedRow();

            if (row == -1) {
                UITheme.error(this, "Select an appointment first.");
                return;
            }

            String id = historyModel.getValueAt(row, 0).toString();

            ArrayList<String> updated = new ArrayList<>();

            for (String line : FileHandler.read("appointments.txt")) {
                String[] d = line.split(",");

                if (d.length == 6 && !d[0].equals(id)) {
                    updated.add(line);
                }
            }

            FileHandler.writeAll("appointments.txt", updated);
            refreshHistory();

            UITheme.info(this, "Appointment cancelled.");
        });

        south.add(refresh);
        south.add(cancel);

        p.add(south, BorderLayout.SOUTH);
        return p;
    }

    // ================= BOOK SERVICE =================
    private JPanel buildBookServicePage() {
        JPanel p = new JPanel(new BorderLayout(0, 12));
        p.setBackground(UITheme.CONTENT_BG);

        JComboBox<String> serviceType = new JComboBox<>(new String[]{
                "Engine Repair",
                "Oil Change",
                "Brake Service",
                "Tyre Replacement",
                "Battery Replacement",
                "Air Conditioning Service",
                "Transmission Repair",
                "Wheel Alignment",
                "Suspension Check",
                "Car Inspection",
                "Body Repair",
                "Paint Job",
                "Electrical Diagnostics",
                "Spark Plug Replacement",
                "Fuel System Cleaning"
        });

        JTextField tech = new JTextField();
        JTextField price = new JTextField();

        JButton submit = UITheme.primaryButton("Book Service");

        submit.addActionListener(e -> {

            String entry =
                    "A" + System.currentTimeMillis() + "," +
                    username + "," +
                    serviceType.getSelectedItem() + "," +
                    tech.getText() + "," +
                    "PENDING" + "," +
                    price.getText();

            FileHandler.write("appointments.txt", entry);
            refreshHistory();

            UITheme.info(this, "Service booked successfully!");
        });

        JPanel card = UITheme.card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        card.add(new JLabel("Service Type"));
        card.add(serviceType);
        card.add(new JLabel("Technician"));
        card.add(tech);
        card.add(new JLabel("Price"));
        card.add(price);
        card.add(submit);

        p.add(card, BorderLayout.NORTH);
        return p;
    }

    // ================= FEEDBACK =================
    private JPanel buildFeedbackPage() {
        JPanel p = new JPanel(new BorderLayout(0, 12));
        p.setBackground(UITheme.CONTENT_BG);

        feedbackArea.setEditable(false);
        feedbackArea.setLineWrap(true);
        feedbackArea.setWrapStyleWord(true);
        feedbackArea.setFont(UITheme.BODY_FONT);
        feedbackArea.setBorder(new EmptyBorder(12, 14, 12, 14));

        JLabel title = UITheme.heading("Feedback related to your account");
        p.add(title, BorderLayout.NORTH);
        p.add(UITheme.scrollPane(feedbackArea), BorderLayout.CENTER);

        JButton refresh = UITheme.secondaryButton("Refresh");
        refresh.addActionListener(e -> loadFeedback());

        JPanel south = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        south.setBackground(UITheme.CONTENT_BG);
        south.add(refresh);

        p.add(south, BorderLayout.SOUTH);
        return p;
    }

    // ================= COMMENT =================
    private JPanel buildCommentPage() {
        JPanel p = new JPanel(new BorderLayout(0, 12));
        p.setBackground(UITheme.CONTENT_BG);

        JPanel card = UITheme.card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel head = UITheme.heading("Leave a comment");
        JLabel sub = UITheme.muted("Your comment is shared with the manager and staff involved.");

        JComboBox<String> target = new JComboBox<>(
                new String[]{"Technician", "Counter Staff", "Manager"});

        JButton submit = UITheme.primaryButton("Submit Comment");

        submit.addActionListener(e -> submitComment((String) target.getSelectedItem()));

        card.add(head);
        card.add(sub);
        card.add(target);
        card.add(new JScrollPane(commentArea));
        card.add(submit);

        p.add(card, BorderLayout.NORTH);
        return p;
    }

    private void submitComment(String target) {
        String text = commentArea.getText().trim();

        if (text.isEmpty()) {
            UITheme.error(this, "Please write a comment first.");
            return;
        }

        FileHandler.write("feedback.txt",
                username + "," + target + "," + text);

        commentArea.setText("");
        loadFeedback();

        UITheme.info(this, "Comment submitted.");
    }

    // ================= HISTORY LOAD =================
    private void refreshHistory() {
        historyModel.setRowCount(0);

        for (String line : FileHandler.read("appointments.txt")) {
            String[] d = line.split(",");

            if (d.length == 6 && d[1].equals(username)) {
                historyModel.addRow(new Object[]{
                        d[0], d[2], d[3], d[4], d[5]
                });
            }
        }
    }

    // ================= FEEDBACK LOAD =================
    private void loadFeedback() {
        StringBuilder sb = new StringBuilder();

        for (String line : FileHandler.read("feedback.txt")) {
            String[] d = line.split(",", 3);

            if (d.length == 3 && d[0].equals(username)) {
                sb.append("To ").append(d[1])
                        .append(": ").append(d[2])
                        .append("\n\n");
            }
        }

        feedbackArea.setText(
                sb.length() == 0
                        ? "No feedback for your account yet."
                        : sb.toString()
        );

        feedbackArea.setCaretPosition(0);
    }
}