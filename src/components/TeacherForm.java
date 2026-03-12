package components;

import javax.swing.*;
import javax.swing.text.MaskFormatter;
import java.awt.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class TeacherForm extends JFrame {
    private Teacher teacherObj;
    private JComboBox<String> cbFaculty;
    private JComboBox<String> cbDepartment;

    private JTextField tfName, tfAge, tfEmpId, tfDesignation;
    private JTextField tfPermanentAddress, tfPresentAddress, tfEmail;
    private JFormattedTextField tfJoiningDate;
    private JTextField tfBasicSalary, tfHRA, tfMedical, tfTransport;
    private JTextField tfPF, tfTax, tfInsurance, tfLoanRepayment, tfSalaryAdvance;

    private final String[] faculties = {
            "Faculty of Engineering and Technology",
            "Faculty of Biological Science and Technology",
            "Faculty of Applied Science and Technology",
            "Faculty of Health Science",
            "Faculty of Arts and Social Science",
            "Faculty of Science",
            "Faculty of Business Studies",
            "Faculty of Veterinary Medicine"
    };

    private final String[] departments = {
            "CSE", "IPE", "PME", "ChE", "EEE", "BME", "TE",
            "MB", "BMB", "GEBT", "PHY", "CHEM", "MATH"
    };

    public TeacherForm() {
        teacherObj = new Teacher();

        setTitle("Add Teacher Details");
        setSize(900, 800);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(null);
        setLocationRelativeTo(null);
        getContentPane().setBackground(Color.WHITE);

        createHeader();
        createForm();
        createButtons();

        setVisible(true);
    }

    private void createHeader() {
        JLabel heading = new JLabel("Teacher Information Form");
        heading.setBounds(250, 20, 400, 40);
        heading.setFont(new Font("Arial", Font.BOLD, 28));
        heading.setForeground(new Color(27, 191, 182));
        add(heading);
    }

    private void createForm() {
        int labelX = 50, fieldX = 250, width = 200, height = 30;
        int labelX2 = 500, fieldX2 = 650;
        int y = 80, gap = 45;

        JLabel lblBasicInfo = new JLabel("Basic Information");
        lblBasicInfo.setBounds(labelX, y, 200, 25);
        lblBasicInfo.setFont(new Font("Arial", Font.BOLD, 16));
        add(lblBasicInfo);
        y += 35;

        tfEmpId = addLabelAndField("Employee ID:", y, labelX, fieldX, width, height);
        y += gap;
        tfName = addLabelAndField("Name:", y, labelX, fieldX, width, height);
        y += gap;
        tfAge = addLabelAndField("Age:", y, labelX, fieldX, width, height);
        y += gap;
        tfDesignation = addLabelAndField("Designation:", y, labelX, fieldX, width, height);
        tfDesignation.setText("Teacher");
        tfDesignation.setEditable(false);
        y += gap;
        cbFaculty = addLabelAndComboBox("Faculty:", y, labelX, fieldX, width, height, faculties);
        y += gap;
        cbDepartment = addLabelAndComboBox("Department:", y, labelX, fieldX, width, height, departments);
        y += gap;

        y = 115;
        JLabel lblContact = new JLabel("Contact & Dates");
        lblContact.setBounds(labelX2, y, 200, 25);
        lblContact.setFont(new Font("Arial", Font.BOLD, 16));
        add(lblContact);
        y += 35;

        tfEmail = addLabelAndField("Email:", y, labelX2, fieldX2, width, height);
        y += gap;
        tfPermanentAddress = addLabelAndField("Permanent Address:", y, labelX2, fieldX2, width, height);
        y += gap;
        tfPresentAddress = addLabelAndField("Present Address:", y, labelX2, fieldX2, width, height);
        y += gap;
        tfJoiningDate = addDateField("Joining Date:", y, labelX2, fieldX2, width, height);
        tfJoiningDate.setEditable(false);
        y += gap;

        y = 400;
        JLabel lblAllowances = new JLabel("Allowances");
        lblAllowances.setBounds(labelX, y, 200, 25);
        lblAllowances.setFont(new Font("Arial", Font.BOLD, 16));
        add(lblAllowances);
        y += 35;

        tfBasicSalary = addLabelAndField("Basic Salary:", y, labelX, fieldX, width, height);
        y += gap;
        tfHRA = addLabelAndField("House Rent Allowance:", y, labelX, fieldX, width, height);
        y += gap;
        tfMedical = addLabelAndField("Medical Allowance:", y, labelX, fieldX, width, height);
        y += gap;
        tfTransport = addLabelAndField("Transport Allowance:", y, labelX, fieldX, width, height);

        y = 400;
        JLabel lblDeductions = new JLabel("Deductions");
        lblDeductions.setBounds(labelX2, y, 200, 25);
        lblDeductions.setFont(new Font("Arial", Font.BOLD, 16));
        add(lblDeductions);
        y += 35;

        tfPF = addLabelAndField("Provident Fund:", y, labelX2, fieldX2, width, height);
        y += gap;
        tfTax = addLabelAndField("Tax:", y, labelX2, fieldX2, width, height);
        y += gap;
        tfInsurance = addLabelAndField("Insurance:", y, labelX2, fieldX2, width, height);
        y += gap;
        tfLoanRepayment = addLabelAndField("Loan Repayment:", y, labelX2, fieldX2, width, height);
        y += gap;
        tfSalaryAdvance = addLabelAndField("Salary Advance:", y, labelX2, fieldX2, width, height);
    }

    private JTextField addLabelAndField(String labelText, int y, int labelX, int fieldX, int width, int height) {
        JLabel label = new JLabel(labelText);
        label.setBounds(labelX, y, 180, height);
        label.setFont(new Font("Arial", Font.PLAIN, 14));
        add(label);

        JTextField textField = new JTextField();
        textField.setBounds(fieldX, y, width, height);
        textField.setFont(new Font("Arial", Font.PLAIN, 13));
        add(textField);
        return textField;
    }

    private JComboBox<String> addLabelAndComboBox(String labelText, int y, int labelX, int fieldX,
                                                  int width, int height, String[] items) {
        JLabel label = new JLabel(labelText);
        label.setBounds(labelX, y, 180, height);
        label.setFont(new Font("Arial", Font.PLAIN, 14));
        add(label);

        JComboBox<String> comboBox = new JComboBox<>(items);
        comboBox.setBounds(fieldX, y, width, height);
        comboBox.setFont(new Font("Arial", Font.PLAIN, 13));
        comboBox.setBackground(Color.WHITE);
        add(comboBox);
        return comboBox;
    }

    private JFormattedTextField addDateField(String labelText, int y, int labelX, int fieldX, int width, int height) {
        JLabel label = new JLabel(labelText);
        label.setBounds(labelX, y, 180, height);
        label.setFont(new Font("Arial", Font.PLAIN, 14));
        add(label);

        JFormattedTextField dateField = null;
        try {
            MaskFormatter dateMask = new MaskFormatter("##/##/####");
            dateMask.setPlaceholderCharacter('_');
            dateField = new JFormattedTextField(dateMask);
            dateField.setBounds(fieldX, y, width, height);
            dateField.setFont(new Font("Arial", Font.PLAIN, 13));

            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
            dateField.setText(sdf.format(new Date()));

            add(dateField);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return dateField;
    }

    private void createButtons() {
        JButton btnSubmit = new JButton("Submit");
        btnSubmit.setBounds(320, 710, 120, 40);
        btnSubmit.setBackground(new Color(27, 191, 182));
        btnSubmit.setForeground(Color.WHITE);
        btnSubmit.setFont(new Font("Arial", Font.BOLD, 14));
        btnSubmit.addActionListener(e -> submitTeacher());
        add(btnSubmit);

        JButton btnCancel = new JButton("Cancel");
        btnCancel.setBounds(460, 710, 120, 40);
        btnCancel.setBackground(new Color(220, 53, 69));
        btnCancel.setForeground(Color.WHITE);
        btnCancel.setFont(new Font("Arial", Font.BOLD, 14));
        btnCancel.addActionListener(e -> dispose());
        add(btnCancel);
    }

    private void submitTeacher() {
        try {
            int empId = Integer.parseInt(tfEmpId.getText().trim());

            EmployeeAddDb db = new EmployeeAddDb();
            if (db.isEmployeeIdExists(empId)) {
                JOptionPane.showMessageDialog(this,
                        "Employee ID " + empId + " already exists!\nPlease enter a unique Employee ID.",
                        "Duplicate Employee ID",
                        JOptionPane.ERROR_MESSAGE);
                tfEmpId.requestFocus();
                return;
            }

            teacherObj.setEmpId(empId);
            teacherObj.setName(tfName.getText());
            teacherObj.setAge(Integer.parseInt(tfAge.getText()));
            teacherObj.setDesignation(tfDesignation.getText());
            teacherObj.setPermanentAddress(tfPermanentAddress.getText());

            teacherObj.setFaculty((String) cbFaculty.getSelectedItem());
            teacherObj.setDepartment((String) cbDepartment.getSelectedItem());

            teacherObj.setPresentAddress(tfPresentAddress.getText());
            teacherObj.setJoiningDate(tfJoiningDate.getText());
            teacherObj.setEmail(tfEmail.getText());

            teacherObj.setBasicSalary(Double.parseDouble(tfBasicSalary.getText()));
            teacherObj.setHouseRentAllowance(Double.parseDouble(tfHRA.getText()));
            teacherObj.setMedicalAllowance(Double.parseDouble(tfMedical.getText()));
            teacherObj.setTransportAllowance(Double.parseDouble(tfTransport.getText()));

            teacherObj.setProvidentFund(Double.parseDouble(tfPF.getText()));
            teacherObj.setTax(Double.parseDouble(tfTax.getText()));
            teacherObj.setInsurance(Double.parseDouble(tfInsurance.getText()));
            teacherObj.setLoanRepayment(Double.parseDouble(tfLoanRepayment.getText()));
            teacherObj.setSalaryAdvance(Double.parseDouble(tfSalaryAdvance.getText()));

            boolean success = db.addTeacher(teacherObj);
            System.out.println("Success= " + success);

            if(success) {
                JOptionPane.showMessageDialog(this,
                        "Teacher details saved successfully!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Failed to save teacher details. Please try again.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Please enter valid numeric values!",
                    "Input Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
