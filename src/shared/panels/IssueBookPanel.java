
package shared.panels;

import common.service.LibraryService;
import java.awt.*;
import javax.swing.*;

public class IssueBookPanel extends JPanel {     //inheirits from JPanel class
//private JTextField studentIdField;
    private LibraryService libraryService = new LibraryService();
    private JTextField studentIdField;
    private JTextField bookIdField;
    
    // designing the IssueBookPanel constructor to create the panel for issuing books
    public IssueBookPanel() {   
        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(34, 34, 38));
        setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        //creating heading label for the panel
        JLabel heading = new JLabel("Issue a Book");
        heading.setFont(new Font("Arial", Font.BOLD, 26));
        heading.setForeground(new Color(210, 180, 100));

        //creating a form panel to hold the input fields and button
        JPanel form = new JPanel(new GridLayout(3, 2, 12, 15));
        form.setBackground(new Color(34, 34, 38));

        JLabel studentLabel = new JLabel("Student ID:");
        studentLabel.setForeground(Color.WHITE);

        studentIdField = new JTextField();
        studentIdField.setFont(new Font("Arial", Font.PLAIN, 16));

        JLabel bookLabel = new JLabel("Book ID:");
        bookLabel.setForeground(Color.WHITE);

        bookIdField = new JTextField();
        bookIdField.setFont(new Font("Arial", Font.PLAIN, 16));

        JButton issueButton = new JButton("Issue Book");
        issueButton.setBackground(new Color(210, 180, 100));
        issueButton.setFocusPainted(false);
        
        form.add(studentLabel);
        form.add(studentIdField);
        form.add(bookLabel);
        form.add(bookIdField);
        form.add(new JLabel(""));
        form.add(issueButton);
       
        add(heading, BorderLayout.NORTH);
        add(form, BorderLayout.CENTER);

        issueButton.addActionListener(e -> issueBook());
    }


   //method to issue a book to a student  
private void issueBook() {
    String studentText = studentIdField.getText().trim();
    String bookText = bookIdField.getText().trim();

    // Check that neither field is empty
    if (studentText.isEmpty() || bookText.isEmpty()) {
        JOptionPane.showMessageDialog(
            this,
            "Please enter both Student ID and Book ID."
        );
        return;
    }

    int studentId;
    int bookId;

    // Convert the entered IDs into integers //exception handling for invalid input
    try {
        studentId = Integer.parseInt(studentText);
        bookId = Integer.parseInt(bookText);

        if (studentId <= 0 || bookId <= 0) {
            throw new NumberFormatException();
        }
    } catch (NumberFormatException e) {
        JOptionPane.showMessageDialog(
            this,
            "Student ID and Book ID must be positive numbers."
        );
        return;
    }
// Send the borrowing request to LibraryService
try {
    libraryService.issueBook(studentId, bookId);

    JOptionPane.showMessageDialog(
        this,
        "Book issued successfully!\n" +
        "Student ID: " + studentId +
        "\nBook ID: " + bookId +
        "\nLoan period: 7 days."
    );

    studentIdField.setText("");
    bookIdField.setText("");

} catch (java.sql.SQLException e) {
    JOptionPane.showMessageDialog(
        this,
        "Database error: " + e.getMessage(),
        "Database Error",
        JOptionPane.ERROR_MESSAGE
    );
    e.printStackTrace();

} catch (Exception e) {
    JOptionPane.showMessageDialog(
        this,
        e.getMessage(),
        "Issue Failed",
        JOptionPane.WARNING_MESSAGE
    );
 }
    }

}
