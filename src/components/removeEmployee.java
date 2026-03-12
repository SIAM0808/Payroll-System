// java
package components;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.*;

public class removeEmployee extends JFrame {
    private final JTextField tfEmpId = new JTextField(12);
    private final JButton btnRemove = new JButton("Remove");
    private final JButton btnCancel = new JButton("Cancel");
    private Connection conn;

    public removeEmployee() {
        this(null);
    }

    // Optional constructor if caller can provide a Connection
    public removeEmployee(Connection connection) {
        this.conn = connection;
        initUI();
        if (this.conn == null) {
            tryCreateDefaultConnection();
        }
    }

    private void initUI() {
        setTitle("Remove Employee");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0;
        gbc.gridy = 0;
        add(new JLabel("Emp ID:"), gbc);

        gbc.gridx = 1;
        add(tfEmpId, gbc);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.add(btnRemove);
        buttons.add(btnCancel);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.EAST;
        add(buttons, gbc);

        btnRemove.addActionListener(this::onRemove);
        btnCancel.addActionListener(e -> dispose());

        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void tryCreateDefaultConnection() {
        SwingWorker<Void, Void> w = new SwingWorker<>() {
            @Override
            protected Void doInBackground() {
                try {
                    Class.forName("com.mysql.cj.jdbc.Driver");
                } catch (ClassNotFoundException ignored) {
                }
                try {
                    conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/payroll", "root", "565656");
                } catch (SQLException ex) {
                    SwingUtilities.invokeLater(() ->
                            JOptionPane.showMessageDialog(removeEmployee.this,
                                    "Could not open default DB connection:\n" + ex.getMessage(),
                                    "DB Error", JOptionPane.ERROR_MESSAGE));
                }
                return null;
            }
        };
        w.execute();
    }

    private void onRemove(ActionEvent ev) {
        String empIdText = tfEmpId.getText().trim();
        if (empIdText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter Emp ID.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete employee with Emp ID = " + empIdText + " from all records?\nThis cannot be undone.",
                "Confirm remove", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;

        btnRemove.setEnabled(false);

        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            String message = null;

            @Override
            protected Void doInBackground() {
                if (conn == null) {
                    message = "No database connection available.";
                    return null;
                }

                // Use transaction to delete from all tables
                String[] tables = {"teachers", "staff", "officers"};
                try {
                    conn.setAutoCommit(false);
                    int totalDeleted = 0;
                    for (String t : tables) {
                        String sql = "DELETE FROM " + t + " WHERE emp_id = ?";
                        try (PreparedStatement pst = conn.prepareStatement(sql)) {
                            // try integer first, else set string
                            try {
                                pst.setInt(1, Integer.parseInt(empIdText));
                            } catch (NumberFormatException nfe) {
                                pst.setString(1, empIdText);
                            }
                            int cnt = pst.executeUpdate();
                            totalDeleted += cnt;
                        }
                    }
                    conn.commit();
                    message = "Removed records: " + totalDeleted;
                } catch (SQLException ex) {
                    try { if (conn != null) conn.rollback(); } catch (SQLException ignored) {}
                    message = "Error removing employee:\n" + ex.getMessage();
                } finally {
                    try { if (conn != null) conn.setAutoCommit(true); } catch (SQLException ignored) {}
                }
                return null;
            }

            @Override
            protected void done() {
                btnRemove.setEnabled(true);
                JOptionPane.showMessageDialog(removeEmployee.this, message,
                        message != null && message.startsWith("Removed") ? "Success" : "Result",
                        message != null && message.startsWith("Removed") ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);
                if (message != null && message.startsWith("Removed")) {
                    tfEmpId.setText("");
                }
            }
        };
        worker.execute();
    }
}
