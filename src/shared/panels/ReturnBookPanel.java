
package shared.panels;

import common.service.LibraryService;
import java.awt.*;
import java.math.BigDecimal;
import javax.swing.*;

public class ReturnBookPanel extends JPanel {

    private JTextField loanIdField;
    private LibraryService libraryService = new LibraryService();
    public ReturnBookPanel() {
        setLayout(new BorderLayout(15, 20));
        setBackground(new Color(34, 34, 38));
        setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JLabel heading = new JLabel("Return a Book");
        heading.setFont(new Font("Arial", Font.BOLD, 26));
        heading.setForeground(new Color(210, 180, 100));

        JLabel instruction = new JLabel(
            "Enter the Loan ID of the book being returned."
        );
        instruction.setForeground(Color.WHITE);

        JPanel form = new JPanel(new GridLayout(2, 2, 12, 15));
        form.setBackground(new Color(34, 34, 38));

        JLabel loanLabel = new JLabel("Loan ID:");
        loanLabel.setForeground(Color.WHITE);

        loanIdField = new JTextField();
        loanIdField.setFont(new Font("Arial", Font.PLAIN, 16));

        JButton returnButton = new JButton("Return Book");
        returnButton.setBackground(new Color(210, 180, 100));
        returnButton.setFocusPainted(false);

        form.add(loanLabel);
        form.add(loanIdField);
        form.add(new JLabel(""));
        form.add(returnButton);

        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setBackground(new Color(34, 34, 38));
        top.add(heading);
        top.add(Box.createVerticalStrut(10));
        top.add(instruction);

        add(top, BorderLayout.NORTH);
        add(form, BorderLayout.CENTER);

        returnButton.addActionListener(e -> returnBook());
    }

    private void returnBook() {
        String text = loanIdField.getText().trim();

        if (text.isEmpty()) {
            JOptionPane.showMessageDialog(
                this, "Please enter a Loan ID."
            );
            return;
        }

        int loanId;

        try {
            loanId = Integer.parseInt(text);

            if (loanId <= 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(
                this, "Loan ID must be a positive number."
            );
            return;
        }
        // Send return request to LibraryService
try {

    BigDecimal fineAmount = libraryService.returnBook(loanId);

    String message = "Book returned successfully!";

    if (fineAmount.compareTo(BigDecimal.ZERO) > 0) {
        message += "\nOverdue fine: ₹" + fineAmount;
    } else {
        message += "\nNo overdue fine.";
    }

    JOptionPane.showMessageDialog(this, message);

    loanIdField.setText("");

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
        "Return Failed",
        JOptionPane.WARNING_MESSAGE
    );
}
    }
    
}