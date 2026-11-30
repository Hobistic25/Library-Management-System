
package student;

import app.ui.LoginFrame;
import common.database.DatabaseConnection;
import common.security.PasswordUtil;
import java.awt.*;
import java.sql.*;
import java.util.Arrays;
import javax.swing.*;

public class StudentRegistrationFrame extends JFrame {

    private Runnable onRegistrationSuccess;
    private JTextField nameField;
    private JTextField emailField;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;

    public StudentRegistrationFrame() {
    this(null);
}

public StudentRegistrationFrame(Runnable onRegistrationSuccess) {

    this.onRegistrationSuccess = onRegistrationSuccess;
        setTitle("BBAU Library - Student Registration");
        setSize(500, 550);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel(new GridLayout(0, 1, 8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(25, 45, 25, 45));
        panel.setBackground(new Color(240, 244, 248));

        JLabel title = new JLabel("Create Student Account", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        panel.add(title);

        panel.add(new JLabel("Full Name:"));
        nameField = new JTextField();
        panel.add(nameField);

        panel.add(new JLabel("Email:"));
        emailField = new JTextField();
        panel.add(emailField);

        panel.add(new JLabel("Choose Username:"));
        usernameField = new JTextField();
        panel.add(usernameField);

        panel.add(new JLabel("Create Password:"));
        passwordField = new JPasswordField();
        panel.add(passwordField);

        panel.add(new JLabel("Confirm Password:"));
        confirmPasswordField = new JPasswordField();
        panel.add(confirmPasswordField);

        JButton registerButton = new JButton("Register");
        registerButton.addActionListener(e -> registerStudent());
        panel.add(registerButton);

        JButton backButton = new JButton("Back to Student Login");
        backButton.addActionListener(e -> {
            dispose();

if (onRegistrationSuccess != null) {
    onRegistrationSuccess.run();
} else {
    new LoginFrame().setVisible(true);
}
        });
        panel.add(backButton);

        add(panel);
    }

    private void registerStudent() {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String username = usernameField.getText().trim();

        char[] passwordChars = passwordField.getPassword();
        char[] confirmChars = confirmPasswordField.getPassword();

        if (name.isEmpty() || email.isEmpty() || username.isEmpty()
                || passwordChars.length == 0 || confirmChars.length == 0) {
            JOptionPane.showMessageDialog(this,
                    "Please fill in every field.");
            Arrays.fill(passwordChars, '\0');
            Arrays.fill(confirmChars, '\0');
            return;
        }

        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a valid email address.");
            Arrays.fill(passwordChars, '\0');
            Arrays.fill(confirmChars, '\0');
            return;
        }

        if (passwordChars.length < 8) {
            JOptionPane.showMessageDialog(this,
                    "Password must contain at least 8 characters.");
            Arrays.fill(passwordChars, '\0');
            Arrays.fill(confirmChars, '\0');
            return;
        }

        if (!Arrays.equals(passwordChars, confirmChars)) {
            JOptionPane.showMessageDialog(this,
                    "Passwords do not match.");
            Arrays.fill(passwordChars, '\0');
            Arrays.fill(confirmChars, '\0');
            return;
        }

        String password = new String(passwordChars);
        Arrays.fill(passwordChars, '\0');
        Arrays.fill(confirmChars, '\0');

        String studentSql =
                "INSERT INTO students (full_name, email, registration_date) " +
                "VALUES (?, ?, CURDATE())";

        String userSql =
                "INSERT INTO users (student_id, username, password_hash, role) " +
                "VALUES (?, ?, ?, 'STUDENT')";

        try (Connection con = DatabaseConnection.getConnection()) {
            con.setAutoCommit(false);

            try {
                int studentId;

                try (PreparedStatement ps = con.prepareStatement(
                        studentSql, Statement.RETURN_GENERATED_KEYS)) {

                    ps.setString(1, name);
                    ps.setString(2, email);
                    ps.executeUpdate();

                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException(
                                    "Could not generate student ID.");
                        }
                        studentId = keys.getInt(1);
                    }
                }

                String passwordHash = PasswordUtil.hashPassword(password);

                try (PreparedStatement ps = con.prepareStatement(userSql)) {
                    ps.setInt(1, studentId);
                    ps.setString(2, username);
                    ps.setString(3, passwordHash);
                    ps.executeUpdate();
                }

                con.commit();

                JOptionPane.showMessageDialog(this,
                        "Registration successful!\n\n" +
                        "Your Student ID is: " + studentId +
                        "\nYour username is: " + username +
                        "\nPlease remember your Student ID and username.");

                dispose();
                new LoginFrame().setVisible(true);

            } catch (Exception ex) {
                con.rollback();

                String message = ex.getMessage() == null
                        ? "Unknown error" : ex.getMessage();

                if (message.toLowerCase().contains("duplicate")) {
                    message = "That username or another unique value " +
                            "already exists. Please try different details.";
                }

                JOptionPane.showMessageDialog(this,
                        "Registration failed: " + message,
                        "Registration Error",
                        JOptionPane.ERROR_MESSAGE);
            } finally {
                con.setAutoCommit(true);
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Database connection failed: " + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
