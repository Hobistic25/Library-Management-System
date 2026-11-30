
package shared.panels;

import common.service.LibraryService;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class FinesPanel extends JPanel {

    private LibraryService libraryService = new LibraryService();
    private JTextField loanIdField;
    private JTextField paymentField;
    private JTable finesTable;
    private DefaultTableModel tableModel;

    public FinesPanel() {
        setLayout(new BorderLayout(15, 20));
        setBackground(new Color(34, 34, 38));
        setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        JLabel heading = new JLabel("Fines & Payments");
        heading.setFont(new Font("Arial", Font.BOLD, 26));
        heading.setForeground(new Color(210, 180, 100));

        loanIdField = new JTextField(8);
        paymentField = new JTextField(8);

        JButton calculateButton = new JButton("Calculate Fine");
        JButton payButton = new JButton("Record Payment");
        JButton refreshButton = new JButton("Refresh");

        calculateButton.addActionListener(e -> calculateFine());
        payButton.addActionListener(e -> recordPayment());
        refreshButton.addActionListener(e -> loadFines());

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        controls.setBackground(new Color(34, 34, 38));

        controls.add(new JLabel("Loan ID:"));
        controls.add(loanIdField);
        controls.add(calculateButton);
        controls.add(new JLabel("Payment (₹):"));
        controls.add(paymentField);
        controls.add(payButton);
        controls.add(refreshButton);

        tableModel = new DefaultTableModel(
            new String[]{"Fine ID", "Loan ID", "Fine Amount (₹)",
                         "Amount Paid (₹)", "Balance (₹)", "Created At"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        finesTable = new JTable(tableModel);
        finesTable.setRowHeight(28);
        finesTable.setBackground(new Color(45, 45, 50));
        finesTable.setForeground(Color.WHITE);
        finesTable.setGridColor(new Color(80, 80, 85));
        finesTable.getTableHeader().setBackground(new Color(60, 55, 45));
        finesTable.getTableHeader().setForeground(new Color(210, 180, 100));

        JPanel top = new JPanel(new BorderLayout(10, 15));
        top.setBackground(new Color(34, 34, 38));
        top.add(heading, BorderLayout.NORTH);
        top.add(controls, BorderLayout.CENTER);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(finesTable), BorderLayout.CENTER);

        loadFines();
    }

    private void calculateFine() {

    try {
        int loanId = Integer.parseInt(loanIdField.getText().trim());

        if (loanId <= 0) {
            JOptionPane.showMessageDialog(this, "Enter a valid Loan ID.");
            return;
        }

        BigDecimal fineAmount = libraryService.calculateFine(loanId);

        if (fineAmount.compareTo(BigDecimal.ZERO) == 0) {

            JOptionPane.showMessageDialog(
                this,
                "No overdue fine is due for this loan."
            );

        } else {

            JOptionPane.showMessageDialog(
                this,
                "Fine amount: ₹" + fineAmount
            );
        }

        loadFines();

    } catch (NumberFormatException e) {

        JOptionPane.showMessageDialog(this, "Enter a valid Loan ID.");

    } catch (Exception e) {

        JOptionPane.showMessageDialog(
            this,
            e.getMessage(),
            "Fine Calculation Failed",
            JOptionPane.ERROR_MESSAGE
        );
    }
}

   private void recordPayment() {

    int selectedRow = finesTable.getSelectedRow();

    if (selectedRow == -1) {
        JOptionPane.showMessageDialog(
            this,
            "Please select a fine record first."
        );
        return;
    }

    try {
        int fineId = (int) tableModel.getValueAt(selectedRow, 0);

        BigDecimal payment =
            new BigDecimal(paymentField.getText().trim());

        if (payment.compareTo(BigDecimal.ZERO) <= 0) {
            JOptionPane.showMessageDialog(
                this,
                "Enter a payment greater than zero."
            );
            return;
        }

        libraryService.recordFinePayment(fineId, payment);

        paymentField.setText("");

        JOptionPane.showMessageDialog(
            this,
            "Payment recorded successfully."
        );

        loadFines();

    } catch (NumberFormatException e) {

        JOptionPane.showMessageDialog(
            this,
            "Enter a valid payment amount."
        );

    } catch (Exception e) {

        JOptionPane.showMessageDialog(
            this,
            e.getMessage(),
            "Payment Failed",
            JOptionPane.ERROR_MESSAGE
        );
    }
}

    private void loadFines() {

    tableModel.setRowCount(0);

    try {

        List<Object[]> fines = libraryService.getAllFines();

        for (Object[] fine : fines) {
            tableModel.addRow(fine);
        }

    } catch (Exception e) {

        JOptionPane.showMessageDialog(
            this,
            "Unable to load fine records: " + e.getMessage(),
            "Database Error",
            JOptionPane.ERROR_MESSAGE
        );
    }
}
}
