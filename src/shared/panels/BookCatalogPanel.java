package shared.panels;

import common.database.DatabaseConnection;
import java.awt.*;
import java.sql.*;
import java.util.regex.Pattern;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

public class BookCatalogPanel extends JPanel {

    private JTable bookTable;
    private DefaultTableModel tableModel;
    //designing the BookCatalogPanel constructor to create the panel for displaying book catalog
    public BookCatalogPanel() {          //constructor
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(34, 34, 38));
        setBorder(
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );
        //non-editable columns for the book catalog table
        String[] columns = {
            "Book ID",
            "Title",
            "Author",
            "ISBN",
            "Total Copies",
            "Available Copies"
        };
       
//creating a table model for the book catalog table
        tableModel = new DefaultTableModel(columns, 0) {
            @Override    //runtime polymorphism 
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        bookTable = new JTable(tableModel);
        bookTable.setRowHeight(30);
        bookTable.setFont(new Font("Arial", Font.PLAIN, 13));
        bookTable.setBackground(new Color(45, 45, 50));
        bookTable.setForeground(new Color(235, 231, 220));
        bookTable.setGridColor(new Color(75, 75, 80));
        bookTable.setSelectionBackground(new Color(100, 85, 55));
        bookTable.setSelectionForeground(Color.WHITE);

        bookTable.getTableHeader().setBackground(new Color(55, 50, 42));
        bookTable.getTableHeader().setForeground(new Color(210, 180, 100));
        bookTable.getTableHeader().setFont(
            new Font("Arial", Font.BOLD, 13)
        );

        JScrollPane scrollPane = new JScrollPane(bookTable);
        scrollPane.getViewport().setBackground(new Color(45, 45, 50));
        
JPanel topPanel = new JPanel(new BorderLayout(10, 0));
topPanel.setBackground(new Color(34, 34, 38));

JLabel heading = new JLabel("Book Catalog");
heading.setFont(new Font("Arial", Font.BOLD, 24));
heading.setForeground(new Color(210, 180, 100));

JTextField searchField = new JTextField();
searchField.setFont(new Font("Arial", Font.PLAIN, 14));
searchField.setPreferredSize(new Dimension(250, 35));
searchField.setToolTipText("Search by title, author, or ISBN");

JButton searchButton = new JButton("Search");
searchButton.setBackground(new Color(210, 180, 100));
searchButton.setForeground(Color.BLACK);
searchButton.setFocusPainted(false);

JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
searchPanel.setBackground(new Color(34, 34, 38));
searchPanel.add(searchField);
searchPanel.add(searchButton);
TableRowSorter<DefaultTableModel> sorter =
        new TableRowSorter<>(tableModel);

bookTable.setRowSorter(sorter);

//event listener for the search button
searchButton.addActionListener(e -> {
    String text = searchField.getText().trim();

    if (text.isEmpty()) {
        sorter.setRowFilter(null);
    } else {
        sorter.setRowFilter(
            RowFilter.regexFilter(
                "(?i)" + Pattern.quote(text), 1, 2, 3
            )
        );
    }
});

topPanel.add(heading, BorderLayout.WEST);
topPanel.add(searchPanel, BorderLayout.EAST);

add(topPanel, BorderLayout.NORTH);

        add(scrollPane, BorderLayout.CENTER);
      loadBooks();
    }
    
private void loadBooks() {
    String sql = "SELECT book_id, title, author, isbn, " +
                 "total_copies, available_copies FROM books";

    try (Connection connection = DatabaseConnection.getConnection();
         PreparedStatement statement = connection.prepareStatement(sql);
         ResultSet result = statement.executeQuery()) {

        tableModel.setRowCount(0);

        while (result.next()) {
            Object[] row = {
                result.getInt("book_id"),
                result.getString("title"),
                result.getString("author"),
                result.getString("isbn"),
                result.getInt("total_copies"),
                result.getInt("available_copies")
            };

            tableModel.addRow(row);
        }

    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(
            this,
            "Unable to load books: " + ex.getMessage(),
            "Database Error",
            JOptionPane.ERROR_MESSAGE
        );
    }
}

}

