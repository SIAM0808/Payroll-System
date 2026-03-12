package components;

public class employee {
    // Basic Info (common)
    private int empId;
    private String name;
    private int age;
    private String designation;
    private String permanentAddress;

    // Salary Info (common)
    private double basicSalary;
    private double houseRentAllowance;
    private double medicalAllowance;
    private double transportAllowance;
    private double providentFund;
    private double tax;
    private double insurance;

    // Getters
    public int getEmpId() { return empId; }
    public String getName() { return name; }
    public int getAge() { return age; }
    public String getDesignation() { return designation; }
    public String getPermanentAddress() { return permanentAddress; }
    public double getBasicSalary() { return basicSalary; }
    public double getHouseRentAllowance() { return houseRentAllowance; }
    public double getMedicalAllowance() { return medicalAllowance; }
    public double getTransportAllowance() { return transportAllowance; }
    public double getProvidentFund() { return providentFund; }
    public double getTax() { return tax; }
    public double getInsurance() { return insurance; }

    // Setters
    public void setEmpId(int empId) { this.empId = empId; }
    public void setName(String name) { this.name = name; }
    public void setAge(int age) { this.age = age; }
    public void setDesignation(String designation) { this.designation = designation; }
    public void setPermanentAddress(String permanentAddress) { this.permanentAddress = permanentAddress; }
    public void setBasicSalary(double basicSalary) { this.basicSalary = basicSalary; }
    public void setHouseRentAllowance(double houseRentAllowance) { this.houseRentAllowance = houseRentAllowance; }
    public void setMedicalAllowance(double medicalAllowance) { this.medicalAllowance = medicalAllowance; }
    public void setTransportAllowance(double transportAllowance) { this.transportAllowance = transportAllowance; }
    public void setProvidentFund(double providentFund) { this.providentFund = providentFund; }
    public void setTax(double tax) { this.tax = tax; }
    public void setInsurance(double insurance) { this.insurance = insurance; }

    // Salary calculation (inherited by all)
    public double calculateTotalSalary() {
        double totalAllowances = houseRentAllowance + medicalAllowance + transportAllowance;
        double totalDeductions = providentFund + tax + insurance;
        return basicSalary + totalAllowances - totalDeductions;
    }

    public double getTotalAllowances() {
        return houseRentAllowance + medicalAllowance + transportAllowance;
    }

    public double getTotalDeductions() {
        return providentFund + tax + insurance;
    }
}
