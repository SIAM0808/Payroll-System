package components;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Home extends JFrame implements ActionListener {
    JButton b1, b2, b3, b4, b5, b6;
    JLabel l1;
    private Connection conn;

    public Home() {
        // initialize DB connection
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/payroll",
                    "root",
                    "565656");
        } catch (ClassNotFoundException | SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database connection failed:\n" + ex.getMessage(),
                    "DB Error", JOptionPane.ERROR_MESSAGE);
            conn = null; // allow UI to open even if DB is unavailable
        }

        setTitle("Payroll Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Use BorderLayout for the frame so center area grows/shrinks with window
        getContentPane().setLayout(new BorderLayout(8, 8));

        // Top toolbar panel — FlowLayout (left) so buttons reposition automatically
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        top.setBackground(new Color(27, 191, 182));




        // create buttons and set preferred sizes for consistent look
        Dimension btnSize = new Dimension(160, 40);

        b1 = new JButton("Add Employee");
        b1.setPreferredSize(btnSize);
        styleButton(b1);
        top.add(b1);
        b1.addActionListener(this);

        b2 = new JButton("View Employees");
        b2.setPreferredSize(btnSize);
        styleButton(b2);
        top.add(b2);
        b2.addActionListener(this);

        b3 = new JButton("Make Payment");
        b3.setPreferredSize(btnSize);
        styleButton(b3);
        top.add(b3);
        b3.addActionListener(this);

        b4 = new JButton("Remove Employee");
        b4.setPreferredSize(btnSize);
        styleButton(b4);
        top.add(b4);
        b4.addActionListener(this);

        b5 = new JButton("View Payment Details");
        b5.setPreferredSize(new Dimension(200, 40));
        styleButton(b5);
        top.add(b5);
        b5.addActionListener(this);

        b6 = new JButton("Payment Receipt");
        b6.setPreferredSize(btnSize);
        styleButton(b6);
        top.add(b6);
        b6.addActionListener(this);

        // add top panel to NORTH so it stays at top and other content fills center
        getContentPane().add(top, BorderLayout.NORTH);

        // center panel placeholder (useful to add main content later)
        JPanel center = new JPanel(new BorderLayout());
        getContentPane().add(center, BorderLayout.CENTER);

        // open maximized so it takes full screen; components reflow because of layout managers
        setExtendedState(getExtendedState() | JFrame.MAXIMIZED_BOTH);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void styleButton(JButton b) {
        b.setBackground(Color.BLACK);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Home::new);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == b1) {
            new addEmployee(); // keep as-is (or pass conn if addEmployee supports it)
        } else if (e.getSource() == b2) {
            if (conn == null) {
                JOptionPane.showMessageDialog(this, "No database connection available.", "DB Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            JFrame frame = new JFrame("View Employees");
            frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            frame.setSize(1100, 700);
            frame.setLocationRelativeTo(this);
            frame.getContentPane().add(new viewEmployee(conn));
            frame.setVisible(true);
        } else if (e.getSource() == b3) {
            new makePayment();
        } else if (e.getSource() == b4) {
            // pass connection if your removeEmployee has a constructor that accepts it
            try {
                // try to pass connection if available
                new removeEmployee(conn);
            } catch (NoSuchMethodError | Exception ex) {
                // fallback if class has only default constructor
                new removeEmployee();
            }
        } else if (e.getSource() == b5) {
            new viewPaymentDetails();
        } else if (e.getSource() == b6) {
            paymentRecipt.showReceipt(this);
        }
    }
}
