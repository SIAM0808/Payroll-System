package components;

import javax.swing.*;

public class addEmployee extends JFrame {
    addEmployee(){
        // Show role selection dialog
        String selectedRole = showRoleDialog();
        if (selectedRole != null) {
            System.out.println("Selected role: " + selectedRole);

            // Open the appropriate FORM based on role
            if(selectedRole.equals("Teacher")){
                new TeacherForm();  // Open TeacherForm, not teacher
            } else if(selectedRole.equals("Staff")){
                new StaffForm();    // Open StaffForm, not staff
            } else if(selectedRole.equals("Officer")){
                new OfficerForm();  // Open OfficerForm, not officer
            }
        }
    }

    private String showRoleDialog() {
        String[] roles = {"Teacher", "Staff", "Officer"};
        JComboBox<String> comboBox = new JComboBox<>(roles);

        int result = JOptionPane.showConfirmDialog(
                this,
                comboBox,
                "Select Employee Role",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (result == JOptionPane.OK_OPTION) {
            return (String) comboBox.getSelectedItem();
        }
        return null; // user cancelled
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(addEmployee::new);
    }
}
