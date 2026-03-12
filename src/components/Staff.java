package components;

public class Staff extends employee{

    private String email;

    private String presentAddress;
    private String joiningDate;
    private String designation;
    private String department;
    private String officeLocation;

    private double loanRepayment;
    private double salaryAdvance;
    private String faculty;



    // Getters and Setters
    public String getFaculty() { return faculty; }
    public void setFaculty(String faculty) { this.faculty = faculty; }


    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }



    public String getPresentAddress() { return presentAddress; }
    public void setPresentAddress(String presentAddress) { this.presentAddress = presentAddress; }

    public String getJoiningDate() { return joiningDate; }
    public void setJoiningDate(String joiningDate) { this.joiningDate = joiningDate; }



    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getOfficeLocation() { return officeLocation; }
    public void setOfficeLocation(String officeLocation) { this.officeLocation = officeLocation; }



    public double getLoanRepayment() { return loanRepayment; }
    public void setLoanRepayment(double loanRepayment) { this.loanRepayment = loanRepayment; }

    public double getSalaryAdvance() { return salaryAdvance; }
    public void setSalaryAdvance(double salaryAdvance) { this.salaryAdvance = salaryAdvance; }
}
