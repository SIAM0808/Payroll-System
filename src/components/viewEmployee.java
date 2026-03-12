package components;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class viewEmployee extends JPanel {
    private final Connection conn;
    private final JComboBox<String> cbFaculty = new JComboBox<>();
    private final JComboBox<String> cbDepartment = new JComboBox<>();
    private final JComboBox<String> cbType = new JComboBox<>();
    private final JComboBox<String> cbEmpId = new JComboBox<>();
    private final JTextField tfSearch = new JTextField(20);
    private final JButton btnSearch = new JButton("Search");
    private final JButton btnReset = new JButton("Reset");
    private final JTable table = new JTable();
    private final DefaultTableModel model = new DefaultTableModel();

    private static final String[] DEFAULT_FACULTIES = {
            "Faculty of Engineering and Technology",
            "Faculty of Biological Science and Technology",
            "Faculty of Applied Science and Technology",
            "Faculty of Health Science",
            "Faculty of Arts and Social Science",
            "Faculty of Science",
            "Faculty of Business Studies",
            "Faculty of Veterinary Medicine"
    };

    private static final String[] DEFAULT_DEPARTMENTS = {
            "CSE","IPE","PME","ChE","EEE","BME","TE","MB","BMB","GEBT","PHY","CHEM","MATH"
    };

    private static final String[] DEFAULT_TYPES = {
            "Teacher", "Staff", "Officer"
    };

    public viewEmployee(Connection connection) {
        this.conn = connection;
        setLayout(new BorderLayout(8, 8));
        initUI();
        loadFilterOptions();
        loadTableData(null, null, null, null, null);
    }

    private void initUI() {
        JPanel top = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.gridy = 0;
        gbc.gridx = 0;

        cbFaculty.setPreferredSize(new Dimension(260, 26));
        cbDepartment.setPreferredSize(new Dimension(140, 26));
        cbType.setPreferredSize(new Dimension(120, 26));
        cbEmpId.setPreferredSize(new Dimension(100, 26));
        tfSearch.setPreferredSize(new Dimension(220, 26));
        btnSearch.setPreferredSize(new Dimension(90, 26));
        btnReset.setPreferredSize(new Dimension(80, 26));

        cbFaculty.addItem("All");
        cbDepartment.addItem("All");
        cbType.addItem("All");
        cbEmpId.addItem("All");

        top.add(new JLabel("Faculty:"), gbc);
        gbc.gridx++;
        top.add(cbFaculty, gbc);

        gbc.gridx++;
        top.add(new JLabel("Department:"), gbc);
        gbc.gridx++;
        top.add(cbDepartment, gbc);

        gbc.gridx++;
        top.add(new JLabel("Type:"), gbc);
        gbc.gridx++;
        top.add(cbType, gbc);

        gbc.gridx++;
        top.add(new JLabel("Emp ID:"), gbc);
        gbc.gridx++;
        top.add(cbEmpId, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        top.add(new JLabel("Name/Keyword:"), gbc);
        gbc.gridx++;
        top.add(tfSearch, gbc);
        gbc.gridx++;
        top.add(btnSearch, gbc);
        gbc.gridx++;
        top.add(btnReset, gbc);

        add(top, BorderLayout.NORTH);

        model.setColumnIdentifiers(new String[] {
                "Emp ID", "Name", "Age", "Designation", "Faculty", "Department/Location",
                "Email", "Permanent Address", "Present Address", "Joining Date", "Type"
        });
        table.setModel(model);
        table.setAutoCreateRowSorter(true);
        table.setFillsViewportHeight(true);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setPreferredSize(new Dimension(1000, 500));
        add(scroll, BorderLayout.CENTER);

        btnSearch.addActionListener(e -> onSearch());
        btnReset.addActionListener(e -> onReset());
        tfSearch.addActionListener(e -> onSearch());
    }

    private void onSearch() {
        String faculty = (String) cbFaculty.getSelectedItem();
        String department = (String) cbDepartment.getSelectedItem();
        String type = (String) cbType.getSelectedItem();
        String empId = (String) cbEmpId.getSelectedItem();
        String keyword = tfSearch.getText().trim();
        if ("All".equals(faculty)) faculty = null;
        if ("All".equals(department)) department = null;
        if ("All".equals(type)) type = null;
        if ("All".equals(empId)) empId = null;
        loadTableData(faculty, department, type, empId, keyword.isEmpty() ? null : keyword);
    }

    private void onReset() {
        cbFaculty.setSelectedItem("All");
        cbDepartment.setSelectedItem("All");
        cbType.setSelectedItem("All");
        cbEmpId.setSelectedItem("All");
        tfSearch.setText("");
        loadTableData(null, null, null, null, null);
    }

    private void loadFilterOptions() {
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            List<String> faculties = new ArrayList<>();
            List<String> departments = new ArrayList<>();
            List<String> empIds = new ArrayList<>();

            @Override
            protected Void doInBackground() {
                String facultySql = "SELECT DISTINCT faculty FROM (" +
                        "SELECT faculty FROM teachers UNION SELECT faculty FROM staff UNION SELECT faculty FROM officers" +
                        ") AS u WHERE faculty IS NOT NULL ORDER BY faculty";
                String deptSql = "SELECT DISTINCT dept FROM (" +
                        "SELECT department AS dept FROM teachers UNION " +
                        "SELECT office_location AS dept FROM staff UNION " +
                        "SELECT department AS dept FROM officers" +
                        ") AS u WHERE dept IS NOT NULL ORDER BY dept";
                String empSql = "SELECT DISTINCT emp_id FROM (" +
                        "SELECT emp_id FROM teachers UNION SELECT emp_id FROM staff UNION SELECT emp_id FROM officers" +
                        ") AS u ORDER BY emp_id";

                try (Statement st = conn.createStatement()) {
                    ResultSet rs1 = st.executeQuery(facultySql);
                    while (rs1.next()) faculties.add(rs1.getString(1));

                    ResultSet rs2 = st.executeQuery(deptSql);
                    while (rs2.next()) departments.add(rs2.getString(1));

                    ResultSet rs3 = st.executeQuery(empSql);
                    while (rs3.next()) empIds.add(String.valueOf(rs3.getInt(1)));
                } catch (SQLException ex) {
                    SwingUtilities.invokeLater(() ->
                            JOptionPane.showMessageDialog(viewEmployee.this, "Error loading filters:\n" + ex.getMessage(),
                                    "DB Error", JOptionPane.ERROR_MESSAGE));
                }
                return null;
            }

            @Override
            protected void done() {
                Set<String> facSet = new LinkedHashSet<>();
                for (String f : DEFAULT_FACULTIES) facSet.add(f.trim());
                for (String f : faculties) if (f != null && !f.trim().isEmpty()) facSet.add(f.trim());

                cbFaculty.removeAllItems();
                cbFaculty.addItem("All");
                for (String f : facSet) cbFaculty.addItem(f);

                Set<String> depSet = new LinkedHashSet<>();
                for (String d : DEFAULT_DEPARTMENTS) depSet.add(d.trim());
                for (String d : departments) if (d != null && !d.trim().isEmpty()) depSet.add(d.trim());

                cbDepartment.removeAllItems();
                cbDepartment.addItem("All");
                for (String d : depSet) cbDepartment.addItem(d);

                cbType.removeAllItems();
                cbType.addItem("All");
                for (String t : DEFAULT_TYPES) cbType.addItem(t);

                cbEmpId.removeAllItems();
                cbEmpId.addItem("All");
                for (String id : empIds) cbEmpId.addItem(id);
            }
        };
        worker.execute();
    }

    private void loadTableData(String facultyFilter, String deptFilter, String typeFilter, String empIdFilter, String keyword) {
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            List<Object[]> rows = new ArrayList<>();

            @Override
            protected Void doInBackground() {
                String union = ""
                        + "SELECT emp_id, name, age, designation, faculty, department, email, permanent_address, present_address, joining_date, 'Teacher' AS type FROM teachers "
                        + "UNION ALL "
                        + "SELECT emp_id, name, age, designation, faculty, office_location AS department, email, permanent_address, present_address, joining_date, 'Staff' AS type FROM staff "
                        + "UNION ALL "
                        + "SELECT emp_id, name, age, designation, faculty, department, email, permanent_address, present_address, joining_date, 'Officer' AS type FROM officers";

                StringBuilder sql = new StringBuilder("SELECT * FROM (").append(union).append(") AS all_emp WHERE 1=1");
                List<Object> params = new ArrayList<>();

                if (facultyFilter != null) {
                    sql.append(" AND faculty = ?");
                    params.add(facultyFilter);
                }
                if (deptFilter != null) {
                    sql.append(" AND department = ?");
                    params.add(deptFilter);
                }
                if (typeFilter != null) {
                    sql.append(" AND type = ?");
                    params.add(typeFilter);
                }
                if (empIdFilter != null) {
                    sql.append(" AND emp_id = ?");
                    try {
                        params.add(Integer.parseInt(empIdFilter));
                    } catch (NumberFormatException nfe) {
                        params.add(empIdFilter);
                    }
                }
                if (keyword != null && !keyword.isEmpty()) {
                    sql.append(" AND (LOWER(name) LIKE ? OR LOWER(email) LIKE ? OR LOWER(permanent_address) LIKE ? OR LOWER(present_address) LIKE ? OR LOWER(designation) LIKE ? OR LOWER(faculty) LIKE ? OR LOWER(department) LIKE ?)");
                    String like = "%" + keyword.toLowerCase() + "%";
                    for (int i = 0; i < 7; i++) params.add(like);
                }
                sql.append(" ORDER BY emp_id");

                try (PreparedStatement pst = conn.prepareStatement(sql.toString())) {
                    for (int i = 0; i < params.size(); i++) {
                        pst.setObject(i + 1, params.get(i));
                    }
                    ResultSet rs = pst.executeQuery();
                    while (rs.next()) {
                        Object[] row = new Object[11];
                        row[0] = rs.getObject("emp_id");
                        row[1] = rs.getString("name");
                        row[2] = rs.getObject("age");
                        row[3] = rs.getString("designation");
                        row[4] = rs.getString("faculty");
                        row[5] = rs.getString("department");
                        row[6] = rs.getString("email");
                        row[7] = rs.getString("permanent_address");
                        row[8] = rs.getString("present_address");
                        row[9] = rs.getString("joining_date");
                        row[10] = rs.getString("type");
                        rows.add(row);
                    }
                } catch (SQLException ex) {
                    SwingUtilities.invokeLater(() ->
                            JOptionPane.showMessageDialog(viewEmployee.this, "Error loading employees:\n" + ex.getMessage(),
                                    "DB Error", JOptionPane.ERROR_MESSAGE));
                }
                return null;
            }

            @Override
            protected void done() {
                model.setRowCount(0);
                for (Object[] r : rows) model.addRow(r);
                for (int c = 0; c < table.getColumnCount(); c++) {
                    int width = 100;
                    if (c == 1) width = 180;
                    if (c == 7 || c == 8) width = 250;
                    table.getColumnModel().getColumn(c).setPreferredWidth(width);
                }
            }
        };
        worker.execute();
    }
}
