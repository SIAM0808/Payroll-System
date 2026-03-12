package components;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.*;

public class makePayment extends JFrame {
    // Configure your database connection here
    private static final String DB_URL = "jdbc:mysql://localhost:3306/payroll?serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "565656";

    // Table schema (execute once in MySQL):
    // CREATE TABLE makePayment (
    //   month VARCHAR(20) PRIMARY KEY,
    //   payment_status VARCHAR(10) NOT NULL
    // );

    private final String[] months = {
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
    };
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JComboBox<String> monthCombo;

    public makePayment() {
        setTitle("Payroll System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(640, 420);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        setVisible(true);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // Top: Project title
        JLabel title = new JLabel("Payroll System", SwingConstants.CENTER);
        title.setOpaque(true);
        title.setBackground(new Color(30, 144, 255));
        title.setForeground(Color.white);
        title.setFont(new Font("SansSerif", Font.BOLD, 26));
        title.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        add(title, BorderLayout.NORTH);

        // Center: Table with months and payment status
        String[] cols = {"Month", "Payment Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setFillsViewportHeight(true);
        table.setRowHeight(28);
        JScrollPane sp = new JScrollPane(table);
        add(sp, BorderLayout.CENTER);

        // Bottom: controls
        JPanel bottom = new JPanel(new GridBagLayout());
        bottom.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        monthCombo = new JComboBox<>(months);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        bottom.add(monthCombo, gbc);

        JButton payBtn = new JButton("Make Payment");
        styleButton(payBtn, new Color(34, 139, 34));
        payBtn.addActionListener(this::onMakePayment);
        gbc.gridx = 1;
        gbc.weightx = 0.0;
        bottom.add(payBtn, gbc);

        JButton refreshBtn = new JButton("Refresh");
        styleButton(refreshBtn, new Color(70, 130, 180));
        refreshBtn.addActionListener(e -> loadFromDatabase());
        gbc.gridx = 2;
        bottom.add(refreshBtn, gbc);

        add(bottom, BorderLayout.SOUTH);

        // Load JDBC driver and initial data
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException ex) {
            JOptionPane.showMessageDialog(this, "MySQL JDBC driver not found.", "Driver Error", JOptionPane.ERROR_MESSAGE);
        }
        loadFromDatabase();
    }

    private void styleButton(JButton btn, Color bg) {
        btn.setBackground(bg);
        btn.setForeground(Color.white);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
    }

    private void loadFromDatabase() {
        SwingUtilities.invokeLater(() -> {
            tableModel.setRowCount(0);
            try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
                String selectSql = "SELECT payment_status FROM makePayment WHERE month = ?";
                String insertSql = "INSERT INTO makePayment(month, payment_status) VALUES(?, 'Unpaid')";

                try (PreparedStatement psSelect = conn.prepareStatement(selectSql);
                     PreparedStatement psInsert = conn.prepareStatement(insertSql)) {

                    for (String month : months) {
                        psSelect.setString(1, month);
                        try (ResultSet rs = psSelect.executeQuery()) {
                            if (rs.next()) {
                                String status = rs.getString(1);
                                tableModel.addRow(new Object[]{month, status});
                            } else {
                                // Insert missing month as Unpaid
                                psInsert.setString(1, month);
                                psInsert.executeUpdate();
                                tableModel.addRow(new Object[]{month, "Unpaid"});
                            }
                        }
                    }
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "DB Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    private String getStatusFromDB(String month) {
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement ps = conn.prepareStatement("SELECT payment_status FROM makePayment WHERE month = ?")) {
            ps.setString(1, month);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString(1);
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "DB Error", JOptionPane.ERROR_MESSAGE);
        }
        return "Unpaid";
    }

    private void updateStatusInDB(String month, String status) throws SQLException {
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement ps = conn.prepareStatement("UPDATE makePayment SET payment_status = ? WHERE month = ?")) {
            ps.setString(1, status);
            ps.setString(2, month);
            int rows = ps.executeUpdate();

            if (rows == 0) {
                // Insert if row doesn't exist
                try (PreparedStatement psInsert = conn.prepareStatement("INSERT INTO makePayment(month, payment_status) VALUES(?, ?)")) {
                    psInsert.setString(1, month);
                    psInsert.setString(2, status);
                    psInsert.executeUpdate();
                }
            }
        }
    }

    private void onMakePayment(ActionEvent e) {
        int idx = monthCombo.getSelectedIndex();
        String selectedMonth = months[idx];

        // Re-check rules from database
        String currentStatus = getStatusFromDB(selectedMonth);

        // Rule 1: cannot pay same month twice
        if ("Paid".equalsIgnoreCase(currentStatus)) {
            JOptionPane.showMessageDialog(this,
                    "Cannot make payment: " + selectedMonth + " is already paid.",
                    "Payment Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Rule 2: previous month must be paid (January has no previous)
        if (idx > 0) {
            String prevMonth = months[idx - 1];
            String prevStatus = getStatusFromDB(prevMonth);
            if (!"Paid".equalsIgnoreCase(prevStatus)) {
                JOptionPane.showMessageDialog(this,
                        "Cannot make payment for " + selectedMonth + ".\nPrevious month (" + prevMonth + ") is not paid yet.",
                        "Payment Rule Violation", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        // All rules passed -> update database and refresh UI
        try {
            updateStatusInDB(selectedMonth, "Paid");
            loadFromDatabase();
            JOptionPane.showMessageDialog(this,
                    "Payment recorded for " + selectedMonth + " (applies to all employees).",
                    "Payment Successful", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Failed to update payment: " + ex.getMessage(), "DB Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        new makePayment();
    }
}
