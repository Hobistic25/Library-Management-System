
package librarian;

import common.service.LibraryService;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.Book;

public class ManageBooksPanel extends JPanel {

    private LibraryService libraryService = new LibraryService();
    private JTextField titleField;
    private JTextField authorField;
    private JTextField isbnField;
    private JTextField totalCopiesField;
    private JTextField searchField;

    private JTable booksTable;
    private DefaultTableModel tableModel;

    public ManageBooksPanel() {
        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(34, 34, 38));
        setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        JLabel heading = new JLabel("Manage Books");
        heading.setFont(new Font("Arial", Font.BOLD, 26));
        heading.setForeground(new Color(210, 180, 100));

        searchField = new JTextField(18);
        JButton searchButton = new JButton("Search");
        JButton refreshButton = new JButton("Show All");

        searchButton.addActionListener(e -> loadBooks(searchField.getText().trim()));
        refreshButton.addActionListener(e -> {
            searchField.setText("");
            loadBooks("");
        });

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.setBackground(new Color(34, 34, 38));
        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(refreshButton);

        JPanel top = new JPanel(new BorderLayout(10, 12));
        top.setBackground(new Color(34, 34, 38));
        top.add(heading, BorderLayout.NORTH);
        top.add(searchPanel, BorderLayout.CENTER);

        tableModel = new DefaultTableModel(
            new String[]{"Book ID", "Title", "Author", "ISBN",
                         "Total Copies", "Available Copies"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        booksTable = new JTable(tableModel);
        booksTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        booksTable.setRowHeight(25);

        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.add(new JScrollPane(booksTable), BorderLayout.CENTER);

        titleField = new JTextField(20);
        authorField = new JTextField(20);
        isbnField = new JTextField(20);
        totalCopiesField = new JTextField(20);

        JPanel form = new JPanel(new GridLayout(4, 2, 10, 8));
        form.add(new JLabel("Title:"));
        form.add(titleField);
        form.add(new JLabel("Author:"));
        form.add(authorField);
        form.add(new JLabel("ISBN:"));
        form.add(isbnField);
        form.add(new JLabel("Total Copies:"));
        form.add(totalCopiesField);

        JButton addButton = new JButton("Add Book");
        JButton updateButton = new JButton("Update Selected");
        JButton deleteButton = new JButton("Delete Selected");
        JButton clearButton = new JButton("Clear Form");

        addButton.addActionListener(e -> addBook());
        updateButton.addActionListener(e -> updateBook());
        deleteButton.addActionListener(e -> deleteBook());
        clearButton.addActionListener(e -> clearForm());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(addButton);
        buttons.add(updateButton);
        buttons.add(deleteButton);
        buttons.add(clearButton);

        JPanel bottom = new JPanel(new BorderLayout(8, 8));
        bottom.add(form, BorderLayout.CENTER);
        bottom.add(buttons, BorderLayout.SOUTH);

        add(top, BorderLayout.NORTH);
        add(tablePanel, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        booksTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillFormFromSelection();
            }
        });

        loadBooks("");
    }

    private void loadBooks(String search) {

    tableModel.setRowCount(0);

    try {
        List<Book> books = libraryService.getAllBooks(search);

        for (Book book : books) {

            tableModel.addRow(new Object[] {
                book.getBookId(),
                book.getTitle(),
                book.getAuthor(),
                book.getIsbn(),
                book.getTotalCopies(),
                book.getAvailableCopies()
            });
        }

    } catch (Exception e) {
        showError("Could not load books: " + e.getMessage());
    }
}

private void addBook() {

    String title = titleField.getText().trim();
    String author = authorField.getText().trim();
    String isbn = isbnField.getText().trim();

    if (title.isEmpty() || author.isEmpty()
            || isbn.isEmpty() || totalCopiesField.getText().trim().isEmpty()) {

        showError("Please fill in all four fields.");
        return;
    }

    int totalCopies;

    try {
        totalCopies = Integer.parseInt(totalCopiesField.getText().trim());

        if (totalCopies <= 0) {
            throw new NumberFormatException();
        }

    } catch (NumberFormatException e) {
        showError("Total copies must be a positive whole number.");
        return;
    }

    try {
        libraryService.addBook(title, author, isbn, totalCopies);

        JOptionPane.showMessageDialog(this, "Book added successfully!");

        clearForm();
        loadBooks("");

    } catch (Exception e) {
        showError("Could not add book: " + e.getMessage());
    }
}

    private void fillFormFromSelection() {
        int row = booksTable.getSelectedRow();

        if (row < 0) {
            return;
        }

        int modelRow = booksTable.convertRowIndexToModel(row);

        titleField.setText(tableModel.getValueAt(modelRow, 1).toString());
        authorField.setText(tableModel.getValueAt(modelRow, 2).toString());
        isbnField.setText(tableModel.getValueAt(modelRow, 3).toString());
        totalCopiesField.setText(tableModel.getValueAt(modelRow, 4).toString());
    }

    private void updateBook() {
        int row = booksTable.getSelectedRow();

        if (row < 0) {
            showError("Select a book from the table first.");
            return;
        }

        int modelRow = booksTable.convertRowIndexToModel(row);
        int bookId = Integer.parseInt(
            tableModel.getValueAt(modelRow, 0).toString()
        );

        String title = titleField.getText().trim();
        String author = authorField.getText().trim();
        String isbn = isbnField.getText().trim();

        if (title.isEmpty() || author.isEmpty() || isbn.isEmpty()
                || totalCopiesField.getText().trim().isEmpty()) {
            showError("Please fill in all four fields.");
            return;
        }

        int totalCopies;

        try {
            totalCopies = Integer.parseInt(totalCopiesField.getText().trim());
            if (totalCopies <= 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            showError("Total copies must be a positive whole number.");
            return;
        }

        try {
    libraryService.updateBook(
        bookId,
        title,
        author,
        isbn,
        totalCopies
    );

    JOptionPane.showMessageDialog(
        this,
        "Book updated successfully!"
    );

    clearForm();
    loadBooks("");

} catch (Exception e) {
    showError(e.getMessage());
}
    }

    private void deleteBook() {

    int row = booksTable.getSelectedRow();

    if (row < 0) {
        showError("Select a book from the table first.");
        return;
    }

    int modelRow = booksTable.convertRowIndexToModel(row);

    int bookId = Integer.parseInt(
        tableModel.getValueAt(modelRow, 0).toString()
    );

    int choice = JOptionPane.showConfirmDialog(
        this,
        "Delete this book permanently? This is allowed only " +
        "if the book has no loan history.",
        "Confirm Delete",
        JOptionPane.YES_NO_OPTION,
        JOptionPane.WARNING_MESSAGE
    );

    if (choice != JOptionPane.YES_OPTION) {
        return;
    }

    try {
        libraryService.deleteBook(bookId);

        JOptionPane.showMessageDialog(
            this,
            "Book deleted successfully!"
        );

        clearForm();
        loadBooks("");

    } catch (Exception e) {
        showError(e.getMessage());
    }
}
    private void clearForm() {
        titleField.setText("");
        authorField.setText("");
        isbnField.setText("");
        totalCopiesField.setText("");
        booksTable.clearSelection();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(
            this, message, "Manage Books",
            JOptionPane.WARNING_MESSAGE
        );
    }
}
