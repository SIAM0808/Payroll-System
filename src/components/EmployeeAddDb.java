package components;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.Date;

public class EmployeeAddDb {
    private connection conn;

    public EmployeeAddDb() {
        conn = new connection();
    }

    // Check if Employee ID already exists across all employee tables
    public boolean isEmployeeIdExists(int empId) {
        try {
            // Check in teachers table
            String sql1 = "SELECT emp_id FROM teachers WHERE emp_id = ?";
            PreparedStatement pst1 = conn.connection.prepareStatement(sql1);
            pst1.setInt(1, empId);
            ResultSet rs1 = pst1.executeQuery();
            if (rs1.next()) {
                return true;
            }

            // Check in staff table
            String sql2 = "SELECT emp_id FROM staff WHERE emp_id = ?";
            PreparedStatement pst2 = conn.connection.prepareStatement(sql2);
            pst2.setInt(1, empId);
            ResultSet rs2 = pst2.executeQuery();
            if (rs2.next()) {
                return true;
            }

            // Check in officers table
            String sql3 = "SELECT emp_id FROM officers WHERE emp_id = ?";
            PreparedStatement pst3 = conn.connection.prepareStatement(sql3);
            pst3.setInt(1, empId);
            ResultSet rs3 = pst3.executeQuery();
            if (rs3.next()) {
                return true;
            }

            return false;

        } catch (Exception e) {
            System.err.println("Error checking Employee ID:");
            e.printStackTrace();
            return false;
        }
    }


    // Helper method to convert date format from dd/MM/yyyy to yyyy-MM-dd
    private String convertDateFormat(String dateStr) {
        try {
            if (dateStr == null || dateStr.trim().isEmpty()) {
                return null;
            }
            SimpleDateFormat inputFormat = new SimpleDateFormat("dd/MM/yyyy");
            SimpleDateFormat outputFormat = new SimpleDateFormat("yyyy-MM-dd");
            Date parsedDate = inputFormat.parse(dateStr);
            return outputFormat.format(parsedDate);
        } catch (Exception e) {
            System.err.println("Error converting date: " + dateStr);
            e.printStackTrace();
            return dateStr;
        }
    }

    public boolean addTeacher(Teacher teacher) {
        try {
            // Check if Employee ID already exists
            if (isEmployeeIdExists(teacher.getEmpId())) {
                System.err.println("Employee ID " + teacher.getEmpId() + " already exists!");
                return false;
            }

            String formattedJoiningDate = convertDateFormat(teacher.getJoiningDate());

            // Insert into teachers table (basic info)
            String sql1 = "INSERT INTO teachers (emp_id, name, age, designation, faculty, department, " +
                    "email, permanent_address, present_address, joining_date) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement pst1 = conn.connection.prepareStatement(sql1);
            pst1.setInt(1, teacher.getEmpId());
            pst1.setString(2, teacher.getName());
            pst1.setInt(3, teacher.getAge());
            pst1.setString(4, teacher.getDesignation());
            pst1.setString(5, teacher.getFaculty());
            pst1.setString(6, teacher.getDepartment());
            pst1.setString(7, teacher.getEmail());
            pst1.setString(8, teacher.getPermanentAddress());
            pst1.setString(9, teacher.getPresentAddress());
            pst1.setString(10, formattedJoiningDate);

            int rows1 = pst1.executeUpdate();
            System.out.println("Rows inserted in teachers: " + rows1);

            // Insert into teacher_salary table (salary info)
            String sql2 = "INSERT INTO teacher_salary (emp_id, basic_salary, house_rent_allowance, " +
                    "medical_allowance, transport_allowance, provident_fund, tax, insurance, " +
                    "loan_repayment, salary_advance) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement pst2 = conn.connection.prepareStatement(sql2);
            pst2.setInt(1, teacher.getEmpId());
            pst2.setDouble(2, teacher.getBasicSalary());
            pst2.setDouble(3, teacher.getHouseRentAllowance());
            pst2.setDouble(4, teacher.getMedicalAllowance());
            pst2.setDouble(5, teacher.getTransportAllowance());
            pst2.setDouble(6, teacher.getProvidentFund());
            pst2.setDouble(7, teacher.getTax());
            pst2.setDouble(8, teacher.getInsurance());
            pst2.setDouble(9, teacher.getLoanRepayment());
            pst2.setDouble(10, teacher.getSalaryAdvance());

            int rows2 = pst2.executeUpdate();
            System.out.println("Rows inserted in teacher_salary: " + rows2);

            return true;
        } catch (Exception e) {
            System.err.println("Error adding teacher:");
            e.printStackTrace();
            return false;
        }
    }


