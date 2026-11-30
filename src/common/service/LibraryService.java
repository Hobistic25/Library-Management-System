
package common.service;

import model.Book;
import java.util.List;
import java.util.ArrayList;
import java.math.BigDecimal;
import common.database.DatabaseManager;
import model.Book;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

// Handles the library's borrowing operations
public class LibraryService {

    public void issueBook(int studentId, int bookId)
            throws Exception {

        // Get database connection and start transaction
        try (Connection con = DatabaseManager.getConnection()) {

            con.setAutoCommit(false);

            try {

                // 1. Check whether the student exists
                String studentSQL =
                    "SELECT student_id FROM students WHERE student_id = ?";

                try (PreparedStatement ps =
                         con.prepareStatement(studentSQL)) {

                    ps.setInt(1, studentId);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new Exception(
                                "Student ID does not exist."
                            );
                        }
                    }
                }

                // 2. Lock book row and check available copies
                String bookSQL =
                    "SELECT available_copies FROM books " +
                    "WHERE book_id = ? FOR UPDATE";

                try (PreparedStatement ps =
                         con.prepareStatement(bookSQL)) {

                    ps.setInt(1, bookId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            throw new Exception(
                                "Book ID does not exist."
                            );
                        }

                        if (rs.getInt("available_copies") <= 0) {
                            throw new Exception(
                                "No copies of this book are currently available."
                            );
                        }
                    }
                }

                // 3. Check the student's active loan count
                String countSQL =
                    "SELECT COUNT(*) FROM loans " +
                    "WHERE student_id = ? AND status = 'ISSUED'";

                try (PreparedStatement ps =
                         con.prepareStatement(countSQL)) {

                    ps.setInt(1, studentId);

                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();

                        if (rs.getInt(1) >= 3) {
                            throw new Exception(
                                "This student already has 3 books issued. " +
                                "Return a book before borrowing another."
                            );
                        }
                    }
                }

                // 4. Insert new loan with a 7-day period
                String insertSQL =
                    "INSERT INTO loans " +
                    "(student_id, book_id, issue_date, due_date, " +
                    "return_date, status) " +
                    "VALUES (?, ?, CURDATE(), DATE_ADD(CURDATE(), " +
                    "INTERVAL 7 DAY), NULL, 'ISSUED')";

                try (PreparedStatement ps =
                         con.prepareStatement(insertSQL)) {

                    ps.setInt(1, studentId);
                    ps.setInt(2, bookId);
                    ps.executeUpdate();
                }

                // 5. Decrease available book copies
                String updateSQL =
                    "UPDATE books SET available_copies = " +
                    "available_copies - 1 " +
                    "WHERE book_id = ? AND available_copies > 0";

                try (PreparedStatement ps =
                         con.prepareStatement(updateSQL)) {

                    ps.setInt(1, bookId);

                    if (ps.executeUpdate() != 1) {
                        throw new Exception(
                            "Could not update book availability."
                        );
                    }
                }

                // Save the transaction
                con.commit();

            } catch (Exception e) {

                // Undo changes if any operation fails
                con.rollback();
                throw e;

            } finally {

                con.setAutoCommit(true);
            }
        }
    }


