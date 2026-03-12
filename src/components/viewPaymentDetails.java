package components;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class viewPaymentDetails extends JFrame {
    private JTable table;
    private DefaultTableModel tableModel;
    private JComboBox<String> facultyCombo, departmentCombo, empTypeCombo, totalFilterCombo;
    private JLabel totalSalaryLabel;
    private Connection conn;

    private static final String[] FACULTIES = {
            "All",
            "Faculty of Engineering and Technology",
            "Faculty of Biological Science and Technology",
            "Faculty of Applied Science and Technology",
            "Faculty of Health Science",
            "Faculty of Arts and Social Science",
            "Faculty of Science",
            "Faculty of Business Studies",
            "Faculty of Veterinary Medicine"
    };

    private static final String[] DEPARTMENTS = {
            "All", "CSE", "IPE", "PME", "ChE", "EEE", "BME", "TE",
            "MB", "BMB", "GEBT", "PHY", "CHEM", "MATH"
    };

    public viewPaymentDetails() {
        setTitle("View Payment Details");
        setSize(1100, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        connectDatabase();
        initComponents();
        loadData();
        setVisible(true);
    }

    private void connectDatabase() {
        try {
            conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/payroll", "root", "565656");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database connection failed: " + e.getMessage());
        }
    }

    private void initComponents() {
        // Filter Panel
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        filterPanel.setBorder(BorderFactory.createTitledBorder("Filters"));

        filterPanel.add(new JLabel("Employee Type:"));
        empTypeCombo = new JComboBox<>(new String[]{"All", "Teacher", "Officer", "Staff"});
        empTypeCombo.addActionListener(e -> loadData());
        filterPanel.add(empTypeCombo);

        filterPanel.add(new JLabel("Faculty:"));
        facultyCombo = new JComboBox<>(FACULTIES);
        facultyCombo.addActionListener(e -> loadData());
        filterPanel.add(facultyCombo);

        filterPanel.add(new JLabel("Department:"));
        departmentCombo = new JComboBox<>(DEPARTMENTS);
        departmentCombo.addActionListener(e -> loadData());
        filterPanel.add(departmentCombo);

        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> loadData());
        filterPanel.add(refreshBtn);

        add(filterPanel, BorderLayout.NORTH);

        // Table
        String[] columns = {"Emp ID", "Name", "Type", "Faculty", "Department", "Basic Salary",
                "Gross Salary", "Total Deductions", "Net Salary"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setRowHeight(25);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        // Bottom Panel - Total Salary with filter
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 15));
        bottomPanel.setBorder(BorderFactory.createEtchedBorder());

        bottomPanel.add(new JLabel("Show Total For:"));
        totalFilterCombo = new JComboBox<>(new String[]{
                "All Employees", "Selected Faculty Only", "Selected Department Only", "Current Filter"
        });
        totalFilterCombo.addActionListener(e -> updateTotalSalary());
        bottomPanel.add(totalFilterCombo);

        bottomPanel.add(new JLabel("Total Net Salary:"));
        totalSalaryLabel = new JLabel("৳ 0.00");
        totalSalaryLabel.setFont(new Font("Arial", Font.BOLD, 18));
        totalSalaryLabel.setForeground(new Color(0, 100, 0));
        bottomPanel.add(totalSalaryLabel);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void updateTotalSalary() {
        double totalSalary = 0;
        String totalFilter = (String) totalFilterCombo.getSelectedItem();
        String faculty = (String) facultyCombo.getSelectedItem();
        String department = (String) departmentCombo.getSelectedItem();
        String empType = (String) empTypeCombo.getSelectedItem();

        try {
            Statement stmt = conn.createStatement();
            String[] tables = {
                    "SELECT s.net_salary FROM teachers t JOIN teacher_salary s ON t.emp_id = s.emp_id",
                    "SELECT s.net_salary FROM officers o JOIN officer_salary s ON o.emp_id = s.emp_id",
                    "SELECT s.net_salary FROM staff st JOIN staff_salary s ON st.emp_id = s.emp_id"
            };
            String[] facultyCols = {"t.faculty", "o.faculty", "st.faculty"};
            String[] deptCols = {"t.department", "o.department", "st.office_location"};
            String[] empTypes = {"Teacher", "Officer", "Staff"};

            for (int i = 0; i < 3; i++) {
                // Skip if employee type filter doesn't match
                if (!"All".equals(empType) && !empTypes[i].equals(empType)) {
                    continue;
                }

                StringBuilder query = new StringBuilder(tables[i]);
                query.append(" WHERE 1=1");

                if ("Selected Faculty Only".equals(totalFilter) && !"All".equals(faculty)) {
                    query.append(" AND ").append(facultyCols[i]).append(" = '").append(faculty).append("'");
                } else if ("Selected Department Only".equals(totalFilter) && !"All".equals(department)) {
                    query.append(" AND ").append(deptCols[i]).append(" = '").append(department).append("'");
                } else if ("Current Filter".equals(totalFilter)) {
                    if (!"All".equals(faculty)) {
                        query.append(" AND ").append(facultyCols[i]).append(" = '").append(faculty).append("'");
                    }
                    if (!"All".equals(department)) {
                        query.append(" AND ").append(deptCols[i]).append(" = '").append(department).append("'");
                    }
                }

                ResultSet rs = stmt.executeQuery(query.toString());
                while (rs.next()) {
                    totalSalary += rs.getDouble("net_salary");
                }
            }

            totalSalaryLabel.setText(String.format("৳ %.2f", totalSalary));

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void loadData() {
        tableModel.setRowCount(0);

        String faculty = (String) facultyCombo.getSelectedItem();
        String department = (String) departmentCombo.getSelectedItem();
        String empType = (String) empTypeCombo.getSelectedItem();

        try {
            Statement stmt = conn.createStatement();

            // Load Teachers
            if ("All".equals(empType) || "Teacher".equals(empType)) {
                StringBuilder query = new StringBuilder(
                        "SELECT t.emp_id, t.name, 'Teacher' as emp_type, t.faculty, t.department, " +
                                "s.basic_salary, s.gross_salary, s.total_deductions, s.net_salary " +
                                "FROM teachers t JOIN teacher_salary s ON t.emp_id = s.emp_id WHERE 1=1"
                );
                if (!"All".equals(faculty)) {
                    query.append(" AND t.faculty = '").append(faculty).append("'");
                }
                if (!"All".equals(department)) {
                    query.append(" AND t.department = '").append(department).append("'");
                }
                executeAndAddRows(stmt, query.toString());
            }

            // Load Officers
            if ("All".equals(empType) || "Officer".equals(empType)) {
                StringBuilder query = new StringBuilder(
                        "SELECT o.emp_id, o.name, 'Officer' as emp_type, o.faculty, o.department, " +
                                "s.basic_salary, s.gross_salary, s.total_deductions, s.net_salary " +
                                "FROM officers o JOIN officer_salary s ON o.emp_id = s.emp_id WHERE 1=1"
                );
                if (!"All".equals(faculty)) {
                    query.append(" AND o.faculty = '").append(faculty).append("'");
                }
                if (!"All".equals(department)) {
                    query.append(" AND o.department = '").append(department).append("'");
                }
                executeAndAddRows(stmt, query.toString());
            }

            // Load Staff
            if ("All".equals(empType) || "Staff".equals(empType)) {
                StringBuilder query = new StringBuilder(
                        "SELECT st.emp_id, st.name, 'Staff' as emp_type, st.faculty, st.office_location as department, " +
                                "s.basic_salary, s.gross_salary, s.total_deductions, s.net_salary " +
                                "FROM staff st JOIN staff_salary s ON st.emp_id = s.emp_id WHERE 1=1"
                );
                if (!"All".equals(faculty)) {
                    query.append(" AND st.faculty = '").append(faculty).append("'");
                }
                if (!"All".equals(department)) {
                    query.append(" AND st.office_location = '").append(department).append("'");
                }
                executeAndAddRows(stmt, query.toString());
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading data: " + e.getMessage());
        }

        updateTotalSalary();
    }

    private void executeAndAddRows(Statement stmt, String query) throws SQLException {
        ResultSet rs = stmt.executeQuery(query);
        while (rs.next()) {
            tableModel.addRow(new Object[]{
                    rs.getInt("emp_id"),
                    rs.getString("name"),
                    rs.getString("emp_type"),
                    rs.getString("faculty"),
                    rs.getString("department"),
                    String.format("%.2f", rs.getDouble("basic_salary")),
                    String.format("%.2f", rs.getDouble("gross_salary")),
                    String.format("%.2f", rs.getDouble("total_deductions")),
                    String.format("%.2f", rs.getDouble("net_salary"))
            });
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(viewPaymentDetails::new);
    }
}
