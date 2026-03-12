package components;

import javax.swing.*;
import java.awt.*;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class paymentRecipt extends JDialog {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/payroll?serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "565656";

    private int empId;
    private String selectedMonth;
    private JTextArea receiptArea;

    // Salary components
    private String empName = "";
    private String empType = "";
    private String paymentStatus = "Not Paid";
    private double basicSalary = 0.0;
    private double houseRentAllowance = 0.0;
    private double transportAllowance = 0.0;
    private double medicalAllowance = 0.0;
    private double providentFund = 0.0;
    private double tax = 0.0;
    private double insurance = 0.0;
    private double loanRepayment = 0.0;
    private double salaryAdvance = 0.0;
    private double grossSalary = 0.0;
    private double totalDeductions = 0.0;
    private double netSalary = 0.0;

    private static final String[] MONTHS = {
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
    };

    public paymentRecipt(Window parent, int empId, String month) {
        super(parent, "Payment Receipt", Dialog.ModalityType.APPLICATION_MODAL);
        this.empId = empId;
        this.selectedMonth = month;
        setSize(550, 750);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));

        loadEmployeeData();
        checkPaymentStatus();

        // Header
        JLabel header = new JLabel("PAYMENT RECEIPT", SwingConstants.CENTER);
        header.setFont(new Font("SansSerif", Font.BOLD, 24));
        header.setOpaque(true);
        header.setBackground(new Color(30, 144, 255));
        header.setForeground(Color.white);
        header.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10));
        add(header, BorderLayout.NORTH);

        receiptArea = new JTextArea();
        receiptArea.setEditable(false);
        receiptArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        receiptArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        generateReceiptText();

        JScrollPane scrollPane = new JScrollPane(receiptArea);
        add(scrollPane, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));

        JButton downloadBtn = new JButton("Download Receipt");
        styleButton(downloadBtn, new Color(34, 139, 34));
        downloadBtn.addActionListener(e -> downloadReceipt());
        bottomPanel.add(downloadBtn);

        JButton closeBtn = new JButton("Close");
        styleButton(closeBtn, new Color(220, 53, 69));
        closeBtn.addActionListener(e -> dispose());
        bottomPanel.add(closeBtn);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void checkPaymentStatus() {
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
            String sql = "SELECT payment_status FROM makePayment WHERE month = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
//                ps.setInt(1, empId);
                ps.setString(1, selectedMonth);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        paymentStatus = rs.getString("payment_status");
                    } else {
                        paymentStatus = "Not Paid";
                    }
                }
            }
        } catch (SQLException ex) {
            paymentStatus = "Unknown";
        }
    }

    private void loadEmployeeData() {
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
            if (findTeacher(conn)) return;
            if (findOfficer(conn)) return;
            if (findStaff(conn)) return;
            empName = "Employee Not Found";
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Database error: " + ex.getMessage(),
                    "DB Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean findTeacher(Connection conn) throws SQLException {
        String empSql = "SELECT name FROM teachers WHERE emp_id = ?";
        String salarySql = "SELECT basic_salary, house_rent_allowance, medical_allowance, " +
                "transport_allowance, provident_fund, tax, insurance, loan_repayment, " +
                "salary_advance, gross_salary, total_deductions, net_salary " +
                "FROM teacher_salary WHERE emp_id = ?";
        return findEmployee(conn, empSql, salarySql, "Teacher");
    }

    private boolean findOfficer(Connection conn) throws SQLException {
        String empSql = "SELECT name FROM officers WHERE emp_id = ?";
        String salarySql = "SELECT basic_salary, house_rent_allowance, medical_allowance, " +
                "transport_allowance, provident_fund, tax, insurance, loan_repayment, " +
                "salary_advance, gross_salary, total_deductions, net_salary " +
                "FROM officer_salary WHERE emp_id = ?";
        return findEmployee(conn, empSql, salarySql, "Officer");
    }

    private boolean findStaff(Connection conn) throws SQLException {
        String empSql = "SELECT name FROM staff WHERE emp_id = ?";
        String salarySql = "SELECT basic_salary, house_rent_allowance, medical_allowance, " +
                "transport_allowance, provident_fund, tax, insurance, loan_repayment, " +
                "salary_advance, gross_salary, total_deductions, net_salary " +
                "FROM staff_salary WHERE emp_id = ?";
        return findEmployee(conn, empSql, salarySql, "Staff");
    }

    private boolean findEmployee(Connection conn, String empSql, String salarySql, String type) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(empSql)) {
            ps.setInt(1, empId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    empName = rs.getString("name");
                    empType = type;
                    loadSalaryData(conn, salarySql);
                    return true;
                }
            }
        }
        return false;
    }

    private void loadSalaryData(Connection conn, String sql) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, empId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    basicSalary = rs.getDouble("basic_salary");
                    houseRentAllowance = rs.getDouble("house_rent_allowance");
                    medicalAllowance = rs.getDouble("medical_allowance");
                    transportAllowance = rs.getDouble("transport_allowance");
                    providentFund = rs.getDouble("provident_fund");
                    tax = rs.getDouble("tax");
                    insurance = rs.getDouble("insurance");
                    loanRepayment = rs.getDouble("loan_repayment");
                    salaryAdvance = rs.getDouble("salary_advance");
                    grossSalary = rs.getDouble("gross_salary");
                    totalDeductions = rs.getDouble("total_deductions");
                    netSalary = rs.getDouble("net_salary");
                }
            }
        }
    }

    private void generateReceiptText() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        StringBuilder sb = new StringBuilder();
        sb.append("═══════════════════════════════════════════════════\n");
        sb.append("              PAYROLL SYSTEM RECEIPT              \n");
        sb.append("═══════════════════════════════════════════════════\n\n");
        sb.append(String.format("Receipt Date:   %s\n", timestamp));
        sb.append(String.format("Salary Month:   %s\n", selectedMonth));
        sb.append(String.format("Employee ID:    %d\n", empId));
        sb.append(String.format("Employee Name:  %s\n", empName));
        sb.append(String.format("Employee Type:  %s\n", empType));
        sb.append(String.format("Payment Status: %s\n\n", paymentStatus));

        if (!"Paid".equalsIgnoreCase(paymentStatus)) {
            sb.append("───────────────────────────────────────────────────\n");
            sb.append("⚠️  WARNING: Payment for this month is NOT completed!\n");
            sb.append("───────────────────────────────────────────────────\n\n");
        }

        sb.append("───────────────────────────────────────────────────\n");
        sb.append("SALARY COMPONENTS\n");
        sb.append("───────────────────────────────────────────────────\n\n");

        sb.append("ALLOWANCES:\n");
        sb.append(String.format("  Basic Salary          : ৳%,10.2f\n", basicSalary));
        sb.append(String.format("  House Rent Allowance  : ৳%,10.2f\n", houseRentAllowance));
        sb.append(String.format("  Medical Allowance     : ৳%,10.2f\n", medicalAllowance));
        sb.append(String.format("  Transport Allowance   : ৳%,10.2f\n", transportAllowance));
        sb.append(String.format("  %-22s: ৳%,10.2f\n\n", "Gross Salary", grossSalary));

        sb.append("DEDUCTIONS:\n");
        sb.append(String.format("  Provident Fund        : ৳%,10.2f\n", providentFund));
        sb.append(String.format("  Tax                   : ৳%,10.2f\n", tax));
        sb.append(String.format("  Insurance             : ৳%,10.2f\n", insurance));
        sb.append(String.format("  Loan Repayment        : ৳%,10.2f\n", loanRepayment));
        sb.append(String.format("  Salary Advance        : ৳%,10.2f\n", salaryAdvance));
        sb.append(String.format("  %-22s: ৳%,10.2f\n\n", "Total Deductions", totalDeductions));

        sb.append("═══════════════════════════════════════════════════\n");
        sb.append(String.format("NET SALARY                : ৳%,10.2f\n", netSalary));
        sb.append("═══════════════════════════════════════════════════\n\n");

        receiptArea.setText(sb.toString());
    }

    private void downloadReceipt() {
        if (!"Paid".equalsIgnoreCase(paymentStatus)) {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Payment for " + selectedMonth + " is not completed.\nDo you still want to download?",
                    "Payment Not Completed",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);
            if (confirm != JOptionPane.YES_OPTION) return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save Receipt");
        fileChooser.setSelectedFile(new java.io.File("Receipt_" + empId + "_" + selectedMonth + ".txt"));

        int userSelection = fileChooser.showSaveDialog(this);

        if (userSelection == JFileChooser.APPROVE_OPTION) {
            try (FileWriter writer = new FileWriter(fileChooser.getSelectedFile())) {
                writer.write(receiptArea.getText());
                JOptionPane.showMessageDialog(this,
                        "Receipt downloaded successfully!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this,
                        "Error saving file: " + ex.getMessage(),
                        "File Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void styleButton(JButton btn, Color bg) {
        btn.setBackground(bg);
        btn.setForeground(Color.white);
        btn.setFocusPainted(false);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
    }

    public static void showReceipt(Window parent) {
        JPanel inputPanel = new JPanel(new GridLayout(2, 2, 10, 10));

        JTextField empIdField = new JTextField();
        JComboBox<String> monthCombo = new JComboBox<>(MONTHS);

        inputPanel.add(new JLabel("Employee ID:"));
        inputPanel.add(empIdField);
        inputPanel.add(new JLabel("Month:"));
        inputPanel.add(monthCombo);

        int result = JOptionPane.showConfirmDialog(parent, inputPanel,
                "Employee Payment Receipt", JOptionPane.OK_CANCEL_OPTION);

        if (result == JOptionPane.OK_OPTION) {
            String empIdText = empIdField.getText().trim();
            String month = (String) monthCombo.getSelectedItem();

            if (empIdText.isEmpty()) {
                JOptionPane.showMessageDialog(parent, "Please enter Employee ID.",
                        "Invalid Input", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                int empId = Integer.parseInt(empIdText);
                paymentRecipt dialog = new paymentRecipt(parent, empId, month);
                dialog.setVisible(true);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(parent,
                        "Please enter a valid numeric Employee ID.",
                        "Invalid Input", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> showReceipt(null));
    }
}
