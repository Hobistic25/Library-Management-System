package app.ui;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

import common.database.DatabaseConnection;
import common.security.PasswordUtil;
import model.User;
import model.Student;
import model.Librarian;
public class LoginFrame extends JFrame {

    public LoginFrame() {
        setTitle("Library Management System");
        setSize(600,550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
         JPanel panel = new JPanel(new BorderLayout(0, 10));
         panel.setBorder(new EmptyBorder(15, 70, 15, 70));
         panel.setBackground(new Color(240, 244, 248));
         ImageIcon originalIcon = new ImageIcon("images/bbau.png");
         int newWidth = 50;
         int newHeight = 60;
         Image scaledImage = originalIcon.getImage().getScaledInstance(
         newWidth, newHeight, Image.SCALE_SMOOTH
     );
    ImageIcon logoIcon = new ImageIcon(scaledImage);
    JLabel logoLabel = new JLabel(logoIcon);
    logoLabel.setAlignmentX(JLabel.CENTER_ALIGNMENT);
    logoLabel.setHorizontalAlignment(JLabel.CENTER);
         logoLabel.setPreferredSize(new java.awt.Dimension(50, 50));
         logoLabel.setHorizontalTextPosition(JLabel.CENTER);
         JLabel universityName = new JLabel(
        "Babasaheb Bhimrao Ambedkar University",
        JLabel.CENTER
    );
      universityName.setFont(new Font("Arial", Font.BOLD, 18));
     universityName.setForeground(new Color(25, 55, 95));
      
          JLabel heading = new JLabel(
            "Library Management System",
            JLabel.CENTER
        );
        heading.setFont(new Font("Arial", Font.BOLD, 16));
        heading.setForeground(new Color(45, 90, 140));
        JPanel headerPanel = new JPanel(new GridLayout(3, 1, 0, 8));
        JPanel logoPanel = new JPanel(new BorderLayout());
        logoPanel.setOpaque(false);
        logoPanel.add(logoLabel, BorderLayout.CENTER);
        headerPanel.add(logoPanel);
        headerPanel.add(universityName);
        headerPanel.add(heading);
        logoPanel.setBorder(
        javax.swing.BorderFactory.createEmptyBorder(35, 0, 0, 0)
     );
        JLabel roleLabel = new JLabel("Login as:");
        String[] roles = {"Student", "Librarian/Admin"};
        JComboBox<String> roleBox = new JComboBox<>(roles);

        JLabel usernameLabel = new JLabel("Student ID / Username:");
        JTextField usernameField = new JTextField();

        JLabel passwordLabel = new JLabel("Password:");
        JPasswordField passwordField = new JPasswordField();

        JButton loginButton = new JButton("Login");
        loginButton.setFont(new Font("Arial", Font.BOLD, 16));
        loginButton.setBackground(new Color(25, 55, 95));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFocusPainted(false);
        JPanel loginPanel = new JPanel(new GridLayout(0, 1, 10, 8));
        loginPanel.setOpaque(false);
        
loginButton.addActionListener(e -> {
    String loginInput = usernameField.getText().trim();
    String password = new String(passwordField.getPassword());

    String selectedRole = roleBox.getSelectedItem().toString();
    String requiredRole = selectedRole.equals("Librarian/Admin")
            ? "ADMIN" : "STUDENT";

    if (loginInput.isEmpty() || password.isEmpty()) {
        JOptionPane.showMessageDialog(
                this,
                "Please enter your username or Student ID and password."
        );
        return;
    }

    String sql;

    if (requiredRole.equals("STUDENT")) {
        sql = "SELECT user_id, student_id, username, password_hash, role " +
              "FROM users " +
              "WHERE (username = ? OR CAST(student_id AS CHAR) = ?) " +
              "AND role = 'STUDENT'";
    } else {
        sql = "SELECT user_id, student_id, username, password_hash, role " +
              "FROM users WHERE username = ? AND role = 'ADMIN'";
    }

    try (Connection connection = DatabaseConnection.getConnection();
         PreparedStatement statement = connection.prepareStatement(sql)) {

        statement.setString(1, loginInput);

        if (requiredRole.equals("STUDENT")) {
            statement.setString(2, loginInput);
        }

        try (ResultSet result = statement.executeQuery()) {
            if (result.next()) {
                String storedHash = result.getString("password_hash");
                String actualRole = result.getString("role");

                if (PasswordUtil.verifyPassword(password, storedHash)) {

                    
User loggedInUser;

int userId = result.getInt("user_id");
String username = result.getString("username");

if (actualRole.equals("STUDENT")) {

    int studentId = result.getInt("student_id");

    if (result.wasNull()) {
        JOptionPane.showMessageDialog(
                this,
                "This student account has no linked student ID.",
                "Login Failed",
                JOptionPane.ERROR_MESSAGE
        );
        return;
    }

    loggedInUser = new Student(
            userId, username, studentId, 0
    );

} else {

    loggedInUser = new Librarian(
            userId, username
    );
}

DashboardFrame dashboard =
        new DashboardFrame(loggedInUser);


                    dashboard.setVisible(true);
                    dispose();

                } else {
                    showLoginError();
                }

            } else {
                showLoginError();
            }
        }

    } catch (Exception ex) {
        JOptionPane.showMessageDialog(
                this,
                "Unable to complete login: " + ex.getMessage(),
                "Login Error",
                JOptionPane.ERROR_MESSAGE
        );
        ex.printStackTrace();
    }
});

loginPanel.add(roleLabel);
loginPanel.add(roleBox);
loginPanel.add(usernameLabel);
loginPanel.add(usernameField);
loginPanel.add(passwordLabel);
loginPanel.add(passwordField);
loginPanel.add(loginButton);

panel.add(headerPanel, BorderLayout.NORTH);
JPanel loginWrapper = new JPanel(new BorderLayout());
loginWrapper.setOpaque(false);
loginWrapper.setBorder(
    new EmptyBorder(0, 35, 0, 35)
);

loginWrapper.add(loginPanel, BorderLayout.CENTER);
panel.add(loginWrapper, BorderLayout.CENTER);

    add(panel);
 }
     public static void main(String[] args) {
        LoginFrame frame = new LoginFrame();
        frame.setVisible(true);
   }
   private void showLoginError() {
    JOptionPane.showMessageDialog(
            this,
            "Incorrect username, Student ID, password, or role.",
            "Login Failed",
            JOptionPane.ERROR_MESSAGE
    );
}
}