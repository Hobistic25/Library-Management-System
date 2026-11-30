
package librarian;

import common.database.DatabaseConnection;
import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import student.StudentRegistrationFrame;

public class ManageStudentsPanel extends JPanel {

    private JTable studentsTable;
    private DefaultTableModel studentsModel;
    private JTextField searchField;

    private JTable historyTable;
    private DefaultTableModel historyModel;

    public ManageStudentsPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(240, 244, 248));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        add(createTopPanel(), BorderLayout.NORTH);
        add(createStudentsPanel(), BorderLayout.CENTER);
        add(createHistoryPanel(), BorderLayout.SOUTH);

        loadStudents("");
    }

    private JPanel createTopPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setOpaque(false);

        JLabel title = new JLabel("Manage Students");
        title.setFont(new Font("SansSerif", Font.BOLD, 25));
        title.setForeground(new Color(35, 45, 65));

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.setOpaque(false);

        searchField = new JTextField(20);
        JButton searchButton = new JButton("Search");
        JButton showAllButton = new JButton("Show All");
        JButton registerButton = new JButton("Register Student");
        JButton historyButton = new JButton("View Loan History");
        JButton deleteButton = new JButton("Delete Selected");
        JButton refreshButton = new JButton("Refresh");
    

        registerButton.addActionListener(e -> {
    StudentRegistrationFrame frame =
            new StudentRegistrationFrame(
                    () -> loadStudents(searchField.getText().trim())
            );

    frame.setVisible(true);
});

        searchButton.addActionListener(e -> searchStudents());
        showAllButton.addActionListener(e -> {
            searchField.setText("");
            loadStudents("");
        });
        historyButton.addActionListener(e -> viewLoanHistory());
        deleteButton.addActionListener(e -> deleteStudent());
        refreshButton.addActionListener(e -> loadStudents(searchField.getText().trim()));

        searchPanel.add(new JLabel("Search by ID, name or email:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(registerButton);
        searchPanel.add(showAllButton);
        searchPanel.add(historyButton);
        searchPanel.add(deleteButton);
        searchPanel.add(refreshButton);

        panel.add(title, BorderLayout.NORTH);
        panel.add(searchPanel, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createStudentsPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createTitledBorder("Registered Students"));

        studentsModel = new DefaultTableModel(
                new String[]{"Student ID", "Full Name", "Email", "Registration Date"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        studentsTable = new JTable(studentsModel);
        studentsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        studentsTable.setRowHeight(25);
        studentsTable.setAutoCreateRowSorter(true);

        JScrollPane scrollPane = new JScrollPane(studentsTable);
        scrollPane.setPreferredSize(new Dimension(800, 220));
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createHistoryPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createTitledBorder("Selected Student's Loan History"));

        historyModel = new DefaultTableModel(
                new String[]{"Loan ID", "Book ID", "Book Title",
                        "Issue Date", "Due Date", "Return Date", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        historyTable = new JTable(historyModel);
        historyTable.setRowHeight(23);

        JScrollPane scrollPane = new JScrollPane(historyTable);
        scrollPane.setPreferredSize(new Dimension(800, 160));
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private void searchStudents() {
        loadStudents(searchField.getText().trim());
    }

    private void loadStudents(String search) {
        studentsModel.setRowCount(0);
        historyModel.setRowCount(0);

        String sql =
                "SELECT student_id, full_name, email, registration_date " +
                "FROM students " +
                "WHERE CAST(student_id AS CHAR) LIKE ? " +
                "OR full_name LIKE ? OR email LIKE ? " +
                "ORDER BY student_id";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            String pattern = "%" + search + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    studentsModel.addRow(new Object[]{
                            rs.getObject("student_id"),
                            rs.getString("full_name"),
                            rs.getString("email"),
                            rs.getDate("registration_date")
                    });
                }
            }

        } catch (SQLException ex) {
            showError("Could not load students: " + ex.getMessage());
        }
    }

    private void viewLoanHistory() {
        int selectedRow = studentsTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select a student first.");
            return;
        }

        // Convert the displayed row to the correct model row when sorting.
        int modelRow = studentsTable.convertRowIndexToModel(selectedRow);
        Object studentId = studentsModel.getValueAt(modelRow, 0);

        historyModel.setRowCount(0);

        String sql =
                "SELECT l.loan_id, l.book_id, b.title, " +
                "l.issue_date, l.due_date, l.return_date, l.status " +
                "FROM loans l " +
                "JOIN books b ON l.book_id = b.book_id " +
                "WHERE l.student_id = ? " +
                "ORDER BY l.issue_date DESC";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setObject(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    historyModel.addRow(new Object[]{
                            rs.getObject("loan_id"),
                            rs.getObject("book_id"),
                            rs.getString("title"),
                            rs.getDate("issue_date"),
                            rs.getDate("due_date"),
                            rs.getDate("return_date"),
                            rs.getString("status")
                    });
                }
            }

            if (historyModel.getRowCount() == 0) {
                JOptionPane.showMessageDialog(this,
                        "This student has no loan history.");
            }

        } catch (SQLException ex) {
            showError("Could not load loan history: " + ex.getMessage());
        }
    }

    private void deleteStudent() {
        int selectedRow = studentsTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select a student to delete.");
            return;
        }

        int modelRow = studentsTable.convertRowIndexToModel(selectedRow);
        Object studentId = studentsModel.getValueAt(modelRow, 0);
        String studentName = String.valueOf(
                studentsModel.getValueAt(modelRow, 1));

        int confirmation = JOptionPane.showConfirmDialog(
                this,
                "Delete student " + studentName + " (ID: " + studentId + ")?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirmation != JOptionPane.YES_OPTION) {
            return;
        }

        String historySql =
                "SELECT COUNT(*) FROM loans WHERE student_id = ?";

        String deleteSql =
                "DELETE FROM students WHERE student_id = ?";

        try (Connection con = DatabaseConnection.getConnection()) {
            con.setAutoCommit(false);

            try {
                // Lock the student record while checking and deleting it.
                String lockSql =
                        "SELECT student_id FROM students " +
                        "WHERE student_id = ? FOR UPDATE";

                try (PreparedStatement lockPs = con.prepareStatement(lockSql)) {
                    lockPs.setObject(1, studentId);

                    try (ResultSet rs = lockPs.executeQuery()) {
                        if (!rs.next()) {
                            con.rollback();
                            JOptionPane.showMessageDialog(this,
                                    "Student no longer exists.");
                            return;
                        }
                    }
                }

                try (PreparedStatement historyPs =
                             con.prepareStatement(historySql)) {
                    historyPs.setObject(1, studentId);

                    try (ResultSet rs = historyPs.executeQuery()) {
                        rs.next();

                        if (rs.getInt(1) > 0) {
                            con.rollback();
                            JOptionPane.showMessageDialog(this,
                                    "This student cannot be deleted because " +
                                    "loan history exists.\n\n" +
                                    "Loan history must be preserved.",
                                    "Deletion Not Allowed",
                                    JOptionPane.WARNING_MESSAGE);
                            return;
                        }
                    }
                }

                try (PreparedStatement deletePs =
                             con.prepareStatement(deleteSql)) {
                    deletePs.setObject(1, studentId);

                    if (deletePs.executeUpdate() == 1) {
                        con.commit();
                        JOptionPane.showMessageDialog(this,
                                "Student deleted successfully.");
                    } else {
                        con.rollback();
                        JOptionPane.showMessageDialog(this,
                                "Student was not deleted.");
                    }
                }

                historyModel.setRowCount(0);
                loadStudents(searchField.getText().trim());

            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            } finally {
                con.setAutoCommit(true);
            }

        } catch (SQLException ex) {
            showError("Could not delete student: " + ex.getMessage());
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(
                this, message, "Database Error",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
