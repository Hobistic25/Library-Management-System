package student;

import java.awt.*;
import java.sql.*;
import java.util.Arrays;
import javax.swing.*;

import common.database.DatabaseConnection;
import common.security.PasswordUtil;

public class StudentLoginFrame extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;

    public StudentLoginFrame() {
        setTitle("BBAU Library - Student Login");
        setSize(450, 350);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel(new GridLayout(0, 1, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 45, 30, 45));
        panel.setBackground(new Color(240, 244, 248));

        JLabel title = new JLabel("Student Login", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        panel.add(title);

        panel.add(new JLabel("Student ID / Username:"));
        usernameField = new JTextField();
        panel.add(usernameField);

        panel.add(new JLabel("Password:"));
        passwordField = new JPasswordField();
        panel.add(passwordField);

        JButton loginButton = new JButton("Login");
        loginButton.addActionListener(e -> loginStudent());
        panel.add(loginButton);


        add(panel);
    }

    private void loginStudent() {
        String loginInput = usernameField.getText().trim();
        char[] passwordChars = passwordField.getPassword();

        if (loginInput.isEmpty() || passwordChars.length == 0) {
            JOptionPane.showMessageDialog(this,
                    "Enter your Student ID or username and password.");
            Arrays.fill(passwordChars, '\0');
            return;
        }

        String password = new String(passwordChars);
        Arrays.fill(passwordChars, '\0');

        String sql =
                "SELECT student_id, password_hash FROM users " +
                "WHERE (username = ? OR CAST(student_id AS CHAR) = ?) " +
                "AND role = 'STUDENT'";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, loginInput);
            ps.setString(2, loginInput);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    showLoginError();
                    return;
                }

                String storedHash = rs.getString("password_hash");

                // PasswordUtil.verifyPassword may throw a general Exception.
                boolean validPassword =
                        PasswordUtil.verifyPassword(password, storedHash);

                if (!validPassword) {
                    showLoginError();
                    return;
                }

                int studentId = rs.getInt("student_id");

                if (rs.wasNull()) {
                    JOptionPane.showMessageDialog(this,
                            "This account has no linked student record.");
                    return;
                }

                JOptionPane.showMessageDialog(this,
                        "Student login successful!\nStudent ID: " + studentId);

                // The student dashboard will be connected here later.
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Unable to complete student login: " + ex.getMessage(),
                    "Login Error",
                    JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }

    private void showLoginError() {
        JOptionPane.showMessageDialog(this,
                "Incorrect Student ID, username, or password.",
                "Login Failed",
                JOptionPane.ERROR_MESSAGE);
    }
}