public BigDecimal returnBook(int loanId) throws Exception {

    try (Connection con = DatabaseManager.getConnection()) {

        con.setAutoCommit(false);

        try {
            int bookId;
            long overdueDays;

            // 1. Find and lock the active loan
            String loanSQL =
                "SELECT book_id, " +
                "GREATEST(DATEDIFF(CURDATE(), due_date), 0) " +
                "AS overdue_days FROM loans " +
                "WHERE loan_id = ? AND status = 'ISSUED' " +
                "AND return_date IS NULL FOR UPDATE";

            try (PreparedStatement ps =
                     con.prepareStatement(loanSQL)) {

                ps.setInt(1, loanId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {
                        throw new Exception(
                            "No active loan found with this Loan ID."
                        );
                    }

                    bookId = rs.getInt("book_id");
                    overdueDays = rs.getLong("overdue_days");
                }
            }

            // 2. Calculate fine: ₹10 per overdue day
            BigDecimal fineAmount =
                new BigDecimal("10.00")
                    .multiply(BigDecimal.valueOf(overdueDays));

            // 3. Mark the loan as returned
            String returnSQL =
                "UPDATE loans SET return_date = CURDATE(), " +
                "status = 'RETURNED' WHERE loan_id = ? " +
                "AND status = 'ISSUED' AND return_date IS NULL";

            try (PreparedStatement ps =
                     con.prepareStatement(returnSQL)) {

                ps.setInt(1, loanId);

                if (ps.executeUpdate() != 1) {
                    throw new Exception(
                        "The loan could not be marked as returned."
                    );
                }
            }

            // 4. Restore one available book copy
            String bookSQL =
                "UPDATE books SET available_copies = " +
                "available_copies + 1 " +
                "WHERE book_id = ? AND available_copies < total_copies";

            try (PreparedStatement ps =
                     con.prepareStatement(bookSQL)) {

                ps.setInt(1, bookId);

                if (ps.executeUpdate() != 1) {
                    throw new Exception(
                        "Could not update the book's available copies."
                    );
                }
            }

           // 5. Save fine only if the book is overdue
if (overdueDays > 0) {

    String fineSQL =
        "INSERT INTO fines " +
        "(loan_id, fine_amount, amount_paid) " +
        "VALUES (?, ?, 0.00) " +
        "ON DUPLICATE KEY UPDATE " +
        "fine_amount = GREATEST(amount_paid, VALUES(fine_amount))";

    try (PreparedStatement ps =
             con.prepareStatement(fineSQL)) {

        ps.setInt(1, loanId);
        ps.setBigDecimal(2, fineAmount);
        ps.executeUpdate();
    }
}

            // 6. Commit all changes together
            con.commit();

            return fineAmount;

        } catch (Exception e) {

            con.rollback();
            throw e;

        } finally {
            con.setAutoCommit(true);
        }
    }
}
public BigDecimal calculateFine(int loanId) throws Exception {

    try (Connection con = DatabaseManager.getConnection()) {

        con.setAutoCommit(false);

        try {
            long overdueDays;

            String sql =
                "SELECT GREATEST(" +
                "DATEDIFF(COALESCE(return_date, CURDATE()), due_date), 0) " +
                "AS overdue_days FROM loans WHERE loan_id = ?";

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, loanId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {
                        throw new Exception("Loan ID not found.");
                    }

                    overdueDays = rs.getLong("overdue_days");
                }
            }

            BigDecimal fineAmount =
                new BigDecimal("10.00")
                    .multiply(BigDecimal.valueOf(overdueDays));

            if (overdueDays == 0) {
                con.commit();
                return BigDecimal.ZERO;
            }

            // Check whether a fine already exists for this loan
            String checkSQL =
                "SELECT amount_paid FROM fines " +
                "WHERE loan_id = ? FOR UPDATE";

            try (PreparedStatement ps = con.prepareStatement(checkSQL)) {

                ps.setInt(1, loanId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {

                        BigDecimal amountPaid =
                            rs.getBigDecimal("amount_paid");

                        if (amountPaid.compareTo(fineAmount) > 0) {
                            fineAmount = amountPaid;
                        }

                        String updateSQL =
                            "UPDATE fines SET fine_amount = ? " +
                            "WHERE loan_id = ?";

                        try (PreparedStatement update =
                                 con.prepareStatement(updateSQL)) {

                            update.setBigDecimal(1, fineAmount);
                            update.setInt(2, loanId);
                            update.executeUpdate();
                        }

                    } else {

                        String insertSQL =
                            "INSERT INTO fines " +
                            "(loan_id, fine_amount, amount_paid) " +
                            "VALUES (?, ?, 0.00)";

                        try (PreparedStatement insert =
                                 con.prepareStatement(insertSQL)) {

                            insert.setInt(1, loanId);
                            insert.setBigDecimal(2, fineAmount);
                            insert.executeUpdate();
                        }
                    }
                }
            }

            con.commit();
            return fineAmount;

        } catch (Exception e) {
            con.rollback();
            throw e;

        } finally {
            con.setAutoCommit(true);
        }
    }
}
public void recordFinePayment(
        int fineId, BigDecimal payment) throws Exception {

    if (payment == null ||
        payment.compareTo(BigDecimal.ZERO) <= 0) {

        throw new Exception("Enter a valid payment amount.");
    }

    try (Connection con = DatabaseManager.getConnection()) {

        con.setAutoCommit(false);

        try {
            BigDecimal fineAmount;
            BigDecimal amountPaid;

            String selectSQL =
                "SELECT fine_amount, amount_paid " +
                "FROM fines WHERE fine_id = ? FOR UPDATE";

            try (PreparedStatement ps =
                     con.prepareStatement(selectSQL)) {

                ps.setInt(1, fineId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {
                        throw new Exception("Fine record not found.");
                    }

                    fineAmount = rs.getBigDecimal("fine_amount");
                    amountPaid = rs.getBigDecimal("amount_paid");
                }
            }

            BigDecimal balance = fineAmount.subtract(amountPaid);

            if (payment.compareTo(balance) > 0) {
                throw new Exception(
                    "Payment exceeds the remaining balance of ₹" + balance
                );
            }

            String updateSQL =
                "UPDATE fines SET amount_paid = amount_paid + ? " +
                "WHERE fine_id = ?";

            try (PreparedStatement ps =
                     con.prepareStatement(updateSQL)) {

                ps.setBigDecimal(1, payment);
                ps.setInt(2, fineId);

                if (ps.executeUpdate() != 1) {
                    throw new Exception("Payment could not be recorded.");
                }
            }

            con.commit();

        } catch (Exception e) {
            con.rollback();
            throw e;

        } finally {
            con.setAutoCommit(true);
        }
    }
}
public List<Object[]> getAllFines() throws SQLException {

    List<Object[]> fines = new ArrayList<>();

    String sql =
        "SELECT fine_id, loan_id, fine_amount, amount_paid, " +
        "(fine_amount - amount_paid) AS balance, created_at " +
        "FROM fines ORDER BY fine_id DESC";

    try (Connection con = DatabaseManager.getConnection();
         PreparedStatement ps = con.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        while (rs.next()) {

            fines.add(new Object[] {
                rs.getInt("fine_id"),
                rs.getInt("loan_id"),
                rs.getBigDecimal("fine_amount"),
                rs.getBigDecimal("amount_paid"),
                rs.getBigDecimal("balance"),
                rs.getTimestamp("created_at")
            });
        }
    }

    return fines;
}
public List<Book> getAllBooks(String search) throws SQLException {

    List<Book> books = new ArrayList<>();

    String sql =
    "SELECT book_id, title, author, isbn, total_copies, " +
    "available_copies FROM books " +
    "WHERE CAST(book_id AS CHAR) LIKE ? " +
    "OR title LIKE ? OR author LIKE ? OR isbn LIKE ? " +
    "ORDER BY book_id";

    try (Connection con = DatabaseManager.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {

        String pattern = "%" + search + "%";

        ps.setString(1, pattern);
        ps.setString(2, pattern);
        ps.setString(3, pattern);
        ps.setString(4, pattern);

        try (ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Book book = new Book(
    rs.getInt("book_id"),
    rs.getString("title"),
    rs.getString("author"),
    rs.getString("isbn"),
    rs.getInt("total_copies"),
    rs.getInt("available_copies")
);

                books.add(book);
            }
        }
    }

    return books;
}
public void addBook(
        String title,
        String author,
        String isbn,
        int totalCopies) throws SQLException {

    String sql =
        "INSERT INTO books " +
        "(title, author, isbn, total_copies, available_copies) " +
        "VALUES (?, ?, ?, ?, ?)";

    try (Connection con = DatabaseManager.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setString(1, title);
        ps.setString(2, author);
        ps.setString(3, isbn);
        ps.setInt(4, totalCopies);
        ps.setInt(5, totalCopies);

        ps.executeUpdate();
    }
}
public void updateBook(
        int bookId,
        String title,
        String author,
        String isbn,
        int totalCopies) throws Exception {

    try (Connection con = DatabaseManager.getConnection()) {

        con.setAutoCommit(false);

        try {
            int borrowedCopies;

            // 1. Lock the book record and check borrowed copies
            String checkSQL =
                "SELECT total_copies, available_copies " +
                "FROM books WHERE book_id = ? FOR UPDATE";

            try (PreparedStatement ps =
                     con.prepareStatement(checkSQL)) {

                ps.setInt(1, bookId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {
                        throw new Exception("Book not found.");
                    }

                    borrowedCopies =
                        rs.getInt("total_copies") -
                        rs.getInt("available_copies");
                }
            }

            // 2. Do not allow total copies below borrowed copies
            if (totalCopies < borrowedCopies) {
                throw new Exception(
                    "Total copies cannot be less than the " +
                    borrowedCopies + " copies currently borrowed."
                );
            }

            // 3. Update book details and available copies
            String updateSQL =
                "UPDATE books SET title = ?, author = ?, isbn = ?, " +
                "total_copies = ?, available_copies = ? " +
                "WHERE book_id = ?";

            try (PreparedStatement ps =
                     con.prepareStatement(updateSQL)) {

                ps.setString(1, title);
                ps.setString(2, author);
                ps.setString(3, isbn);
                ps.setInt(4, totalCopies);
                ps.setInt(5, totalCopies - borrowedCopies);
                ps.setInt(6, bookId);

                if (ps.executeUpdate() != 1) {
                    throw new Exception("Book could not be updated.");
                }
            }

            con.commit();

        } catch (Exception e) {

            con.rollback();
            throw e;

        } finally {
            con.setAutoCommit(true);
        }
    }
}
public void deleteBook(int bookId) throws Exception {

    try (Connection con = DatabaseManager.getConnection()) {

        con.setAutoCommit(false);

        try {

            // 1. Lock the book record
            String lockSQL =
                "SELECT book_id FROM books " +
                "WHERE book_id = ? FOR UPDATE";

            try (PreparedStatement ps =
                     con.prepareStatement(lockSQL)) {

                ps.setInt(1, bookId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {
                        throw new Exception("Book not found.");
                    }
                }
            }

            // 2. Check whether loan history exists
            String historySQL =
                "SELECT COUNT(*) FROM loans WHERE book_id = ?";

            try (PreparedStatement ps =
                     con.prepareStatement(historySQL)) {

                ps.setInt(1, bookId);

                try (ResultSet rs = ps.executeQuery()) {

                    rs.next();

                    if (rs.getInt(1) > 0) {
                        throw new Exception(
                            "This book has loan history and cannot be deleted."
                        );
                    }
                }
            }

            // 3. Delete the book
            String deleteSQL =
                "DELETE FROM books WHERE book_id = ?";

            try (PreparedStatement ps =
                     con.prepareStatement(deleteSQL)) {

                ps.setInt(1, bookId);

                if (ps.executeUpdate() != 1) {
                    throw new Exception("Book could not be deleted.");
                }
            }

            con.commit();

        } catch (Exception e) {

            con.rollback();
            throw e;

        } finally {
            con.setAutoCommit(true);
        }
    }
}

}
