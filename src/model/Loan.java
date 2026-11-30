
package model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

// Represents a borrowing record from the loans table.
public class Loan {

    private int loanId;
    private LocalDate issueDate;
    private LocalDate dueDate;
    private LocalDate returnDate;

    private static final BigDecimal FINE_PER_DAY =
            new BigDecimal("10.00");

    public Loan(int loanId, LocalDate issueDate,
                LocalDate dueDate, LocalDate returnDate) {

        this.loanId = loanId;
        this.issueDate = issueDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
    }

    public int getLoanId() {
        return loanId;
    }

    public LocalDate getIssueDate() {
        return issueDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    // Checks whether the loan is overdue.
    public boolean isOverdue() {
        LocalDate endDate = (returnDate == null)
                ? LocalDate.now() : returnDate;

        return endDate.isAfter(dueDate);
    }

    // Calculates the fine at Rs. 10 per overdue day.
    public BigDecimal calculateFine() {
        LocalDate endDate = (returnDate == null)
                ? LocalDate.now() : returnDate;

        long overdueDays = Math.max(
                0, ChronoUnit.DAYS.between(dueDate, endDate)
        );

        return FINE_PER_DAY.multiply(
                BigDecimal.valueOf(overdueDays)
        );
    }
}