    public boolean addStaff(Staff staff) {
        try {
            // Check if Employee ID already exists
            if (isEmployeeIdExists(staff.getEmpId())) {
                System.err.println("Employee ID " + staff.getEmpId() + " already exists!");
                return false;
            }

            String formattedJoiningDate = convertDateFormat(staff.getJoiningDate());

            // Insert into staff table (basic info)
            String sql1 = "INSERT INTO staff (emp_id, name, age, designation, faculty, office_location, " +
                    "email, permanent_address, present_address, joining_date) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement pst1 = conn.connection.prepareStatement(sql1);
            pst1.setInt(1, staff.getEmpId());
            pst1.setString(2, staff.getName());
            pst1.setInt(3, staff.getAge());
            pst1.setString(4, staff.getDesignation());
            pst1.setString(5, staff.getFaculty());
            pst1.setString(6, staff.getOfficeLocation());
            pst1.setString(7, staff.getEmail());
            pst1.setString(8, staff.getPermanentAddress());
            pst1.setString(9, staff.getPresentAddress());
            pst1.setString(10, formattedJoiningDate);

            int rows1 = pst1.executeUpdate();
            System.out.println("Rows inserted in staff: " + rows1);

            // Insert into staff_salary table (salary info)
            String sql2 = "INSERT INTO staff_salary (emp_id, basic_salary, house_rent_allowance, " +
                    "medical_allowance, transport_allowance, provident_fund, tax, insurance, " +
                    "loan_repayment, salary_advance) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement pst2 = conn.connection.prepareStatement(sql2);
            pst2.setInt(1, staff.getEmpId());
            pst2.setDouble(2, staff.getBasicSalary());
            pst2.setDouble(3, staff.getHouseRentAllowance());
            pst2.setDouble(4, staff.getMedicalAllowance());
            pst2.setDouble(5, staff.getTransportAllowance());
            pst2.setDouble(6, staff.getProvidentFund());
            pst2.setDouble(7, staff.getTax());
            pst2.setDouble(8, staff.getInsurance());
            pst2.setDouble(9, staff.getLoanRepayment());
            pst2.setDouble(10, staff.getSalaryAdvance());

            int rows2 = pst2.executeUpdate();
            System.out.println("Rows inserted in staff_salary: " + rows2);

            return true;
        } catch (Exception e) {
            System.err.println("Error adding staff:");
            e.printStackTrace();
            return false;
        }
    }


    public boolean addOfficer(Officer officer) {
        try {
            // Check if Employee ID already exists
            if (isEmployeeIdExists(officer.getEmpId())) {
                System.err.println("Employee ID " + officer.getEmpId() + " already exists!");
                return false;
            }

            String formattedJoiningDate = convertDateFormat(officer.getJoiningDate());

            // Insert into officers table (basic info)
            String sql1 = "INSERT INTO officers (emp_id, name, age, designation, faculty, department, " +
                    "email, permanent_address, present_address, joining_date) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement pst1 = conn.connection.prepareStatement(sql1);
            pst1.setInt(1, officer.getEmpId());
            pst1.setString(2, officer.getName());
            pst1.setInt(3, officer.getAge());
            pst1.setString(4, officer.getDesignation());
            pst1.setString(5, officer.getFaculty());
            pst1.setString(6, officer.getDepartment());
            pst1.setString(7, officer.getEmail());
            pst1.setString(8, officer.getPermanentAddress());
            pst1.setString(9, officer.getPresentAddress());
            pst1.setString(10, formattedJoiningDate);

            int rows1 = pst1.executeUpdate();
            System.out.println("Rows inserted in officers: " + rows1);

            // Insert into officer_salary table (salary info)
            String sql2 = "INSERT INTO officer_salary (emp_id, basic_salary, house_rent_allowance, " +
                    "medical_allowance, transport_allowance, provident_fund, tax, insurance, " +
                    "loan_repayment, salary_advance) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement pst2 = conn.connection.prepareStatement(sql2);
            pst2.setInt(1, officer.getEmpId());
            pst2.setDouble(2, officer.getBasicSalary());
            pst2.setDouble(3, officer.getHouseRentAllowance());
            pst2.setDouble(4, officer.getMedicalAllowance());
            pst2.setDouble(5, officer.getTransportAllowance());
            pst2.setDouble(6, officer.getProvidentFund());
            pst2.setDouble(7, officer.getTax());
            pst2.setDouble(8, officer.getInsurance());
            pst2.setDouble(9, officer.getLoanRepayment());
            pst2.setDouble(10, officer.getSalaryAdvance());

            int rows2 = pst2.executeUpdate();
            System.out.println("Rows inserted in officer_salary: " + rows2);

            return true;
        } catch (Exception e) {
            System.err.println("Error adding officer:");
            e.printStackTrace();
            return false;
        }
    }

}
